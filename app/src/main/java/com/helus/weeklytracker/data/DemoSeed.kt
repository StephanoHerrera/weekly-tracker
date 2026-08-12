package com.helus.weeklytracker.data

import com.helus.weeklytracker.data.local.CategoryEntity
import com.helus.weeklytracker.data.local.RoutineBlockEntity
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.Priority
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.Recurrence
import com.helus.weeklytracker.domain.ScheduleConstraint
import com.helus.weeklytracker.domain.weekdaysMask
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

object DemoSeed {
    const val WORK = 1L
    const val COMMUTE = 2L
    const val SLEEP = 3L
    const val GYM = 4L
    const val PARTNER = 5L
    const val FRIENDS = 6L
    const val FAMILY = 7L
    const val HOME = 8L
    const val HOBBIES = 9L
    const val ENTERTAINMENT = 10L
    const val PERSONAL = 11L
    const val OTHER = 15L

    val categories = listOf(
        CategoryEntity(WORK, "Work", "work", 0xFF4F6D7A, true),
        CategoryEntity(COMMUTE, "Commute", "directions_car", 0xFF7B6D5E, true),
        CategoryEntity(SLEEP, "Sleep", "bedtime", 0xFF5E6287, true),
        CategoryEntity(GYM, "Gym", "fitness_center", 0xFF3C7D68, true),
        CategoryEntity(PARTNER, "Partner", "favorite", 0xFF8A5E6B, true),
        CategoryEntity(FRIENDS, "Friends", "groups", 0xFF7B614A, true),
        CategoryEntity(FAMILY, "Family", "family_restroom", 0xFF7C5A82, true),
        CategoryEntity(HOME, "Home", "home", 0xFF617058, true),
        CategoryEntity(HOBBIES, "Hobbies", "palette", 0xFF826A43, true),
        CategoryEntity(ENTERTAINMENT, "Entertainment", "movie", 0xFF586C83, true),
        CategoryEntity(PERSONAL, "Personal Time", "self_improvement", 0xFF48756E, true),
        CategoryEntity(12, "Food", "restaurant", 0xFF80614F, true),
        CategoryEntity(13, "Study", "school", 0xFF596D86, true),
        CategoryEntity(14, "Health", "health_and_safety", 0xFF6C7850, true),
        CategoryEntity(OTHER, "Other", "category", 0xFF696969, true),
    )

    fun routines(now: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): List<RoutineBlockEntity> {
        val created = System.currentTimeMillis()
        val anchor = LocalDate.of(2020, 1, 6).toEpochDay()
        fun routine(
            id: Long,
            title: String,
            categoryId: Long,
            startMinutes: Int,
            endMinutes: Int,
            days: Int,
            constraint: ScheduleConstraint,
            requirement: CompletionRequirement,
            protection: ProtectionLevel,
            priority: Priority,
            preparation: Int = 0,
            travelBefore: Int = 0,
            travelAfter: Int = 0,
            reminders: Boolean = false,
            recurrence: Recurrence = Recurrence.WEEKLY,
            notes: String = "",
        ) = RoutineBlockEntity(
            id = id,
            title = title,
            categoryId = categoryId,
            startMinutes = startMinutes,
            endMinutes = endMinutes,
            recurrence = recurrence,
            weekdaysMask = days,
            interval = 1,
            anchorEpochDay = if (recurrence == Recurrence.NONE) now.toEpochDay() else anchor,
            zoneId = zone.id,
            scheduleConstraint = constraint,
            completionRequirement = requirement,
            protectionLevel = protection,
            priority = priority,
            preparationMinutesBefore = preparation,
            travelMinutesBefore = travelBefore,
            travelMinutesAfter = travelAfter,
            remindersEnabled = reminders,
            notes = notes,
            createdAtEpochMillis = created,
            updatedAtEpochMillis = created,
        )

        return listOf(
            routine(101, "Work", WORK, 9 * 60, 19 * 60, weekdaysMask(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.CRITICAL, travelBefore = 40, reminders = true),
            routine(102, "Gym", GYM, 7 * 60 + 40, 8 * 60 + 40, weekdaysMask(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, preparation = 20, travelBefore = 40, travelAfter = 5, reminders = true),
            routine(103, "Partner", PARTNER, 19 * 60 + 40, 22 * 60, weekdaysMask(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, travelBefore = 35),
            routine(104, "Board games", FRIENDS, 19 * 60 + 40, 22 * 60 + 30, weekdaysMask(DayOfWeek.MONDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, travelBefore = 35),
            routine(105, "Friends", FRIENDS, 20 * 60, 23 * 60 + 30, weekdaysMask(DayOfWeek.FRIDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.OPTIONAL, ProtectionLevel.NORMAL, Priority.MEDIUM, travelBefore = 35),
            routine(106, "Protected personal time", PERSONAL, 12 * 60, 18 * 60, weekdaysMask(DayOfWeek.SATURDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.HIGH, notes = "Rest and unallocated time are legitimate uses of this block."),
            routine(107, "Family", FAMILY, 9 * 60, 21 * 60, weekdaysMask(DayOfWeek.SUNDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.CRITICAL, travelBefore = 40),
            routine(108, "Sleep", SLEEP, 23 * 60 + 30, 6 * 60 + 30, weekdaysMask(*DayOfWeek.entries.toTypedArray()), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.CRITICAL, recurrence = Recurrence.DAILY),
        )
    }
}

