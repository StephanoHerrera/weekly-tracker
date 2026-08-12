package com.helus.weeklytracker.domain

import java.time.Duration
import java.time.Instant

enum class ConflictType {
    INVALID_DURATION,
    OVERLAP,
    FIXED_OVERLAP,
    INSUFFICIENT_TRAVEL,
    SLEEP_BELOW_TARGET,
    SLEEP_BELOW_MINIMUM,
    PROTECTED_TIME_COLLISION,
}

enum class ConflictSeverity { INFO, WARNING, BLOCKING }

data class Conflict(
    val type: ConflictType,
    val severity: ConflictSeverity,
    val affectedBlockIds: List<Long>,
    val message: String,
    val suggestedActions: List<String> = emptyList(),
)

class SleepCalculator {
    fun availableMinutes(sleepStart: Instant, wakeTime: Instant): Long =
        Duration.between(sleepStart, wakeTime).toMinutes().coerceAtLeast(0)

    fun remainingAfterOverlap(sleep: ScheduleBlock, overlapping: ScheduleBlock): Long {
        val overlapStart = maxOf(sleep.start, overlapping.start)
        val overlapEnd = minOf(sleep.end, overlapping.end)
        val overlap = if (overlapStart < overlapEnd) Duration.between(overlapStart, overlapEnd).toMinutes() else 0
        return (sleep.durationMinutes - overlap).coerceAtLeast(0)
    }
}

class ConflictEngine(
    private val sleepTargetMinutes: Long = 7 * 60,
    private val minimumSleepMinutes: Long = 6 * 60 + 30,
    private val sleepCalculator: SleepCalculator = SleepCalculator(),
) {
    fun detect(blocks: List<ScheduleBlock>): List<Conflict> {
        val active = blocks.filter { it.status != ScheduledBlockStatus.CANCELLED && it.status != ScheduledBlockStatus.SKIPPED }
        val conflicts = mutableListOf<Conflict>()

        active.filter { !it.end.isAfter(it.start) }.forEach { block ->
            conflicts += Conflict(
                ConflictType.INVALID_DURATION,
                ConflictSeverity.BLOCKING,
                listOf(block.id),
                "${block.title} must end after it starts.",
                listOf("Edit times"),
            )
        }

        val sorted = active.sortedWith(compareBy<ScheduleBlock> { it.start }.thenBy { it.id })
        for (index in sorted.indices) {
            for (otherIndex in index + 1 until sorted.size) {
                val first = sorted[index]
                val second = sorted[otherIndex]
                if (!second.start.isBefore(first.end)) break
                if (!overlaps(first, second)) continue
                val sleep = listOf(first, second).firstOrNull { it.categoryName.equals("Sleep", ignoreCase = true) }
                if (sleep != null) {
                    val other = if (sleep.id == first.id) second else first
                    val remaining = sleepCalculator.remainingAfterOverlap(sleep, other)
                    val type = if (remaining < minimumSleepMinutes) ConflictType.SLEEP_BELOW_MINIMUM else ConflictType.SLEEP_BELOW_TARGET
                    conflicts += Conflict(
                        type,
                        ConflictSeverity.WARNING,
                        listOf(sleep.id, other.id),
                        "${other.title} leaves approximately ${formatMinutes(remaining)} in the planned sleep window.",
                        listOf("Move ${other.title}", "Review sleep target"),
                    )
                } else {
                    val fixed = first.scheduleConstraint == ScheduleConstraint.FIXED && second.scheduleConstraint == ScheduleConstraint.FIXED
                    conflicts += Conflict(
                        if (fixed) ConflictType.FIXED_OVERLAP else ConflictType.OVERLAP,
                        if (fixed) ConflictSeverity.BLOCKING else ConflictSeverity.WARNING,
                        listOf(first.id, second.id),
                        "${first.title} overlaps ${second.title}.",
                        listOf("Move a block", "Shorten a block"),
                    )
                }
                val protected = listOf(first, second).firstOrNull { it.protectionLevel == ProtectionLevel.PROTECTED }
                val intruder = listOf(first, second).firstOrNull { it.protectionLevel != ProtectionLevel.PROTECTED }
                if (protected != null && intruder != null) {
                    conflicts += Conflict(
                        ConflictType.PROTECTED_TIME_COLLISION,
                        ConflictSeverity.WARNING,
                        listOf(protected.id, intruder.id),
                        "${intruder.title} is scheduled inside protected ${protected.title.lowercase()} time.",
                        listOf("Move ${intruder.title}", "Explicitly override protection"),
                    )
                }
            }
        }

        sorted.zipWithNext().forEach { (previous, next) ->
            if (next.categoryName.equals("Sleep", true) || previous.categoryName.equals("Sleep", true)) return@forEach
            val requiredTravel = previous.travelMinutesAfter.takeIf { it > 0 } ?: next.travelMinutesBefore
            if (requiredTravel <= 0) return@forEach
            val gap = Duration.between(previous.end, next.start).toMinutes()
            if (gap < requiredTravel) {
                conflicts += Conflict(
                    ConflictType.INSUFFICIENT_TRAVEL,
                    ConflictSeverity.BLOCKING,
                    listOf(previous.id, next.id),
                    "${next.title} needs $requiredTravel min travel, but only ${gap.coerceAtLeast(0)} min is available after ${previous.title}.",
                    listOf("Move ${next.title}", "Adjust travel time"),
                )
            }
        }
        return conflicts.distinctBy { Triple(it.type, it.affectedBlockIds, it.message) }
    }

    private fun overlaps(first: ScheduleBlock, second: ScheduleBlock): Boolean =
        first.start < second.end && second.start < first.end

    private fun formatMinutes(minutes: Long): String = "${minutes / 60} h ${minutes % 60} min"
}
