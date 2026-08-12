# Android Weekly Routine Planner --- Product & Implementation Specification

## Role

Act as a senior Android engineer, product designer, and software
architect.

Design and implement a production-quality Android application for weekly
personal planning, routine management, and life-balance scheduling.

The application must **not** be a generic habit tracker, streak tracker,
to-do list, or motivational productivity app.

Its core purpose is:

> Help the user distribute a finite week among work, partner, friends,
> family, exercise, sleep, commuting, household maintenance, hobbies,
> entertainment, and protected personal time without allowing one area
> to silently consume all remaining time.

The product should treat **rest and unallocated time as legitimate uses
of time**.

Do not optimize for filling every free hour.

------------------------------------------------------------------------

# 1. Product principles

The application should be built around these principles:

1.  **The week is the primary planning unit.**
2.  **Time is finite and conflicts must be visible.**
3.  **Not every activity is equally movable.**
4.  **Optional activities are not failures when skipped.**
5.  **Protected time should remain protected unless the user explicitly
    overrides it.**
6.  **Sleep and travel time are real scheduling constraints.**
7.  **Rest is not an empty slot waiting to be filled.**
8.  **The application should adapt when reality deviates from the
    plan.**
9.  **Replanning must be transparent and reversible.**
10. **Avoid guilt, streaks, arbitrary productivity scores, and
    infantilizing gamification.**
11. **Notifications should help execute the plan, not punish the user
    for deviating from it.**
12. **The application must remain useful without cloud services or AI.**

------------------------------------------------------------------------

# 2. Core user question

The product should continuously help answer:

> "Given the commitments I already have, what can realistically fit into
> my week without sacrificing sleep, recovery, relationships, or the
> activities I care about?"

The application should make trade-offs explicit.

Examples:

-   "Adding this event leaves 5 h 40 min of sleep."
-   "This would remove your only protected personal block this week."
-   "You need approximately 40 minutes of travel before this activity."
-   "Moving this gym session to Thursday preserves your three-session
    weekly target."
-   "Saturday afternoon is protected time. Continue anyway?"

Do not use moralizing language such as:

-   "You failed."
-   "You broke your streak."
-   "Bad productivity."
-   "You were lazy."

------------------------------------------------------------------------

# 3. Product scope

The application is a **weekly routine operating system**, combining:

-   calendar-style time blocks;
-   recurring routines;
-   protected time;
-   weekly time budgets;
-   travel constraints;
-   sleep constraints;
-   reminders and alarms;
-   Android home-screen widgets;
-   lightweight completion tracking;
-   conflict detection;
-   manual and rule-based replanning.

It is **not** initially:

-   a project manager;
-   a social network;
-   a shared family calendar;
-   a task management suite;
-   an AI chatbot;
-   a health tracker;
-   a location-tracking service.

------------------------------------------------------------------------

# 4. Initial demo profile

The following routine is **demo/seed data only**.

Do not hard-code product behavior around this specific person or
routine.

The domain model must support arbitrary users and schedules.

## Monday

-   Work: 09:00--19:00.
-   Board games with friends after work.
-   Sleep target: 23:30.

## Tuesday

-   Wake: approximately 06:30.
-   Commute to gym/work area: 30--40 minutes by car.
-   Alternative commute by bus: approximately 60 minutes.
-   Gym is approximately 5 minutes from work.
-   Gym before work.
-   Work: 09:00--19:00.
-   Partner: after work until 22:00.
-   Return home: approximately 30--40 minutes.
-   Sleep target: 23:30.

## Wednesday

Same general structure as Tuesday:

-   Gym before work.
-   Work 09:00--19:00.
-   Partner until approximately 22:00.
-   Sleep 23:30.

## Thursday

Same general structure as Tuesday:

-   Gym before work.
-   Work 09:00--19:00.
-   Partner until approximately 22:00.
-   Sleep 23:30.

## Friday

-   Work: 09:00--19:00.
-   Friends/social activity after work.
-   Sleep may be later than the weekday target.

## Saturday

Saturday is primarily **protected personal/recovery time**.

Potential activities:

-   approximately 1 hour of household chores;
-   gardening;
-   entertainment;
-   watching series;
-   personal projects;
-   resting;
-   sleeping later;
-   seeing partner, but this must be **optional**, not a fixed recurring
    commitment.

The application must not interpret an empty Saturday as unused
productivity capacity.

## Sunday

-   Family commitments consume almost the entire day.
-   Treat these as fixed/protected commitments in the demo data.

------------------------------------------------------------------------

# 5. Domain concepts

The domain must distinguish independent scheduling properties instead of
collapsing them into one "flexibility" enum.

## 5.1 Schedule constraint

``` text
ScheduleConstraint
- FIXED
- MOVABLE
```

### FIXED

Should not be automatically moved.

Examples:

-   work;
-   medical appointment;
-   family commitment;
-   flight.

