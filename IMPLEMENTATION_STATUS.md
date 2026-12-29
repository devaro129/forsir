# Implementation status

## Committed to main
- [x] Kotlin Android project, Material 3 theme and XML dashboard/note-card layouts
- [x] Room database with User and Note entities, user foreign key and indexed queries
- [x] Local account registration/login repository using salted PBKDF2-HMAC-SHA256 password hashes
- [x] Persistent sign-in session
- [x] User-scoped note create, read, edit and search
- [x] Favorites, pin-to-top, archive, recently deleted, restore and permanent delete
- [x] Android share-sheet support
- [x] Category color suggestions, word count, character count and reading-time utility
- [x] Notes ViewModel and RecyclerView adapter
- [x] GitHub Actions workflow for debug APK and unit tests
- [x] Initial university report and QA checklist

## Not yet implemented
- [ ] Full set of 18 separate screens, navigation, splash and profile/settings
- [ ] Note reminders/notifications and scheduling
- [ ] PIN note locking/unlocking
- [ ] Auto-save, note history/version restore, checklist items, tags as relational entities
- [ ] Templates, focus mode, writing goals, activity log and complete statistics dashboard
- [ ] Grid/list toggle, note color picker, moods and all requested dashboard widgets
- [ ] Full lifecycle/configuration-change coverage and automated Room/auth integration tests
- [ ] Actual device screenshots and manual QA

## Verification
- A GitHub Actions Android CI run was created for an earlier push and was still queued at the last check. No successful build or APK artifact has been verified yet.
- Unit tests are committed but have not yet been confirmed as executed.
- Do not treat any unchecked feature or unverified test as complete.
