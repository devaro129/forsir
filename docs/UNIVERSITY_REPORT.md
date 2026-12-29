# NoteNest — Smart Personal Notes Manager

## Page 1 — Introduction and objectives
NoteNest is an Android note-taking application intended to keep personal notes organized on one device. Its main goal is to provide a simple place to create, find, update, and organize notes without requiring an internet connection. The application is built with Kotlin and Android XML layouts. Room provides a structured local database on top of SQLite.

**Student details:** Name: [YOUR NAME] · Roll number: [YOUR ROLL NUMBER] · Semester: [YOUR SEMESTER] · Course: [YOUR COURSE]

**Problem statement:** Notes can become scattered across paper, chat messages, and unrelated apps. A focused notes application can make information easier to store and retrieve.

**Objectives:** provide local accounts, save notes persistently, search note text and tags, and organize notes with favorites, pinning, archive, and recently deleted states.

## Page 2 — Android Activity lifecycle
Android manages an Activity through lifecycle callbacks. `onCreate()` initializes the Activity, inflates the XML view binding, and connects the list and controls. `onStart()` makes the Activity visible. `onResume()` places it in the foreground and ready for interaction. `onPause()` is called when focus is leaving the Activity. `onStop()` is called when it is no longer visible. `onRestart()` runs before a stopped Activity starts again. `onDestroy()` is the final callback before the Activity is destroyed.

NoteNest initializes its interface and database access in `onCreate()`. Database reads and writes use lifecycle-aware coroutines rather than blocking the main thread. The notes collection job is cancelled in `onDestroy()`. Persistent note data is stored in Room, so it is not dependent on the Activity remaining alive. Android may recreate an Activity after configuration changes; longer-term UI state should be held in a ViewModel.

## Page 3 — Database and architecture
Room is an Android persistence library that generates SQLite access code from annotated entities and DAO interfaces. NoteNest currently defines a User entity and a Note entity. Each note has a `userId` foreign key referencing its owner, with cascade deletion and an index for user queries. Email is indexed uniquely to prevent duplicate local accounts.

The DAO contains parameterized SQL queries for login lookup, note insertion and update, search, filtering, restoration, and permanent deletion. The repository handles local account validation and PBKDF2 password hashing with a random salt. The UI is XML-based and uses View Binding. The ViewModel exposes note flows and lifecycle-scoped save operations. The repository/DAO/database form the data layer, while the Activity and RecyclerView adapter form the presentation layer.

## Page 4 — Important code, features, testing and conclusion

Important implementation files include `MainActivity.kt` for dashboard and feature navigation, `NoteEntities.kt` and `AdvancedEntities.kt` for Room tables, `NoteDao.kt` and `FeatureDao.kt` for database queries, `NoteRepository.kt` for local authentication, and `FeatureRepository.kt` for additional note operations. `ReminderScheduler.kt` and `ReminderReceiver.kt` handle local reminders.

The application implements the 25 requested additional features: smart note colors, Daily Thought, note mood, reading time, word counter, auto-save, PIN lock, archive, recently deleted, templates, favorites, color categories, custom reminders, statistics, writing goals, Focus Mode, duplicate note, TXT export, share, pin-to-top, checklist notes, note history, smart search, font customization, and app activity log. See [FEATURE_MATRIX.md](FEATURE_MATRIX.md) for the implementation map.

Automated unit tests cover word counting, reading-time rounding, and smart category colors. GitHub Actions builds the debug APK and runs the unit tests. Build results and manual QA must be copied into the report only after they are verified. Notification delivery can depend on Android notification permission, device battery restrictions and manufacturer-specific background limits.

**Conclusion:** NoteNest provides an offline-first place to create and organize personal notes, with additional writing, organization, reminder, and history tools. The final demonstration should be performed on an Android device or emulator and should use real screenshots rather than mockups.

**References**
- Android Activity lifecycle: https://developer.android.com/guide/components/activities/activity-lifecycle
- Room persistence library: https://developer.android.com/training/data-storage/room
- Android architecture guidance: https://developer.android.com/topic/architecture
- Kotlin coroutines on Android: https://developer.android.com/kotlin/coroutines
 — Features, testing and references
The current implementation includes local registration and login, persistent user-scoped notes, note creation and editing, title/content/tag/category search, favorites, pinning, archive, recently deleted, restore, permanent delete, and Android share-sheet integration. A text utility provides word count, character count, estimated reading time, and category-based color suggestions.

The GitHub Actions workflow runs a debug APK build and unit tests on pushes and pull requests. The test suite currently includes utility tests. Manual Android testing is still required for account flows, note operations, rotation, notifications, and device compatibility. Do not report these manual checks as passed until they have actually been run on a device or emulator.

**References**
- Android Activity lifecycle: https://developer.android.com/guide/components/activities/activity-lifecycle
- Room persistence library: https://developer.android.com/training/data-storage/room
- Android architecture guidance: https://developer.android.com/topic/architecture
- Kotlin coroutines on Android: https://developer.android.com/kotlin/coroutines
