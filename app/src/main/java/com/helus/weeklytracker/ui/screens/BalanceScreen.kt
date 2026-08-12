package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CategoryBalance
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.WeeklyBalanceCalculator
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun BalanceScreen(
    contentPadding: PaddingValues,
    blocks: List<ScheduleBlock>,
    weekStart: LocalDate,
) {
    val zone = ZoneId.systemDefault()
    val summary = remember(blocks, weekStart) {
        WeeklyBalanceCalculator().calculate(
            blocks,
            weekStart.atStartOfDay(zone).toInstant(),
            weekStart.plusDays(7).atStartOfDay(zone).toInstant(),
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text("Time allocation", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Concrete planned and completed time — no productivity score.") }
        item {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gym sessions", fontWeight = FontWeight.SemiBold)
                    Text("${summary.gymSessionsCompleted} actual · ${summary.gymSessionsPlanned} planned")
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth()) {
                Text("Category", modifier = Modifier.weight(1.4f), fontWeight = FontWeight.SemiBold)
                Text("Planned", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("Actual", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("Δ", modifier = Modifier.weight(.7f), fontWeight = FontWeight.SemiBold)
            }
        }
        items(summary.categories, key = { it.category }) { row ->
            BalanceRow(row, summary.hasActualData)
            HorizontalDivider()
        }
        item {
            BalanceRow(CategoryBalance("Unallocated", summary.unallocatedMinutes, 0), hasActual = false)
        }
        if (!summary.hasActualData) {
            item { Text("Actual time appears after blocks are completed.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun BalanceRow(row: CategoryBalance, hasActual: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(row.category, modifier = Modifier.weight(1.4f))
        Text(row.plannedMinutes.shortDuration(), modifier = Modifier.weight(1f))
        Text(if (hasActual) row.actualMinutes.shortDuration() else "—", modifier = Modifier.weight(1f))
        val difference = row.actualMinutes - row.plannedMinutes
        Text(if (hasActual) difference.signedHours() else "—", modifier = Modifier.weight(.7f))
    }
}

private fun Long.shortDuration(): String = if (this % 60L == 0L) "${this / 60} h" else "${this / 60}h ${this % 60}m"
private fun Long.signedHours(): String = "${if (this > 0) "+" else ""}${this / 60}h"

