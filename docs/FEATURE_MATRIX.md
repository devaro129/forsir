# NoteNest — 25-feature implementation matrix

The feature entry points below describe the committed implementation. Build and device verification are tracked separately; a source-code entry is not proof of a passed device test.

| # | Required feature | Implementation |
|---:|---|---|
| 1 | Smart Note Color | Category-derived colors in `FeatureRepository.colorFor`; color chosen in note editor |
| 2 | Daily Thought | Random saved note from Room, opened from toolbar menu |
| 3 | Note Mood | Mood selection persisted on each note |
| 4 | Reading Time | 200-words/minute estimate in editor and statistics |
| 5 | Word Counter | Live words and characters in note editor |
| 6 | Auto Save | Debounced Room save while editing |
| 7 | Note Lock | Per-note PIN hash using PBKDF2 with random salt; verify before opening |
| 8 | Archive System | Room archive state and archive filter |
| 9 | Recently Deleted | Soft delete, restore, permanent delete |
| 10 | Note Templates | Room-backed built-in journal, meeting, lecture and task templates |
| 11 | Favorite Notes | Persisted favorite flag and favorites filter |
| 12 | Color Categories | Category color suggestions and per-note color selection |
| 13 | Custom Reminders | Date/time picker, AlarmManager notification, pending reminder list and reboot rescheduling |
| 14 | Note Statistics | Active notes, word total, favorites, archive count and reading estimate |
| 15 | Writing Goals | Per-user daily target saved by date; daily word progress display |
| 16 | Focus Mode | Distraction-free note reader with selectable font size |
| 17 | Duplicate Note | Creates a persisted copy with independent ID |
| 18 | Export to TXT | Android document picker writes a plain-text note |
| 19 | Share Note | Android native ACTION_SEND chooser |
| 20 | Pin to Top | Persisted pin flag sorts before other notes |
| 21 | Checklist Notes | Room-backed checklist items with completion state |
| 22 | Note History | Snapshots saved during edits; previous content can be restored |
| 23 | Smart Search | Room query searches title, content, tags and category |
| 24 | Font Customization | User font size preference applied to editor, focus reader and note cards |
| 25 | App Activity Log | Per-user persisted activity events with recent history screen |

## Verification status

- Unit tests cover text metrics and smart category colors.
- GitHub Actions builds a debug APK and runs unit tests.
- Real-device behavior still requires manual QA, particularly notification permission behavior, reboot rescheduling, alarms under battery restrictions, PIN flows, and file export.
- Do not mark a feature as fully verified until the automated build and relevant manual test pass.
