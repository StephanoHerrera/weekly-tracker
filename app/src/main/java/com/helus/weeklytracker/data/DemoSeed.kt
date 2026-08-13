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

    fun localizedTitle(title: String): String = when (title) {
        "Work" -> "Trabajo"
        "Gym" -> "Gimnasio"
        "Partner" -> "Pareja"
        "Board games" -> "Juegos de mesa"
        "Friends" -> "Amigos"
        "Protected personal time" -> "Tiempo personal protegido"
        "Family" -> "Familia"
        "Sleep" -> "Sueño"
        else -> title
    }

    val categories = listOf(
        CategoryEntity(WORK, "Work", "work", 0xFF2F6B73, true),
        CategoryEntity(COMMUTE, "Commute", "directions_car", 0xFFD18B47, true),
        CategoryEntity(SLEEP, "Sleep", "bedtime", 0xFF6563A6, true),
        CategoryEntity(GYM, "Gym", "fitness_center", 0xFF2F8F6B, true),
        CategoryEntity(PARTNER, "Partner", "favorite", 0xFFD56473, true),
        CategoryEntity(FRIENDS, "Friends", "groups", 0xFFE0844F, true),
        CategoryEntity(FAMILY, "Family", "family_restroom", 0xFF8A5DA6, true),
        CategoryEntity(HOME, "Home", "home", 0xFF6E8B55, true),
        CategoryEntity(HOBBIES, "Hobbies", "palette", 0xFFC9902F, true),
        CategoryEntity(ENTERTAINMENT, "Entertainment", "movie", 0xFF4A7DB7, true),
        CategoryEntity(PERSONAL, "Personal Time", "self_improvement", 0xFF2C8C83, true),
        CategoryEntity(12, "Food", "restaurant", 0xFFBC6C4D, true),
        CategoryEntity(13, "Study", "school", 0xFF5578B8, true),
        CategoryEntity(14, "Health", "health_and_safety", 0xFF7D9850, true),
        CategoryEntity(OTHER, "Other", "category", 0xFF70747C, true),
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
            routine(101, "Trabajo", WORK, 9 * 60, 19 * 60, weekdaysMask(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.CRITICAL, travelBefore = 40, reminders = true),
            routine(102, "Gimnasio", GYM, 7 * 60 + 40, 8 * 60 + 40, weekdaysMask(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, preparation = 20, travelBefore = 40, travelAfter = 5, reminders = true),
            routine(103, "Pareja", PARTNER, 19 * 60 + 40, 22 * 60, weekdaysMask(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, travelBefore = 35),
            routine(104, "Juegos de mesa", FRIENDS, 19 * 60 + 40, 22 * 60 + 30, weekdaysMask(DayOfWeek.MONDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.REQUIRED, ProtectionLevel.NORMAL, Priority.HIGH, travelBefore = 35),
            routine(105, "Amigos", FRIENDS, 20 * 60, 23 * 60 + 30, weekdaysMask(DayOfWeek.FRIDAY), ScheduleConstraint.MOVABLE, CompletionRequirement.OPTIONAL, ProtectionLevel.NORMAL, Priority.MEDIUM, travelBefore = 35),
            routine(106, "Tiempo personal protegido", PERSONAL, 12 * 60, 18 * 60, weekdaysMask(DayOfWeek.SATURDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.HIGH, notes = "Descansar y dejar tiempo sin asignar son usos legítimos de este bloque."),
            routine(107, "Familia", FAMILY, 9 * 60, 21 * 60, weekdaysMask(DayOfWeek.SUNDAY), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.CRITICAL, travelBefore = 40),
            routine(108, "Sueño", SLEEP, 23 * 60 + 30, 6 * 60 + 30, weekdaysMask(*DayOfWeek.entries.toTypedArray()), ScheduleConstraint.FIXED, CompletionRequirement.REQUIRED, ProtectionLevel.PROTECTED, Priority.CRITICAL, recurrence = Recurrence.DAILY),
        )
    }
}