### MOVABLE

Can be rescheduled according to rules.

Examples:

-   gym;
-   gardening;
-   household chores.

------------------------------------------------------------------------

# 5.2 Completion requirement

``` text
CompletionRequirement
- REQUIRED
- OPTIONAL
```

An OPTIONAL activity must not count as a failure when skipped.

Example:

-   seeing partner on Saturday.

------------------------------------------------------------------------

# 5.3 Protection level

``` text
ProtectionLevel
- NORMAL
- PROTECTED
```

Protected blocks should not be automatically consumed by replanning.

Examples:

-   Saturday recovery time;
-   sleep;
-   deliberately reserved personal time.

The user may manually override protection after being informed of the
consequence.

------------------------------------------------------------------------

# 5.4 Priority

``` text
Priority
- LOW
- MEDIUM
- HIGH
- CRITICAL
```

Priority and movability are independent.

For example:

``` text
Work
FIXED
REQUIRED
CRITICAL
```

``` text
Gym
MOVABLE
REQUIRED
HIGH
```

``` text
Saturday partner time
MOVABLE
OPTIONAL
MEDIUM
```

``` text
Saturday rest
MOVABLE or FIXED depending on user configuration
OPTIONAL or REQUIRED depending on configuration
PROTECTED
HIGH
```

------------------------------------------------------------------------

# 5.5 Recurrence

Support:

``` text
Recurrence
- NONE
- DAILY
- WEEKLY
- CUSTOM
```

CUSTOM recurrence should be architecturally possible even if the MVP UI
initially supports only common weekly patterns.

------------------------------------------------------------------------

# 6. Categories

Provide built-in categories:

-   Work
-   Commute
-   Sleep
-   Gym
-   Partner
-   Friends
-   Family
-   Home
-   Hobbies
-   Entertainment
-   Personal Time
-   Food
-   Study
-   Health
-   Other

Allow custom categories.

Each category may have:

-   name;
-   icon;
-   color;
-   default reminder behavior.

Do not rely solely on color to communicate meaning.

------------------------------------------------------------------------

# 7. Core data model

Design the Room schema around clear domain entities.

At minimum consider:

``` text
UserSettings
Category
RoutineTemplate
RoutineBlock
ScheduledBlock
RecurrenceRule
WeeklyGoal
CompletionRecord
DayOverride
Reminder
LocationPreset
TravelProfile
```

Do not duplicate derived state unnecessarily.

------------------------------------------------------------------------

# 8. RoutineBlock

A routine definition should contain fields conceptually equivalent to:

``` text
RoutineBlock
- id
- title
- categoryId
- defaultStartTime
- defaultEndTime
- recurrenceRuleId
- scheduleConstraint
- completionRequirement
- protectionLevel
- priority
- locationId
- preparationMinutesBefore
- travelProfileId
- travelMinutesBeforeOverride
- travelMinutesAfterOverride
- notes
- remindersEnabled
- createdAt
- updatedAt
```

------------------------------------------------------------------------

# 9. ScheduledBlock

A ScheduledBlock represents an actual occurrence on a specific date.

Suggested fields:

``` text
ScheduledBlock
- id
- routineBlockId nullable
- title
- categoryId
- startDateTime
- endDateTime
- scheduleConstraint
- completionRequirement
- protectionLevel
- priority
- locationId nullable
- preparationMinutesBefore
- travelMinutesBefore
- travelMinutesAfter
- status
- source
- notes
```

Status:

``` text
ScheduledBlockStatus
- PLANNED
- ACTIVE
- COMPLETED
- SKIPPED
- CANCELLED
```

Source:

``` text
ScheduledBlockSource
- ROUTINE
- MANUAL
- REPLANNED
```

------------------------------------------------------------------------

# 10. Locations and travel

The MVP must support **manual travel durations**.

Do not require maps or geolocation.

Suggested location types:

``` text
LocationType
- NONE
- HOME
- WORK
- GYM
- CUSTOM
```

Suggested travel modes:

``` text
TravelMode
- CAR
- TRANSIT
- WALK
- BIKE
- NONE
```

A TravelProfile may contain:

``` text
TravelProfile
- id
- originLocationId
- destinationLocationId
- travelMode
- estimatedMinutes
- bufferMinutes
```

Example demo values:

-   Home → Work/Gym by car: 40 min planning value.
-   Home → Work/Gym by transit: 60 min.
-   Gym → Work: 5 min.

Use conservative planning values rather than optimistic minimums.

------------------------------------------------------------------------

# 11. Derived departure time

When applicable:

``` text
requiredDepartureTime =
activityStartTime
- travelMinutesBefore
- arrivalBufferMinutes
```

Preparation time is separate:

``` text
preparationStartTime =
requiredDepartureTime
- preparationMinutesBefore
```

Example:

