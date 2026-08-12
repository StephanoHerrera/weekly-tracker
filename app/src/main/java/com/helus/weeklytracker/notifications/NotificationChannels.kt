package com.helus.weeklytracker.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val ROUTINE = "routine"
    const val LEAVE_REMINDERS = "leave_reminders"
    const val SLEEP = "sleep"
    const val ALARMS = "alarms"

    fun create(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(ROUTINE, "Routine", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(LEAVE_REMINDERS, "Leave reminders", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel(SLEEP, "Sleep", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(ALARMS, "Alarms", NotificationManager.IMPORTANCE_HIGH),
            ),
        )
    }
}

