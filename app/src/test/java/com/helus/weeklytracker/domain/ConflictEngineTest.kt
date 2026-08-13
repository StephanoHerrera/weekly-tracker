package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConflictEngineTest {
    private val engine = ConflictEngine()

    @Test
    fun `overlapping fixed events are blocking`() {
        val conflicts = engine.detect(listOf(block(1, "Work", "Work", "2026-08-12T15:00:00Z", "2026-08-12T18:00:00Z"), block(2, "Appointment", "Health", "2026-08-12T17:00:00Z", "2026-08-12T19:00:00Z")))
        assertTrue(conflicts.any { it.type == ConflictType.FIXED_OVERLAP && it.severity == ConflictSeverity.BLOCKING })
    }

    @Test
    fun `touching boundaries do not overlap`() {
        val conflicts = engine.detect(listOf(block(1, "A", "Work", "2026-08-12T15:00:00Z", "2026-08-12T16:00:00Z"), block(2, "B", "Other", "2026-08-12T16:00:00Z", "2026-08-12T17:00:00Z")))
        assertFalse(conflicts.any { it.type == ConflictType.OVERLAP || it.type == ConflictType.FIXED_OVERLAP })
    }

    @Test
    fun `insufficient travel is detected`() {
        val first = block(1, "A", "Work", "2026-08-12T15:00:00Z", "2026-08-12T19:00:00Z")
        val second = block(2, "B", "Partner", "2026-08-12T19:10:00Z", "2026-08-12T21:00:00Z").copy(travelMinutesBefore = 40)
        val conflict = engine.detect(listOf(first, second)).first { it.type == ConflictType.INSUFFICIENT_TRAVEL }
        assertTrue(conflict.message.contains("sólo hay 10 min"))
    }

    @Test
    fun `sleep overlap reports reduced available window`() {
        val sleep = block(1, "Sleep", "Sleep", "2026-08-12T23:30:00Z", "2026-08-13T06:30:00Z").copy(protectionLevel = ProtectionLevel.PROTECTED)
        val social = block(2, "Friends", "Friends", "2026-08-12T20:00:00Z", "2026-08-13T00:30:00Z").copy(scheduleConstraint = ScheduleConstraint.MOVABLE)
        val conflict = engine.detect(listOf(sleep, social)).first { it.type == ConflictType.SLEEP_BELOW_MINIMUM }
        assertTrue(conflict.message.contains("6 h 0 min"))
    }

    @Test
    fun `protected time collision is a warning and not silent`() {
        val protected = block(1, "Personal time", "Personal Time", "2026-08-15T12:00:00Z", "2026-08-15T18:00:00Z").copy(protectionLevel = ProtectionLevel.PROTECTED)
        val chore = block(2, "Chores", "Home", "2026-08-15T13:00:00Z", "2026-08-15T14:00:00Z").copy(scheduleConstraint = ScheduleConstraint.MOVABLE)
        assertTrue(engine.detect(listOf(protected, chore)).any { it.type == ConflictType.PROTECTED_TIME_COLLISION })
    }

    @Test
    fun `sleep calculator handles ordinary window`() {
        assertEquals(370, SleepCalculator().availableMinutes(Instant.parse("2026-08-13T00:20:00Z"), Instant.parse("2026-08-13T06:30:00Z")))
    }

    private fun block(id: Long, title: String, category: String, start: String, end: String) = ScheduleBlock(
        id = id,
        routineId = null,
        title = title,
        categoryId = id,
        categoryName = category,
        categoryColor = 0xFF555555,
        start = Instant.parse(start),
        end = Instant.parse(end),
        originalDate = LocalDate.of(2026, 8, 12),
        zoneId = "UTC",
        scheduleConstraint = ScheduleConstraint.FIXED,
        completionRequirement = CompletionRequirement.REQUIRED,
        protectionLevel = ProtectionLevel.NORMAL,
        priority = Priority.HIGH,
        preparationMinutesBefore = 0,
        travelMinutesBefore = 0,
        travelMinutesAfter = 0,
        status = ScheduledBlockStatus.PLANNED,
        source = ScheduledBlockSource.MANUAL,
        remindersEnabled = false,
        notes = "",
    )
}
