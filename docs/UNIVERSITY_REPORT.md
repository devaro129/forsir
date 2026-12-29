# NoteNest — Smart Personal Notes Manager

## Page 1 — Introduction and objectives

**Student details:** Name: [YOUR NAME] · Roll number: [YOUR ROLL NUMBER] · Semester: [YOUR SEMESTER] · Course: [YOUR COURSE]

NoteNest is an Android application for creating and organizing personal notes. It keeps the user's notes on the device and does not need an internet connection for normal note-taking. The application is written in Kotlin. Its screens use Android XML layouts and Material Design components. Room provides a structured local database using SQLite.

**Problem statement:** Notes can become scattered across paper, chat messages, and different applications. It can then be difficult to find, update, or organize important information. NoteNest provides one place to keep notes and retrieve them using search and categories.

**Objectives:**
- Create a simple and professional note-taking application.
- Provide local registration and login.
- Save notes reliably on the device.
- Allow users to create, read, update, search, archive, and delete notes.
- Provide writing and organization tools such as reminders, templates, favorites, and checklists.
- Keep core functionality available offline.

## Page 2 — Android Activity lifecycle

Android manages an Activity through lifecycle callbacks. `onCreate()` initializes the Activity, inflates its XML view binding, and connects the screen controls. `onStart()` makes the Activity visible. `onResume()` places it in the foreground and ready for interaction. `onPause()` is called when focus is leaving the Activity. `onStop()` is called when it is no longer visible. `onRestart()` runs before a stopped Activity starts again. `onDestroy()` is the final callback before an Activity instance is destroyed.

NoteNest initializes its interface and database access in `onCreate()`. Database reads and writes use Kotlin coroutines so database work does not block the main UI thread. The notes collection job is cancelled when the Activity is destroyed. Note data is stored in Room, so it remains available after the Activity closes. The editor also uses a short debounce period to save changes automatically while the user types.

Android can recreate an Activity after events such as screen rotation. The project includes a Notes ViewModel for lifecycle-aware note operations. A full device QA pass is still required to confirm all configuration-change and background/foreground behavior.

## Page 3 — Database design and architecture

Room is an Android persistence library that generates SQLite access code from annotated entities and DAO interfaces. The database includes User and Note entities. Each note has a `userId` foreign key referencing its owner. Email addresses are uniquely indexed to prevent duplicate local accounts. Notes are indexed by owner, category, and update time.

Additional Room entities store note versions, checklist items, activity log entries, daily writing goals, and note templates. DAO interfaces contain parameterized SQL queries for account lookup, note insertion and update, search, filtering, archive and trash operations, checklist state, history, and statistics. The database uses a versioned migration to add the additional feature tables without deleting existing notes.

The local authentication repository validates registration and login information. Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes rather than plain text. The UI uses XML layouts and View Binding. The Activity and RecyclerView adapter display the data, while the repositories and DAOs handle persistence. A Notes ViewModel provides a separate lifecycle-aware data layer.

## Page 4 — Features, testing and conclusion

The application includes the 25 additional features requested in the assignment: smart note colors, Daily Thought, note mood, reading time, word counter, auto-save, PIN lock, archive, recently deleted, note templates, favorites, color categories, custom reminders, statistics, writing goals, Focus Mode, duplicate note, TXT export, native sharing, pin-to-top, checklist notes, note history, smart search, font customization, and an app activity log. The implementation map is available in [FEATURE_MATRIX.md](FEATURE_MATRIX.md).

Automated unit tests cover word counting, reading-time rounding, and smart category colors. GitHub Actions is configured to build a debug APK and run unit tests. The final test results must be copied into this report after the latest CI run completes. Manual Android testing is still needed for account flows, note operations, alarms, notification permission, reboot rescheduling, PIN protection, file export, rotation, and application crash checks.

**Conclusion:** NoteNest provides an offline-first place to create and organize personal notes. Its additional features support writing, reminders, organization, and recovery of earlier note versions. The final demonstration should be performed on an Android device or emulator. Screenshots should be captured from the actual running application rather than from static mockups.

**References**
- Android Activity lifecycle: https://developer.android.com/guide/components/activities/activity-lifecycle
- Room persistence library: https://developer.android.com/training/data-storage/room
- Android architecture guidance: https://developer.android.com/topic/architecture
- Kotlin coroutines on Android: https://developer.android.com/kotlin/coroutines
