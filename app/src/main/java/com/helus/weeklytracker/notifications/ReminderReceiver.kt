package com.helus.weeklytracker.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.helus.weeklytracker.MainActivity
import com.helus.weeklytracker.WeeklyTrackerApplication
import com.helus.weeklytracker.domain.ReminderType
import androidx.glance.appwidget.updateAll
import com.helus.weeklytracker.widget.WeeklyTrackerWidget
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (id < 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as WeeklyTrackerApplication
                val (reminder, block) = app.container.reminderCoordinator.reminderAndBlock(id) ?: return@launch
                NotificationChannels.create(context)
                if (android.os.Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return@launch
                val time = Instant.ofEpochMilli(block.startEpochMillis).atZone(ZoneId.of(block.zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))
                val title = when (reminder.type) {
                    ReminderType.PREPARE -> "Prepárate para ${block.title}"
                    ReminderType.LEAVE_NOW -> "Sal ahora para ${block.title}"
                    ReminderType.BLOCK_START -> "${block.title} comienza ahora"
                    else -> block.title
                }
                val channel = if (reminder.type == ReminderType.LEAVE_NOW) NotificationChannels.LEAVE_REMINDERS else NotificationChannels.ROUTINE
                val openIntent = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val notification = NotificationCompat.Builder(context, channel)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(title)
                    .setContentText("Hora planeada · $time")
                    .setContentIntent(openIntent)
                    .setAutoCancel(true)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .build()
                NotificationManagerCompat.from(context).notify(id.hashCode(), notification)
                WeeklyTrackerWidget().updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object { const val EXTRA_REMINDER_ID = "reminder_id" }
}
