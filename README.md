# MemoFlow

A simple notes app for Android, written in Kotlin. Notes are saved on the device.

## Screenshots

| Home | Add note | Notes list |
|---|---|---|
| <img src="screenshots/home.png" width="220"> | <img src="screenshots/add.png" width="220"> | <img src="screenshots/list.png" width="220"> |

## Features

- Add notes using a dialog (title is required)
- Tap a note to edit it
- View notes in a scrollable list
- Swipe left or right to delete, with a confirmation
- Newest notes appear first
- Notes stay saved after the app is closed

## Tech Stack

| Tool | Purpose |
|---|---|
| Kotlin | Programming language |
| XML layouts | Screen design |
| Material 3 | Theme |
| Room | Local database |
| ViewModel + LiveData | Keeps the screen in sync with the data |
| RecyclerView | Displays the list |
| ItemTouchHelper | Swipe gestures |

## Project Structure

```
app/src/main/
├── java/.../memoflow/
│   ├── MainActivity     # Main screen and user actions
│   ├── Note             # Data model for one note
│   ├── NoteDao          # Database queries
│   ├── noteDatabase     # Room database setup
│   ├── NoteRepository   # Layer between ViewModel and DAO
│   ├── NoteViewModel    # Connects the screen and repository
│   └── NoteAdapter      # Binds notes to the list
├── res/
│   ├── layout/          # activity_main, dialog_note, item_note
│   ├── drawable/        # note_card background
│   └── values/          # colors, strings, themes
└── AndroidManifest.xml
```

## How It Works

1. `MainActivity` opens and shows the list.
2. You enter a note in the dialog.
3. `MainActivity` passes it to `NoteViewModel`.
4. `NoteViewModel` calls `NoteRepository`, which uses `NoteDao` to write to the Room database.
5. LiveData reports the change.
6. `NoteAdapter` updates the list on screen.

```
MainActivity → NoteViewModel → NoteRepository → NoteDao → Database
      ↑                                                      │
      └────────────────────── LiveData ──────────────────────┘
```

## Workflow Chart

```mermaid
flowchart TD
    A([Open app]) --> B[Load notes from database]
    B --> C{Any notes?}
    C -- No --> D[Show empty message]
    C -- Yes --> E[Show notes list]
    D --> F{User action}
    E --> F
    F -- Tap + --> G[New note dialog]
    F -- Tap a note --> H[Edit note dialog]
    F -- Swipe a note --> I{Delete note?}
    G --> J{Save or Cancel?}
    H --> J
    J -- Cancel --> F
    J -- Save --> K{Title empty?}
    K -- Yes --> L[Show title error]
    L --> J
    K -- No --> M[(Insert or update in Room)]
    I -- Cancel --> N[Keep the note]
    N --> F
    I -- Delete --> O[(Delete from Room)]
    M --> P[LiveData updates the screen]
    O --> P
    P --> C
```

## Code Explanation

### Note.kt: the data
```kotlin
@Entity(tableName = "notes_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis()
)
```
`@Entity` makes this class a database table. Each note gets an automatic `id` and the time it was saved.

### NoteDao.kt: database queries
```kotlin
@Query("SELECT * FROM notes_table ORDER BY id DESC")
fun getAll(): LiveData<List<Note>>
```
Returns all notes, newest first. `@Insert`, `@Update` and `@Delete` functions change the data. They are `suspend` functions, so they run without freezing the screen.

### noteDatabase.kt: database setup
`NoteDatabase.get()` creates the `memo_database` Room database once and reuses it everywhere.

### NoteRepository.kt: data access
Passes insert, update and delete calls to the DAO, so the ViewModel does not talk to the database directly.

### NoteViewModel.kt: app logic
```kotlin
if (existing == null) {
    repository.insert(Note(title = title, body = body))
} else {
    repository.update(existing.copy(title = title, body = body,
        timestamp = System.currentTimeMillis()))
}
```
A new note is inserted; an existing one is updated with a new time. `viewModelScope.launch` runs this in a coroutine.

### NoteAdapter.kt: the list
Shows the title, body and date of each note in `item_note.xml`. `DiffUtil` redraws only the notes that changed. Tapping a note opens the editor.

### MainActivity.kt: the screen
- `vm.notes.observe` updates the list and shows the empty message when there are no notes.
- `showEditor()` opens one dialog for both new and edited notes, and checks that the title is not empty.
- `ItemTouchHelper` detects a swipe and asks before deleting.

### Layouts
| File | Purpose |
|---|---|
| `activity_main.xml` | Heading, list, empty message and + button |
| `dialog_note.xml` | Title and body inputs |
| `item_note.xml` | One note card |
| `note_card.xml` | White rounded card with a border |

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/pugazh-ppk/Memo-Flow.git
   ```
2. Open the folder in Android Studio.
3. Use JDK 17 for Gradle.
4. Wait for Gradle sync to finish.
5. Select an emulator or phone and press **Run**.

## How to Use

1. Tap the add button.
2. Type your note and save it.
3. Tap a note to edit it.
4. Swipe a note and choose **Delete** to remove it, or **Cancel** to keep it.

## Author

[pugazh-ppk](https://github.com/pugazh-ppk)
