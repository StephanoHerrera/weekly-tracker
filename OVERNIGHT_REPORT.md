# Overnight Prototype Report

## Status

PARTIAL PROTOTYPE — the high-value vertical slice builds, is covered by unit tests and has a validated debug APK. Runtime UI/widget/notification behavior could not be manually verified because the installed emulator cannot run without Windows hardware acceleration.

## Build

- Result: PASS
- Final command: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug`
- Final duration: 50 s (incremental final verification after privacy hardening)
- APK: `C:\Users\helus\OneDrive\Documentos\Proyectos\Weekly tracker\artifacts\weekly-tracker-debug.apk`
- Size: 16,788,794 bytes
- SHA-256: `7E24DA0EE36AF57223858DA66D84EEE8B79A60A9FCBD42885B89783810405AC0`
- Package: `com.helus.weeklytracker`
- Version: `0.1.0` (`versionCode` 1)
- Android: minSdk 26, targetSdk/compileSdk 36
- Signature: valid Android debug certificate, APK Signature Scheme v2
- Launchable activity: `com.helus.weeklytracker.MainActivity`

The build output directory is redirected to `C:\Users\helus\.codex-build\weekly-tracker` because OneDrive repeatedly locked generated resource intermediates inside the project. Sources and the validated APK copy remain in the project.

## Implemented

- Kotlin/Compose/Material 3 Android project with edge-to-edge light/dark UI.
- Bottom navigation: Today, Week, Balance and Settings.
- Room v2 database with exported schemas for categories, routine blocks, scheduled blocks and reminders.
- Idempotent demo routine and a rolling 12-week occurrence horizon.
- Today current/free state, next blocks, stable clock times, departure/travel/preparation information and sleep targets.
- Seven-day Week view with week navigation and explicit unallocated states.
- Persistent block editor for title, date, times, travel, preparation, reminders, fixed/movable, required/optional, normal/protected and priority.
- “This occurrence” edits preserve other recurring occurrences.
- “Entire routine” edits update future planned materialized occurrences.
- Deterministic overlap/fixed overlap, travel feasibility, sleep reduction and protected-time collision warnings.
- Complete/Skip actions persist status without streaks or negative optional-skip language.
- Deterministic late-work replanning proposal with before/after, impact text, fixed/protected safeguards and explicit accept/reject.
- Balance calculation showing planned, actual and difference by category, union-based unallocated time, and gym session counts.
- Reminder derivation for PREPARE, LEAVE_NOW and BLOCK_START.
- Inexact `AlarmManager.setAndAllowWhileIdle` platform scheduling; no exact-alarm permission is requested.
- Obsolete reminders are cancelled/replaced after block edits.
- Notification channels: ROUTINE, LEAVE_REMINDERS, SLEEP and ALARMS.
- Android 13+ notification permission is requested only from an explanatory Settings section.
- WorkManager reminder rebuild after boot, manual time change or timezone change.
- Compact responsive Glance widget with current/free/done/conflict states and a deep link to Today.
- Widget refreshes after seed, edit, completion/skip, replanning and reminder rebuild.
- No backend, account, analytics, map, GPS, internet permission, streak or productivity score.
- Android system backup and cleartext traffic are disabled so schedule data is not silently uploaded or sent in cleartext.

## Verified manually

- Repository initially contained only the three specification documents; no prior build/tests or Git repository existed.
- Final APK exists at the reported path and has the reported size/hash.
- `apksigner` verifies the debug APK using v2 with one Android Debug signer.
- `aapt2 dump badging` verifies package/version/minSdk/targetSdk, launchable activity and app-widget component.
- `aapt2 dump xmltree` verifies `allowBackup=false` and `usesCleartextTraffic=false` in the packaged manifest.
- Source scan found no TODO/FIXME markers, foundation placeholder text or empty click handlers in `app/src`.
- Room schema files exist for versions 1 and 2.

No UI behavior is listed as manually verified because no Android runtime was available.

## Automated tests

- Result: PASS — 21 tests, 0 failures, 0 errors, 0 skipped, 6 suites.
- Recurrence: weekly weekdays, following week and overnight end dates.
- Conflict/sleep/travel: fixed overlap, touching boundaries, insufficient travel, reduced sleep, protected collision and sleep-window arithmetic.
- Reminders: prepare/leave/start derivation, shifted derivation after moving a block and disabled state.
- Widget projection: active+next, free time and done-for-today.
- Replanning: late work, downstream shortening, fixed preservation, protected preservation and optional/priority ranking.
- Balance: planned/actual totals, overlap-safe unallocated time and session counts.
- Lint: PASS (`lintDebug`), after replacing restricted Glance color APIs and hardening the protected-broadcast receiver.

## Screens implemented

- Today
- Week
- Balance
- Settings / reminder permission explanation
- Block editor
- Replanning proposal

## Widget

- Compact/responsive Jetpack Glance widget implemented and declared.
- Reads the same Room-backed repository as the app.
- Shows current activity, end time, next block/departure, free time, done-for-today or blocking conflict.
- Tapping opens `MainActivity` on Today.
- Compile/lint and pure state projection are verified; launcher rendering and live refresh are not runtime-verified.

## Notifications

- Room-derived reminder rows and AlarmManager scheduling are implemented.
- Edit/status/replanning paths cancel and regenerate affected reminders.
- Notification permission denial is safe; the receiver returns without crashing.
- Reboot/time/timezone reconstruction is implemented through WorkManager.
- Compile/lint and derivation logic are verified; actual delivery and reboot behavior are not runtime-verified.

## Known bugs / limitations

- Runtime launch and visual interaction were not verified. `Aqua_API_34` exists, but Android Emulator 36.6.11 reports: “x86_64 emulation currently requires hardware acceleration” and no Windows hypervisor driver is installed. `adb` therefore sees no device.
- Settings values are currently demo configuration, not editable DataStore-backed preferences.
- Entire-routine editing applies from the selected occurrence forward; “This and future” is not a separate editor option.
- Week uses a dense agenda grouped by day rather than drag/resize timeline gestures.
- Replanning demonstrates the high-value late-work case rather than every reason/slot-search scenario.
- KAPT produces a harmless processor-option warning during unit-test compilation; Room application schema export succeeds.

## Deferred

- Onboarding and editable DataStore user settings.
- New routine/category/goal creation UI and custom recurrence editor.
- Separate “This and future occurrences” behavior.
- Drag-to-move and resize timeline gestures.
- Full general-purpose deterministic replanning slot search and rollback UI.
- Medium widget and launcher widget/runtime tests.
- Notification Done/Skip/+10/Replan actions and runtime alarm testing.
- Completion records with partial actual duration and historical comparisons.
- Instrumentation/accessibility screenshot suite and full large-text visual QA.
- Explicit Room migrations for production; prototype uses destructive migration during development.

## How to run

```powershell
cd "C:\Users\helus\OneDrive\Documentos\Proyectos\Weekly tracker"
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
adb install -r ".\artifacts\weekly-tracker-debug.apk"
adb shell am start -n com.helus.weeklytracker/.MainActivity
```

Use a physical API 26+ device or enable a supported Windows hypervisor and start `Aqua_API_34` first.

## Recommended next steps

1. Enable Windows Hypervisor Platform/Android Emulator Hypervisor Driver, boot the AVD, install the APK, execute the Today/Week/edit/reopen smoke flow and inspect Logcat/screenshots.
2. Add DataStore-backed onboarding/settings so sleep, wake and minimum-sleep values feed ConflictEngine.
3. Add creation UI and explicit occurrence-override records before expanding drag/resize interactions.
4. Runtime-test notification rescheduling, reboot reconstruction and widget refresh from a real edit.
