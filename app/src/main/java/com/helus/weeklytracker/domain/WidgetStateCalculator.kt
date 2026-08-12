package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class WidgetState(
    val headline: String,
    val detail: String,
    val nextLine: String?,
    val hasConflict: Boolean = false,
)

class WidgetStateCalculator(
    private val conflictEngine: ConflictEngine = ConflictEngine(),
) {
    fun calculate(blocks: List<ScheduleBlock>, now: Instant): WidgetState {
        val actionable = blocks.filter { it.status == ScheduledBlockStatus.PLANNED || it.status == ScheduledBlockStatus.ACTIVE }
        val conflicts = conflictEngine.detect(actionable)
        if (conflicts.any { it.severity == ConflictSeverity.BLOCKING }) {
            return WidgetState("Schedule conflict", "Open to review", null, hasConflict = true)
        }
        val current = actionable.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
        val next = actionable.firstOrNull { it.start.isAfter(now) }
        if (current != null) {
            val leaveLine = next?.takeIf { it.travelMinutesBefore > 0 && !now.isBefore(it.departureTime.minusSeconds(30 * 60L)) }
                ?.let { "Leave at ${it.departureTime.displayTime(it.zoneId)} · ${it.title}" }
            return WidgetState(
                headline = current.title,
                detail = "Until ${current.end.displayTime(current.zoneId)}",
                nextLine = leaveLine ?: next?.let { "Next: ${it.title} · ${it.start.displayTime(it.zoneId)}" },
            )
        }
        if (next != null) {
            val departure = next.takeIf { it.travelMinutesBefore > 0 }?.let { "Leave at ${it.departureTime.displayTime(it.zoneId)}" }
            return WidgetState("Free time", departure ?: "Next at ${next.start.displayTime(next.zoneId)}", "Next: ${next.title}")
        }
        return WidgetState("Done for today", "Rest or unallocated time", "Sleep target · 23:30")
    }
}

private fun Instant.displayTime(zoneId: String): String =
    atZone(ZoneId.of(zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))

