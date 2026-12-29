package com.forsir.notenest

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.forsir.notenest.data.*
import com.forsir.notenest.databinding.ActivityMainBinding
import com.forsir.notenest.notifications.ReminderScheduler
import com.forsir.notenest.ui.NoteAdapter
import com.forsir.notenest.util.PinHasher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val database by lazy { NoteDatabase.get(this) }
    private val dao by lazy { database.noteDao() }
    private val featureDao by lazy { database.featureDao() }
    private val repository by lazy { NoteRepository(dao) }
    private val features by lazy { FeatureRepository(this, dao, featureDao) }
    private lateinit var adapter: NoteAdapter
    private var user: UserEntity? = null
    private var query = ""
    private var filter = Filter.ALL
    private var notesJob: Job? = null
    private var pendingExport = ""
    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri != null) {
            runCatching { contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(pendingExport) } }
                .onSuccess { toast("TXT export saved.") }
                .onFailure { toast("Could not export this note.") }
        }
    }

    private enum class Filter { ALL, FAVORITES, ARCHIVE, TRASH }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.topAppBar)
        adapter = NoteAdapter(::openNote, ::showNoteActions, getSharedPreferences("notenest_settings", MODE_PRIVATE).getFloat("font_size", 16f))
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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, 1, 1, "Daily Thought")
        menu.add(0, 2, 2, "Categories")
        menu.add(0, 3, 3, "Note Statistics")
        menu.add(0, 4, 4, "Writing Goal")
        menu.add(0, 5, 5, "Note Templates")
        menu.add(0, 6, 6, "Activity Log")
        menu.add(0, 7, 7, "Focus Mode")
        menu.add(0, 8, 8, "Font Size")
        menu.add(0, 9, 9, "Profile")
        menu.add(0, 10, 10, "Settings / Log out")
        menu.add(0, 11, 11, "Reminders")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            1 -> showDailyThought()
            2 -> showCategories()
            3 -> showStatistics()
            4 -> showWritingGoal()
            5 -> showTemplates()
            6 -> showActivityLog()
            7 -> showFocusMode(null)
            8 -> showFontSettings()
            9 -> showProfile()
            10 -> showSettings()
            11 -> showReminders()
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun showAuth() {
        val email = EditText(this).apply { hint = "Email address"; inputType = 33 }
        val password = EditText(this).apply { hint = "Password (8+ characters)"; inputType = 129 }
        val box = verticalBox(email, password)
        AlertDialog.Builder(this).setTitle("Welcome to NoteNest").setMessage("Sign in to your private notes.")
            .setView(box).setPositiveButton("Sign in") { _, _ ->
                lifecycleScope.launch {
                    repository.login(email.text.toString(), password.text.toString().toCharArray())
                        .onSuccess { user = it; saveSession(it); onSignedIn() }
                        .onFailure { toast(it.message ?: "Could not sign in."); showAuth() }
                }
            }.setNeutralButton("Create account") { _, _ -> showRegistration() }
            .setCancelable(false).show()
    }

    private fun showRegistration() {
        val name = EditText(this).apply { hint = "Your name" }
        val email = EditText(this).apply { hint = "Email address"; inputType = 33 }
        val password = EditText(this).apply { hint = "Password (at least 8 characters)"; inputType = 129 }
        val confirm = EditText(this).apply { hint = "Confirm password"; inputType = 129 }
        AlertDialog.Builder(this).setTitle("Create your account").setView(verticalBox(name, email, password, confirm))
            .setPositiveButton("Register") { _, _ ->
                if (password.text.toString() != confirm.text.toString()) {
                    toast("Passwords do not match."); showRegistration()
                } else lifecycleScope.launch {
                    repository.register(name.text.toString(), email.text.toString(), password.text.toString().toCharArray())
                        .onSuccess { user = it; saveSession(it); onSignedIn() }
                        .onFailure { toast(it.message ?: "Could not create account."); showRegistration() }
                }
            }.setNegativeButton("Back") { _, _ -> showAuth() }.show()
    }

    private fun saveSession(account: UserEntity) {
        getSharedPreferences("notenest_session", MODE_PRIVATE).edit()
            .putLong("user_id", account.id).putString("email", account.email).apply()
    }

    private fun onSignedIn() {
        binding.greeting.text = "Hello, ${user?.displayName ?: "there"}"
        lifecycleScope.launch { features.seedTemplates() }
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
            hint = "Write something..."; minLines = 5; gravity = android.view.Gravity.TOP
            setText(existing?.content.orEmpty())
            setTextSize(getSharedPreferences("notenest_settings", MODE_PRIVATE).getFloat("font_size", 16f))
        }
        val category = EditText(this).apply { hint = "Category"; setText(existing?.category ?: "Personal") }
        val tags = EditText(this).apply { hint = "Tags, separated by commas"; setText(existing?.tags.orEmpty()) }
        val moods = listOf("Neutral", "Happy", "Grateful", "Excited", "Focused", "Calm", "Stressed", "Sad")
        val mood = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, moods)
            setSelection(moods.indexOf(existing?.mood ?: "Neutral").coerceAtLeast(0))
        }
        val colors = listOf("Auto (by category)", "Cream", "Blue", "Pink", "Green", "Lavender")
        val colorValues = listOf(0, 0xFFFFF0C9.toInt(), 0xFFE3ECF8.toInt(), 0xFFF5E3ED.toInt(), 0xFFE2EFE4.toInt(), 0xFFEAE3F8.toInt())
        val color = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, colors)
            setSelection(colorValues.indexOf(existing?.color ?: 0).let { if (it < 0) 0 else it })
        }
        val metrics = TextView(this).apply { text = metricsText(body.text.toString()); setPadding(0, 10, 0, 10) }
        body.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                metrics.text = metricsText(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        val box = verticalBox(title, body, metrics, category, tags, label("Mood"), mood, label("Note color"), color)
        var currentId = existing?.id ?: 0L
        var saveJob: Job? = null
        suspend fun persist(showMessage: Boolean) {
            val account = user ?: return
            val cleanTitle = title.text.toString().trim()
            if (cleanTitle.isBlank()) {
                if (showMessage) toast("A note needs a title.")
                return
            }
            val selectedColor = colorValues[color.selectedItemPosition]
            val chosenColor = if (selectedColor == 0) FeatureRepository.colorFor(category.text.toString()) else selectedColor
            val now = System.currentTimeMillis()
            if (currentId == 0L) {
                currentId = dao.insertNote(NoteEntity(userId=account.id, title=cleanTitle, content=body.text.toString(),
                    category=category.text.toString().ifBlank { "Personal" }, tags=tags.text.toString(),
                    mood=mood.selectedItem.toString(), color=chosenColor, updatedAt=now))
                features.log(account.id, currentId, "Created note", cleanTitle)
            } else {
                val old = dao.getNote(currentId, account.id) ?: return
                if (old.title != cleanTitle || old.content != body.text.toString()) features.saveVersion(old)
                dao.updateNote(old.copy(title=cleanTitle, content=body.text.toString(),
                    category=category.text.toString().ifBlank { "Personal" }, tags=tags.text.toString(),
                    mood=mood.selectedItem.toString(), color=chosenColor, updatedAt=now))
                features.log(account.id, currentId, "Auto-saved note", cleanTitle)
            }
            if (showMessage) toast("Note saved.")
        }
        fun scheduleAutoSave() {
            saveJob?.cancel()
            saveJob = lifecycleScope.launch { delay(850); persist(false) }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { scheduleAutoSave() }
            override fun afterTextChanged(s: Editable?) = Unit
        }
        title.addTextChangedListener(watcher); body.addTextChangedListener(watcher)
        category.addTextChangedListener(watcher); tags.addTextChangedListener(watcher)
        mood.onItemSelectedListener = SimpleItemSelectedListener { scheduleAutoSave() }
        color.onItemSelectedListener = SimpleItemSelectedListener { scheduleAutoSave() }

        val dialog = AlertDialog.Builder(this).setTitle(if (existing == null) "New note" else "Edit note")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Save", null).setNegativeButton("Close", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                saveJob?.cancel()
                if (title.text.toString().isBlank()) { toast("A note needs a title."); return@setOnClickListener }
                lifecycleScope.launch { persist(true); dialog.dismiss() }
            }
        }
        dialog.setOnDismissListener {
            saveJob?.cancel()
            lifecycleScope.launch { persist(false) }
        }
        dialog.show()
    }

    private fun openNote(note: NoteEntity) {
        requireUnlocked(note) {
            if (note.deleted) {
                AlertDialog.Builder(this).setTitle(note.title).setMessage(note.content)
                    .setPositiveButton("Restore") { _, _ -> lifecycleScope.launch { dao.restore(note.id, note.userId); features.log(note.userId, note.id, "Restored note") } }
                    .setNegativeButton("Close", null).show()
            } else showEditor(note)
        }
    }

    private fun requireUnlocked(note: NoteEntity, action: () -> Unit) {
        val storedHash = note.lockPinHash
        if (storedHash == null) { action(); return }
        val pin = EditText(this).apply { hint = "Enter note PIN"; inputType = 18 }
        AlertDialog.Builder(this).setTitle("Locked note").setView(pin)
            .setPositiveButton("Unlock") { _, _ ->
                if (PinHasher.verify(pin.text.toString().toCharArray(), storedHash)) action()
                else toast("Incorrect PIN.")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showNoteActions(note: NoteEntity) {
        requireUnlocked(note) { showNoteActionsMenu(note) }
    }

    private fun showNoteActionsMenu(note: NoteEntity) {
        val actions = if (note.deleted) arrayOf("Restore", "Delete permanently", "Cancel") else arrayOf(
            if (note.favorite) "Remove favorite" else "Add to favorites",
            if (note.pinned) "Unpin" else "Pin to top",
            if (note.archived) "Unarchive" else "Archive",
            "Move to recently deleted", "Duplicate note", "Share note", "Export TXT",
            if (note.lockPinHash == null) "Set PIN lock" else "Remove PIN lock",
            "Set reminder", "Cancel reminder", "Checklist", "Note history", "Focus mode", "Cancel"
        )
        AlertDialog.Builder(this).setTitle(note.title).setItems(actions) { _, which ->
            when (actions[which]) {
                "Restore" -> lifecycleScope.launch { dao.restore(note.id, note.userId); features.log(note.userId,note.id,"Restored note") }
                "Delete permanently" -> { ReminderScheduler.cancel(this, note.id); lifecycleScope.launch { dao.permanentlyDelete(note.id, note.userId) } }
                "Add to favorites", "Remove favorite" -> updateNote(note.copy(favorite=!note.favorite), "Changed favorite")
                "Pin to top", "Unpin" -> updateNote(note.copy(pinned=!note.pinned), "Changed pin")
                "Archive", "Unarchive" -> lifecycleScope.launch { dao.setArchived(note.id,note.userId,!note.archived); features.log(note.userId,note.id,"Changed archive state") }
                "Move to recently deleted" -> { ReminderScheduler.cancel(this, note.id); lifecycleScope.launch { dao.moveToTrash(note.id,note.userId); features.log(note.userId,note.id,"Moved to trash") } }
                "Duplicate note" -> lifecycleScope.launch { features.duplicate(note); toast("Note duplicated.") }
                "Share note" -> shareNote(note)
                "Export TXT" -> exportNote(note)
                "Set PIN lock" -> setNotePin(note)
                "Remove PIN lock" -> removeNotePin(note)
                "Set reminder" -> setReminder(note)
                "Cancel reminder" -> { ReminderScheduler.cancel(this, note.id); lifecycleScope.launch { dao.updateNote(note.copy(reminderAt=null)); features.log(note.userId,note.id,"Cancelled reminder") } }
                "Checklist" -> showChecklist(note)
                "Note history" -> showHistory(note)
                "Focus mode" -> displayFocusMode(note)
            }
        }.show()
    }

    private fun updateNote(note: NoteEntity, action: String) {
        lifecycleScope.launch {
            val old=dao.getNote(note.id,note.userId) ?: return@launch
            dao.updateNote(note.copy(updatedAt=System.currentTimeMillis()))
            features.log(note.userId,note.id,action)
        }
    }

    private fun setNotePin(note: NoteEntity) {
        val first=EditText(this).apply { hint="Choose 4 or 6 digit PIN"; inputType=18 }
        val second=EditText(this).apply { hint="Confirm PIN"; inputType=18 }
        AlertDialog.Builder(this).setTitle("Protect note").setView(verticalBox(first,second))
            .setPositiveButton("Lock") { _, _ ->
                if(first.text.toString()!=second.text.toString()) toast("PINs do not match.")
                else runCatching { PinHasher.create(first.text.toString().toCharArray()) }
                    .onSuccess { hash -> lifecycleScope.launch { dao.updateNote(note.copy(lockPinHash=hash)); features.log(note.userId,note.id,"Locked note") } }
                    .onFailure { toast(it.message ?: "Invalid PIN.") }
            }.setNegativeButton("Cancel",null).show()
    }

    private fun removeNotePin(note: NoteEntity) {
        val pin=EditText(this).apply { hint="Enter current PIN"; inputType=18 }
        AlertDialog.Builder(this).setTitle("Unlock note").setView(pin)
            .setPositiveButton("Remove lock") { _, _ ->
                if(PinHasher.verify(pin.text.toString().toCharArray(),note.lockPinHash.orEmpty()))
                    lifecycleScope.launch { dao.updateNote(note.copy(lockPinHash=null)); features.log(note.userId,note.id,"Removed note lock") }
                else toast("Incorrect PIN.")
            }.setNegativeButton("Cancel",null).show()
    }

    private fun setReminder(note: NoteEntity) {
        val calendar=Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY,1) }
        DatePickerDialog(this,{ _,year,month,day ->
            calendar.set(year,month,day)
            TimePickerDialog(this,{ _,hour,minute ->
                calendar.set(Calendar.HOUR_OF_DAY,hour);calendar.set(Calendar.MINUTE,minute);calendar.set(Calendar.SECOND,0)
                val whenAt=calendar.timeInMillis
                runCatching {
                    ReminderScheduler.schedule(this,note.id,note.title,note.content.take(100).ifBlank{"Time to review your note."},whenAt)
                }.onSuccess {
                    lifecycleScope.launch { dao.updateNote(note.copy(reminderAt=whenAt,updatedAt=System.currentTimeMillis()));features.log(note.userId,note.id,"Set reminder",Date(whenAt).toString()) }
                    if(Build.VERSION.SDK_INT>=33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),301)
                    toast("Reminder scheduled.")
                }.onFailure { toast(it.message ?: "Could not schedule reminder.") }
            },calendar.get(Calendar.HOUR_OF_DAY),calendar.get(Calendar.MINUTE),false).show()
        },calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH),calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showChecklist(note: NoteEntity) {
        lifecycleScope.launch {
            val items=featureDao.checklist(note.id).first()
            val checks=items.map { CheckBox(this@MainActivity).apply { text=it.text;isChecked=it.checked } }
            val box=verticalBox(*checks.toTypedArray())
            AlertDialog.Builder(this@MainActivity).setTitle("Checklist — ${note.title}").setView(box)
                .setPositiveButton("Add item") { _, _ ->
                    checks.forEachIndexed { index, check -> lifecycleScope.launch { features.toggleChecklist(items[index].copy(checked=check.isChecked)) } }
                    val input=EditText(this@MainActivity).apply { hint="New checklist item" }
                    AlertDialog.Builder(this@MainActivity).setTitle("Add checklist item").setView(input)
                        .setPositiveButton("Add") { _, _ -> lifecycleScope.launch { features.addChecklist(note.id,input.text.toString());features.log(note.userId,note.id,"Added checklist item") } }
                        .setNegativeButton("Cancel",null).show()
                }.setNegativeButton("Done") { _, _ ->
                    checks.forEachIndexed { index, check -> lifecycleScope.launch { features.toggleChecklist(items[index].copy(checked=check.isChecked)) } }
                }.show()
        }
    }

    private fun showHistory(note: NoteEntity) {
        lifecycleScope.launch {
            val versions=features.versions(note.id).first()
            if(versions.isEmpty()) { toast("No saved versions yet."); return@launch }
            val labels=versions.map { DateFormat.getDateTimeInstance().format(Date(it.savedAt))+" — "+it.title }
            AlertDialog.Builder(this@MainActivity).setTitle("Note history")
                .setItems(labels.toTypedArray()) { _, index ->
                    AlertDialog.Builder(this@MainActivity).setMessage("Restore this previous version?")
                        .setPositiveButton("Restore") { _, _ -> lifecycleScope.launch {
                            val current=dao.getNote(note.id,note.userId) ?: return@launch
                            features.saveVersion(current)
                            dao.updateNote(current.copy(title=versions[index].title,content=versions[index].content,updatedAt=System.currentTimeMillis()))
                            features.log(note.userId,note.id,"Restored note history")
                        } }.setNegativeButton("Cancel",null).show()
                }.setNegativeButton("Close",null).show()
        }
    }

    private fun shareNote(note: NoteEntity) {
        val send=Intent(Intent.ACTION_SEND).apply { type="text/plain";putExtra(Intent.EXTRA_SUBJECT,note.title);putExtra(Intent.EXTRA_TEXT,features.exportText(note)) }
        startActivity(Intent.createChooser(send,"Share note"))
        lifecycleScope.launch { features.log(note.userId,note.id,"Shared note") }
    }

    private fun exportNote(note: NoteEntity) {
        pendingExport=features.exportText(note)
        exportLauncher.launch(note.title.replace(Regex("[^A-Za-z0-9_-]"),"_")+".txt")
        lifecycleScope.launch { features.log(note.userId,note.id,"Exported TXT") }
    }

    private fun showReminders() {
        lifecycleScope.launch {
            val reminders=dao.upcomingReminders()
            if(reminders.isEmpty()) { toast("No upcoming reminders.");return@launch }
            val labels=reminders.map { "${it.title} — ${DateFormat.getDateTimeInstance().format(Date(it.reminderAt ?: 0L))}" }
            AlertDialog.Builder(this@MainActivity).setTitle("Upcoming reminders")
                .setItems(labels.toTypedArray()) { _, index -> openNote(reminders[index]) }
                .setNegativeButton("Close",null).show()
        }
    }

    private fun showDailyThought() {
        lifecycleScope.launch {
            val note=dao.dailyThought(user?.id ?: return@launch)
            if(note==null) toast("Create a note first to get your Daily Thought.")
            else requireUnlocked(note) {
                AlertDialog.Builder(this@MainActivity).setTitle("Daily Thought · ${note.title}")
                    .setMessage(note.content).setPositiveButton("Open") { _, _ -> openNote(note) }
                    .setNegativeButton("Close",null).show()
            }
        }
    }

    private fun showTemplates() {
        lifecycleScope.launch {
            val templates=features.templates().first()
            AlertDialog.Builder(this@MainActivity).setTitle("Choose a template")
                .setItems(templates.map { it.title }.toTypedArray()) { _, index ->
                    val template=templates[index]
                    user?.let { account -> showEditor(NoteEntity(userId=account.id,title=template.title,content=template.content,category=template.category)) }
                }.setNegativeButton("Cancel",null).show()
        }
    }

    private fun showCategories() {
        lifecycleScope.launch {
            val account=user ?: return@launch
            val categories=dao.categories(account.id)
            if(categories.isEmpty()) toast("Your categories will appear after you create notes.")
            else AlertDialog.Builder(this@MainActivity).setTitle("Color categories")
                .setItems(categories.toTypedArray()) { _, index ->
                    query=categories[index];binding.searchInput.setText(query)
                }.setNegativeButton("Close",null).show()
        }
    }

    private fun showStatistics() {
        lifecycleScope.launch {
            val account=user ?: return@launch
            val notes=dao.observeNotes(account.id,"",false,false,false).first()
            val words=notes.sumOf { FeatureRepository.wordCount(it.content) }
            val favorites=notes.count { it.favorite }
            val archived=dao.observeNotes(account.id,"",false,true,false).first().size
            val message="Active notes: ${notes.size}\nWords written: $words\nFavorites: $favorites\nArchived notes: $archived\nAverage reading time: ${if(notes.isEmpty()) 0 else notes.map{FeatureRepository.readingMinutes(it.content)}.average().toInt()} min"
            AlertDialog.Builder(this@MainActivity).setTitle("Note Statistics").setMessage(message).setPositiveButton("Done",null).show()
        }
    }

    private fun showWritingGoal() {
        val input=EditText(this).apply { hint="Daily word target";inputType=2 }
        lifecycleScope.launch {
            val account=user ?: return@launch
            val current=features.writingGoal(account.id)
            input.setText(current?.targetWords?.toString().orEmpty())
            val todayStart=Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY,0);set(Calendar.MINUTE,0);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0) }.timeInMillis
            val todaysNotes=dao.observeNotes(account.id,"",false,false,false).first().filter { it.updatedAt>=todayStart }
            val written=todaysNotes.sumOf { FeatureRepository.wordCount(it.content) }
            val target=current?.targetWords ?: 0
            val progress=if(target==0) "No goal set yet." else "Today's progress: $written / $target words (${(written*100/target).coerceAtMost(100)}%)."
            AlertDialog.Builder(this@MainActivity).setTitle("Daily writing goal")
                .setMessage("$progress\nSet how many words you want to write each day.")
                .setView(input).setPositiveButton("Save goal") { _, _ ->
                    val value=input.text.toString().toIntOrNull()
                    if(value==null || value<=0) toast("Enter a positive word target.")
                    else lifecycleScope.launch { features.setWritingGoal(account.id,value);toast("Daily goal saved: $value words.") }
                }.setNegativeButton("Cancel",null).show()
        }
    }

    private fun showActivityLog() {
        lifecycleScope.launch {
            val account=user ?: return@launch
            val entries=features.activity(account.id).first()
            val message=if(entries.isEmpty()) "No activity yet." else entries.joinToString("\n\n") { "${DateFormat.getDateTimeInstance().format(Date(it.createdAt))}\n${it.action}: ${it.detail}" }
            AlertDialog.Builder(this@MainActivity).setTitle("App Activity Log").setMessage(message)
                .setPositiveButton("Close",null).show()
        }
    }

    private fun showFocusMode(note: NoteEntity?) {
        lifecycleScope.launch {
            val selected=note ?: dao.latestNote(user?.id ?: return@launch)
            if(selected==null) { toast("Create a note to use Focus Mode.");return@launch }
            requireUnlocked(selected) { displayFocusMode(selected) }
        }
    }

    private fun displayFocusMode(selected: NoteEntity) {
        val size=getSharedPreferences("notenest_settings",MODE_PRIVATE).getFloat("font_size",18f)
        val title=TextView(this).apply { text=selected.title;textSize=(size+4);setPadding(0,0,0,16) }
        val content=TextView(this).apply { text=selected.content;textSize=size;setTextIsSelectable(true) }
        AlertDialog.Builder(this).setTitle("Focus Mode").setView(ScrollView(this).apply { addView(verticalBox(title,content)) })
            .setPositiveButton("Done",null).show()
    }

    private fun showFontSettings() {
        val choices=arrayOf("Small (14sp)","Normal (16sp)","Large (20sp)","Extra large (24sp)")
        val sizes=floatArrayOf(14f,16f,20f,24f)
        val current=getSharedPreferences("notenest_settings",MODE_PRIVATE).getFloat("font_size",16f)
        val selected=sizes.indices.minByOrNull { kotlin.math.abs(sizes[it] - current) } ?: 1
        AlertDialog.Builder(this).setTitle("Font customization").setSingleChoiceItems(choices,selected) { dialog,index ->
            getSharedPreferences("notenest_settings",MODE_PRIVATE).edit().putFloat("font_size",sizes[index]).apply()
            adapter.setFontSize(sizes[index]); dialog.dismiss();toast("Font size updated.")
        }.setNegativeButton("Cancel",null).show()
    }

    private fun showProfile() {
        val account=user ?: return
        AlertDialog.Builder(this).setTitle("Profile").setMessage("Name: ${account.displayName}\nEmail: ${account.email}\nAccount created: ${DateFormat.getDateInstance().format(Date(account.createdAt))}")
            .setPositiveButton("Close",null).show()
    }

    private fun showSettings() {
        AlertDialog.Builder(this).setTitle("Settings").setItems(arrayOf("Font size","Log out")) { _,which ->
            if(which==0) showFontSettings() else {
                getSharedPreferences("notenest_session",MODE_PRIVATE).edit().clear().apply()
                user=null;showAuth()
            }
        }.setNegativeButton("Close",null).show()
    }

    private fun metricsText(text: String): String {
        val words=FeatureRepository.wordCount(text)
        val chars=text.length
        return "$words words · $chars characters · ${FeatureRepository.readingMinutes(text)} min read"
    }

    private fun verticalBox(vararg views: View): LinearLayout = LinearLayout(this).apply {
        orientation=LinearLayout.VERTICAL
        setPadding(48,12,48,0)
        views.forEach { addView(it) }
    }
    private fun label(value:String)=TextView(this).apply { text=value;setPadding(0,12,0,4) }
    private fun toast(message:String)=Toast.makeText(this,message,Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        notesJob?.cancel()
        super.onDestroy()
    }
}

private class SimpleItemSelectedListener(private val selected: () -> Unit) : android.widget.AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) = selected()
    override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
}
