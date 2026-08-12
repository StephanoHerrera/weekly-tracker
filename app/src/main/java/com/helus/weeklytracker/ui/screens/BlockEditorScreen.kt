package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.Priority
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduleConstraint
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun BlockEditorScreen(
    contentPadding: PaddingValues,
    blockId: Long?,
    block: ScheduleBlock?,
    onLoad: (Long) -> Unit,
    onClear: () -> Unit,
    onSave: (ScheduleBlock, Boolean) -> Unit,
) {
    LaunchedEffect(blockId) { if (blockId != null) onLoad(blockId) }
    DisposableEffect(Unit) { onDispose(onClear) }

    if (blockId == null) {
        Text("Invalid activity", modifier = Modifier.padding(contentPadding).padding(24.dp))
        return
    }
    if (block == null || block.id != blockId) {
        Text("Loading activity…", modifier = Modifier.padding(contentPadding).padding(24.dp))
        return
    }
    EditorForm(contentPadding = contentPadding, block = block, onSave = onSave)
}

@Composable
private fun EditorForm(
    contentPadding: PaddingValues,
    block: ScheduleBlock,
    onSave: (ScheduleBlock, Boolean) -> Unit,
) {
    val zone = remember(block.zoneId) { ZoneId.of(block.zoneId) }
    var title by remember(block.id) { mutableStateOf(block.title) }
    var dateText by remember(block.id) { mutableStateOf(block.start.atZone(zone).toLocalDate().toString()) }
    var startText by remember(block.id) { mutableStateOf(block.start.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var endText by remember(block.id) { mutableStateOf(block.end.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var constraint by remember(block.id) { mutableStateOf(block.scheduleConstraint) }
    var requirement by remember(block.id) { mutableStateOf(block.completionRequirement) }
    var protection by remember(block.id) { mutableStateOf(block.protectionLevel) }
    var priority by remember(block.id) { mutableStateOf(block.priority) }
    var travel by remember(block.id) { mutableStateOf(block.travelMinutesBefore.toString()) }
    var preparation by remember(block.id) { mutableStateOf(block.preparationMinutesBefore.toString()) }
    var reminders by remember(block.id) { mutableStateOf(block.remindersEnabled) }
    var entireRoutine by remember(block.id) { mutableStateOf(false) }
    var error by remember(block.id) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 20.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                end = 20.dp,
                bottom = contentPadding.calculateBottomPadding() + 32.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text("Date (YYYY-MM-DD)") },
            enabled = !entireRoutine,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = startText, onValueChange = { startText = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = endText, onValueChange = { endText = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
        }
        Text("Apply change", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !entireRoutine, onClick = { entireRoutine = false }, label = { Text("This occurrence") })
            FilterChip(selected = entireRoutine, onClick = { entireRoutine = true }, label = { Text("Entire routine") })
        }
        if (entireRoutine) Text("Date remains tied to each routine occurrence; time and scheduling properties update from this occurrence forward.", style = MaterialTheme.typography.bodySmall)

        Text("Scheduling", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = constraint == ScheduleConstraint.FIXED, onClick = { constraint = ScheduleConstraint.FIXED }, label = { Text("Fixed") })
            FilterChip(selected = constraint == ScheduleConstraint.MOVABLE, onClick = { constraint = ScheduleConstraint.MOVABLE }, label = { Text("Movable") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = requirement == CompletionRequirement.REQUIRED, onClick = { requirement = CompletionRequirement.REQUIRED }, label = { Text("Required") })
            FilterChip(selected = requirement == CompletionRequirement.OPTIONAL, onClick = { requirement = CompletionRequirement.OPTIONAL }, label = { Text("Optional") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = protection == ProtectionLevel.NORMAL, onClick = { protection = ProtectionLevel.NORMAL }, label = { Text("Normal") })
            FilterChip(selected = protection == ProtectionLevel.PROTECTED, onClick = { protection = ProtectionLevel.PROTECTED }, label = { Text("Protected") })
        }
        Text("Priority", style = MaterialTheme.typography.titleSmall)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Priority.entries.forEach { item ->
                FilterChip(selected = priority == item, onClick = { priority = item }, label = { Text(item.name.lowercase().replaceFirstChar(Char::uppercase)) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = travel,
                onValueChange = { travel = it.filter(Char::isDigit) },
                label = { Text("Travel min") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = preparation,
                onValueChange = { preparation = it.filter(Char::isDigit) },
                label = { Text("Prepare min") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Derive reminders from this activity")
            Checkbox(checked = reminders, onCheckedChange = { reminders = it })
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
                val startTime = runCatching { LocalTime.parse(startText) }.getOrNull()
                val endTime = runCatching { LocalTime.parse(endText) }.getOrNull()
                if (title.isBlank() || date == null || startTime == null || endTime == null) {
                    error = "Enter a title, ISO date, and times in HH:mm format."
                    return@Button
                }
                val actualDate = if (entireRoutine) block.originalDate else date
                val start = actualDate.atTime(startTime).atZone(zone).toInstant()
                val endDate = if (!endTime.isAfter(startTime)) actualDate.plusDays(1) else actualDate
                val end = endDate.atTime(endTime).atZone(zone).toInstant()
                onSave(
                    block.copy(
                        title = title.trim(),
                        start = start,
                        end = end,
                        scheduleConstraint = constraint,
                        completionRequirement = requirement,
                        protectionLevel = protection,
                        priority = priority,
                        travelMinutesBefore = travel.toIntOrNull() ?: 0,
                        preparationMinutesBefore = preparation.toIntOrNull() ?: 0,
                        remindersEnabled = reminders,
                    ),
                    entireRoutine,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save activity") }
    }
}
