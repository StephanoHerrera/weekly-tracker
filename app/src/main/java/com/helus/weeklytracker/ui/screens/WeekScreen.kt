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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.Conflict
import com.helus.weeklytracker.domain.ConflictSeverity
import com.helus.weeklytracker.ui.components.ScheduleBlockCard
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WeekScreen(
    contentPadding: PaddingValues,
    weekStart: LocalDate,
    blocks: List<ScheduleBlock>,
    conflicts: List<Conflict>,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrent: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    val days = (0L..6L).map(weekStart::plusDays)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onPrevious) { Text("Previous") }
                OutlinedButton(onClick = onCurrent) { Text("This week") }
                OutlinedButton(onClick = onNext) { Text("Next") }
            }
        }
        if (conflicts.isNotEmpty()) {
            item {
                val blocking = conflicts.count { it.severity == ConflictSeverity.BLOCKING }
                Text(
                    text = if (blocking > 0) "$blocking blocking conflict(s) · ${conflicts.size} total" else "${conflicts.size} scheduling warning(s)",
                    color = if (blocking > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            items(conflicts.take(4), key = { "conflict-${it.type}-${it.affectedBlockIds.joinToString()}" }) { conflict ->
                Text("• ${conflict.message}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Text(
                "${weekStart.format(DateTimeFormatter.ofPattern("d MMM"))} – ${weekStart.plusDays(6).format(DateTimeFormatter.ofPattern("d MMM"))}",
                style = MaterialTheme.typography.titleLarge,
            )
        }
        days.forEach { day ->
            val dayBlocks = blocks.filter { it.start.atZone(ZoneId.of(it.zoneId)).toLocalDate() == day }
            item(key = "header-$day") {
                Column(Modifier.padding(top = 8.dp)) {
                    Text(
                        day.format(DateTimeFormatter.ofPattern("EEEE")),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(day.format(DateTimeFormatter.ofPattern("d MMMM")), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (dayBlocks.isEmpty()) {
                item(key = "empty-$day") {
                    Text("Unallocated", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
                }
            } else {
                items(dayBlocks, key = { "${day}-${it.id}" }) { block ->
                    ScheduleBlockCard(block = block, onClick = { onEdit(block.id) })
                }
            }
        }
    }
}
