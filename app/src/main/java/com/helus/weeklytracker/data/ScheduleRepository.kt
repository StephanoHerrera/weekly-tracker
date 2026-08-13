package com.helus.weeklytracker.data

import androidx.room.withTransaction
import com.helus.weeklytracker.data.local.RoutineBlockEntity
import com.helus.weeklytracker.data.local.ScheduledBlockEntity
import com.helus.weeklytracker.data.local.WeeklyTrackerDatabase
import com.helus.weeklytracker.domain.GeneratedOccurrence
import com.helus.weeklytracker.domain.CategoryOption
import com.helus.weeklytracker.domain.RecurrenceEngine
import com.helus.weeklytracker.domain.RoutineDefinition
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduledBlockSource
import com.helus.weeklytracker.domain.ScheduledBlockStatus
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ScheduleRepository(
    private val database: WeeklyTrackerDatabase,
    private val recurrenceEngine: RecurrenceEngine = RecurrenceEngine(),
    private val onBlocksChanged: suspend (List<Long>) -> Unit = {},
) {
    private val categories = database.categoryDao()
    private val routines = database.routineBlockDao()
    private val blocks = database.scheduledBlockDao()

    suspend fun seedIfEmpty(today: LocalDate = LocalDate.now()) {
        val insertedIds = database.withTransaction {
            categories.insertAll(DemoSeed.categories)
            categories.updateAll(DemoSeed.categories)
            if (routines.count() == 0) {
                routines.insertAll(DemoSeed.routines(today))
            }
            val availableRoutines = routines.getAll().map { routine ->
                val localized = routine.copy(title = DemoSeed.localizedTitle(routine.title))
                if (localized != routine) routines.update(localized)
                localized
            }
            val start = today.minusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val end = today.plusWeeks(12).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            val inserted = blocks.insertAll(availableRoutines.flatMap { it.materialize(start, end) }).filter { it > 0 }
            val localizedBlocks = blocks.getBetween(
                start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            ).mapNotNull { row ->
                val localizedTitle = DemoSeed.localizedTitle(row.title)
                row.copy(title = localizedTitle).takeIf { localizedTitle != row.title }
            }
            blocks.updateAll(localizedBlocks)
            inserted
        }
        if (insertedIds.isNotEmpty()) onBlocksChanged(insertedIds)
    }

    fun observeCategories(): Flow<List<CategoryOption>> = categories.observeAll().map { rows ->
        rows.map { CategoryOption(it.id, it.name, it.iconKey, it.colorArgb) }
    }

    suspend fun newDraft(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): ScheduleBlock {
        val category = categories.getAll().firstOrNull { it.name == "Personal Time" }
            ?: categories.getAll().first()
        val now = LocalTime.now(zoneId)
        val roundedHour = if (date == LocalDate.now(zoneId)) {
            now.plusHours(1).withMinute(0).withSecond(0).withNano(0)
        } else {
            LocalTime.of(9, 0)
        }
        val start = date.atTime(roundedHour).atZone(zoneId).toInstant()
        return ScheduleBlock(
            id = 0,
            routineId = null,
            title = "",
            categoryId = category.id,
            categoryName = category.name,
            categoryColor = category.colorArgb,
            start = start,
            end = start.plusSeconds(60 * 60),
            originalDate = date,
            zoneId = zoneId.id,
            scheduleConstraint = com.helus.weeklytracker.domain.ScheduleConstraint.MOVABLE,
            completionRequirement = com.helus.weeklytracker.domain.CompletionRequirement.OPTIONAL,
            protectionLevel = com.helus.weeklytracker.domain.ProtectionLevel.NORMAL,
            priority = com.helus.weeklytracker.domain.Priority.MEDIUM,
            preparationMinutesBefore = 0,
            travelMinutesBefore = 0,
            travelMinutesAfter = 0,
            status = ScheduledBlockStatus.PLANNED,
            source = ScheduledBlockSource.MANUAL,
            remindersEnabled = false,
            notes = "",
        )
    }

    suspend fun createOccurrence(block: ScheduleBlock) {
        val id = blocks.insertAll(listOf(block.toEntity())).firstOrNull()?.takeIf { it > 0 } ?: return
        onBlocksChanged(listOf(id))
    }

    fun observeBetween(start: Instant, endExclusive: Instant): Flow<List<ScheduleBlock>> =
        combine(
            blocks.observeBetween(start.toEpochMilli(), endExclusive.toEpochMilli()),
            categories.observeAll(),
        ) { blockRows, categoryRows ->
            val categoryMap = categoryRows.associateBy { it.id }
            blockRows.map { row ->
                val category = categoryMap[row.categoryId]
                row.toDomain(category?.name ?: "Other", category?.colorArgb ?: 0xFF696969)
            }
        }

    suspend fun getBetween(start: Instant, endExclusive: Instant): List<ScheduleBlock> {
        val categoryMap = categories.getAll().associateBy { it.id }
        return blocks.getBetween(start.toEpochMilli(), endExclusive.toEpochMilli()).map { row ->
            val category = categoryMap[row.categoryId]
            row.toDomain(category?.name ?: "Other", category?.colorArgb ?: 0xFF696969)
        }
    }

    suspend fun getBlock(id: Long): ScheduleBlock? {
        val row = blocks.getById(id) ?: return null
        val category = categories.getAll().associateBy { it.id }[row.categoryId]
        return row.toDomain(category?.name ?: "Other", category?.colorArgb ?: 0xFF696969)
    }

    suspend fun updateOccurrence(block: ScheduleBlock) {
        val current = blocks.getById(block.id) ?: return
        blocks.update(current.fromDomain(block.copy(source = ScheduledBlockSource.MANUAL)))
        onBlocksChanged(listOf(block.id))
    }

    suspend fun updateEntireRoutine(block: ScheduleBlock) {
        val routineId = block.routineId ?: return updateOccurrence(block)
        val changedIds = database.withTransaction {
            val routine = routines.getById(routineId) ?: return@withTransaction emptyList<Long>()
            val zone = ZoneId.of(block.zoneId)
            val startLocal = block.start.atZone(zone).toLocalTime()
            val endLocal = block.end.atZone(zone).toLocalTime()
            val updatedRoutine = routine.copy(
                title = block.title,
                categoryId = block.categoryId,
                startMinutes = startLocal.toSecondOfDay() / 60,
                endMinutes = endLocal.toSecondOfDay() / 60,
                scheduleConstraint = block.scheduleConstraint,
                completionRequirement = block.completionRequirement,
                protectionLevel = block.protectionLevel,
                priority = block.priority,
                preparationMinutesBefore = block.preparationMinutesBefore,
                travelMinutesBefore = block.travelMinutesBefore,
                travelMinutesAfter = block.travelMinutesAfter,
                remindersEnabled = block.remindersEnabled,
                notes = block.notes,
                updatedAtEpochMillis = System.currentTimeMillis(),
            )
            routines.update(updatedRoutine)
            val future = blocks.getFuturePlannedForRoutine(routineId, block.originalDate.toEpochDay())
            val changed = future.map { row ->
                val date = LocalDate.ofEpochDay(row.originalEpochDay)
                val start = date.atTime(startLocal).atZone(zone).toInstant()
                val endDate = if (!endLocal.isAfter(startLocal)) date.plusDays(1) else date
                row.copy(
                    title = block.title,
                    categoryId = block.categoryId,
                    startEpochMillis = start.toEpochMilli(),
                    endEpochMillis = endDate.atTime(endLocal).atZone(zone).toInstant().toEpochMilli(),
                    scheduleConstraint = block.scheduleConstraint,
                    completionRequirement = block.completionRequirement,
                    protectionLevel = block.protectionLevel,
                    priority = block.priority,
                    preparationMinutesBefore = block.preparationMinutesBefore,
                    travelMinutesBefore = block.travelMinutesBefore,
                    travelMinutesAfter = block.travelMinutesAfter,
                    remindersEnabled = block.remindersEnabled,
                    notes = block.notes,
                )
            }
            blocks.updateAll(changed)
            changed.map { it.id }
        }
        onBlocksChanged(changedIds)
    }

    suspend fun setStatus(id: Long, status: ScheduledBlockStatus) {
        val current = blocks.getById(id) ?: return
        blocks.update(current.copy(status = status))
        onBlocksChanged(listOf(id))
    }

    suspend fun applyReplanning(changedBlocks: List<ScheduleBlock>) {
        val ids = database.withTransaction {
            val rows = changedBlocks.mapNotNull { changed ->
                blocks.getById(changed.id)?.fromDomain(changed.copy(source = ScheduledBlockSource.REPLANNED))
            }
            blocks.updateAll(rows)
            rows.map { it.id }
        }
        onBlocksChanged(ids)
    }

    private fun RoutineBlockEntity.materialize(start: LocalDate, end: LocalDate): List<ScheduledBlockEntity> =
        recurrenceEngine.generate(toDefinition(), start, end).map { it.toEntity(this) }
}

