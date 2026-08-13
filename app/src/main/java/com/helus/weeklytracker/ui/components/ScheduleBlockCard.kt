package com.helus.weeklytracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.CompletionRequirement
import com.helus.weeklytracker.domain.ProtectionLevel
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduleConstraint
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun ScheduleBlockCard(
    block: ScheduleBlock,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val accent = Color(block.categoryColor.toInt())
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (block.protectionLevel == ProtectionLevel.PROTECTED) 2.dp else 1.dp,
            if (block.protectionLevel == ProtectionLevel.PROTECTED) accent else MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (compact) 0.dp else 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryGlyph(categoryIconForName(block.categoryName), accent)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        block.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(block)
                }
                Text(
                    "${block.timeRange()}  ·  ${categoryLabel(block.categoryName)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!compact) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (block.protectionLevel == ProtectionLevel.PROTECTED) Icons.Rounded.Lock else Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = accent,
                        )
                        val traits = buildList {
                            add(if (block.scheduleConstraint == ScheduleConstraint.FIXED) "Fijo" else "Flexible")
                            if (block.completionRequirement == CompletionRequirement.OPTIONAL) add("Opcional")
                            if (block.protectionLevel == ProtectionLevel.PROTECTED) add("Protegido")
                        }
                        Text(traits.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = accent)
                    }
                }
            }
        }
    }
}

fun ScheduleBlock.timeRange(): String {
    val zone = ZoneId.of(zoneId)
    return "${start.atZone(zone).format(timeFormatter)}–${end.atZone(zone).format(timeFormatter)}"
}
