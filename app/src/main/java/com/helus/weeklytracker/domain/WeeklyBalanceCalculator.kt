package com.helus.weeklytracker.domain

import java.time.Duration
import java.time.Instant

data class CategoryBalance(
    val category: String,
    val plannedMinutes: Long,
    val actualMinutes: Long,
)

data class WeeklyBalance(
    val categories: List<CategoryBalance>,
    val unallocatedMinutes: Long,
    val hasActualData: Boolean,
    val gymSessionsPlanned: Int,
    val gymSessionsCompleted: Int,
)

class WeeklyBalanceCalculator {
    fun calculate(
        blocks: List<ScheduleBlock>,
        rangeStart: Instant,
        rangeEndExclusive: Instant,
    ): WeeklyBalance {
        require(rangeEndExclusive > rangeStart)
        val eligible = blocks.filter { it.status != ScheduledBlockStatus.CANCELLED }
        val clamped = eligible.mapNotNull { block ->
            val start = maxOf(block.start, rangeStart)
            val end = minOf(block.end, rangeEndExclusive)
            if (start < end) Triple(block, start, end) else null
        }
        val categories = clamped
            .groupBy { it.first.categoryName }
            .map { (category, entries) ->
                val planned = entries.sumOf { Duration.between(it.second, it.third).toMinutes() }
                val actual = entries.filter { it.first.status == ScheduledBlockStatus.COMPLETED }
                    .sumOf { Duration.between(it.second, it.third).toMinutes() }
                CategoryBalance(category, planned, actual)
            }
            .sortedByDescending { it.plannedMinutes }

        val intervals = clamped.map { it.second to it.third }.sortedBy { it.first }
        var occupied = 0L
        var currentStart: Instant? = null
        var currentEnd: Instant? = null
        intervals.forEach { (start, end) ->
            if (currentStart == null) {
                currentStart = start
                currentEnd = end
            } else if (!start.isAfter(currentEnd!!)) {
                currentEnd = maxOf(currentEnd!!, end)
            } else {
                occupied += Duration.between(currentStart!!, currentEnd!!).toMinutes()
                currentStart = start
                currentEnd = end
            }
        }
        if (currentStart != null) occupied += Duration.between(currentStart!!, currentEnd!!).toMinutes()
        val total = Duration.between(rangeStart, rangeEndExclusive).toMinutes()
        val gym = eligible.filter { it.categoryName.equals("Gym", true) }
        return WeeklyBalance(
            categories = categories,
            unallocatedMinutes = (total - occupied).coerceAtLeast(0),
            hasActualData = eligible.any { it.status == ScheduledBlockStatus.COMPLETED },
            gymSessionsPlanned = gym.count { it.status != ScheduledBlockStatus.SKIPPED },
            gymSessionsCompleted = gym.count { it.status == ScheduledBlockStatus.COMPLETED },
        )
    }
}
