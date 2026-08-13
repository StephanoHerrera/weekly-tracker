package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStateCalculatorTest {
    private val calculator = WidgetStateCalculator()

    @Test
    fun `active block shows current and next`() {
        val state = calculator.calculate(
            listOf(block(1, "Work", "15:00:00", "19:00:00"), block(2, "Partner", "19:40:00", "22:00:00")),
            Instant.parse("2026-08-12T18:00:00Z"),
        )
        assertEquals("Work", state.headline)
        assertTrue(state.nextLine.orEmpty().contains("Partner"))
    }

    @Test
    fun `between blocks treats free time as legitimate`() {
        val state = calculator.calculate(listOf(block(1, "Gym", "17:30:00", "18:30:00")), Instant.parse("2026-08-12T15:00:00Z"))
        assertEquals("Tiempo libre", state.headline)
        assertEquals("Después: Gym", state.nextLine)
    }

    @Test
    fun `empty remainder says done for today`() {
        val state = calculator.calculate(emptyList(), Instant.parse("2026-08-12T23:00:00Z"))
        assertEquals("Listo por hoy", state.headline)
    }

    private fun block(id: Long, title: String, start: String, end: String) = ScheduleBlock(
        id = id,
        routineId = id,
        title = title,
        categoryId = id,
        categoryName = title,
        categoryColor = 0,
        start = Instant.parse("2026-08-12T$start" + "Z"),
        end = Instant.parse("2026-08-12T$end" + "Z"),
        originalDate = LocalDate.of(2026, 8, 12),
        zoneId = "UTC",
        scheduleConstraint = ScheduleConstraint.MOVABLE,
        completionRequirement = CompletionRequirement.REQUIRED,
        protectionLevel = ProtectionLevel.NORMAL,
        priority = Priority.HIGH,
        preparationMinutesBefore = 0,
        travelMinutesBefore = 0,
        travelMinutesAfter = 0,
        status = ScheduledBlockStatus.PLANNED,
        source = ScheduledBlockSource.ROUTINE,
        remindersEnabled = false,
        notes = "",
    )
}
