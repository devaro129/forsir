package com.forsir.notenest.data
import android.content.Context
import androidx.room.*
@Database(entities=[UserEntity::class,NoteEntity::class],version=1,exportSchema=false)
abstract class NoteDatabase:RoomDatabase(){
 abstract fun noteDao():NoteDao
 companion object{
  @Volatile private var INSTANCE:NoteDatabase?=null
  fun get(context:Context):NoteDatabase=INSTANCE?: synchronized(this){INSTANCE?:Room.databaseBuilder(context.applicationContext,NoteDatabase::class.java,"notenest.db").build().also{INSTANCE=it}}
 }
}