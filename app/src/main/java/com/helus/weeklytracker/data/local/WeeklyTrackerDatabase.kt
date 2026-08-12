package com.helus.weeklytracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [CategoryEntity::class, RoutineBlockEntity::class, ScheduledBlockEntity::class, ReminderEntity::class],
    version = 2,
    exportSchema = true,
)
@TypeConverters(ScheduleTypeConverters::class)
abstract class WeeklyTrackerDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun routineBlockDao(): RoutineBlockDao
    abstract fun scheduledBlockDao(): ScheduledBlockDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        fun create(context: Context): WeeklyTrackerDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                WeeklyTrackerDatabase::class.java,
                "weekly-tracker.db",
            ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }
}
