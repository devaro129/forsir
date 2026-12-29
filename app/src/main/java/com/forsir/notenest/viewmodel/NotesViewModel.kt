package com.forsir.notenest.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.forsir.notenest.data.NoteDatabase
import com.forsir.notenest.data.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
class NotesViewModel(application:Application):AndroidViewModel(application){
 private val dao=NoteDatabase.get(application).noteDao()
 fun notes(userId:Long,query:String="",deleted:Boolean=false,archived:Boolean=false,favorites:Boolean=false):Flow<List<NoteEntity>> =
  dao.observeNotes(userId,query,deleted,archived,favorites)
 fun save(note:NoteEntity,onSaved:(Long)->Unit={})=viewModelScope.launch{
  if(note.id==0L) onSaved(dao.insertNote(note)) else {dao.updateNote(note);onSaved(note.id)}
 }
 fun moveToTrash(note:NoteEntity)=viewModelScope.launch{dao.moveToTrash(note.id,note.userId)}
 fun restore(note:NoteEntity)=viewModelScope.launch{dao.restore(note.id,note.userId)}
}