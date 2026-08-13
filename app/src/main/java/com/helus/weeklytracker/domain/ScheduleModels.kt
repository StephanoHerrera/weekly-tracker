package com.helus.weeklytracker.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class ScheduleConstraint { FIXED, MOVABLE }
enum class CompletionRequirement { REQUIRED, OPTIONAL }
enum class ProtectionLevel { NORMAL, PROTECTED }
enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class Recurrence { NONE, DAILY, WEEKLY, CUSTOM }
enum class ScheduledBlockStatus { PLANNED, ACTIVE, COMPLETED, SKIPPED, CANCELLED }
enum class ScheduledBlockSource { ROUTINE, MANUAL, REPLANNED }
enum class ReminderType { PREPARE, LEAVE_NOW, BLOCK_START, BLOCK_END, BEDTIME, WAKE_UP, CUSTOM }
enum class ReminderDeliveryMode { NOTIFICATION, TIME_SENSITIVE, ALARM }
enum class GoalMetric { SESSION_COUNT, DURATION_MINUTES, MINIMUM_DURATION, MAXIMUM_DURATION }

data class CategoryOption(
    val id: Long,
    val name: String,
    val iconKey: String,
    val colorArgb: Long,
)

data class RoutineDefinition(
    val id: Long,
    val title: String,
    val categoryId: Long,
    val startMinutes: Int,
    val endMinutes: Int,
    val recurrence: Recurrence,
    val weekdaysMask: Int,
    val interval: Int = 1,
    val anchorDate: LocalDate,
    val zoneId: String,
    val scheduleConstraint: ScheduleConstraint,
    val completionRequirement: CompletionRequirement,
    val protectionLevel: ProtectionLevel,
    val priority: Priority,
    val preparationMinutesBefore: Int = 0,
    val travelMinutesBefore: Int = 0,
    val travelMinutesAfter: Int = 0,
    val remindersEnabled: Boolean = false,
    val notes: String = "",
)

data class GeneratedOccurrence(
    val routineId: Long,
    val originalDate: LocalDate,
    val start: Instant,
    val end: Instant,
)

data class ScheduleBlock(
    val id: Long,
    val routineId: Long?,
    val title: String,
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Long,
    val start: Instant,
    val end: Instant,
    val originalDate: LocalDate,
    val zoneId: String,
    val scheduleConstraint: ScheduleConstraint,
    val completionRequirement: CompletionRequirement,
    val protectionLevel: ProtectionLevel,
    val priority: Priority,
    val preparationMinutesBefore: Int,
    val travelMinutesBefore: Int,
    val travelMinutesAfter: Int,
    val status: ScheduledBlockStatus,
    val source: ScheduledBlockSource,
    val remindersEnabled: Boolean,
    val notes: String,
) {
    val durationMinutes: Long get() = ChronoUnit.MINUTES.between(start, end).coerceAtLeast(0)
    val departureTime: Instant get() = start.minusSeconds(travelMinutesBefore * 60L)
    val preparationTime: Instant get() = departureTime.minusSeconds(preparationMinutesBefore * 60L)
}

fun weekdaysMask(vararg days: DayOfWeek): Int =
    days.fold(0) { result, day -> result or (1 shl (day.value - 1)) }

fun Int.contains(day: DayOfWeek): Boolean = this and (1 shl (day.value - 1)) != 0

class RecurrenceEngine {
    fun generate(
        routine: RoutineDefinition,
        rangeStart: LocalDate,
        rangeEndInclusive: LocalDate,
    ): List<GeneratedOccurrence> {
        require(!rangeEndInclusive.isBefore(rangeStart))
        val zone = ZoneId.of(routine.zoneId)
        return generateSequence(rangeStart) { current ->
            current.plusDays(1).takeUnless { it.isAfter(rangeEndInclusive) }
        }
            .filter { matches(routine, it) }
            .map { date ->
                val startLocal = LocalTime.ofSecondOfDay(routine.startMinutes * 60L)
                val endLocal = LocalTime.ofSecondOfDay(routine.endMinutes * 60L)
                val start = date.atTime(startLocal).atZone(zone).toInstant()
                val endDate = if (routine.endMinutes <= routine.startMinutes) date.plusDays(1) else date
                val end = endDate.atTime(endLocal).atZone(zone).toInstant()
                GeneratedOccurrence(routine.id, date, start, end)
            }
            .toList()
    }

    private fun matches(routine: RoutineDefinition, date: LocalDate): Boolean {
        if (date.isBefore(routine.anchorDate)) return false
        return when (routine.recurrence) {
            Recurrence.NONE -> date == routine.anchorDate
            Recurrence.DAILY -> ChronoUnit.DAYS.between(routine.anchorDate, date) % routine.interval == 0L
            Recurrence.WEEKLY, Recurrence.CUSTOM -> {
                val anchorWeek = routine.anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val dateWeek = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val weeks = ChronoUnit.WEEKS.between(anchorWeek, dateWeek)
                routine.weekdaysMask.contains(date.dayOfWeek) && weeks % routine.interval == 0L
            }
        }
    }
}
