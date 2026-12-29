package com.forsir.notenest.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FeatureRepository(private val context: Context, private val dao: NoteDao, private val featureDao: FeatureDao) {
    suspend fun seedTemplates() {
        featureDao.insertTemplates(listOf(
            NoteTemplateEntity("daily-journal","Daily Journal","Personal","Today's highlights:\n\nWhat went well?\n\nWhat can improve?\n\nOne thing I am grateful for:"),
            NoteTemplateEntity("meeting","Meeting Notes","Work","Date:\nAttendees:\n\nAgenda:\n\nDecisions:\n\nAction items:"),
            NoteTemplateEntity("lecture","Lecture Notes","Study","Subject:\nTopic:\nDate:\n\nKey concepts:\n\nExamples:\n\nQuestions to review:"),
            NoteTemplateEntity("task-plan","Task Plan","Tasks","Goal:\n\nTasks:\n- [ ] First task\n- [ ] Second task\n\nDeadline:")
        ))
    }
    fun templates(): Flow<List<NoteTemplateEntity>> = featureDao.templates()
    fun checklist(noteId: Long): Flow<List<ChecklistItemEntity>> = featureDao.checklist(noteId)
    fun versions(noteId: Long): Flow<List<NoteVersionEntity>> = featureDao.versions(noteId)
    fun activity(userId: Long): Flow<List<ActivityLogEntity>> = featureDao.activity(userId)

    suspend fun log(userId: Long, noteId: Long?, action: String, detail: String = "") {
        featureDao.log(ActivityLogEntity(userId=userId, noteId=noteId, action=action, detail=detail))
    }

    suspend fun saveVersion(note: NoteEntity) {
        featureDao.addVersion(NoteVersionEntity(noteId=note.id, title=note.title, content=note.content))
    }

    suspend fun restoreVersion(version: NoteVersionEntity) {
        val current = dao.getNote(version.noteId, dao.ownerOfNote(version.noteId) ?: return) ?: return
        saveVersion(current)
        dao.updateNote(current.copy(title=version.title, content=version.content, updatedAt=System.currentTimeMillis()))
        log(current.userId, current.id, "Restored version", "Version from ${Date(version.savedAt)}")
    }

    suspend fun addChecklist(noteId: Long, text: String) {
        if (text.isNotBlank()) featureDao.addChecklistItem(ChecklistItemEntity(noteId=noteId, text=text.trim()))
    }
    suspend fun toggleChecklist(item: ChecklistItemEntity) = featureDao.updateChecklistItem(item.copy(checked=!item.checked))

    suspend fun setWritingGoal(userId: Long, target: Int) {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        featureDao.saveGoal(WritingGoalEntity(userId=userId, day=day, targetWords=target.coerceAtLeast(1)))
    }
    suspend fun writingGoal(userId: Long): WritingGoalEntity? {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return featureDao.goal(userId, day)
    }

    suspend fun duplicate(note: NoteEntity): Long {
        val now=System.currentTimeMillis()
        val id=dao.insertNote(note.copy(id=0,title=note.title+" (copy)",favorite=false,pinned=false,
            reminderAt=null,createdAt=now,updatedAt=now))
        featureDao.checklist(note.id).first().forEach { item ->
            featureDao.addChecklistItem(item.copy(id=0,noteId=id))
        }
        log(note.userId,id,"Duplicated note",note.title)
        return id
    }

    fun exportText(note: NoteEntity): String = buildString {
        append(note.title).append("\n")
        append("Category: ").append(note.category).append("\n")
        append("Mood: ").append(note.mood).append("\n")
        append("Created: ").append(Date(note.createdAt)).append("\n\n")
        append(note.content)
    }

    companion object {
        fun readingMinutes(text: String): Int {
            val words=text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            return if(words==0) 0 else (words+199)/200
        }
        fun wordCount(text: String)=text.trim().split(Regex("\\s+")).count{it.isNotBlank()}
        fun colorFor(category: String): Int = when(category.trim().lowercase()) {
            "study","work" -> 0xFFE3ECF8.toInt()
            "personal","journal" -> 0xFFFFF0C9.toInt()
            "ideas","creative" -> 0xFFF5E3ED.toInt()
            "todo","tasks" -> 0xFFE2EFE4.toInt()
            else -> 0xFFF0E9DF.toInt()
        }
    }
}
