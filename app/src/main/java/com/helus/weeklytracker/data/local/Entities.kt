package com.helus.weeklytracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.Priority
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.Recurrence
import com.helus.weeklytracker.domain.ReminderDeliveryMode
import com.helus.weeklytracker.domain.ReminderType
import com.helus.weeklytracker.domain.ScheduleConstraint
import com.helus.weeklytracker.domain.ScheduledBlockSource
import com.helus.weeklytracker.domain.ScheduledBlockStatus

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorArgb: Long,
    val builtIn: Boolean,
)

@Entity(
    tableName = "routine_blocks",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [Index("categoryId")],
)
data class RoutineBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryId: Long,
    val startMinutes: Int,
    val endMinutes: Int,
    val recurrence: Recurrence,
    val weekdaysMask: Int,
    val interval: Int,
    val anchorEpochDay: Long,
    val zoneId: String,
    val scheduleConstraint: ScheduleConstraint,
    val completionRequirement: CompletionRequirement,
    val protectionLevel: ProtectionLevel,
    val priority: Priority,
    val preparationMinutesBefore: Int,
    val travelMinutesBefore: Int,
    val travelMinutesAfter: Int,
    val remindersEnabled: Boolean,
    val notes: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(
    tableName = "scheduled_blocks",
    foreignKeys = [
        ForeignKey(
            entity = RoutineBlockEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [
        Index("routineId"),
        Index("categoryId"),
        Index("startEpochMillis"),
        Index(value = ["routineId", "originalEpochDay"], unique = true),
    ],
)
data class ScheduledBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long?,
    val title: String,
    val categoryId: Long,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val originalEpochDay: Long,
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
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = ScheduledBlockEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduledBlockId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("scheduledBlockId"), Index("triggerEpochMillis"), Index(value = ["scheduledBlockId", "type"], unique = true)],
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledBlockId: Long,
    val type: ReminderType,
    val triggerEpochMillis: Long,
    val deliveryMode: ReminderDeliveryMode,
    val enabled: Boolean,
    val snoozeMinutes: Int,
    val createdAutomatically: Boolean,
)
