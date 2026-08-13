package com.helus.weeklytracker.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.Conflict
import com.helus.weeklytracker.domain.ConflictSeverity
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduledBlockStatus
import com.helus.weeklytracker.ui.components.CategoryGlyph
import com.helus.weeklytracker.ui.components.ScheduleBlockCard
import com.helus.weeklytracker.ui.components.SectionTitle
import com.helus.weeklytracker.ui.components.categoryIconForName
import com.helus.weeklytracker.ui.components.categoryLabel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val esLocale = Locale.forLanguageTag("es-MX")
private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun TodayScreen(
    contentPadding: PaddingValues,
    blocks: List<ScheduleBlock>,
    conflicts: List<Conflict>,
    onEdit: (Long) -> Unit,
    onStatus: (Long, ScheduledBlockStatus) -> Unit,
    onStartNow: (Long) -> Unit,
    onEndNow: (Long) -> Unit,
    onAdd: () -> Unit,
    onReplan: () -> Unit,
) {
    val now = Instant.now()
    val localNow = LocalTime.now()
    val actionable = blocks.filter { it.status == ScheduledBlockStatus.PLANNED || it.status == ScheduledBlockStatus.ACTIVE }
    val current = actionable.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
    val next = actionable.firstOrNull { it.start.isAfter(now) }
    val dayProgress = (localNow.toSecondOfDay() / 86_400f).coerceIn(0f, 1f)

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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(greeting(localNow), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
                    Text(
                        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", esLocale)).replaceFirstChar(Char::uppercase),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledIconButton(onClick = onAdd) {
                    Icon(Icons.Rounded.Add, contentDescription = "Agregar actividad")
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tu día", style = MaterialTheme.typography.labelLarge)
                    Text("${(dayProgress * 100).toInt()}% transcurrido", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LinearProgressIndicator(progress = { dayProgress }, modifier = Modifier.fillMaxWidth())
            }
        }
        if (conflicts.isNotEmpty()) item { ConflictPanel(conflicts) }
        item {
            NowPanel(
                current = current,
                next = next,
                now = now,
                onEdit = onEdit,
                onSkip = { onStatus(it, ScheduledBlockStatus.SKIPPED) },
                onStartNow = onStartNow,
                onEndNow = onEndNow,
            )
        }
        if (next != null && next.travelMinutesBefore > 0) item { DeparturePanel(next, now) }
        item {
            Surface(
                onClick = onReplan,
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("¿Cambió tu día?", style = MaterialTheme.typography.titleMedium)
                        Text("Revisa el impacto antes de mover nada.", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Replanear", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item { SectionTitle("Agenda de hoy") }
        if (blocks.isEmpty()) {
            item { EmptyDay(onAdd) }
        } else {
            items(blocks, key = { it.id }) { block ->
                ScheduleBlockCard(block = block, onClick = { onEdit(block.id) })
            }
        }
        item {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Cierre del día · 23:30", style = MaterialTheme.typography.titleMedium)
                        Text("Mañana: despertar 06:30", color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.76f))
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPanel(
    current: ScheduleBlock?,
    next: ScheduleBlock?,
    now: Instant,
    onEdit: (Long) -> Unit,
    onSkip: (Long) -> Unit,
    onStartNow: (Long) -> Unit,
    onEndNow: (Long) -> Unit,
) {
    val focus = current ?: next
    val accent = focus?.let { Color(it.categoryColor.toInt()) } ?: MaterialTheme.colorScheme.primary
    Surface(
        color = accent.copy(alpha = 0.14f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.extraLarge,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (focus != null) CategoryGlyph(categoryIconForName(focus.categoryName), accent)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (current != null) "AHORA" else "SIGUIENTE", style = MaterialTheme.typography.labelLarge, color = accent)
                    Text(
                        current?.title ?: next?.title ?: "Tiempo libre",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (focus != null) IconButton(onClick = { onEdit(focus.id) }) { Icon(Icons.Rounded.Edit, contentDescription = "Editar") }
            }
            when {
                current != null -> {
                    val remaining = Duration.between(now, current.end).toMinutes().coerceAtLeast(0)
                    Text("Hasta ${current.end.atZone(ZoneId.of(current.zoneId)).format(hourFormatter)} · ${remaining} min restantes · ${categoryLabel(current.categoryName)}")
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Button(
                            onClick = { onEndNow(current.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                        ) { Text("Terminar ahora") }
                        OutlinedButton(onClick = { onSkip(current.id) }) { Text("Omitir") }
                    }
                }
                next != null -> {
                    Text("Comienza a las ${next.start.atZone(ZoneId.of(next.zoneId)).format(hourFormatter)}. Este espacio no necesita llenarse.")
                    OutlinedButton(onClick = { onStartNow(next.id) }) { Text("Iniciar ahora") }
                }
                else -> Text("No hay nada más programado. Descansar también cuenta.")
            }
        }
    }
}

@Composable
private fun ConflictPanel(conflicts: List<Conflict>) {
    val blocking = conflicts.count { it.severity == ConflictSeverity.BLOCKING }
    Surface(
        color = if (blocking > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (blocking > 0) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (blocking > 0) "$blocking conflicto que requiere atención" else "${conflicts.size} aviso en tu plan", fontWeight = FontWeight.SemiBold)
                Text(conflicts.first().message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun DeparturePanel(next: ScheduleBlock, now: Instant) {
    val minutes = Duration.between(now, next.departureTime).toMinutes()
    val urgent = minutes in 0..45
    val color = if (urgent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    Surface(color = color, shape = MaterialTheme.shapes.large) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NearMe, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (urgent) "Es momento de prepararte" else "Próxima salida", style = MaterialTheme.typography.titleMedium)
                Text("Sal a las ${next.departureTime.atZone(ZoneId.of(next.zoneId)).format(hourFormatter)} · ${next.travelMinutesBefore} min de trayecto")
            }
            Icon(Icons.Rounded.Schedule, contentDescription = null)
        }
    }
}

@Composable
private fun EmptyDay(onAdd: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Tu día está abierto", style = MaterialTheme.typography.titleLarge)
            Text("Puedes proteger este espacio o agregar sólo lo que realmente importa.")
            Button(onClick = onAdd) { Text("Agregar actividad") }
        }
    }
}

private fun greeting(time: LocalTime): String = when (time.hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}
