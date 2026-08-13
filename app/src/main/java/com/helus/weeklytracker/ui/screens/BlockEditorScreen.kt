package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CategoryOption
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.Priority
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduleConstraint
import com.helus.weeklytracker.ui.components.CategoryGlyph
import com.helus.weeklytracker.ui.components.categoryIcon
import com.helus.weeklytracker.ui.components.categoryLabel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val editorLocale = Locale.forLanguageTag("es-MX")

@Composable
fun BlockEditorScreen(
    contentPadding: PaddingValues,
    blockId: Long?,
    createEpochDay: Long?,
    block: ScheduleBlock?,
    categories: List<CategoryOption>,
    onLoad: (Long) -> Unit,
    onLoadNew: (Long) -> Unit,
    onClear: () -> Unit,
    onSave: (ScheduleBlock, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
) {
    LaunchedEffect(blockId, createEpochDay) {
        when {
            blockId != null -> onLoad(blockId)
            createEpochDay != null -> onLoadNew(createEpochDay)
        }
    }
    DisposableEffect(Unit) { onDispose(onClear) }

    if (blockId == null && createEpochDay == null) {
        Text("Actividad inválida", modifier = Modifier.padding(contentPadding).padding(24.dp))
        return
    }
    if (block == null || (blockId != null && block.id != blockId)) {
        Text("Preparando editor…", modifier = Modifier.padding(contentPadding).padding(24.dp))
        return
    }
    EditorForm(contentPadding, block, categories, onSave, onDelete)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorForm(
    contentPadding: PaddingValues,
    block: ScheduleBlock,
    categories: List<CategoryOption>,
    onSave: (ScheduleBlock, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val zone = remember(block.zoneId) { ZoneId.of(block.zoneId) }
    val isNew = block.id == 0L
    var title by remember(block.id) { mutableStateOf(block.title) }
    var date by remember(block.id) { mutableStateOf(block.start.atZone(zone).toLocalDate()) }
    var startTime by remember(block.id) { mutableStateOf(block.start.atZone(zone).toLocalTime()) }
    var endTime by remember(block.id) { mutableStateOf(block.end.atZone(zone).toLocalTime()) }
    var categoryId by remember(block.id) { mutableLongStateOf(block.categoryId) }
    var constraint by remember(block.id) { mutableStateOf(block.scheduleConstraint) }
    var requirement by remember(block.id) { mutableStateOf(block.completionRequirement) }
    var protection by remember(block.id) { mutableStateOf(block.protectionLevel) }
    var priority by remember(block.id) { mutableStateOf(block.priority) }
    var travel by remember(block.id) { mutableFloatStateOf(block.travelMinutesBefore.toFloat()) }
    var preparation by remember(block.id) { mutableFloatStateOf(block.preparationMinutesBefore.toFloat()) }
    var reminders by remember(block.id) { mutableStateOf(block.remindersEnabled) }
    var notes by remember(block.id) { mutableStateOf(block.notes) }
    var entireRoutine by remember(block.id) { mutableStateOf(false) }
    var error by remember(block.id) { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val selectedCategory = categories.firstOrNull { it.id == categoryId }
    val accent = selectedCategory?.let { Color(it.colorArgb.toInt()) } ?: Color(block.categoryColor.toInt())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 18.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                end = 18.dp,
                bottom = contentPadding.calculateBottomPadding() + 32.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = accent.copy(alpha = 0.14f)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                CategoryGlyph(categoryIcon(selectedCategory?.iconKey ?: "category"), accent)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(if (isNew) "Nueva actividad" else "Editando actividad", style = MaterialTheme.typography.labelLarge, color = accent)
                    Text(title.ifBlank { "Ponle un nombre" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; error = null },
            label = { Text("Nombre") },
            placeholder = { Text("Ej. Gimnasio, cena, tiempo personal") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        EditorSection("Cuándo") {
            EditorPickerRow(
                icon = Icons.Rounded.CalendarMonth,
                label = "Fecha",
                value = date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", editorLocale)).replaceFirstChar(Char::uppercase),
                enabled = !entireRoutine,
                onClick = { showDatePicker = true },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorPickerRow(Icons.Rounded.Schedule, "Empieza", startTime.format(DateTimeFormatter.ofPattern("HH:mm")), Modifier.weight(1f)) { showStartPicker = true }
                EditorPickerRow(Icons.Rounded.Timer, "Termina", endTime.format(DateTimeFormatter.ofPattern("HH:mm")), Modifier.weight(1f)) { showEndPicker = true }
            }
        }

        if (!isNew && block.routineId != null) {
            EditorSection("Alcance del cambio") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !entireRoutine, onClick = { entireRoutine = false }, label = { Text("Sólo esta vez") })
                    FilterChip(selected = entireRoutine, onClick = { entireRoutine = true }, label = { Text("Toda la rutina") })
                }
                Text(
                    if (entireRoutine) "Actualizaremos la hora y las propiedades de las próximas apariciones." else "Las demás semanas conservarán su horario.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        EditorSection("Categoría") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = categoryId == category.id,
                        onClick = { categoryId = category.id },
                        label = { Text(categoryLabel(category.name)) },
                        leadingIcon = { Icon(categoryIcon(category.iconKey), contentDescription = null) },
                    )
                }
            }
        }

        EditorSection("Cómo tratar este bloque") {
            Text("Horario", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = constraint == ScheduleConstraint.FIXED, onClick = { constraint = ScheduleConstraint.FIXED }, label = { Text("Fijo") })
                FilterChip(selected = constraint == ScheduleConstraint.MOVABLE, onClick = { constraint = ScheduleConstraint.MOVABLE }, label = { Text("Flexible") })
            }
            Text("Importancia", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = requirement == CompletionRequirement.REQUIRED, onClick = { requirement = CompletionRequirement.REQUIRED }, label = { Text("Necesario") })
                FilterChip(selected = requirement == CompletionRequirement.OPTIONAL, onClick = { requirement = CompletionRequirement.OPTIONAL }, label = { Text("Opcional") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = protection == ProtectionLevel.NORMAL, onClick = { protection = ProtectionLevel.NORMAL }, label = { Text("Normal") })
                FilterChip(selected = protection == ProtectionLevel.PROTECTED, onClick = { protection = ProtectionLevel.PROTECTED }, label = { Text("Proteger tiempo") })
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(Priority.entries) { item ->
                    FilterChip(selected = priority == item, onClick = { priority = item }, label = { Text(item.priorityLabel()) })
                }
            }
        }

        EditorSection("Logística") {
            SliderField(Icons.Rounded.Route, "Trayecto previo", travel, 0f..120f) { travel = it }
            SliderField(Icons.Rounded.Timer, "Preparación", preparation, 0f..60f) { preparation = it }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Recordatorios", fontWeight = FontWeight.SemiBold)
                    Text("Preparar, salir e iniciar", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = reminders, onCheckedChange = { reminders = it })
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notas") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                if (title.isBlank()) {
                    error = "Escribe un nombre para la actividad."
                    return@Button
                }
                val actualDate = if (entireRoutine) block.originalDate else date
                val start = actualDate.atTime(startTime).atZone(zone).toInstant()
                val endDate = if (!endTime.isAfter(startTime)) actualDate.plusDays(1) else actualDate
                val category = selectedCategory
                onSave(
                    block.copy(
                        title = title.trim(),
                        categoryId = category?.id ?: block.categoryId,
                        categoryName = category?.name ?: block.categoryName,
                        categoryColor = category?.colorArgb ?: block.categoryColor,
                        start = start,
                        end = endDate.atTime(endTime).atZone(zone).toInstant(),
                        originalDate = if (isNew) date else block.originalDate,
                        scheduleConstraint = constraint,
                        completionRequirement = requirement,
                        protectionLevel = protection,
                        priority = priority,
                        travelMinutesBefore = travel.roundToInt(),
                        preparationMinutesBefore = preparation.roundToInt(),
                        remindersEnabled = reminders,
                        notes = notes.trim(),
                    ),
                    entireRoutine,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (isNew) "Crear actividad" else "Guardar cambios") }

        if (!isNew) {
            TextButton(onClick = { confirmDelete = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Eliminar esta aparición")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    showDatePicker = false
                }) { Text("Elegir") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } },
        ) { DatePicker(state = pickerState) }
    }
    if (showStartPicker) {
        TimeDialog("Hora de inicio", startTime, { showStartPicker = false }) { startTime = it; showStartPicker = false }
    }
    if (showEndPicker) {
        TimeDialog("Hora de fin", endTime, { showEndPicker = false }) { endTime = it; showEndPicker = false }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
            title = { Text("¿Eliminar esta actividad?") },
            text = { Text("Sólo desaparecerá esta aparición; la rutina seguirá intacta.") },
            confirmButton = { TextButton(onClick = { onDelete(block.id) }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Conservar") } },
        )
    }
}

@Composable
private fun EditorSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun EditorPickerRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(9.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SliderField(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, fontWeight = FontWeight.SemiBold)
                Text("${value.roundToInt()} min", color = MaterialTheme.colorScheme.primary)
            }
            Slider(value = value, onValueChange = onValueChange, valueRange = range, steps = ((range.endInclusive - range.start) / 10).roundToInt() - 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(title: String, value: LocalTime, onDismiss: () -> Unit, onConfirm: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(initialHour = value.hour, initialMinute = value.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) { Text("Elegir") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

private fun Priority.priorityLabel(): String = when (this) {
    Priority.LOW -> "Baja"
    Priority.MEDIUM -> "Media"
    Priority.HIGH -> "Alta"
    Priority.CRITICAL -> "Crítica"
}