``` text
Gym starts: 07:40
Travel: 40 min
Preparation: 20 min
```

Derived:

``` text
06:40 preparation
07:00 leave
07:40 gym
```

Do not persist derived values unless there is a compelling
implementation reason.

------------------------------------------------------------------------

# 12. Sleep model

Sleep must be a first-class scheduling constraint.

UserSettings should include:

``` text
sleepTargetDurationMinutes
preferredBedtime
preferredWakeTime
minimumAcceptableSleepMinutes
```

The conflict engine must detect when planned events reduce sleep.

Example:

> "If you return home at 00:20 and wake at 06:30, your available sleep
> window is approximately 6 h 10 min."

Do not diagnose health conditions or make medical claims.

Treat sleep warnings as scheduling information.

------------------------------------------------------------------------

# 13. Weekly goals / time budgets

Allow approximate weekly targets.

Examples:

``` text
Gym: 3 sessions
Partner: 3 evenings
Friends: 2 blocks
Gardening: 1–2 hours
Household: 1 hour
Personal time: minimum 4 hours
Sleep: minimum configured duration/night
```

Goals may use:

``` text
GoalMetric
- SESSION_COUNT
- DURATION_MINUTES
- MINIMUM_DURATION
- MAXIMUM_DURATION
```

Do not turn goals into streaks.

Do not show arbitrary productivity percentages.

------------------------------------------------------------------------

# 14. Main navigation

Use a simple bottom navigation structure.

Recommended destinations:

1.  Today
2.  Week
3.  Balance
4.  Settings

Avoid deep navigation.

Editing a block should open as a sheet or dedicated editor depending on
complexity.

------------------------------------------------------------------------

# 15. Today screen

The Today screen is the execution-oriented interface.

It should answer immediately:

1.  What am I doing now?
2.  When does it end?
3.  What happens next?
4.  When do I need to leave?
5.  Is there anything important I should prepare?
6.  Has my day drifted from the plan?

Display:

-   current block;
-   remaining time or end time;
-   next 2--3 blocks;
-   required departure time when relevant;
-   travel duration;
-   preparation warning;
-   sleep/late-night warning if relevant.

Actions:

-   Complete
-   Skip
-   Move
-   Start now
-   End now
-   "My day changed"

Avoid presenting the screen as a long task list.

------------------------------------------------------------------------

# 16. Current-state rules

Define "current activity" deterministically.

If:

``` text
startDateTime <= now < endDateTime
```

the block is ACTIVE unless manually overridden.

If no block is active, show:

> Free / unallocated time

Do not automatically label unallocated time as "available for
productivity."

If a departure deadline is approaching, surface it above less urgent
information.

Example:

``` text
Now: Work
Ends: 19:00

Next: Partner
Leave by: 19:05
Travel: 35 min
```

------------------------------------------------------------------------

# 17. Week screen

The weekly timeline is the primary planning interface.

Requirements:

-   seven-day overview;
-   vertically scrollable time axis;
-   blocks positioned by time;
-   clear differentiation of fixed, movable, optional, and protected
    states;
-   drag to move;
-   resize to change duration;
-   tap to edit;
-   long press for quick actions;
-   recurring blocks;
-   one-time overrides;
-   visible travel blocks or travel indicators;
-   sleep blocks;
-   conflict indicators.

The user must be able to move a single occurrence without changing the
entire recurring routine.

When modifying a recurring block, offer:

-   This occurrence
-   This and future occurrences
-   Entire routine

------------------------------------------------------------------------

# 18. Block editor

The block editor should support:

-   title;
-   category;
-   date;
-   start;
-   end;
-   recurrence;
-   fixed/movable;
-   required/optional;
-   normal/protected;
-   priority;
-   location;
-   travel mode;
-   manual travel duration;
-   preparation time;
-   reminders;
-   notes.

Use progressive disclosure so the default editor remains simple.

------------------------------------------------------------------------

# 19. Conflict engine

Create a deterministic `ConflictEngine`.

It should detect at minimum:

## Hard conflicts

-   overlapping fixed events;
-   impossible travel between consecutive blocks;
-   negative duration;
-   event ending after another fixed event begins.

## Soft conflicts

-   sleep below configured target;
-   sleep below configured minimum;
-   no travel buffer;
-   excessive consecutive scheduled time;
-   removal of all protected personal time;
-   weekly goal becoming impossible under the current plan;
-   flexible activity repeatedly displaced;
-   activity scheduled inside protected time;
-   insufficient preparation time.

Return structured conflicts:

``` text
Conflict
- type
- severity
- affectedBlockIds
- message
- suggestedActions
```

Severity:

``` text
INFO
WARNING
BLOCKING
```

Do not block user actions for soft conflicts.

------------------------------------------------------------------------

# 20. Replanning engine

Create a deterministic `ReplanningEngine`.

The MVP must not depend on generative AI.

The user can invoke:

