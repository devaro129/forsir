package com.forsir.notenest.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "note_versions", indices = [Index("noteId")],
    foreignKeys = [ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE)])
data class NoteVersionEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val noteId: Long, val title: String, val content: String, val savedAt: Long = System.currentTimeMillis())

@Entity(tableName = "checklist_items", indices = [Index("noteId")],
    foreignKeys = [ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE)])
data class ChecklistItemEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val noteId: Long, val text: String, val checked: Boolean = false, val position: Int = 0)

@Entity(tableName = "activity_logs", indices = [Index("userId"), Index("createdAt")])
data class ActivityLogEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val userId: Long, val noteId: Long? = null, val action: String, val detail: String, val createdAt: Long = System.currentTimeMillis())

@Entity(tableName = "writing_goals", indices = [Index(value = ["userId", "day"], unique = true)])
data class WritingGoalEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val userId: Long, val day: String, val targetWords: Int, val updatedAt: Long = System.currentTimeMillis())

@Entity(tableName = "note_templates")
data class NoteTemplateEntity(@PrimaryKey val key: String, val title: String, val category: String, val content: String)
