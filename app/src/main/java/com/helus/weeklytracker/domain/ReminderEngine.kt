package com.helus.weeklytracker.domain

import java.time.Instant

data class DerivedReminder(
    val type: ReminderType,
    val trigger: Instant,
    val deliveryMode: ReminderDeliveryMode,
)

class ReminderEngine {
    fun derive(block: ScheduleBlock): List<DerivedReminder> {
        if (!block.remindersEnabled) return emptyList()
        if (block.status !in setOf(ScheduledBlockStatus.PLANNED, ScheduledBlockStatus.ACTIVE)) return emptyList()
        return buildList {
            if (block.preparationMinutesBefore > 0) {
                add(DerivedReminder(ReminderType.PREPARE, block.preparationTime, ReminderDeliveryMode.NOTIFICATION))
            }
            if (block.travelMinutesBefore > 0) {
                add(DerivedReminder(ReminderType.LEAVE_NOW, block.departureTime, ReminderDeliveryMode.TIME_SENSITIVE))
            }
            add(DerivedReminder(ReminderType.BLOCK_START, block.start, ReminderDeliveryMode.NOTIFICATION))
        }.distinctBy { it.type }
    }
}