> "My day changed"

Reasons may include:

-   finished work late;
-   skipped gym;
-   unexpected social plan;
-   need to work longer;
-   tired;
-   want to see partner;
-   want to rest;
-   transportation delay;
-   custom reason.

The engine should calculate a proposal.

It must **never silently modify the schedule**.

Show:

``` text
Current plan
→
Proposed plan
```

Require explicit confirmation.

------------------------------------------------------------------------

# 21. Replanning rules

Default ordering:

1.  Never automatically move FIXED blocks.
2.  Never automatically overwrite PROTECTED time.
3.  Remove or move OPTIONAL blocks before REQUIRED blocks.
4.  Move LOW priority before MEDIUM.
5.  Move MEDIUM before HIGH.
6.  Avoid moving CRITICAL.
7.  Preserve configured sleep minimum whenever possible.
8.  Preserve travel feasibility.
9.  Attempt to satisfy weekly session goals on another valid day.
10. Avoid creating new conflicts while solving an existing one.

If protected time is the only available solution, ask explicitly:

> "The only available slot is protected Saturday time. Use it?"

The user must confirm.

------------------------------------------------------------------------

# 22. Replanning example

Original:

``` text
19:00 Leave work
19:40 Partner
22:00 Leave
22:40 Home
23:30 Sleep
```

Unexpected event:

``` text
Work ends at 20:00
```

Possible proposal:

``` text
20:00 Leave work
20:40 Partner
22:00 Leave
22:40 Home
23:30 Sleep
```

The application should communicate:

> "Partner time decreases by 1 hour. Sleep remains unchanged."

If instead the user chooses to stay until 23:00:

> "Estimated arrival home: 23:40. Your 23:30 bedtime target will be
> missed."

------------------------------------------------------------------------

# 23. Reminder domain model

Notifications and alarms must be derived from scheduled activities.

Suggested entity:

``` text
Reminder
- id
- scheduledBlockId
- type
- triggerOffsetMinutes nullable
- triggerDateTime
- deliveryMode
- enabled
- snoozeMinutes
- createdAutomatically
```

Types:

``` text
ReminderType
- PREPARE
- LEAVE_NOW
- BLOCK_START
- BLOCK_END
- BEDTIME
- WAKE_UP
- CUSTOM
```

Delivery:

``` text
ReminderDeliveryMode
- NOTIFICATION
- TIME_SENSITIVE
- ALARM
```

Do not create independent reminder state that can silently diverge from
the schedule.

------------------------------------------------------------------------

# 24. Reminder derivation

Example:

``` text
Gym: 07:40
Preparation: 20 min
Travel: 40 min
```

May generate:

``` text
06:40 PREPARE
07:00 LEAVE_NOW
07:40 BLOCK_START
```

If Gym moves to 08:00:

-   cancel obsolete scheduled reminders;
-   calculate new reminder times;
-   schedule replacements.

Optional blocks should not generate reminders by default.

Protected rest should not generate reminders unless explicitly enabled.

------------------------------------------------------------------------

# 25. Android notification architecture

Use Android notification channels.

Recommended channels:

``` text
ROUTINE
LEAVE_REMINDERS
SLEEP
ALARMS
```

Examples:

### ROUTINE

Normal activity reminders.

### LEAVE_REMINDERS

Time-sensitive "leave now" reminders.

### SLEEP

Bedtime / shutdown reminders.

### ALARMS

Explicit user-configured alarms.

Request notification permission when required by the Android version.

Do not immediately request permissions with no explanation.

Use a short pre-permission explanation during onboarding describing why
reminders are useful.

------------------------------------------------------------------------

# 26. WorkManager vs AlarmManager

Do not treat WorkManager and AlarmManager as interchangeable.

Use:

## WorkManager

For:

-   deferrable background work;
-   rebuilding derived state;
-   cleanup;
-   non-time-critical processing;
-   periodic maintenance;
-   persistence-related jobs.

## AlarmManager

For user-visible reminders tied to a meaningful clock time when
appropriate.

Avoid exact alarms unless the user-facing feature genuinely requires
exact timing.

Do not request exact-alarm capabilities merely for convenience.

The implementation must respect current Android restrictions and
permission requirements.

------------------------------------------------------------------------

# 27. Notification actions

Where appropriate, notifications should support actions:

-   Done
-   Skip
-   +10 min
-   Open
-   Replan

Actions must update the underlying ScheduledBlock or Reminder state.

Example:

> Gym in 20 minutes\
> Leave by 07:00

Actions:

``` text
Open | +10 min | Skip
```

Do not create a notification for every minor state transition.

------------------------------------------------------------------------

# 28. Reboot and time changes

The reminder system must account for:

-   device reboot;
-   timezone change;
-   manual clock change;
-   daylight-saving/timezone behavior where applicable;
-   recurring schedule changes.

