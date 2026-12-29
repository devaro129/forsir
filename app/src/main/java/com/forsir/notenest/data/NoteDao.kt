package com.forsir.notenest.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface NoteDao {
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertUser(user:UserEntity):Long
 @Query("SELECT * FROM users WHERE email=:email COLLATE NOCASE LIMIT 1") suspend fun findUser(email:String):UserEntity?
 @Insert suspend fun insertNote(note:NoteEntity):Long
 @Update suspend fun updateNote(note:NoteEntity)
 @Query("SELECT * FROM notes WHERE id=:id AND userId=:userId LIMIT 1") suspend fun getNote(id:Long,userId:Long):NoteEntity?
 @Query("SELECT userId FROM notes WHERE id=:id LIMIT 1") suspend fun ownerOfNote(id:Long):Long?
 @Query("SELECT COUNT(*) FROM notes WHERE userId=:userId AND deleted=0 AND archived=0") suspend fun activeCount(userId:Long):Int
 @Query("SELECT COALESCE(SUM(LENGTH(content)-LENGTH(REPLACE(content,' ',''))+1),0) FROM notes WHERE userId=:userId AND deleted=0") suspend fun totalWordEstimate(userId:Long):Int
 @Query("SELECT DISTINCT category FROM notes WHERE userId=:userId AND deleted=0 ORDER BY category") suspend fun categories(userId:Long):List<String>
 @Query("SELECT * FROM notes WHERE userId=:userId AND deleted=0 AND archived=0 ORDER BY updatedAt DESC LIMIT 1") suspend fun latestNote(userId:Long):NoteEntity?
 @Query("SELECT * FROM notes WHERE reminderAt IS NOT NULL AND reminderAt > :now AND deleted=0") suspend fun upcomingReminders(now:Long=System.currentTimeMillis()):List<NoteEntity>
 @Query("SELECT * FROM notes WHERE userId=:userId AND deleted=:deleted AND archived=:archived AND (:favoritesOnly=0 OR favorite=1) AND (title LIKE '%'||:query||'%' OR content LIKE '%'||:query||'%' OR tags LIKE '%'||:query||'%' OR category LIKE '%'||:query||'%') ORDER BY pinned DESC,updatedAt DESC")
 fun observeNotes(userId:Long,query:String,deleted:Boolean,archived:Boolean,favoritesOnly:Boolean):Flow<List<NoteEntity>>
 @Query("SELECT COUNT(*) FROM notes WHERE userId=:userId AND deleted=0") fun observeCount(userId:Long):Flow<Int>
 @Query("SELECT * FROM notes WHERE userId=:userId AND deleted=0 ORDER BY RANDOM() LIMIT 1") suspend fun dailyThought(userId:Long):NoteEntity?
 @Query("DELETE FROM notes WHERE id=:id AND userId=:userId") suspend fun permanentlyDelete(id:Long,userId:Long)
 @Query("UPDATE notes SET deleted=1,archived=0,reminderAt=NULL,updatedAt=:now WHERE id=:id AND userId=:userId") suspend fun moveToTrash(id:Long,userId:Long,now:Long=System.currentTimeMillis())
 @Query("UPDATE notes SET deleted=0,updatedAt=:now WHERE id=:id AND userId=:userId") suspend fun restore(id:Long,userId:Long,now:Long=System.currentTimeMillis())
 @Query("UPDATE notes SET archived=:archived,updatedAt=:now WHERE id=:id AND userId=:userId") suspend fun setArchived(id:Long,userId:Long,archived:Boolean,now:Long=System.currentTimeMillis())
}