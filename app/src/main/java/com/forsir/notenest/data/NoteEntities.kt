package com.forsir.notenest.data
import androidx.room.*
@Entity(tableName="users", indices=[Index(value=["email"], unique=true)])
data class UserEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val email:String,val passwordSalt:String,val passwordHash:String,val displayName:String,val createdAt:Long=System.currentTimeMillis())
@Entity(tableName="notes", foreignKeys=[ForeignKey(entity=UserEntity::class,parentColumns=["id"],childColumns=["userId"],onDelete=ForeignKey.CASCADE)],indices=[Index("userId"),Index("category"),Index("updatedAt")])
data class NoteEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val userId:Long,val title:String,val content:String,val category:String="Personal",val color:Int=0xFFFFF0C9.toInt(),val tags:String="",val mood:String="Neutral",val favorite:Boolean=false,val pinned:Boolean=false,val archived:Boolean=false,val deleted:Boolean=false,val lockPinHash:String?=null,val reminderAt:Long?=null,val createdAt:Long=System.currentTimeMillis(),val updatedAt:Long=System.currentTimeMillis())
