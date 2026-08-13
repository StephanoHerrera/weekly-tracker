# Weekly Tracker 0.2.0 Redesign Report

## Outcome

This release replaces the original utility-style interface with a task-centered Spanish Android experience. It is a structural UX redesign, not a theme-only pass.

## Flows rebuilt

- **Hoy:** current/next focus, day progress, departure card, start now, end now, skip, add and replanning entry.
- **Semana:** weekly load chart, seven-day selector, selected-day timeline, visible free gaps, conflict summary and add-to-day action.
- **Crear / editar:** native date and time pickers, category selection, fixed/flexible, necessary/optional, protected time, priority, preparation, travel, reminders and notes.
- **Persistence:** create a one-time activity, edit one occurrence, edit an entire routine or cancel one occurrence.
- **Balance:** graphical allocation ring, category bars, gym/personal/sleep metrics and a legitimate unallocated-time summary.
- **Replanning:** choose a 30, 60 or 90-minute work delay, compare before/after, inspect impact and explicitly apply or reject.
- **System surfaces:** meaningful bottom-navigation icons, localized notification channels/messages and localized Glance widget states.

## Visual system

- Warm off-white / deep green base with apricot and violet accents.
- Stronger heading/body hierarchy and larger interactive targets.
- Category colors and icons used together; fixed, flexible, protected and completion states do not rely only on color.
- Rounded surfaces are used for focus and grouping, not around every line of content.

## Verification

- `testDebugUnitTest`: PASS — 21 tests, 0 failures/errors/skips.
- `lintDebug`: PASS.
- `assembleDebug`: PASS.
- APK: `artifacts/weekly-tracker-debug.apk`.
- Version: `0.2.0` (`versionCode 2`).
- SHA-256: `A87D00A39F069EA095E71C0E63D06F4E2985FC0B7DC917635978124E3E6FDDD5`.

## Honest limitation

The installed x86_64 emulator cannot start because this Windows environment has no hypervisor acceleration, and no physical device is connected. The redesigned screens and interactions compile and pass lint/tests, but the final visual/touch pass must be performed on a real Android device. Runtime-only findings are not represented as verified.
