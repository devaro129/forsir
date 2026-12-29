# NoteNest — Smart Personal Notes Manager

Android application project for the NoteNest university assignment.

## Stack
- Kotlin, Android XML layouts, Material Components
- Room (SQLite), MVVM, Kotlin Coroutines
- Minimum Android 8.0 (API 26)

## Build
1. Open this repository in Android Studio (Hedgehog or newer).
2. Allow Gradle sync and install Android SDK 35.
3. Run the `app` configuration on an API 26+ emulator/device.
4. Or run `gradle :app:assembleDebug` with JDK 17 and Gradle 8.9.

GitHub Actions builds a debug APK on pushes and uploads it as the `notenest-debug-apk` workflow artifact. The APK is not committed to source control.

## Current implementation status
This repository is being built in phases. Features are only marked complete after implementation and verification. A successful CI build proves compilation/tests, not every manual device workflow. See [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md).
