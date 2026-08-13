package com.helus.weeklytracker.domain

import java.time.Duration

enum class ReplanningChangeType { EXTEND, MOVE, SHORTEN, SKIP }

data class ReplanningChange(
    val before: ScheduleBlock,
    val after: ScheduleBlock,
    val type: ReplanningChangeType,
)

data class ReplanningProposal(
    val reason: String,
    val changes: List<ReplanningChange>,
    val summary: List<String>,
    val requiresProtectedConfirmation: Boolean,
    val unresolved: List<String>,
) {
    val canApply: Boolean get() = unresolved.isEmpty() && !requiresProtectedConfirmation && changes.isNotEmpty()
}

class ReplanningEngine {
    fun proposeDelay(
        blocks: List<ScheduleBlock>,
        sourceBlockId: Long,
        delayMinutes: Long,
    ): ReplanningProposal {
        require(delayMinutes > 0)
        val source = blocks.firstOrNull { it.id == sourceBlockId }
            ?: return ReplanningProposal("Bloque retrasado", emptyList(), emptyList(), false, listOf("La actividad que cambió ya no está disponible."))
        val changedSource = source.copy(
            end = source.end.plusSeconds(delayMinutes * 60),
            source = ScheduledBlockSource.REPLANNED,
        )
        val changes = mutableListOf(ReplanningChange(source, changedSource, ReplanningChangeType.EXTEND))
        val summary = mutableListOf("${source.title} termina $delayMinutes min más tarde.")
        val unresolved = mutableListOf<String>()
        var protectedRequired = false
        var cursorEnd = changedSource.end

        blocks.asSequence()
            .filter { it.id != source.id && it.start >= source.start && it.status == ScheduledBlockStatus.PLANNED }
            .sortedWith(compareBy<ScheduleBlock> { it.start }.thenBy { it.id })
            .forEach { block ->
                val requiredStart = cursorEnd.plusSeconds(block.travelMinutesBefore * 60L)
                if (!requiredStart.isAfter(block.start)) {
                    cursorEnd = maxOf(cursorEnd, block.end)
                    return@forEach
                }
                if (block.protectionLevel == ProtectionLevel.PROTECTED) {
                    protectedRequired = true
                    unresolved += "${block.title} está protegido y no se modificó."
                    cursorEnd = maxOf(cursorEnd, block.end)
                    return@forEach
                }
                if (block.scheduleConstraint == ScheduleConstraint.FIXED) {
                    unresolved += "${block.title} es fijo y no se movió."
                    cursorEnd = maxOf(cursorEnd, block.end)
                    return@forEach
                }
                if (requiredStart < block.end) {
                    val lost = Duration.between(block.start, requiredStart).toMinutes()
                    val updated = block.copy(start = requiredStart, source = ScheduledBlockSource.REPLANNED)
                    changes += ReplanningChange(block, updated, ReplanningChangeType.SHORTEN)
                    summary += "${block.title} comienza $lost min más tarde y conserva su hora de fin."
                    cursorEnd = block.end
                } else if (block.completionRequirement == CompletionRequirement.OPTIONAL) {
                    val updated = block.copy(status = ScheduledBlockStatus.SKIPPED, source = ScheduledBlockSource.REPLANNED)
                    changes += ReplanningChange(block, updated, ReplanningChangeType.SKIP)
                    summary += "${block.title}, que es opcional, se omite sin marcarlo como fallo."
                } else {
                    unresolved += "${block.title} ya no cabe antes de su hora de fin."
                    cursorEnd = maxOf(cursorEnd, block.end)
                }
            }

        val sleepChanged = changes.any { it.before.categoryName.equals("Sleep", true) }
        if (!sleepChanged) summary += "El bloque de sueño permanece sin cambios."
        return ReplanningProposal(
            reason = "${source.title} termina $delayMinutes min tarde",
            changes = changes,
            summary = summary,
            requiresProtectedConfirmation = protectedRequired,
            unresolved = unresolved,
        )
    }

    fun rankMovableCandidates(blocks: List<ScheduleBlock>): List<ScheduleBlock> =
        blocks.filter { it.scheduleConstraint == ScheduleConstraint.MOVABLE && it.protectionLevel != ProtectionLevel.PROTECTED }
            .sortedWith(
                compareBy<ScheduleBlock> { it.completionRequirement != CompletionRequirement.OPTIONAL }
                    .thenBy { it.priority.ordinal }
                    .thenBy { it.start }
                    .thenBy { it.id },
            )
}
