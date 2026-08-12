package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyBalanceCalculatorTest {
    private val calculator = WeeklyBalanceCalculator()
    private val rangeStart = Instant.parse("2026-08-10T00:00:00Z")
    private val rangeEnd = Instant.parse("2026-08-17T00:00:00Z")

    @Test
    fun `category totals separate planned from completed`() {
        val complete = block(1, "Gym", "2026-08-11T07:00:00Z", "2026-08-11T08:00:00Z").copy(status = ScheduledBlockStatus.COMPLETED)
        val planned = block(2, "Gym", "2026-08-13T07:00:00Z", "2026-08-13T08:30:00Z")
        val gym = calculator.calculate(listOf(complete, planned), rangeStart, rangeEnd).categories.single()
        assertEquals(150, gym.plannedMinutes)
        assertEquals(60, gym.actualMinutes)
    }

    @Test
    fun `unallocated time uses union and does not double count overlaps`() {
        val first = block(1, "Work", "2026-08-10T09:00:00Z", "2026-08-10T11:00:00Z")
        val overlap = block(2, "Meeting", "2026-08-10T10:00:00Z", "2026-08-10T12:00:00Z")
        val result = calculator.calculate(listOf(first, overlap), rangeStart, rangeEnd)
        assertEquals(7 * 24 * 60 - 3 * 60, result.unallocatedMinutes)
    }

    @Test
    fun `weekly gym goal exposes planned and completed sessions`() {
        val blocks = listOf(
            block(1, "Gym", "2026-08-11T07:00:00Z", "2026-08-11T08:00:00Z").copy(status = ScheduledBlockStatus.COMPLETED),
            block(2, "Gym", "2026-08-13T07:00:00Z", "2026-08-13T08:00:00Z"),
            block(3, "Gym", "2026-08-15T07:00:00Z", "2026-08-15T08:00:00Z"),
        )
        val result = calculator.calculate(blocks, rangeStart, rangeEnd)
        assertEquals(3, result.gymSessionsPlanned)
        assertEquals(1, result.gymSessionsCompleted)
        assertTrue(result.hasActualData)
    }

    private fun block(id: Long, category: String, start: String, end: String) = ScheduleBlock(
        id = id,
        routineId = id,
        title = category,
        categoryId = id,
        categoryName = category,
        categoryColor = 0,
        start = Instant.parse(start),
        end = Instant.parse(end),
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
