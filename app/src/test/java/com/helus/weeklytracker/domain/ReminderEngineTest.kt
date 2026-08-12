package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderEngineTest {
    private val engine = ReminderEngine()

    @Test
    fun `gym derives prepare leave and start reminders`() {
        val reminders = engine.derive(block())
        assertEquals(listOf(ReminderType.PREPARE, ReminderType.LEAVE_NOW, ReminderType.BLOCK_START), reminders.map { it.type })
        assertEquals(Instant.parse("2026-08-12T06:40:00Z"), reminders[0].trigger)
        assertEquals(Instant.parse("2026-08-12T07:00:00Z"), reminders[1].trigger)
    }

    @Test
    fun `moving block replaces reminder derivation with shifted times`() {
        val original = engine.derive(block())
        val moved = engine.derive(block().copy(start = Instant.parse("2026-08-12T08:00:00Z"), end = Instant.parse("2026-08-12T09:00:00Z")))
        assertEquals(20, java.time.Duration.between(original.first { it.type == ReminderType.LEAVE_NOW }.trigger, moved.first { it.type == ReminderType.LEAVE_NOW }.trigger).toMinutes())
    }

    @Test
    fun `disabled reminders derive nothing`() {
        assertTrue(engine.derive(block().copy(remindersEnabled = false)).isEmpty())
    }

    private fun block() = ScheduleBlock(
        id = 1,
        routineId = 1,
        title = "Gym",
        categoryId = 4,
        categoryName = "Gym",
        categoryColor = 0,
        start = Instant.parse("2026-08-12T07:40:00Z"),
        end = Instant.parse("2026-08-12T08:40:00Z"),
        originalDate = LocalDate.of(2026, 8, 12),
        zoneId = "UTC",
        scheduleConstraint = ScheduleConstraint.MOVABLE,
        completionRequirement = CompletionRequirement.REQUIRED,
        protectionLevel = ProtectionLevel.NORMAL,
        priority = Priority.HIGH,
        preparationMinutesBefore = 20,
        travelMinutesBefore = 40,
        travelMinutesAfter = 5,
        status = ScheduledBlockStatus.PLANNED,
        source = ScheduledBlockSource.ROUTINE,
        remindersEnabled = true,
        notes = "",
    )
}
