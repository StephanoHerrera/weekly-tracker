package com.helus.weeklytracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduleConstraint
import com.helus.weeklytracker.domain.ScheduledBlockStatus
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun ScheduleBlockCard(
    block: ScheduleBlock,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(block.categoryColor.toInt())
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.16f)),
        border = if (block.protectionLevel == ProtectionLevel.PROTECTED) {
            BorderStroke(2.dp, accent)
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(block.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(block.timeRange(), style = MaterialTheme.typography.labelLarge)
            }
            Text(block.categoryName, style = MaterialTheme.typography.bodySmall)
            val markers = buildList {
                add(if (block.scheduleConstraint == ScheduleConstraint.FIXED) "Fixed" else "Movable")
                if (block.completionRequirement == CompletionRequirement.OPTIONAL) add("Optional")
                if (block.protectionLevel == ProtectionLevel.PROTECTED) add("Protected")
                add(block.priority.name.lowercase().replaceFirstChar(Char::uppercase))
                if (block.status != ScheduledBlockStatus.PLANNED) add(block.status.name.lowercase())
            }
            Text(markers.joinToString(" · "), style = MaterialTheme.typography.labelMedium)
        }
    }
}

fun ScheduleBlock.timeRange(): String {
    val zone = ZoneId.of(zoneId)
    return "${start.atZone(zone).format(timeFormatter)}–${end.atZone(zone).format(timeFormatter)}"
}

