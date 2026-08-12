package com.helus.weeklytracker.domain

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurrenceEngineTest {
    private val engine = RecurrenceEngine()

    @Test
    fun `weekly work generates every weekday in following week`() {
        val routine = routine(
            weekdaysMask(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
            ),
        )

        val occurrences = engine.generate(
            routine,
            LocalDate.of(2026, 8, 17),
            LocalDate.of(2026, 8, 23),
        )

        assertEquals(5, occurrences.size)
        assertEquals(
            listOf(17, 18, 19, 20, 21),
            occurrences.map { it.originalDate.dayOfMonth },
        )
    }

    @Test
    fun `overnight routine ends on the following day`() {
        val routine = routine(weekdaysMask(DayOfWeek.MONDAY)).copy(
            startMinutes = 23 * 60 + 30,
            endMinutes = 6 * 60 + 30,
        )

        val occurrence = engine.generate(
            routine,
            LocalDate.of(2026, 8, 17),
            LocalDate.of(2026, 8, 17),
        ).single()

        assertEquals(7 * 60L, java.time.Duration.between(occurrence.start, occurrence.end).toMinutes())
    }

    private fun routine(mask: Int) = RoutineDefinition(
        id = 1,
        title = "Work",
        categoryId = 1,
        startMinutes = 9 * 60,
        endMinutes = 19 * 60,
        recurrence = Recurrence.WEEKLY,
        weekdaysMask = mask,
        anchorDate = LocalDate.of(2020, 1, 6),
        zoneId = "America/Mexico_City",
        scheduleConstraint = ScheduleConstraint.FIXED,
        completionRequirement = CompletionRequirement.REQUIRED,
        protectionLevel = ProtectionLevel.NORMAL,
        priority = Priority.CRITICAL,
    )
}
