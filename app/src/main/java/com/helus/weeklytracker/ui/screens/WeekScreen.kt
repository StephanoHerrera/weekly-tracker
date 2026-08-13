package com.helus.weeklytracker.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.Conflict
import com.helus.weeklytracker.domain.ConflictSeverity
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.ui.components.ScheduleBlockCard
import com.helus.weeklytracker.ui.components.SectionTitle
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val weekLocale = Locale.forLanguageTag("es-MX")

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
    onAdd: (LocalDate) -> Unit,
) {
    val days = (0L..6L).map(weekStart::plusDays)
    val today = LocalDate.now()
    var selectedDay by remember(weekStart) {
        mutableStateOf(if (today in weekStart..weekStart.plusDays(6)) today else weekStart)
    }
    val selectedBlocks = blocks.filter { it.localDate() == selectedDay }.sortedBy { it.start }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tu semana", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${weekStart.format(DateTimeFormatter.ofPattern("d MMM", weekLocale))} – ${weekStart.plusDays(6).format(DateTimeFormatter.ofPattern("d MMM", weekLocale))}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onPrevious) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Semana anterior") }
                IconButton(onClick = onCurrent) { Icon(Icons.Rounded.Today, contentDescription = "Esta semana") }
                IconButton(onClick = onNext) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Semana siguiente") }
            }
        }
        item { WeekLoadChart(days, blocks) }
        if (conflicts.isNotEmpty()) {
            item {
                val blocking = conflicts.count { it.severity == ConflictSeverity.BLOCKING }
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = if (blocking > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(if (blocking > 0) "$blocking conflictos por resolver" else "${conflicts.size} avisos de planificación", fontWeight = FontWeight.SemiBold)
                            Text(conflicts.first().message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                days.forEach { day ->
                    val selected = day == selectedDay
                    val dayBlocks = blocks.count { it.localDate() == day }
                    Surface(
                        onClick = { selectedDay = day },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(day.format(DateTimeFormatter.ofPattern("EEEEE", weekLocale)).uppercase(), style = MaterialTheme.typography.labelMedium)
                            Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
                            Box(
                                Modifier.size(5.dp).background(
                                    if (dayBlocks > 0) {
                                        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = MaterialTheme.shapes.extraSmall,
                                ),
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionTitle(
                selectedDay.format(DateTimeFormatter.ofPattern("EEEE d", weekLocale)).replaceFirstChar(Char::uppercase),
                action = {
                    FilledIconButton(onClick = { onAdd(selectedDay) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Agregar actividad")
                    }
                },
            )
        }
        if (selectedBlocks.isEmpty()) {
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Día sin compromisos", style = MaterialTheme.typography.titleLarge)
                        Text("No lo tratamos como un hueco que debas llenar.")
                    }
                }
            }
        } else {
            selectedBlocks.forEachIndexed { index, block ->
                if (index > 0) {
                    val gap = Duration.between(selectedBlocks[index - 1].end, block.start).toMinutes()
                    if (gap >= 30) item(key = "gap-${block.id}") { FreeGap(gap) }
                }
                item(key = block.id) { TimelineBlock(block, onEdit) }
            }
        }
    }
}

@Composable
private fun WeekLoadChart(days: List<LocalDate>, blocks: List<ScheduleBlock>) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Ritmo de la semana", style = MaterialTheme.typography.titleMedium)
                    Text("Horas planeadas por día", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val total = blocks.sumOf { it.durationMinutes }
                Text(total.compactDuration(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
            Row(modifier = Modifier.fillMaxWidth().height(92.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) {
                days.forEach { day ->
                    val minutes = blocks.filter { it.localDate() == day }.sumOf { it.durationMinutes }
                    val fraction = (minutes / (16f * 60f)).coerceIn(0.04f, 1f)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Box(
                            Modifier
                                .width(22.dp)
                                .height(68.dp * fraction)
                                .background(
                                    if (minutes > 12 * 60) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.small,
                                ),
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(day.format(DateTimeFormatter.ofPattern("EEEEE", weekLocale)).uppercase(), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineBlock(block: ScheduleBlock, onEdit: (Long) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            block.start.atZone(ZoneId.of(block.zoneId)).format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp).padding(top = 14.dp),
        )
        Spacer(Modifier.width(9.dp))
        ScheduleBlockCard(block = block, onClick = { onEdit(block.id) }, compact = true, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun FreeGap(minutes: Long) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(57.dp))
        Box(Modifier.width(2.dp).height(28.dp).background(MaterialTheme.colorScheme.outlineVariant))
        Spacer(Modifier.width(12.dp))
        Text("${minutes.compactDuration()} libres", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun ScheduleBlock.localDate(): LocalDate = start.atZone(ZoneId.of(zoneId)).toLocalDate()
private fun Long.compactDuration(): String = if (this < 60) "${this} min" else if (this % 60L == 0L) "${this / 60} h" else "${this / 60} h ${this % 60}"
