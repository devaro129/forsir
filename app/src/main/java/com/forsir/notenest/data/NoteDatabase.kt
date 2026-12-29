package com.forsir.notenest.data
import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
@Database(entities=[UserEntity::class,NoteEntity::class,NoteVersionEntity::class,ChecklistItemEntity::class,ActivityLogEntity::class,WritingGoalEntity::class,NoteTemplateEntity::class],version=2,exportSchema=false)
abstract class NoteDatabase:RoomDatabase(){
 abstract fun noteDao():NoteDao
 abstract fun featureDao():FeatureDao
 companion object{
  @Volatile private var INSTANCE:NoteDatabase?=null
  val MIGRATION_1_2=object:Migration(1,2){
   override fun migrate(db:SupportSQLiteDatabase){
    db.execSQL("CREATE TABLE IF NOT EXISTS note_versions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, noteId INTEGER NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, savedAt INTEGER NOT NULL, FOREIGN KEY(noteId) REFERENCES notes(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_note_versions_noteId ON note_versions(noteId)")
    db.execSQL("CREATE TABLE IF NOT EXISTS checklist_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, noteId INTEGER NOT NULL, text TEXT NOT NULL, checked INTEGER NOT NULL, position INTEGER NOT NULL, FOREIGN KEY(noteId) REFERENCES notes(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_checklist_items_noteId ON checklist_items(noteId)")
    db.execSQL("CREATE TABLE IF NOT EXISTS activity_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId INTEGER NOT NULL, noteId INTEGER, action TEXT NOT NULL, detail TEXT NOT NULL, createdAt INTEGER NOT NULL)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_logs_userId ON activity_logs(userId)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_logs_createdAt ON activity_logs(createdAt)")
    db.execSQL("CREATE TABLE IF NOT EXISTS writing_goals (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId INTEGER NOT NULL, day TEXT NOT NULL, targetWords INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_writing_goals_userId_day ON writing_goals(userId,day)")
    db.execSQL("CREATE TABLE IF NOT EXISTS note_templates (key TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, category TEXT NOT NULL, content TEXT NOT NULL)")
   }
  }
  fun get(context:Context):NoteDatabase=INSTANCE?: synchronized(this){INSTANCE?:Room.databaseBuilder(context.applicationContext,NoteDatabase::class.java,"notenest.db").addMigrations(MIGRATION_1_2).build().also{INSTANCE=it}}
 }
}