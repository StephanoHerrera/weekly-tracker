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
                NotificationChannel(ROUTINE, "Rutina", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(LEAVE_REMINDERS, "Avisos para salir", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel(SLEEP, "Sueño", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(ALARMS, "Alarmas", NotificationManager.IMPORTANCE_HIGH),
            ),
        )
    }
}