private fun RoutineBlockEntity.toDefinition() = RoutineDefinition(
    id = id,
    title = title,
    categoryId = categoryId,
    startMinutes = startMinutes,
    endMinutes = endMinutes,
    recurrence = recurrence,
    weekdaysMask = weekdaysMask,
    interval = interval,
    anchorDate = LocalDate.ofEpochDay(anchorEpochDay),
    zoneId = zoneId,
    scheduleConstraint = scheduleConstraint,
    completionRequirement = completionRequirement,
    protectionLevel = protectionLevel,
    priority = priority,
    preparationMinutesBefore = preparationMinutesBefore,
    travelMinutesBefore = travelMinutesBefore,
    travelMinutesAfter = travelMinutesAfter,
    remindersEnabled = remindersEnabled,
    notes = notes,
)

private fun GeneratedOccurrence.toEntity(routine: RoutineBlockEntity) = ScheduledBlockEntity(
    routineId = routine.id,
    title = routine.title,
    categoryId = routine.categoryId,
    startEpochMillis = start.toEpochMilli(),
    endEpochMillis = end.toEpochMilli(),
    originalEpochDay = originalDate.toEpochDay(),
    zoneId = routine.zoneId,
    scheduleConstraint = routine.scheduleConstraint,
    completionRequirement = routine.completionRequirement,
    protectionLevel = routine.protectionLevel,
    priority = routine.priority,
    preparationMinutesBefore = routine.preparationMinutesBefore,
    travelMinutesBefore = routine.travelMinutesBefore,
    travelMinutesAfter = routine.travelMinutesAfter,
    status = ScheduledBlockStatus.PLANNED,
    source = ScheduledBlockSource.ROUTINE,
    remindersEnabled = routine.remindersEnabled,
    notes = routine.notes,
)

