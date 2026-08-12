package com.helus.weeklytracker.domain

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplanningEngineTest {
    private val engine = ReplanningEngine()

    @Test
    fun `late work shortens downstream movable block but preserves its end and sleep`() {
        val work = block(1, "Work", "Work", "09:00", "19:00", ScheduleConstraint.FIXED)
        val partner = block(2, "Partner", "Partner", "19:40", "22:00", ScheduleConstraint.MOVABLE).copy(travelMinutesBefore = 35)
        val sleep = block(3, "Sleep", "Sleep", "23:30", "23:59", ScheduleConstraint.FIXED).copy(protectionLevel = ProtectionLevel.PROTECTED)
        val proposal = engine.proposeDelay(listOf(work, partner, sleep), work.id, 60)
        val partnerChange = proposal.changes.first { it.before.id == partner.id }
        assertEquals(Instant.parse("2026-08-12T20:35:00Z"), partnerChange.after.start)
        assertEquals(partner.end, partnerChange.after.end)
        assertFalse(proposal.changes.any { it.before.id == sleep.id })
        assertTrue(proposal.canApply)
    }

    @Test
    fun `fixed downstream block is never moved`() {
        val work = block(1, "Work", "Work", "09:00", "19:00", ScheduleConstraint.FIXED)
        val appointment = block(2, "Appointment", "Health", "19:30", "20:30", ScheduleConstraint.FIXED)
        val proposal = engine.proposeDelay(listOf(work, appointment), work.id, 60)
        assertFalse(proposal.changes.any { it.before.id == appointment.id })
        assertTrue(proposal.unresolved.any { it.contains("fixed") })
    }

    @Test
    fun `protected block is not silently consumed`() {
        val source = block(1, "Work", "Work", "09:00", "19:00", ScheduleConstraint.FIXED)
        val protected = block(2, "Personal time", "Personal", "19:30", "21:00", ScheduleConstraint.MOVABLE).copy(protectionLevel = ProtectionLevel.PROTECTED)
        val proposal = engine.proposeDelay(listOf(source, protected), source.id, 60)
        assertTrue(proposal.requiresProtectedConfirmation)
        assertFalse(proposal.changes.any { it.before.id == protected.id })
    }

    @Test
    fun `candidate ranking moves optional low priority before required high`() {
        val required = block(1, "Gym", "Gym", "17:00", "18:00", ScheduleConstraint.MOVABLE).copy(priority = Priority.HIGH)
        val optional = block(2, "Series", "Entertainment", "18:00", "19:00", ScheduleConstraint.MOVABLE).copy(completionRequirement = CompletionRequirement.OPTIONAL, priority = Priority.LOW)
        assertEquals(listOf(optional.id, required.id), engine.rankMovableCandidates(listOf(required, optional)).map { it.id })
    }

    private fun block(id: Long, title: String, category: String, start: String, end: String, constraint: ScheduleConstraint) = ScheduleBlock(
        id = id,
        routineId = id,
        title = title,
        categoryId = id,
        categoryName = category,
        categoryColor = 0,
        start = Instant.parse("2026-08-12T${start}:00Z"),
        end = Instant.parse("2026-08-12T${end}:00Z"),
        originalDate = LocalDate.of(2026, 8, 12),
        zoneId = "UTC",
        scheduleConstraint = constraint,
        completionRequirement = CompletionRequirement.REQUIRED,
        protectionLevel = ProtectionLevel.NORMAL,
        priority = Priority.HIGH,
        preparationMinutesBefore = 0,
        travelMinutesBefore = 0,
        travelMinutesAfter = 0,
        status = ScheduledBlockStatus.PLANNED,
        source = ScheduledBlockSource.ROUTINE,
        remindersEnabled = false,
        notes = "",
    )
}