After reboot, reconstruct future alarms/reminders from persisted
schedule state.

Do not persist platform alarm handles as the source of truth.

Room data remains the source of truth.

------------------------------------------------------------------------

# 29. Android home-screen widgets

Widgets are a core MVP feature, not an afterthought.

Implement using **Jetpack Glance**.

Widgets must use the same underlying persisted schedule state as the
application.

Do not maintain a separate calendar database for widgets.

------------------------------------------------------------------------

# 30. Compact widget

Purpose:

> Answer "what am I doing and what happens next?" without opening the
> app.

Display:

``` text
Work
Until 19:00

Next: Partner · 19:00
```

When departure is more important:

``` text
Work
Until 19:00

Leave in 18 min
```

Tap:

-   opens Today screen.

------------------------------------------------------------------------

# 31. Medium widget

Display:

-   current activity;
-   end time;
-   next 2--3 blocks;
-   departure warning when relevant;
-   bedtime when relevant.

Example:

``` text
18:42 · Work
19:00 Partner
22:00 Return
23:30 Sleep
```

or:

``` text
06:48
Leave 07:00
Gym 07:40
Work 09:00
```

------------------------------------------------------------------------

# 32. Widget update rules

Update widgets when:

-   a block is created;
-   a block is edited;
-   a block is moved;
-   a block is completed;
-   a block is skipped;
-   replanning is confirmed;
-   the active block changes;
-   reminders relevant to display change;
-   the device restarts and state is rebuilt.

Do not wake the application every minute solely to display a countdown.

Prefer stable clock times such as:

> Leave at 07:00

instead of requiring:

> Leave in 11:37

If a live countdown cannot be implemented efficiently, prioritize
battery life and correctness.

------------------------------------------------------------------------

# 33. Widget states

Support:

### Active activity

``` text
Now: Work
Until 19:00
```

### Between activities

``` text
Free time
Next: Gym · 17:30
```

### Nothing else today

``` text
Done for today
Sleep target · 23:30
```

### Conflict

``` text
Schedule conflict
Open to review
```

### No routine configured

``` text
Set up your week
```

------------------------------------------------------------------------

# 34. Night shutdown flow

Approximately 30--45 minutes before configured bedtime, the application
may show a shutdown reminder.

Example:

> Start wrapping up. Bedtime target: 23:30.

The Today screen should expose a "Tomorrow" preview:

-   wake time;
-   leave time;
-   first scheduled block;
-   travel;
-   critical preparation items.

Optional preparation checklist:

-   clothes;
-   bag;
-   charger;
-   breakfast/food;
-   documents/materials;
-   custom items.

This checklist is logistical preparation, not a general-purpose task
manager.

------------------------------------------------------------------------

# 35. Weekly Balance screen

Do not display arbitrary productivity scores.

Show concrete time allocation.

At minimum:

-   sleep;
-   work;
-   commuting;
-   partner;
-   friends;
-   family;
-   exercise;
-   personal time;
-   hobbies;
-   entertainment;
-   household maintenance;
-   unallocated time.

Show:

``` text
Planned
Actual
Difference
```

where actual data exists.

Examples:

> "You had 3 h less personal time than your four-week average."

> "You completed 3 gym sessions."

> "You have not had a protected block longer than 2 hours in 8 days."

Avoid judgment.

------------------------------------------------------------------------

# 36. Completion tracking

Completion tracking should remain lightweight.

A block may be:

-   completed;
-   partially completed;
-   skipped;
-   cancelled.

Do not force users to confirm every ordinary block.

Allow automatic inference when appropriate, but never fabricate
completion.

For the MVP, explicit completion is sufficient.

------------------------------------------------------------------------

# 37. Onboarding

Keep onboarding short.

Recommended flow:

## Step 1 --- Sleep

Ask:

-   typical wake time;
-   preferred bedtime;
-   minimum sleep target.

## Step 2 --- Work / fixed commitments

Create recurring fixed blocks.

## Step 3 --- Travel

Ask typical commute durations.

## Step 4 --- Recurring priorities

Examples:

-   gym;
-   partner;
-   friends;
-   family;
-   hobbies.

## Step 5 --- Protected time

Ask:

> "Is there any time you want the app to avoid filling?"

## Step 6 --- Notifications

Explain:

> "Routine can remind you when to prepare, leave, or wind down for
> sleep."

Then request appropriate notification permission.

## Step 7 --- Review week

Show generated weekly timeline before saving.

------------------------------------------------------------------------

# 38. Visual design

Use:

-   Kotlin UI built with Jetpack Compose;
-   Material 3;
-   edge-to-edge layouts;
-   full dark mode;
-   adaptive typography;
-   accessible touch targets;
-   responsive layouts.

Visual direction:

-   clean;
-   mature;
-   calm;
-   information-dense without clutter;
-   calendar-oriented;
-   restrained use of cards;
-   timeline-first.

