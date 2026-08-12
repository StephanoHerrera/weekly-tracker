package com.helus.weeklytracker.notifications

import androidx.room.withTransaction
import com.helus.weeklytracker.data.local.ReminderEntity
import com.helus.weeklytracker.data.local.ScheduledBlockEntity
import com.helus.weeklytracker.data.local.WeeklyTrackerDatabase
import com.helus.weeklytracker.domain.ReminderEngine
import com.helus.weeklytracker.domain.ScheduleBlock
import java.time.Instant
import java.time.LocalDate

class ReminderCoordinator(
    private val database: WeeklyTrackerDatabase,
    private val scheduler: AlarmReminderScheduler,
    private val engine: ReminderEngine = ReminderEngine(),
) {
    private val reminders = database.reminderDao()
    private val blocks = database.scheduledBlockDao()

    suspend fun syncBlocks(blockIds: List<Long>) {
        blockIds.distinct().forEach { syncBlock(it) }
    }

    suspend fun syncBlock(blockId: Long) {
        val existing = reminders.getForBlock(blockId)
        existing.forEach { scheduler.cancel(it.id) }
        val inserted = database.withTransaction {
            reminders.deleteForBlock(blockId)
            val block = blocks.getById(blockId) ?: return@withTransaction emptyList<ReminderEntity>()
            val derived = engine.derive(block.toReminderDomain())
            val rows = derived.map { item ->
                ReminderEntity(
                    scheduledBlockId = blockId,
                    type = item.type,
                    triggerEpochMillis = item.trigger.toEpochMilli(),
                    deliveryMode = item.deliveryMode,
                    enabled = true,
                    snoozeMinutes = 10,
                    createdAutomatically = true,
                )
            }
            val ids = reminders.insertAll(rows)
            rows.zip(ids).map { (row, id) -> row.copy(id = id) }
        }
        inserted.forEach(scheduler::schedule)
    }

    suspend fun rebuildFuture() {
        reminders.getEnabledFuture(System.currentTimeMillis()).forEach(scheduler::schedule)
    }

    suspend fun reminderAndBlock(id: Long): Pair<ReminderEntity, ScheduledBlockEntity>? {
        val reminder = reminders.getById(id) ?: return null
        val block = blocks.getById(reminder.scheduledBlockId) ?: return null
        return reminder to block
    }
}

private fun ScheduledBlockEntity.toReminderDomain() = ScheduleBlock(
    id = id,
    routineId = routineId,
    title = title,
    categoryId = categoryId,
    categoryName = "",
    categoryColor = 0,
    start = Instant.ofEpochMilli(startEpochMillis),
    end = Instant.ofEpochMilli(endEpochMillis),
    originalDate = LocalDate.ofEpochDay(originalEpochDay),
    zoneId = zoneId,
    scheduleConstraint = scheduleConstraint,
    completionRequirement = completionRequirement,
    protectionLevel = protectionLevel,
    priority = priority,
    preparationMinutesBefore = preparationMinutesBefore,
    travelMinutesBefore = travelMinutesBefore,
    travelMinutesAfter = travelMinutesAfter,
    status = status,
    source = source,
    remindersEnabled = remindersEnabled,
    notes = notes,
)

