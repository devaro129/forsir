# NoteNest QA checklist

Record device/emulator model, Android version, build commit, date, and tester before running manual checks. Mark PASS only after executing each case.

| Test | Expected result | Status |
|---|---|---|
| Register valid details / duplicate email | New account works; duplicate rejected | NOT RUN |
| Login correct / incorrect password | Correct opens app; incorrect is rejected and retry is available | NOT RUN |
| Logout and sign back in | Session is cleared and credentials can be re-entered | NOT RUN |
| Restart app | Saved session and notes persist | NOT RUN |
| Add, edit, auto-save and delete note | Room reflects each change; trash can restore | NOT RUN |
| Search title/content/tags/category | Matching notes appear; no match shows empty state | NOT RUN |
| Favorite, pin and archive | State persists and filters/order update | NOT RUN |
| Smart colors and moods | Selection persists and card color changes | NOT RUN |
| Daily Thought | Existing saved note is selected and can be opened | NOT RUN |
| Word count and reading time | Metrics update as text changes | NOT RUN |
| PIN lock/unlock | Correct PIN opens; wrong PIN is rejected | NOT RUN |
| Templates | Selected template creates an editable note | NOT RUN |
| Reminder and notification permission | Reminder fires at expected time when allowed | NOT RUN |
| Reboot with pending reminder | Pending reminders are restored | NOT RUN |
| Statistics and writing goal | Counts and daily progress reflect saved notes | NOT RUN |
| Focus mode and font size | Focus view opens and selected font size applies | NOT RUN |
| Duplicate note | Independent copy appears in list | NOT RUN |
| Export TXT | Document picker saves readable text file | NOT RUN |
| Share note | Android share chooser includes note content | NOT RUN |
| Checklist | Items persist and checked state toggles | NOT RUN |
| Note history | Prior version can be restored | NOT RUN |
| Activity log | Important note actions appear in recent log | NOT RUN |
| Rotation/background/foreground | No crash or lost persisted content | NOT RUN |
| Gradle unit tests | All tests pass in CI (source commit `ab7c10a`) | PASS — GitHub Actions |
| Crash check | No crash during complete walkthrough | NOT RUN |

## Required screenshot checklist

Capture screenshots only from the actual running app. Never use static mockups as proof.

1. Splash screen
2. Login
3. Registration
4. Home dashboard
5. Add note
6. Edit note
7. Search
8. Note details
9. Categories
10. Favorites
11. Archived notes
12. Recently deleted
13. Reminder
14. Statistics
15. Settings
16. Note templates
17. Focus mode

No screenshot is marked complete until captured from a real device/emulator.
