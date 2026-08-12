# Weekly Tracker — Milestone 0 Design

This document is the required pre-implementation design. The product specification remains the source of truth; this records the pragmatic prototype decisions used to implement it.

## A. Product architecture

Weekly Tracker is an offline-first weekly scheduling system. Recurring routine definitions generate concrete occurrences. Room stores those definitions, occurrences, edits, completion state, goals, and derived reminder records. DataStore stores lightweight app preferences. Pure Kotlin engines perform recurrence, current-state selection, conflict detection, travel/sleep calculations, reminder derivation, replanning, and balance totals. Compose screens, Android notifications, and Glance widgets consume the same repository state.

The overnight prototype uses one `app` Gradle module with package boundaries equivalent to the requested modules. Manual dependency wiring is preferred over Hilt tonight because the graph is small, startup is simple, and avoiding annotation-processing complexity improves the chance of a verified vertical slice. This can be replaced by Hilt without changing domain APIs.

## B. Information architecture

- **Today:** current or explicitly unallocated time, next blocks, departure/preparation information, sleep target, completion/skip actions, and entry to replanning.
- **Week:** Monday–Sunday agenda, date navigation, conflict indicators, block creation, and block editing.
- **Balance:** concrete category duration totals and weekly goal progress; no score or streak.
- **Settings:** sleep/wake/minimum-sleep preferences, theme, reminder explanation/permission state, and demo-data reset.
- **Onboarding:** short sleep, work, travel, priorities, protected-time, reminders, and review flow. The prototype may use a compact first-run version backed by seed data.
- **Block editor:** title/date/times plus progressive scheduling controls (fixed/movable, required/optional, normal/protected, priority, travel, preparation, reminders, notes).
- **Replanning:** reason/change input, deterministic proposal, before/after preview and explicit accept/reject; protected time is never consumed without a separate confirmation.

## C. Navigation graph

```text
Launcher -> Onboarding (first run) -> Today
Today <-> Week <-> Balance <-> Settings   [bottom navigation]
Today -> Replanning -> Proposal -> Today
Today/Week -> BlockEditor -> origin
Widget/notification deep link -> Today or BlockEditor
```

## D. Domain model

Persisted entities:

- `Category`: id, name, icon key, color, default reminder behavior, built-in flag.
- `RoutineBlock`: recurring intent with local start/end minute, recurrence rule reference, independent constraint/requirement/protection/priority, location/travel/preparation/reminder metadata, timestamps.
- `RecurrenceRule`: type, weekday set, interval, optional end date, time-zone id.
- `ScheduledBlock`: concrete local occurrence with instants and zone id, copied scheduling properties, status/source, original occurrence date, and optional routine id.
- `OccurrenceOverride`: routine id + original local date, cancellation or replacement scheduled-block id.
- `CompletionRecord`: occurrence id, status, actual start/end and note.
- `WeeklyGoal`: category, metric, target/min/max and enabled flag.
- `Reminder`: occurrence id, type, trigger instant, delivery, enabled/snooze/automatic flags.
- `LocationPreset`: type, name, optional note.
- `TravelProfile`: origin/destination, mode, estimated minutes and buffer.
- `DayOverride`: local date and temporary wake/bedtime or availability changes.

Lightweight preferences in DataStore: onboarding complete, preferred bed/wake local times, target/minimum sleep minutes, theme, and notification explanation state.

Enums include `ScheduleConstraint`, `CompletionRequirement`, `ProtectionLevel`, `Priority`, `Recurrence`, `ScheduledBlockStatus`, `ScheduledBlockSource`, `GoalMetric`, `ReminderType`, `ReminderDeliveryMode`, `LocationType`, `TravelMode`, `ConflictType`, and `ConflictSeverity`.

Derived, not independently persisted: current block, free time, departure/preparation times, conflict list, proposed replanning changes, balance totals, and widget presentation state. Reminder rows are persisted derivations so platform schedules can be rebuilt, but ScheduledBlock remains their source.

