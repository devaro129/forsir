package com.forsir.notenest.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.forsir.notenest.data.NoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                NoteDatabase.get(context).noteDao().upcomingReminders().forEach { note ->
                    ReminderScheduler.schedule(context, note.id, note.title,
                        note.content.take(100).ifBlank { "Time to review your note." }, note.reminderAt ?: return@forEach)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
