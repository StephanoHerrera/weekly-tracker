# Weekly Tracker

Weekly Tracker is an offline-first Android app for planning a finite week across work, relationships, exercise, sleep, travel, family, hobbies and protected personal time. It treats rest and unallocated time as legitimate time. It does not use streaks, guilt, productivity scores, accounts, cloud services, maps or generative AI.

## Prototype status · 0.2.0 UX redesign

The current vertical slice includes:

- a Room-backed rolling weekly demo schedule;
- redesigned Spanish UI with a warm Material 3 system, meaningful icons and explicit protected/flexible/status markers;
- Today with greeting, day progress, current/next focus, departure information, start-now, end-now and skip actions;
- a seven-day Week view with load chart, day selector, free gaps and previous/current/next navigation;
- creation of one-time activities from Today or any selected weekday;
- persistent editing with native date/time pickers, categories, logistics and one-occurrence/entire-routine scope;
- deletion of one occurrence with confirmation;
- deterministic overlap, travel, sleep and protected-time warnings;
- a preview-before-apply replanning flow with selectable 30/60/90-minute work delays;
- graphical weekly allocation, category bars, planned/actual totals and gym session counts;
- real AlarmManager reminders derived from scheduled blocks;
- WorkManager reconstruction after reboot/time/timezone changes;
- an explained notification permission flow;
- a compact responsive Jetpack Glance widget using the same Room data;
- localized notifications and widget states;
- light/dark Material 3 UI and accessibility markers that do not rely only on color.

The prototype is intentionally incomplete compared with the full product specification. See [REDESIGN_REPORT.md](REDESIGN_REPORT.md) for this release and [OVERNIGHT_REPORT.md](OVERNIGHT_REPORT.md) for the original implementation report.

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

Full design decisions, schema and algorithms are in [ARCHITECTURE.md](ARCHITECTURE.md).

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

On first startup Room seeds a rolling demo schedule. Use **+** in **Hoy** or **Semana** to create an activity. Tap any block to edit it with date/time pickers. Choose **Sólo esta vez** to preserve future recurrence times, or **Toda la rutina** to update future planned occurrences. Existing 0.1 demo titles are localized without resetting the database. Open **Ajustes** for the notification explanation and permission action. Add **Weekly Tracker** from the Android widget picker to use the compact widget.

The latest validated APK is version `0.2.0` (`versionCode 2`) with SHA-256:

```text
A87D00A39F069EA095E71C0E63D06F4E2985FC0B7DC917635978124E3E6FDDD5
```

## Privacy

All schedule data stays on device. The app requires no account, backend, analytics, location permission or internet access. AndroidX WorkManager contributes system permissions used for reliable background reconstruction.
