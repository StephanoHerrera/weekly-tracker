package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CategoryBalance
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.WeeklyBalance
import com.helus.weeklytracker.domain.WeeklyBalanceCalculator
import com.helus.weeklytracker.ui.components.categoryIconForName
import com.helus.weeklytracker.ui.components.categoryLabel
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
    val scheduled = summary.categories.sumOf { it.plannedMinutes }
    val personal = summary.categories.firstOrNull { it.category == "Personal Time" }?.plannedMinutes ?: 0
    val sleep = summary.categories.firstOrNull { it.category == "Sleep" }?.plannedMinutes ?: 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            top = contentPadding.calculateTopPadding() + 18.dp,
            end = 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Balance semanal", style = MaterialTheme.typography.headlineMedium)
            Text("Una lectura concreta de dónde está tu tiempo, sin puntuaciones.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { AllocationChart(summary, scheduled) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(Icons.Rounded.FitnessCenter, "Ejercicio", "${summary.gymSessionsCompleted}/${summary.gymSessionsPlanned} sesiones", Modifier.weight(1f))
                MetricCard(Icons.Rounded.SelfImprovement, "Personal", personal.shortDuration(), Modifier.weight(1f))
                MetricCard(Icons.Rounded.Bedtime, "Sueño", sleep.shortDuration(), Modifier.weight(1f))
            }
        }
        item {
            Text("Distribución", style = MaterialTheme.typography.titleLarge)
            Text(
                if (summary.hasActualData) "Compara lo planeado con lo que realmente ocurrió." else "Marca actividades como hechas para comparar lo real.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(summary.categories, key = { it.category }) { row ->
            CategoryBalanceRow(row, summary)
        }
        item {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Tiempo no asignado", style = MaterialTheme.typography.titleMedium)
                        Text("${summary.unallocatedMinutes.shortDuration()} disponibles para vivir, descansar o improvisar.")
                    }
                }
            }
        }
    }
}

@Composable
private fun AllocationChart(summary: WeeklyBalance, scheduled: Long) {
    val chartRows = summary.categories.filter { it.plannedMinutes > 0 }
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(188.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Butt)
                    drawArc(
                        color = Color(0xFFE4E0D8),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    var angle = -90f
                    val denominator = scheduled.coerceAtLeast(1)
                    chartRows.forEach { row ->
                        val sweep = row.plannedMinutes.toFloat() / denominator * 360f
                        drawArc(
                            color = categoryColor(row.category),
                            startAngle = angle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(0.8f),
                            useCenter = false,
                            style = stroke,
                        )
                        angle += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(scheduled.shortDuration(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("planeadas", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("Tu semana no necesita estar llena para estar bien planeada.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MetricCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CategoryBalanceRow(row: CategoryBalance, summary: WeeklyBalance) {
    val max = summary.categories.maxOfOrNull { it.plannedMinutes }?.coerceAtLeast(1) ?: 1
    val accent = categoryColor(row.category)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = accent.copy(alpha = 0.15f), contentColor = accent) {
                Icon(categoryIconForName(row.category), contentDescription = null, modifier = Modifier.padding(9.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(categoryLabel(row.category), fontWeight = FontWeight.SemiBold)
                    Text(row.plannedMinutes.shortDuration(), style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(
                    progress = { row.plannedMinutes.toFloat() / max },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.12f),
                )
                if (summary.hasActualData) {
                    Text("Real: ${row.actualMinutes.shortDuration()}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun categoryColor(name: String): Color = when (name) {
    "Work" -> Color(0xFF2F6B73)
    "Commute" -> Color(0xFFD18B47)
    "Sleep" -> Color(0xFF6563A6)
    "Gym" -> Color(0xFF2F8F6B)
    "Partner" -> Color(0xFFD56473)
    "Friends" -> Color(0xFFE0844F)
    "Family" -> Color(0xFF8A5DA6)
    "Personal Time" -> Color(0xFF2C8C83)
    else -> Color(0xFF5578B8)
}

private fun Long.shortDuration(): String = if (this < 60) "${this} min" else if (this % 60L == 0L) "${this / 60} h" else "${this / 60} h ${this % 60} min"
