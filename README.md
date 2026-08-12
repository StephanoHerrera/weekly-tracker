# Weekly Tracker

Weekly Tracker is an offline-first Android prototype for planning a finite week across work, relationships, exercise, sleep, travel, family, hobbies and protected personal time. It treats rest and unallocated time as legitimate time. It does not use streaks, guilt, a productivity score, accounts, cloud services, maps or generative AI.

## Prototype status

The current vertical slice includes:

- a Room-backed rolling weekly demo schedule;
- Today with current/free state, next activities, departure and preparation information;
- a seven-day Week view with previous/current/next week navigation;
- persistent editing for one occurrence or an entire routine;
- fixed/movable, required/optional, protected/normal and priority properties;
- deterministic overlap, travel, sleep and protected-time warnings;
- a preview-before-apply “Work finishes one hour late” replanning flow;
- planned/actual/difference balance totals and gym session counts;
- real AlarmManager reminders derived from scheduled blocks;
- WorkManager reconstruction after reboot/time/timezone changes;
- an explained notification permission flow;
- a compact responsive Jetpack Glance widget using the same Room data;
- light/dark Material 3 UI and accessibility markers that do not rely only on color.

The prototype is intentionally incomplete compared with the full product specification. See [OVERNIGHT_REPORT.md](OVERNIGHT_REPORT.md) for verified behavior and deferred work.

## Architecture

This is a pragmatic single-module project with package boundaries:

```text
Compose UI / Glance / notifications
                 ↓
         ScheduleViewModel
                 ↓
        ScheduleRepository
                 ↓
              Room

Pure Kotlin: RecurrenceEngine, ConflictEngine, SleepCalculator,
ReminderEngine, ReplanningEngine, WidgetStateCalculator,
WeeklyBalanceCalculator
```

Room is the source of truth for routines, occurrences and reminder derivations. UI, alarms and the widget read from the same repository. The demo data uses the production persistence and domain paths. Recurrence keeps local clock semantics plus a zone id; concrete occurrences store instants and an original local date. The horizon is extended idempotently on app start while the unique routine/date key preserves edited occurrences.

Full design decisions, schema, algorithms and wireframes are in [ARCHITECTURE.md](ARCHITECTURE.md).

## Requirements

- Android Studio or command-line Android SDK
- JDK 17
- Android SDK Platform 36 and Build Tools 36.0.0
- Android device/emulator API 26 or newer

The checked-in `local.properties` is machine-specific and ignored by Git. Point `sdk.dir` at your Android SDK if the existing path does not apply.

## Build and test

From the project root on Windows:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Generated Gradle outputs are deliberately redirected to:

```text
C:\Users\helus\.codex-build\weekly-tracker\app
```

This avoids transient file locks from the OneDrive-synchronized source directory. A validated copy of the final APK is included at:

```text
artifacts\weekly-tracker-debug.apk
```

## Install and run

With a device or running emulator visible to `adb`:

```powershell
adb install -r ".\artifacts\weekly-tracker-debug.apk"
adb shell am start -n com.helus.weeklytracker/.MainActivity
```

On first startup Room seeds a rolling demo schedule. Open **Week** to edit any block. Choose **This occurrence** to preserve future recurrence times, or **Entire routine** to update future planned occurrences. Open **Settings** for the notification explanation and permission action. Add **Weekly Tracker** from the Android widget picker to use the compact widget.

## Privacy

All schedule data stays on device. The app requires no account, backend, analytics, location permission or internet access. AndroidX WorkManager contributes system permissions used for reliable background reconstruction.

