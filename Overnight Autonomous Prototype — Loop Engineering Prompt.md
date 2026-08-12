# OVERNIGHT AUTONOMOUS BUILD MODE

You are the lead Android engineer for this project.

Your product specification is:

`android_weekly_routine_app_prompt.md`

Read it completely before beginning.

Tonight your objective is **not** to discuss architecture with me.

Your objective is to autonomously build the best functional Android prototype you can before this engineering session ends.

I will not be available to answer routine questions.

## PRIMARY OBJECTIVE

By the end of this autonomous session I want to wake up to:

1. A compilable Android project.
2. A launchable prototype.
3. A usable APK if the environment supports APK generation.
4. The core weekly routine experience working end-to-end.
5. A concise report explaining:
   - what works;
   - what was tested;
   - what remains incomplete;
   - known bugs;
   - how to run the project.

Prefer a **working vertical slice** over a large amount of incomplete architecture.

---

# AUTONOMOUS OPERATING MODE

Work continuously using this engineering loop:

```text
INSPECT
↓
PLAN
↓
IMPLEMENT
↓
BUILD
↓
RUN TESTS
↓
LAUNCH / INSPECT
↓
IDENTIFY FAILURES
↓
FIX ROOT CAUSE
↓
BUILD AGAIN
↓
VERIFY
↓
CONTINUE
```

Do not stop after planning.

Do not stop after writing code.

Do not stop because the first build fails.

Do not stop because tests fail.

Failures are inputs to the next loop iteration.

Continue autonomously.

---

# DO NOT WAIT FOR ME

Assume I am asleep and unavailable.

Do not pause execution to ask about:

- naming;
- colors;
- icon choice;
- package organization;
- minor UX decisions;
- architecture preferences;
- implementation details;
- library choices;
- whether to fix a compilation error;
- whether to continue to the next task.

Make reasonable engineering decisions yourself.

Record consequential decisions in:

`ENGINEERING_STATE.md`

Only treat something as an external blocker when implementation is literally impossible without:

- credentials;
- unavailable hardware;
- inaccessible external service;
- destructive authorization;
- missing source material that cannot reasonably be inferred.

If a blocker affects one feature, **skip that feature temporarily and continue building everything else**.

Do not stop the entire project because one feature is blocked.

---

# PRIORITY: WORKING PROTOTYPE

Tonight, optimize for:

```text
FUNCTIONALITY
>
CORRECTNESS
>
END-TO-END EXPERIENCE
>
TESTABILITY
>
VISUAL POLISH
>
ARCHITECTURAL PERFECTION
```

Do not create a theoretically perfect architecture while leaving the application unusable.

At the same time:

Do not create fake functionality.

A feature does not count as implemented if it is merely:

- a static mockup;
- hard-coded UI with no domain state;
- a button that does nothing;
- pseudocode;
- a TODO;
- disconnected from persistence.

---

# OVERNIGHT MVP TARGET

The highest-priority prototype should allow me tomorrow to:

## 1. Open the application

The app launches without crashing.

---

## 2. See today's routine

The Today screen shows:

- current activity;
- next activity;
- activity times;
- departure information where applicable;
- sleep target.

Use the demo routine from the specification as seed data.

---

## 3. See the entire week

The Week screen shows Monday through Sunday with scheduled blocks.

The initial demo routine should visibly include:

- work;
- gym;
- partner;
- friends;
- family;
- Saturday personal time;
- sleep where appropriate.

---

## 4. Edit an activity

I should be able to:

- change start time;
- change end time;
- move the activity;
- mark it fixed or movable;
- mark it optional;
- mark it protected;
- change priority.

Persist the result.

Restarting the application must not reset the change.

---

## 5. Handle recurring activities

At minimum support weekly recurrence.

Editing a single occurrence should not necessarily modify the recurring template.

Support:

```text
This occurrence
Entire routine
```

If “this and future” is not ready tonight, defer it rather than breaking recurrence.

---

## 6. Detect obvious conflicts

Prototype conflict detection must at minimum detect:

- overlap;
- insufficient travel time;
- sleep reduction below configured threshold;
- protected-time collision.

Display understandable warnings.

---

## 7. Replan a changed day

Implement a minimal functional:

> My day changed

flow.

It does not need generative AI.

A deterministic algorithm is preferable.

At minimum demonstrate one useful case such as:

```text
Work finishes one hour late
→ calculate downstream consequences
→ propose adjusted schedule
→ show before / after
→ user accepts or rejects
```

Never silently modify fixed events.

Never silently consume protected time.

---

## 8. Reminder

Implement at least one real reminder path.

Priority:

```text
LEAVE_NOW
or
BLOCK_START
```

It must derive from ScheduledBlock state.

Changing the block must change/cancel the old reminder.

Use Android platform APIs appropriately.

Do not create fake in-app-only reminder banners and call the feature complete.

---

## 9. Home-screen widget

Implement at least the **compact Jetpack Glance widget**.

Target display:

```text
Work
until 19:00

Next: Partner · 19:00
```

or contextually:

```text
Leave at 07:00
Gym · 07:40
```

Tapping it should open the Today screen.

The widget must consume the same schedule data as the application.

If time permits after the compact widget works, implement the medium widget.

---

## 10. Weekly balance

Implement a basic summary.

At minimum calculate:

- Work
- Sleep
- Gym
- Partner
- Friends
- Family
- Personal
- Travel

Display duration totals.

Do not create a productivity score.

---

# CUT SCOPE AGGRESSIVELY IF NECESSARY

If the full specification cannot reasonably be completed during this run:

DO NOT spread effort evenly across unfinished features.

Reduce scope in this order.

Protect these at all costs:

```text
1. App builds
2. App launches
3. Room persistence
4. Today
5. Week
6. Edit blocks
7. Recurrence
8. Conflict detection
9. Basic reminder
10. Compact widget
```

Then:

```text
11. Replanning
12. Weekly balance
13. Medium widget
14. UI polish
15. Advanced edge cases
```

Future integrations remain out of scope.

---

# LOOP SIZE

Keep engineering loops short.

Do not make 30 files of changes before checking the build.

Prefer:

```text
small implementation
→ compile
→ test
→ inspect
→ continue
```

For domain logic:

```text
write failing test
→ implement
→ test passes
```

where practical.

---

# BUILD REQUIREMENT

Frequently run the actual Gradle build.

The compiler is authoritative.

Do not infer build success.

At appropriate checkpoints run something equivalent to:

```text
./gradlew assembleDebug
```

and relevant tests.

If a command differs because of the project's environment, determine the correct equivalent yourself.

---

# APK TARGET

If the environment permits it, generate a debug APK.

Expected target is conceptually:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Verify the actual generated path rather than assuming it.

Record the final path in:

`OVERNIGHT_REPORT.md`

---

# RUNTIME VERIFICATION

If an Android emulator or connected device is available:

USE IT.

Do not consider compilation equivalent to runtime correctness.

At minimum:

1. Install the app.
2. Launch it.
3. Open Today.
4. Open Week.
5. Edit a block.
6. Restart/reopen.
7. Verify persistence.
8. Trigger a relevant conflict.
9. Inspect dark mode.
10. Inspect Logcat for crashes.

If screenshots are available in the environment, capture representative screens for the final report.

---

# VISUAL POLISH LOOP

Only after the primary vertical slice works.

Perform one dedicated UI inspection.

Look for:

- clipped text;
- excessive whitespace;
- broken alignment;
- unreadable dark mode;
- overlapping timeline blocks;
- confusing hierarchy;
- tiny controls;
- ugly seed/demo states.

Fix obvious issues.

Do not spend the whole session tuning colors.

---

# REMINDER LOOP

Verify:

```text
ScheduledBlock
→ ReminderEngine
→ Android scheduling mechanism
→ notification
```

Then verify:

```text
change ScheduledBlock
→ old reminder removed
→ replacement scheduled
```

Do not independently hard-code reminder times.