Relationships: Category 1—N RoutineBlock/ScheduledBlock/WeeklyGoal; RecurrenceRule 1—N RoutineBlock; RoutineBlock 1—N ScheduledBlock/OccurrenceOverride; ScheduledBlock 1—N Reminder/CompletionRecord; LocationPreset participates in TravelProfile origin/destination.

## E. Room schema

All ids are stable `Long` primary keys. Foreign keys use `CASCADE` only for strictly owned data (ScheduledBlock -> Reminder/CompletionRecord) and `SET NULL` or restrictive application logic when historical data must survive category/routine deletion.

Important unique/index rules:

- category name is unique case-insensitively;
- `(routineBlockId, originalOccurrenceDate)` is unique for materialized recurring occurrences;
- `(routineBlockId, originalLocalDate)` is unique for occurrence overrides;
- indexes cover scheduled start/end, routine id, category id, reminder trigger, enabled reminders, and travel origin/destination;
- Room converters serialize enums by stable name, `LocalDate` as ISO text, local minutes as integers, zone ids as text, and instants as epoch milliseconds.

The prototype database starts at schema version 1. During active prototype development destructive migration is acceptable and documented; production versions require exported schemas and explicit migrations.

## F. Scheduling engine

Recurrence retains human intent as local date + minute-of-day + zone. The generator iterates local dates, matches recurrence weekdays/intervals, resolves each local time through the stored `ZoneId`, and materializes a bounded horizon. DST gaps move to the first valid local time; overlaps choose the earlier offset consistently. A single-occurrence edit updates only its concrete ScheduledBlock and records an override. An entire-routine edit updates the template and regenerates non-completed future occurrences.

Active block is deterministic: `start <= now < end` among non-cancelled blocks; otherwise state is “Free / unallocated time.” Departure is `start - travelBefore - arrivalBuffer`; preparation is `departure - preparationBefore`.

SleepCalculator measures the usable window from the latest relevant evening end/arrival to the next configured wake time. ConflictEngine returns structured items for invalid duration, overlap, fixed overlap, insufficient travel, sleep below target/minimum, and protected-time collision. Warnings do not moralize and soft conflicts do not block manual actions.

## G. Reminder architecture

ReminderEngine deterministically derives PREPARE, LEAVE_NOW, and BLOCK_START records from persisted occurrences. Optional blocks and protected rest default to no reminders. On occurrence edit, the repository cancels platform schedules for obsolete reminder ids, replaces Room derivations transactionally, and schedules the replacements.

AlarmManager handles user-visible clock-time reminders using permission-free inexact alarms (`setAndAllowWhileIdle`) for the prototype; exact-alarm permission is not requested. WorkManager performs deferrable reconstruction/maintenance. Channels are ROUTINE, LEAVE_REMINDERS, SLEEP and ALARMS. Android 13+ notification permission is requested only after an explanation. A boot/time/timezone receiver enqueues reconstruction from Room. Notification actions update occurrence/reminder state rather than separate UI state.

## H. Widget architecture

A responsive Glance AppWidget supports compact and, if time permits, medium layouts. It opens Room through the same application repository, computes a stable `WidgetState` (current, next, leave-at, conflict/setup states), and deep-links to Today. Repository mutations request `updateAll`; boot/time rebuild also refreshes. No minute polling or live second countdowns are used.

## I. Replanning algorithm

```text
input = changed block/end time, same-day schedule, sleep settings
keep FIXED blocks unchanged except the explicitly changed source block
compute downstream overlap/travel pressure
candidates = affected MOVABLE blocks sorted by
  OPTIONAL before REQUIRED,
  LOW before MEDIUM before HIGH before CRITICAL,
  then start time and stable id
for candidate:
  search later feasible gaps outside PROTECTED blocks
  reject slots that violate fixed events, travel, or minimum sleep
  if a feasible normal slot exists, add MOVE proposal
  else if optional, add SKIP proposal
  else record unresolved consequence
if only protected capacity fits, return REQUIRES_PROTECTED_CONFIRMATION
return immutable before/after proposal; persist nothing
on explicit accept, apply all changes transactionally and retain old values for rollback
```

