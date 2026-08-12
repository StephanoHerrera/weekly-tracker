package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.Conflict
import com.helus.weeklytracker.domain.ConflictSeverity
import com.helus.weeklytracker.domain.ScheduledBlockStatus
import com.helus.weeklytracker.ui.components.ScheduleBlockCard
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    contentPadding: PaddingValues,
    blocks: List<ScheduleBlock>,
    conflicts: List<Conflict>,
    onEdit: (Long) -> Unit,
    onStatus: (Long, ScheduledBlockStatus) -> Unit,
    onReplan: () -> Unit,
) {
    val now = Instant.now()
    val actionable = blocks.filter { it.status == ScheduledBlockStatus.PLANNED || it.status == ScheduledBlockStatus.ACTIVE }
    val current = actionable.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val next = actionable.firstOrNull { it.start.isAfter(now) }
    val upcoming = actionable.filter { it.start.isAfter(now) }.take(3)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (conflicts.isNotEmpty()) {
            item { ConflictPanel(conflicts) }
        }
        item {
            CurrentBlockPanel(current = current, next = next, onEdit = onEdit, onStatus = onStatus)
        }
        item {
            OutlinedButton(onClick = onReplan, modifier = Modifier.fillMaxWidth()) { Text("My day changed") }
        }
        if (next != null && next.travelMinutesBefore > 0) {
            item { DeparturePanel(next, now) }
        }
        item {
            Text(
                "Next today",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (upcoming.isEmpty()) {
            item { Text("Nothing else is scheduled. Rest and unallocated time are valid uses of time.") }
        } else {
            items(upcoming, key = { it.id }) { block ->
                ScheduleBlockCard(block = block, onClick = { onEdit(block.id) })
            }
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tonight", style = MaterialTheme.typography.titleSmall)
                    Text("Bedtime target · 23:30")
                    Text("Tomorrow wake target · 06:30", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ConflictPanel(conflicts: List<Conflict>) {
    val hasBlocking = conflicts.any { it.severity == ConflictSeverity.BLOCKING }
    Surface(
        color = if (hasBlocking) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = if (hasBlocking) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (hasBlocking) "Schedule conflict" else "Plan warning", fontWeight = FontWeight.SemiBold)
            conflicts.take(3).forEach { Text("• ${it.message}", style = MaterialTheme.typography.bodyMedium) }
            if (conflicts.size > 3) Text("${conflicts.size - 3} more in the week view", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CurrentBlockPanel(
    current: ScheduleBlock?,
    next: ScheduleBlock?,
    onEdit: (Long) -> Unit,
    onStatus: (Long, ScheduledBlockStatus) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("NOW", style = MaterialTheme.typography.labelLarge)
            if (current == null) {
                Text("Free / unallocated time", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                if (next != null) Text("Next: ${next.title} · ${next.timeRangeStart()}")
            } else {
                Text(current.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text("Until ${current.timeRangeEnd()} · ${current.categoryName}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onStatus(current.id, ScheduledBlockStatus.COMPLETED) }) { Text("Complete") }
                    OutlinedButton(onClick = { onStatus(current.id, ScheduledBlockStatus.SKIPPED) }) { Text("Skip") }
                    OutlinedButton(onClick = { onEdit(current.id) }) { Text("Move") }
                }
            }
        }
    }
}

@Composable
private fun DeparturePanel(next: ScheduleBlock, now: Instant) {
    val minutes = java.time.Duration.between(now, next.departureTime).toMinutes()
    val urgent = minutes <= 45
    Surface(
        color = if (urgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (urgent) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${if (urgent) "Departure approaching" else "Departure"} · ${next.title}", fontWeight = FontWeight.SemiBold)
            Text("Leave at ${next.departureTime.atZone(ZoneId.of(next.zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))} · ${next.travelMinutesBefore} min travel")
            if (next.preparationMinutesBefore > 0) Text("Prepare ${next.preparationMinutesBefore} min before leaving")
        }
    }
}

private fun ScheduleBlock.timeRangeStart(): String = start.atZone(ZoneId.of(zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))
private fun ScheduleBlock.timeRangeEnd(): String = end.atZone(ZoneId.of(zoneId)).format(DateTimeFormatter.ofPattern("HH:mm"))