Take conceptual inspiration from modern calendar, fitness, and personal
planning applications, but do not clone proprietary interfaces.

Avoid:

-   childish gamification;
-   confetti;
-   streak flames;
-   excessive gradients;
-   motivational quotes;
-   "productivity score" dashboards;
-   excessive cards surrounding every piece of information.

------------------------------------------------------------------------

# 39. Accessibility

Support:

-   TalkBack semantics;
-   meaningful content descriptions;
-   scalable fonts;
-   adequate contrast;
-   minimum touch target sizes;
-   non-color indicators for schedule states.

A FIXED block, for example, must not be identifiable only by color.

------------------------------------------------------------------------

# 40. Technical stack

Use:

-   Kotlin
-   Jetpack Compose
-   Material 3
-   Navigation Compose
-   Room
-   DataStore
-   Kotlin Coroutines
-   Flow
-   WorkManager
-   AlarmManager where justified
-   Jetpack Glance
-   Hilt for dependency injection unless a simpler justified approach is
    chosen
-   java.time APIs where supported through Android/desugaring strategy

Architecture should be offline-first.

No backend is required for MVP.

------------------------------------------------------------------------

# 41. Architecture

Prefer a pragmatic layered architecture.

Suggested modules/packages:

``` text
app
core:model
core:database
core:notifications
core:designsystem
core:common

feature:onboarding
feature:today
feature:week
feature:balance
feature:settings
feature:editor
feature:replanning
feature:widget
```

If full Gradle modularization would create unnecessary MVP overhead,
maintain equivalent package boundaries in a smaller module structure.

Do not over-engineer solely to satisfy "clean architecture."

------------------------------------------------------------------------

# 42. Suggested application layers

``` text
UI
↓
ViewModel
↓
Use cases / domain services
↓
Repositories
↓
Room / DataStore / Android services
```

Core domain services:

``` text
ScheduleEngine
ConflictEngine
ReplanningEngine
ReminderEngine
TravelTimeCalculator
SleepCalculator
WeeklyBalanceCalculator
```

Keep Android framework dependencies out of pure scheduling logic where
practical so engines can be unit tested.

------------------------------------------------------------------------

# 43. Source of truth

Room is the source of truth for:

-   routine definitions;
-   scheduled occurrences;
-   completion state;
-   reminders;
-   weekly goals;
-   day overrides.

DataStore is appropriate for lightweight user/application preferences.

Widgets, notifications, and alarms must derive their state from the
persisted domain model.

Do not maintain parallel inconsistent copies.

------------------------------------------------------------------------

# 44. Offline-first behavior

All MVP functionality must work without internet:

-   view routine;
-   edit routine;
-   widgets;
-   notifications;
-   alarms;
-   conflict detection;
-   replanning;
-   weekly statistics.

Future network integrations must be optional enhancements.

------------------------------------------------------------------------

# 45. Future integrations --- architecture only

Design extension points for future:

-   Google Calendar;
-   cloud sync;
-   weather;
-   maps / real travel times;
-   location-aware departure estimates;
-   generative AI replanning;
-   multi-device sync;
-   wearable integration.

Do not implement these in the initial MVP.

------------------------------------------------------------------------

# 46. Privacy

The application handles sensitive personal scheduling data.

For MVP:

-   store data locally;
-   do not require an account;
-   do not send analytics containing schedule content;
-   do not upload routines;
-   do not require location permission.

Future cloud functionality must be opt-in.

------------------------------------------------------------------------

# 47. MVP scope

Implement:

1.  Onboarding.
2.  Local user settings.
3.  Weekly recurring routine creation.
4.  Today screen.
5.  Weekly timeline.
6.  Block editor.
7.  Fixed/movable distinction.
8.  Required/optional distinction.
9.  Protected time.
10. Priorities.
11. Sleep constraints.
12. Manual travel durations.
13. Conflict detection.
14. Manual rescheduling.
15. Deterministic replanning proposal.
16. Weekly goals.
17. Basic Weekly Balance.
18. Reminder engine.
19. Notifications.
20. Appropriate AlarmManager integration.
21. Compact Glance widget.
22. Medium Glance widget.
23. Local persistence.
24. Reboot/time-change reminder reconstruction.
25. Dark mode.

------------------------------------------------------------------------

# 48. Explicitly out of MVP

Do not initially implement:

-   accounts;
-   authentication;
-   backend;
-   payments;
-   subscriptions;
-   social features;
-   shared schedules;
-   generative AI;
-   Google Calendar sync;
-   maps;
-   GPS tracking;
-   real-time traffic;
-   weather;
-   wearables;
-   streaks;
-   achievements;
-   badges;
-   leaderboards;
-   productivity scores.

------------------------------------------------------------------------

# 49. Acceptance criteria

The MVP is not complete merely because screens exist.

It must satisfy these scenarios.