The same input and state always produce the same proposal.

## J. Text wireframes

```text
TODAY
Wed 12 Aug                         [warning]
NOW  Work · fixed                  until 19:00
NEXT Partner · 19:40               leave 19:00 · 40 min
[Complete] [Skip]                  [My day changed]
Tomorrow: wake 06:30 · leave 07:00
```

```text
WEEK                           [<] Aug 10–16 [>]
Mon      Tue      Wed ... Sun
09 Work  07 Gym   07 Gym   09 Family [PROTECTED]
19 Friends
         09 Work  09 Work
Legend: lock=fixed · shield=protected · dashed=optional
```

```text
BLOCK EDITOR
Title [Gym]        Date [Tue 11 Aug]
Start [07:40]      End [08:40]
Recurs [Weekly]    Edit [This occurrence v]
Movable · Required · Normal · High
Travel 40 min · Prepare 20 min · Reminder on
[Cancel] [Save]
```

```text
REPLANNING PROPOSAL
Work ends 20:00
CURRENT                 -> PROPOSED
Partner 19:40–22:00        Partner 20:40–22:00
Sleep 23:30               Sleep 23:30
Impact: Partner time decreases 1 h; sleep unchanged.
[Keep current] [Accept proposal]
```

```text
BALANCE
This week — planned / actual
Work       50 h / —
Sleep      49 h / —
Personal    5 h / —
Unallocated 18 h
No productivity score.
```

```text
ONBOARDING
Sleep -> Fixed work -> Travel -> Priorities -> Protected time
-> Reminder explanation/permission -> Review week -> Save
```

```text
COMPACT WIDGET             MEDIUM WIDGET
Work · until 19:00         18:42 · Work until 19:00
Next Partner · 19:40       19:40 Partner
Leave at 19:00             22:00 Return · 23:30 Sleep
```

## K. Testing plan

- Unit: recurrence across week/date boundaries, occurrence override isolation, active state, overlap/fixed overlap, travel feasibility, departure/preparation, sleep windows, protected collision, deterministic replanning ordering, reminder derivation/rescheduling, balance totals, DST/time-zone cases.
- Integration: Room DAO/repository persistence, seed idempotency, edit transaction, reminder replacement, widget state projection.
- UI/instrumentation where environment permits: launch/navigation, edit and reopen persistence, permission denial, replanning preview/accept, dark mode and accessibility semantics.
- Runtime: install debug APK, launch, navigate Today/Week, edit/reopen, inspect Logcat, widget and reminder behavior on an emulator/device.

## L. Implementation plan

1. Runnable single-module Compose/Room/DataStore foundation with seed and Today.
2. Recurrence/materialization, Week and functional editor, then conflicts.
3. Travel/sleep calculations and Today warnings.
4. Derived reminders, AlarmManager, WorkManager and boot/time reconstruction.
5. Shared-state Glance widget.
6. Minimal deterministic replanning flow.
7. Balance totals.
8. Accessibility/dark-mode/error-state polish and final verification/APK/report.

Every batch must compile before expanding scope.

## M. Risks and autonomous decisions

- No pre-existing project or Git history exists; the app is created from scratch.
- No connected device is currently visible. Runtime verification depends on starting an installed emulator image; build/unit tests remain mandatory regardless.
- Full drag/resize week interaction is expensive for the overnight slice; tap-to-edit and time/date editing are protected first, with drag/resize deferred if needed.
- “This and future” recurrence editing is explicitly deferrable tonight; “this occurrence” and “entire routine” are required.
- Manual dependency injection is selected for the prototype; Hilt can be introduced after the vertical slice is stable.
- Alarm delivery is inexact unless the user later opts into a genuinely exact alarm feature.
- The database uses bounded occurrence materialization to make reminders/widgets reliable; the generator extends the horizon event-wise, not through polling.

