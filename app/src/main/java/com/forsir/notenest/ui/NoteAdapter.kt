package com.forsir.notenest.ui
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.forsir.notenest.data.NoteEntity
import com.forsir.notenest.databinding.ItemNoteBinding
import java.text.DateFormat
import java.util.Date
class NoteAdapter(private val onClick:(NoteEntity)->Unit,private val onLongClick:(NoteEntity)->Unit, private var fontSize:Float=16f):RecyclerView.Adapter<NoteAdapter.Holder>(){
 fun setFontSize(size:Float){fontSize=size;notifyDataSetChanged()}
 private val items=mutableListOf<NoteEntity>()
 fun submit(values:List<NoteEntity>){items.clear();items.addAll(values);notifyDataSetChanged()}
 override fun onCreateViewHolder(parent:ViewGroup,viewType:Int)=Holder(ItemNoteBinding.inflate(LayoutInflater.from(parent.context),parent,false))
 override fun getItemCount()=items.size
 override fun onBindViewHolder(holder:Holder,position:Int)=holder.bind(items[position])
 inner class Holder(private val b:ItemNoteBinding):RecyclerView.ViewHolder(b.root){
  fun bind(n:NoteEntity){
   b.noteTitle.text=n.title;b.notePreview.text=if(n.lockPinHash==null) n.content else "Locked note · enter PIN to view"
   b.noteTitle.textSize=fontSize+1f;b.notePreview.textSize=fontSize;b.noteMeta.textSize=(fontSize-4f).coerceAtLeast(10f)
   b.noteMeta.text=n.category+" · "+DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(n.updatedAt))
   b.noteFlags.text=(if(n.pinned)"PIN  " else "")+(if(n.favorite)"★" else "")+(if(n.archived)"ARCHIVED" else "")+(if(n.deleted)"TRASH" else "")+(if(n.lockPinHash!=null)"LOCKED" else "")
   b.root.setOnClickListener{onClick(n)};b.root.setOnLongClickListener{onLongClick(n);true}
  }
 }
}