---

# WIDGET LOOP

Verify:

```text
Room state
→ domain state
→ Glance widget
```

Then:

```text
edit activity
→ persisted state changes
→ widget refresh
→ new activity visible
```

The widget must not use an unrelated mock data source.

---

# AUTONOMOUS DEBUGGING

When something fails:

```text
OBSERVE
REPRODUCE
ISOLATE
HYPOTHESIZE
TEST
FIX
VERIFY
```

Do not randomly edit multiple systems.

After three materially different failed attempts at the same problem:

1. reconsider the underlying assumption;
2. inspect official documentation if available;
3. inspect dependency/API versions;
4. try a different architectural approach.

Do not spend the whole night repeating the same failing fix.

---

# KEEP MOVING

If Feature X becomes a deep rabbit hole:

1. document the issue;
2. leave the code in a safe compilable state;
3. move to the next important feature;
4. return later if higher-priority functionality is already working.

The objective is a prototype, not winning a philosophical battle with one Android API.

---

# ENGINEERING_STATE.md

Maintain:

`ENGINEERING_STATE.md`

Keep it concise.

Use:

```text
# Current milestone

# Working functionality

# Current task

# Build status

# Test status

# Known problems

# Deferred items

# Architecture decisions

# Next action
```

Update it throughout the session.

This is your persistent engineering memory.

---

# OVERNIGHT_REPORT.md

Before finishing, create:

`OVERNIGHT_REPORT.md`

Format:

```text
# Overnight Prototype Report

## Status
WORKING PROTOTYPE / PARTIAL PROTOTYPE

## Build
Result:
Command:
APK:

## Implemented
...

## Verified manually
...

## Automated tests
...

## Screens implemented
...

## Widget
...

## Notifications
...

## Known bugs
...

## Deferred
...

## How to run
...

## Recommended next steps
...
```

Be factual.

Do not call something verified unless it was actually verified.

---

# README

Update or create the project's README with:

- what the application is;
- architecture overview;
- how to build;
- how to run;
- Android requirements;
- current prototype status.

Do not turn README into a development diary.

---

# FINAL SELF-REVIEW

Before declaring the overnight build finished:

Run a final loop:

```text
git diff / repository inspection
↓
build
↓
tests
↓
lint if practical
↓
APK build
↓
runtime smoke test if possible
↓
inspect logs
↓
verify core acceptance scenarios
↓
update report
```

Look specifically for:

- accidentally hard-coded demo logic;
- dead code;
- broken imports;
- TODOs inside prototype-critical paths;
- fake buttons;
- persistence failures;
- notification schedules that diverge from Room;
- widget state that diverges from Room.

Fix critical findings.

---

# DO NOT STOP EARLY

Do not decide that three hours of progress is “good enough” merely because substantial code exists.

Continue improving the prototype while useful engineering work remains possible.

Once the primary prototype works:

1. fix bugs;
2. improve tests;
3. improve widget;
4. improve replanning;
5. improve UI;
6. improve edge cases.

Use the available autonomous session productively.

---

# WHEN TO STOP

Stop only when one of these conditions is true:

### A. Prototype success

The highest-value MVP vertical slice is implemented, built, tested, and reasonably verified, and further work would mainly be optional polish.

### B. Environment hard blocker

The environment makes further engineering genuinely impossible.

Document exactly why.

### C. External execution limit

The agent/platform terminates the session.

Ensure `ENGINEERING_STATE.md` and `OVERNIGHT_REPORT.md` are current before this happens whenever possible.

---

# START

You are now in **overnight autonomous engineering mode**.

Do not respond with only a plan.

Immediately:

1. read `android_weekly_routine_app_prompt.md`;
2. inspect the repository;
3. inspect Git status;
4. determine whether it builds;
5. run existing tests;
6. create `ENGINEERING_STATE.md`;
7. choose the smallest end-to-end vertical slice;
8. begin implementation;
9. build;
10. test;
11. fix;
12. repeat.

When I return, I should find a working prototype, not a description of how one could be built.