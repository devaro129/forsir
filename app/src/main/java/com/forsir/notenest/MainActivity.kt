package com.forsir.notenest

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.forsir.notenest.data.NoteDatabase
import com.forsir.notenest.data.NoteEntity
import com.forsir.notenest.data.NoteRepository
import com.forsir.notenest.data.UserEntity
import com.forsir.notenest.databinding.ActivityMainBinding
import com.forsir.notenest.ui.NoteAdapter
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val dao by lazy { NoteDatabase.get(this).noteDao() }
    private val repository by lazy { NoteRepository(dao) }
    private lateinit var adapter: NoteAdapter
    private var user: UserEntity? = null
    private var query = ""
    private var filter = Filter.ALL
    private var notesJob: Job? = null

    private enum class Filter { ALL, FAVORITES, ARCHIVE, TRASH }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = NoteAdapter(::openNote, ::showNoteActions)
        binding.notesList.layoutManager = LinearLayoutManager(this)
        binding.notesList.adapter = adapter
        binding.addNoteButton.setOnClickListener { showEditor(null) }
        binding.filterGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                filter = when (checkedId) {
                    binding.filterFavorites.id -> Filter.FAVORITES
                    binding.filterArchived.id -> Filter.ARCHIVE
                    binding.filterTrash.id -> Filter.TRASH
                    else -> Filter.ALL
                }
                loadNotes()
            }
        }
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim().orEmpty()
                loadNotes()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        val prefs = getSharedPreferences("notenest_session", MODE_PRIVATE)
        val savedId = prefs.getLong("user_id", -1L)
        if (savedId > 0) {
            lifecycleScope.launch {
                user = dao.findUser(prefs.getString("email", "").orEmpty())
                if (user?.id == savedId) onSignedIn() else showAuth()
            }
        } else showAuth()
    }

    private fun showAuth() {
        val email = EditText(this).apply { hint = "Email address"; inputType = 33 }
        val password = EditText(this).apply { hint = "Password (8+ characters)"; inputType = 129 }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
            addView(email); addView(password)
        }
        AlertDialog.Builder(this).setTitle("Welcome to NoteNest").setMessage("Sign in to your private notes.")
            .setView(box).setPositiveButton("Sign in") { _, _ ->
                lifecycleScope.launch {
                    repository.login(email.text.toString(), password.text.toString().toCharArray())
                        .onSuccess { user = it; saveSession(it); onSignedIn() }
                        .onFailure { toast(it.message ?: "Could not sign in.") }
                }
            }.setNeutralButton("Create account") { _, _ -> showRegistration() }
            .setCancelable(false).show()
    }

    private fun showRegistration() {
        val name = EditText(this).apply { hint = "Your name" }
        val email = EditText(this).apply { hint = "Email address"; inputType = 33 }
        val password = EditText(this).apply { hint = "Password (at least 8 characters)"; inputType = 129 }
        val confirm = EditText(this).apply { hint = "Confirm password"; inputType = 129 }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
            addView(name); addView(email); addView(password); addView(confirm)
        }
        AlertDialog.Builder(this).setTitle("Create your account").setView(box)
            .setPositiveButton("Register") { _, _ ->
                if (password.text.toString() != confirm.text.toString()) {
                    toast("Passwords do not match.")
                    showRegistration()
                } else lifecycleScope.launch {
                    repository.register(name.text.toString(), email.text.toString(), password.text.toString().toCharArray())
                        .onSuccess { user = it; saveSession(it); onSignedIn() }
                        .onFailure { toast(it.message ?: "Could not create account.") }
                }
            }.setNegativeButton("Back") { _, _ -> showAuth() }.show()
    }

    private fun saveSession(account: UserEntity) {
        getSharedPreferences("notenest_session", MODE_PRIVATE).edit()
            .putLong("user_id", account.id).putString("email", account.email).apply()
    }

    private fun onSignedIn() {
        binding.greeting.text = "Hello, ${user?.displayName ?: "there"}"
        loadNotes()
        lifecycleScope.launch {
            dao.observeCount(user!!.id).collectLatest { binding.noteCount.text = "$it notes" }
        }
    }

    private fun loadNotes() {
        val account = user ?: return
        notesJob?.cancel()
        notesJob = lifecycleScope.launch {
            val deleted = filter == Filter.TRASH
            val archived = filter == Filter.ARCHIVE
            val favorites = filter == Filter.FAVORITES
            dao.observeNotes(account.id, query, deleted, archived, favorites).collectLatest { notes ->
                adapter.submit(notes)
                binding.emptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                binding.notesList.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
                binding.notesHeading.text = when (filter) {
                    Filter.ALL -> "Your notes"
                    Filter.FAVORITES -> "Favorites"
                    Filter.ARCHIVE -> "Archived notes"
                    Filter.TRASH -> "Recently deleted"
                }
            }
        }
    }

    private fun showEditor(existing: NoteEntity?) {
        val title = EditText(this).apply { hint = "Title"; setText(existing?.title.orEmpty()) }
        val body = EditText(this).apply {
            hint = "Write something..."
            minLines = 5
            gravity = android.view.Gravity.TOP
            setText(existing?.content.orEmpty())
        }
        val category = EditText(this).apply { hint = "Category (e.g. Personal, Study)"; setText(existing?.category ?: "Personal") }
        val tags = EditText(this).apply { hint = "Tags, separated by commas"; setText(existing?.tags.orEmpty()) }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
            addView(title); addView(body); addView(category); addView(tags)
        }
        AlertDialog.Builder(this).setTitle(if (existing == null) "New note" else "Edit note")
            .setView(box).setPositiveButton("Save") { _, _ ->
                val cleanTitle = title.text.toString().trim()
                if (cleanTitle.isBlank()) { toast("A note needs a title."); return@setPositiveButton }
                val account = user ?: return@setPositiveButton
                lifecycleScope.launch {
                    val now = System.currentTimeMillis()
                    if (existing == null) {
                        dao.insertNote(NoteEntity(userId = account.id, title = cleanTitle,
                            content = body.text.toString(), category = category.text.toString().ifBlank { "Personal" },
                            tags = tags.text.toString(), updatedAt = now))
                    } else {
                        dao.updateNote(existing.copy(title = cleanTitle, content = body.text.toString(),
                            category = category.text.toString().ifBlank { "Personal" }, tags = tags.text.toString(), updatedAt = now))
                    }
                    toast("Note saved.")
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun openNote(note: NoteEntity) {
        if (note.deleted) {
            AlertDialog.Builder(this).setTitle(note.title).setMessage(note.content)
                .setPositiveButton("Restore") { _, _ -> lifecycleScope.launch { dao.restore(note.id, note.userId) } }
                .setNegativeButton("Close", null).show()
        } else showEditor(note)
    }

    private fun showNoteActions(note: NoteEntity) {
        val actions = if (note.deleted) arrayOf("Restore", "Delete permanently", "Cancel")
            else arrayOf(if (note.favorite) "Remove favorite" else "Add to favorites",
                if (note.pinned) "Unpin" else "Pin to top",
                if (note.archived) "Unarchive" else "Archive",
                "Move to recently deleted", "Share", "Cancel")
        AlertDialog.Builder(this).setTitle(note.title).setItems(actions) { _, which ->
            lifecycleScope.launch {
                when (actions[which]) {
                    "Restore" -> dao.restore(note.id, note.userId)
                    "Delete permanently" -> dao.permanentlyDelete(note.id, note.userId)
                    "Add to favorites", "Remove favorite" -> dao.updateNote(note.copy(favorite = !note.favorite, updatedAt = System.currentTimeMillis()))
                    "Pin to top", "Unpin" -> dao.updateNote(note.copy(pinned = !note.pinned, updatedAt = System.currentTimeMillis()))
                    "Archive", "Unarchive" -> dao.setArchived(note.id, note.userId, !note.archived)
                    "Move to recently deleted" -> dao.moveToTrash(note.id, note.userId)
                    "Share" -> shareNote(note)
                }
            }
        }.show()
    }

    private fun shareNote(note: NoteEntity) {
        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_SUBJECT, note.title)
            putExtra(android.content.Intent.EXTRA_TEXT, note.title + "\n\n" + note.content)
        }
        startActivity(android.content.Intent.createChooser(send, "Share note"))
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        notesJob?.cancel()
        super.onDestroy()
    }
}
