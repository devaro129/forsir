# NoteNest QA checklist

Record the device/emulator model, Android version, build commit, date, and tester before running manual checks. Mark a case PASS only after executing it.

| Test | Expected result | Status |
|---|---|---|
| Register with valid details | Account is created and session opens | NOT RUN |
| Register duplicate email | Duplicate is rejected | NOT RUN |
| Register invalid email / weak password | Validation message is shown | NOT RUN |
| Login correct / incorrect password | Correct opens app; incorrect is rejected | NOT RUN |
| Restart app | Saved session and notes persist | NOT RUN |
| Add, edit, delete note | Room reflects each change | NOT RUN |
| Search title/content/tags/category | Matching notes appear | NOT RUN |
| Empty search result | Empty state is shown | NOT RUN |
| Favorite / pin / archive | Note state and list ordering update | NOT RUN |
| Restore / permanently delete | Trash state changes as expected | NOT RUN |
| Share note | Android share chooser opens with note text | NOT RUN |
| Switch between app and background | No crash or lost saved data | NOT RUN |
| Rotate device | Screen remains usable | NOT RUN |
| Run unit tests | Gradle reports all tests passed | PENDING CI |

Automated tests currently cover NoteTextUtils word count, character count, reading-time rounding, and category color suggestions. Authentication and Room integration tests, as well as the manual cases above, remain to be added/run.
