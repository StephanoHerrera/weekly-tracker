package com.helus.weeklytracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.helus.weeklytracker.WeeklyTrackerApplication
import androidx.glance.appwidget.updateAll
import com.helus.weeklytracker.widget.WeeklyTrackerWidget

class ReminderRebuildWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as WeeklyTrackerApplication
        app.container.reminderCoordinator.rebuildFuture()
        WeeklyTrackerWidget().updateAll(applicationContext)
        return Result.success()
    }
}

class ReminderRebuildReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in SUPPORTED_ACTIONS) return
        val request = OneTimeWorkRequestBuilder<ReminderRebuildWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork("rebuild-reminders", ExistingWorkPolicy.REPLACE, request)
    }

    private companion object {
        val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
    }
}