private fun ScheduleBlock.toEntity() = ScheduledBlockEntity(
    id = 0,
    routineId = null,
    title = title,
    categoryId = categoryId,
    startEpochMillis = start.toEpochMilli(),
    endEpochMillis = end.toEpochMilli(),
    originalEpochDay = originalDate.toEpochDay(),
    zoneId = zoneId,
    scheduleConstraint = scheduleConstraint,
    completionRequirement = completionRequirement,
    protectionLevel = protectionLevel,
    priority = priority,
    preparationMinutesBefore = preparationMinutesBefore,
    travelMinutesBefore = travelMinutesBefore,
    travelMinutesAfter = travelMinutesAfter,
    status = status,
    source = ScheduledBlockSource.MANUAL,
    remindersEnabled = remindersEnabled,
    notes = notes,
)

private fun ScheduledBlockEntity.toDomain(categoryName: String, categoryColor: Long) = ScheduleBlock(
    id = id,
    routineId = routineId,
    title = title,
    categoryId = categoryId,
    categoryName = categoryName,
    categoryColor = categoryColor,
    start = Instant.ofEpochMilli(startEpochMillis),
    end = Instant.ofEpochMilli(endEpochMillis),
    originalDate = LocalDate.ofEpochDay(originalEpochDay),
    zoneId = zoneId,
    scheduleConstraint = scheduleConstraint,
    completionRequirement = completionRequirement,
    protectionLevel = protectionLevel,
    priority = priority,
    preparationMinutesBefore = preparationMinutesBefore,
    travelMinutesBefore = travelMinutesBefore,
    travelMinutesAfter = travelMinutesAfter,
    status = status,
    source = source,
    remindersEnabled = remindersEnabled,
    notes = notes,
)

private fun ScheduledBlockEntity.fromDomain(block: ScheduleBlock) = copy(
    title = block.title,
    categoryId = block.categoryId,
    startEpochMillis = block.start.toEpochMilli(),
    endEpochMillis = block.end.toEpochMilli(),
    originalEpochDay = block.originalDate.toEpochDay(),
    zoneId = block.zoneId,
    scheduleConstraint = block.scheduleConstraint,
    completionRequirement = block.completionRequirement,
    protectionLevel = block.protectionLevel,
    priority = block.priority,
    preparationMinutesBefore = block.preparationMinutesBefore,
    travelMinutesBefore = block.travelMinutesBefore,
    travelMinutesAfter = block.travelMinutesAfter,
    status = block.status,
    source = block.source,
    remindersEnabled = block.remindersEnabled,
    notes = block.notes,
)
