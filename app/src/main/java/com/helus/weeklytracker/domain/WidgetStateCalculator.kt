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
            return WidgetState("Conflicto en tu agenda", "Abre para revisarlo", null, hasConflict = true)
        }
        val current = actionable.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
        val next = actionable.firstOrNull { it.start.isAfter(now) }
        if (current != null) {
            val leaveLine = next?.takeIf { it.travelMinutesBefore > 0 && !now.isBefore(it.departureTime.minusSeconds(30 * 60L)) }
                ?.let { "Sal a las ${it.departureTime.displayTime(it.zoneId)} · ${it.title}" }
            return WidgetState(
                headline = current.title,
                detail = "Hasta ${current.end.displayTime(current.zoneId)}",
                nextLine = leaveLine ?: next?.let { "Después: ${it.title} · ${it.start.displayTime(it.zoneId)}" },
            )
        }
        if (next != null) {
            val departure = next.takeIf { it.travelMinutesBefore > 0 }?.let { "Sal a las ${it.departureTime.displayTime(it.zoneId)}" }
            return WidgetState("Tiempo libre", departure ?: "Siguiente a las ${next.start.displayTime(next.zoneId)}", "Después: ${next.title}")
        }
        return WidgetState("Listo por hoy", "Descanso o tiempo sin asignar", "Sueño objetivo · 23:30")
    }
}

private fun Instant.displayTime(zoneId: String): String =
    atZone(ZoneId.of(zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))
