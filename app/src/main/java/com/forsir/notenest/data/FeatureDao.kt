package com.forsir.notenest.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FeatureDao {
    @Insert suspend fun addVersion(version: NoteVersionEntity): Long
    @Query("SELECT * FROM note_versions WHERE noteId=:noteId ORDER BY savedAt DESC") fun versions(noteId: Long): Flow<List<NoteVersionEntity>>
    @Query("SELECT * FROM note_versions WHERE id=:id LIMIT 1") suspend fun version(id: Long): NoteVersionEntity?

    @Insert suspend fun addChecklistItem(item: ChecklistItemEntity): Long
    @Update suspend fun updateChecklistItem(item: ChecklistItemEntity)
    @Query("SELECT * FROM checklist_items WHERE noteId=:noteId ORDER BY position,id") fun checklist(noteId: Long): Flow<List<ChecklistItemEntity>>
    @Query("DELETE FROM checklist_items WHERE id=:id") suspend fun deleteChecklistItem(id: Long)

    @Insert suspend fun log(item: ActivityLogEntity)
    @Query("SELECT * FROM activity_logs WHERE userId=:userId ORDER BY createdAt DESC LIMIT 200") fun activity(userId: Long): Flow<List<ActivityLogEntity>>

    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun saveGoal(goal: WritingGoalEntity)
    @Query("SELECT * FROM writing_goals WHERE userId=:userId AND day=:day LIMIT 1") suspend fun goal(userId: Long, day: String): WritingGoalEntity?

    @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insertTemplates(items: List<NoteTemplateEntity>)
    @Query("SELECT * FROM note_templates ORDER BY title") fun templates(): Flow<List<NoteTemplateEntity>>
}
