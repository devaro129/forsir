package com.forsir.notenest.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object ReminderScheduler {
    fun schedule(context: Context, noteId: Long, title: String, body: String, atMillis: Long) {
        require(atMillis > System.currentTimeMillis()) { "Choose a future reminder time." }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("note_id", noteId); putExtra("title", title); putExtra("text", body)
        }
        val pending = PendingIntent.getBroadcast(context, noteId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
    }
    fun cancel(context: Context, noteId: Long) {
        val intent=Intent(context, ReminderReceiver::class.java)
        val pending=PendingIntent.getBroadcast(context,noteId.toInt(),intent,PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if(pending!=null) (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
    }
}
