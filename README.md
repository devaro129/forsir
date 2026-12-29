# NoteNest — Smart Personal Notes Manager

Kotlin Android notes application using XML/Material 3, Room/SQLite, local authentication and an offline-first data model.

## Build
- JDK 17
- Android SDK 35
- Gradle 8.9
- Open in Android Studio or run `gradle :app:assembleDebug`.

GitHub Actions builds a debug APK and runs unit tests. The APK is uploaded as the `notenest-debug-apk` workflow artifact after a successful run.

## Feature checklist
See [FEATURE_MATRIX.md](docs/FEATURE_MATRIX.md) for all 25 additional feature implementations and [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) for current verification status.

## Core behavior
- Local registration/login; passwords are salted and hashed with PBKDF2-HMAC-SHA256.
- Notes and additional feature data are stored locally in Room.
- The app does not require an online account service.
- Note reminders use Android AlarmManager and notifications; notification permission and battery settings can affect delivery.

## University material
- [Report draft](docs/UNIVERSITY_REPORT.md)
- [QA checklist and screenshot checklist](docs/TEST_CHECKLIST.md)

The report contains placeholders for student identity. Replace them before submission. Do not claim manual tests or screenshots are complete until performed on a real device/emulator.
