package com.helus.weeklytracker.data

import android.content.Context
import com.helus.weeklytracker.data.local.WeeklyTrackerDatabase
import com.helus.weeklytracker.notifications.AlarmReminderScheduler
import com.helus.weeklytracker.notifications.NotificationChannels
import com.helus.weeklytracker.notifications.ReminderCoordinator
import androidx.glance.appwidget.updateAll
import com.helus.weeklytracker.widget.WeeklyTrackerWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val database: WeeklyTrackerDatabase = WeeklyTrackerDatabase.create(context)
    val reminderCoordinator = ReminderCoordinator(database, AlarmReminderScheduler(context))
    val scheduleRepository = ScheduleRepository(database, onBlocksChanged = { ids ->
        reminderCoordinator.syncBlocks(ids)
        WeeklyTrackerWidget().updateAll(context)
    })

    init {
        NotificationChannels.create(context)
    }

    fun start() {
        applicationScope.launch {
            scheduleRepository.seedIfEmpty()
            reminderCoordinator.rebuildFuture()
        }
    }
}
