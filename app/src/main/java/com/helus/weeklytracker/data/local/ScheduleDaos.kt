package com.helus.weeklytracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<CategoryEntity>)

    @Update
    suspend fun updateAll(items: List<CategoryEntity>)
}

@Dao
interface RoutineBlockDao {
    @Query("SELECT COUNT(*) FROM routine_blocks")
    suspend fun count(): Int

    @Query("SELECT * FROM routine_blocks ORDER BY id")
    suspend fun getAll(): List<RoutineBlockEntity>

    @Query("SELECT * FROM routine_blocks WHERE id = :id")
    suspend fun getById(id: Long): RoutineBlockEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(items: List<RoutineBlockEntity>)

    @Update
    suspend fun update(item: RoutineBlockEntity)
}

@Dao
interface ScheduledBlockDao {
    @Query(
        "SELECT * FROM scheduled_blocks " +
            "WHERE startEpochMillis < :endExclusive AND endEpochMillis > :startInclusive " +
            "AND status != 'CANCELLED' ORDER BY startEpochMillis, id",
    )
    fun observeBetween(startInclusive: Long, endExclusive: Long): Flow<List<ScheduledBlockEntity>>

    @Query(
        "SELECT * FROM scheduled_blocks " +
            "WHERE startEpochMillis < :endExclusive AND endEpochMillis > :startInclusive " +
            "AND status != 'CANCELLED' ORDER BY startEpochMillis, id",
    )
    suspend fun getBetween(startInclusive: Long, endExclusive: Long): List<ScheduledBlockEntity>

    @Query("SELECT * FROM scheduled_blocks WHERE id = :id")
    suspend fun getById(id: Long): ScheduledBlockEntity?

    @Query(
        "SELECT * FROM scheduled_blocks WHERE routineId = :routineId " +
            "AND originalEpochDay >= :fromEpochDay AND status = 'PLANNED' ORDER BY originalEpochDay",
    )
    suspend fun getFuturePlannedForRoutine(routineId: Long, fromEpochDay: Long): List<ScheduledBlockEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ScheduledBlockEntity>): List<Long>

    @Update
    suspend fun update(item: ScheduledBlockEntity)

    @Update
    suspend fun updateAll(items: List<ScheduledBlockEntity>)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE scheduledBlockId = :blockId")
    suspend fun getForBlock(blockId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE enabled = 1 AND triggerEpochMillis > :afterEpochMillis ORDER BY triggerEpochMillis")
    suspend fun getEnabledFuture(afterEpochMillis: Long): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReminderEntity>): List<Long>

    @Query("DELETE FROM reminders WHERE scheduledBlockId = :blockId")
    suspend fun deleteForBlock(blockId: Long)
}
