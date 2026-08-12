package com.helus.weeklytracker.data.local

import androidx.room.TypeConverter
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.Priority
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.Recurrence
import com.helus.weeklytracker.domain.ReminderDeliveryMode
import com.helus.weeklytracker.domain.ReminderType
import com.helus.weeklytracker.domain.ScheduleConstraint
import com.helus.weeklytracker.domain.ScheduledBlockSource
import com.helus.weeklytracker.domain.ScheduledBlockStatus

class ScheduleTypeConverters {
    @TypeConverter fun recurrence(value: String): Recurrence = Recurrence.valueOf(value)
    @TypeConverter fun recurrence(value: Recurrence): String = value.name
    @TypeConverter fun constraint(value: String): ScheduleConstraint = ScheduleConstraint.valueOf(value)
    @TypeConverter fun constraint(value: ScheduleConstraint): String = value.name
    @TypeConverter fun requirement(value: String): CompletionRequirement = CompletionRequirement.valueOf(value)
    @TypeConverter fun requirement(value: CompletionRequirement): String = value.name
    @TypeConverter fun protection(value: String): ProtectionLevel = ProtectionLevel.valueOf(value)
    @TypeConverter fun protection(value: ProtectionLevel): String = value.name
    @TypeConverter fun priority(value: String): Priority = Priority.valueOf(value)
    @TypeConverter fun priority(value: Priority): String = value.name
    @TypeConverter fun status(value: String): ScheduledBlockStatus = ScheduledBlockStatus.valueOf(value)
    @TypeConverter fun status(value: ScheduledBlockStatus): String = value.name
    @TypeConverter fun source(value: String): ScheduledBlockSource = ScheduledBlockSource.valueOf(value)
    @TypeConverter fun source(value: ScheduledBlockSource): String = value.name
    @TypeConverter fun reminderType(value: String): ReminderType = ReminderType.valueOf(value)
    @TypeConverter fun reminderType(value: ReminderType): String = value.name
    @TypeConverter fun deliveryMode(value: String): ReminderDeliveryMode = ReminderDeliveryMode.valueOf(value)
    @TypeConverter fun deliveryMode(value: ReminderDeliveryMode): String = value.name
}
