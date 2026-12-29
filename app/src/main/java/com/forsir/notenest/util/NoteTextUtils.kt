package com.forsir.notenest.util
object NoteTextUtils {
 fun wordCount(text:String):Int=text.trim().split(Regex("\\s+")).count{it.isNotBlank()}
 fun characterCount(text:String):Int=text.length
 fun readingMinutes(text:String):Int=((wordCount(text)+199)/200).coerceAtLeast(if(text.isBlank())0 else 1)
 fun suggestedColor(category:String):Int=when(category.trim().lowercase()){
  "study","work"->0xFFE3ECF8.toInt()
  "personal","journal"->0xFFFFF0C9.toInt()
  "ideas","creative"->0xFFF5E3ED.toInt()
  "todo","tasks"->0xFFE2EFE4.toInt()
  else->0xFFF0E9DF.toInt()
 }
}