## Scenario A --- recurring routine

Given:

-   Work Monday--Friday 09:00--19:00.

When:

-   the user views next week.

Then:

-   work blocks appear on all five weekdays.

------------------------------------------------------------------------

## Scenario B --- one occurrence override

Given:

-   recurring Gym Tuesday 07:40.

When:

-   the user moves only next Tuesday to 08:00.

Then:

-   future Tuesdays remain at 07:40.

------------------------------------------------------------------------

## Scenario C --- travel conflict

Given:

-   Activity A ends at 19:00.
-   Activity B begins at 19:10.
-   Travel requires 40 minutes.

Then:

-   the application displays a travel conflict.

------------------------------------------------------------------------

## Scenario D --- sleep warning

Given:

-   wake time 06:30.
-   planned arrival home 00:10.
-   bedtime preparation pushes sleep later.

Then:

-   the application reports the reduced available sleep window.

------------------------------------------------------------------------

## Scenario E --- protected Saturday

Given:

-   Saturday afternoon is protected.

When:

-   replanning needs a two-hour slot.

Then:

-   the engine must not silently use Saturday protected time.

It must ask for explicit permission.

------------------------------------------------------------------------

## Scenario F --- optional partner activity

Given:

-   Saturday partner block is OPTIONAL.

When:

-   the user skips it.

Then:

-   no failure state, broken streak, or negative score is shown.

------------------------------------------------------------------------

## Scenario G --- reminder rescheduling

Given:

-   Gym starts 07:40.
-   leave reminder is 07:00.

When:

-   Gym moves to 08:00.

Then:

-   obsolete reminders are cancelled.
-   replacement reminders use the new derived schedule.

------------------------------------------------------------------------

## Scenario H --- reboot

Given:

-   reminders exist for tomorrow.

When:

-   the device reboots.

Then:

-   persisted schedule data is loaded.
-   relevant future reminders are reconstructed.

------------------------------------------------------------------------

## Scenario I --- widget synchronization

Given:

-   the user changes tonight's partner block from 22:00 to 21:30.

Then:

-   Today screen and widgets reflect the same updated state.

------------------------------------------------------------------------

## Scenario J --- free time

Given:

-   there is no scheduled block from 15:00--17:00.

Then:

-   the application may display "Free time" or "Unallocated."

It must not automatically recommend filling it with productivity.

------------------------------------------------------------------------

# 50. Testing requirements

Write unit tests for pure scheduling logic.

At minimum test:

-   overlap detection;
-   travel feasibility;
-   sleep calculations;
-   recurrence generation;
-   single-occurrence overrides;
-   weekly goal calculations;
-   protected-time behavior;
-   replanning priority ordering;
-   reminder derivation;
-   time/date boundary cases.

Add instrumentation/UI tests for critical flows where appropriate.

Do not attempt to cover every visual detail before core scheduling logic
is stable.

------------------------------------------------------------------------

# 51. Time handling

Time handling must be explicit.

Use timezone-aware date/time modeling where appropriate.

Avoid storing human schedule semantics only as epoch timestamps when
recurrence depends on local clock time.

Consider:

-   local recurring times;
-   timezone;
-   DST changes;
-   device timezone changes.

Document the chosen strategy before implementing recurrence.

------------------------------------------------------------------------

# 52. Error handling

The UI must gracefully handle:

-   invalid time ranges;
-   corrupted or missing optional preferences;
-   reminder permission denied;
-   notification permission denied;
-   exact-alarm capability unavailable;
-   widget state unavailable;
-   empty routine;
-   database migration failure strategy during development.

Do not crash because optional permissions are denied.

------------------------------------------------------------------------

# 53. Performance and battery

Do not implement continuous background polling.

Avoid minute-by-minute WorkManager jobs.

Use event-driven recalculation.

Recompute schedule-derived state when:

-   relevant data changes;
-   application opens;
-   scheduled alarm fires;
-   device/time events require reconstruction.

Widgets should prioritize battery efficiency over live second/minute
countdowns.

------------------------------------------------------------------------

# 54. Implementation milestones

Build incrementally.

Do **not** generate the entire application in one uncontrolled pass.

Each milestone must end with a compilable application.

------------------------------------------------------------------------

## Milestone 0 --- specification

Before writing implementation code:

1.  Restate the domain model.
2.  Identify ambiguous requirements.
3.  Propose architecture.
4.  Define Room entities and relationships.
5.  Define navigation.
6.  Define time-handling strategy.
7.  Define notification/alarm strategy.
8.  Define widget state model.
9.  List implementation risks.

Do not invent additional product scope without justification.

------------------------------------------------------------------------

## Milestone 1 --- runnable foundation

Implement:

-   Android project;
-   Compose;
-   Material 3;
-   navigation;
-   Room;
-   DataStore;
-   dependency injection;
-   demo seed data;
-   Today screen read-only.

Then:

1.  compile;
2.  run tests;
3.  fix errors;
4.  confirm the application launches.

Do not continue until the build succeeds.

------------------------------------------------------------------------

## Milestone 2 --- scheduling core

Implement:

-   RoutineBlock;
-   ScheduledBlock;
-   recurrence;
-   weekly generation;
-   Week screen;
-   block editing;
-   occurrence overrides;
-   ScheduleEngine;
-   ConflictEngine.

Then compile and test.

------------------------------------------------------------------------

## Milestone 3 --- sleep and travel

Implement:

-   sleep calculations;
-   manual travel profiles;
-   departure calculation;
-   travel conflicts;
-   preparation time;
-   Today departure indicators.

Then compile and test.

------------------------------------------------------------------------

## Milestone 4 --- reminders

Implement:

-   ReminderEngine;
-   notification channels;
-   notification permission flow;
-   WorkManager integration;
-   AlarmManager integration where justified;
-   notification actions;
-   reminder rescheduling;
-   reboot/time-change reconstruction.

Then compile and test.

------------------------------------------------------------------------

## Milestone 5 --- widgets

Implement:

-   Jetpack Glance;
-   compact widget;
-   medium widget;
-   shared schedule state;
-   widget refresh triggers;
-   deep links into Today.

Then compile and test.

------------------------------------------------------------------------

## Milestone 6 --- replanning

Implement:

-   "My day changed" flow;
-   deterministic ReplanningEngine;
-   proposal preview;
-   protected-time confirmation;
-   accept/reject proposal;
-   rollback where practical.

Then compile and test.

------------------------------------------------------------------------

## Milestone 7 --- balance

Implement:

-   WeeklyGoal;
-   WeeklyBalanceCalculator;
-   planned vs actual summaries;
-   category time totals;
-   simple historical comparison where data exists.

Then compile and test.

------------------------------------------------------------------------

## Milestone 8 --- polish

Implement:

-   accessibility pass;
-   dark mode validation;
-   empty states;
-   error states;
-   performance review;
-   battery review;
-   onboarding refinement.

Then run final build and tests.

------------------------------------------------------------------------

# 55. Development rules

During implementation:

1.  Never leave the current milestone intentionally uncompilable.
2.  Do not proceed to the next milestone while tests/build are failing.
3.  Do not replace requested functionality with pseudocode.
4.  Avoid TODO placeholders for functionality explicitly included in the
    current milestone.
5.  Explain important architectural decisions briefly.
6.  Prefer simple, maintainable implementations over speculative
    abstraction.
7.  Do not add external libraries when AndroidX/platform APIs are
    sufficient without explaining why.
8.  Do not silently change requirements.
9.  If a requirement conflicts with Android platform restrictions,
    explain the restriction and implement the closest platform-compliant
    behavior.
10. Keep scheduling engines independently testable from Compose UI.
11. Preserve offline operation.
12. Do not introduce backend dependencies.

------------------------------------------------------------------------

# 56. First requested output

Before generating application code, produce the following:

## A. Product architecture

Explain the major features and how they interact.

## B. Information architecture

Describe:

-   Today
-   Week
-   Balance
-   Settings
-   Onboarding
-   Block editor
-   Replanning flow

## C. Navigation graph

Provide the navigation destinations and transitions.

## D. Domain model

Provide entities, enums, relationships, and which values are persisted
versus derived.

## E. Room schema

Propose Room entities, primary keys, foreign keys, indexes, converters,
and relationships.

## F. Scheduling engine

Explain recurrence, overrides, active-block calculation, travel
calculation, sleep calculation, and conflict detection.

## G. Reminder architecture

Explain:

-   ReminderEngine;
-   WorkManager;
-   AlarmManager;
-   notification channels;
-   permissions;
-   reboot reconstruction;
-   rescheduling.

## H. Widget architecture

Explain:

-   Glance implementation;
-   widget state;
-   refresh triggers;
-   deep links;
-   battery strategy.

## I. Replanning algorithm

Provide deterministic pseudocode and explain priority/protection rules.

## J. Wireframes

Provide text wireframes for:

-   Today;
-   Week;
-   Block editor;
-   Replanning proposal;
-   Balance;
-   onboarding;
-   compact widget;
-   medium widget.

## K. Testing plan

Identify unit, integration, and UI tests.

## L. Implementation plan

Break implementation into the milestones defined above.

## M. Risks / unresolved decisions

Explicitly identify anything that should be decided before
implementation.

Only after presenting this design should implementation begin.

------------------------------------------------------------------------

# 57. Final product standard

The finished application should feel like a calm personal scheduling
system rather than a productivity game.

Its success criterion is not:

> "Did the user fill every hour?"

It is:

> "Can the user see what their week actually contains, protect the parts
> of life they care about, recognize impossible plans before they
> happen, and adapt when reality changes?"
