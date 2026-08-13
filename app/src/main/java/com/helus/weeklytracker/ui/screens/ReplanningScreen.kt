package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.ReplanningChangeType
import com.helus.weeklytracker.domain.ReplanningProposal
import com.helus.weeklytracker.ui.components.timeRange

@Composable
fun ReplanningScreen(
    contentPadding: PaddingValues,
    proposal: ReplanningProposal?,
    onGenerate: (Long) -> Unit,
    onReject: () -> Unit,
    onAccept: () -> Unit,
) {
    var delay by remember { mutableLongStateOf(60) }
    LaunchedEffect(Unit) { if (proposal == null) onGenerate(delay) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            end = 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 30.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Text("Ajustemos el día", style = MaterialTheme.typography.headlineSmall)
                    Text("Nada cambia hasta que revises y aceptes la propuesta.")
                }
            }
        }
        item {
            Text("¿Cuánto se alargó el trabajo?", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30L, 60L, 90L).forEach { minutes ->
                    FilterChip(
                        selected = delay == minutes,
                        onClick = { delay = minutes; onGenerate(minutes) },
                        label = { Text("+$minutes min") },
                    )
                }
            }
        }
        if (proposal == null) {
            item { Text("Calculando una propuesta segura…") }
        } else {
            item { Text("Cambios propuestos", style = MaterialTheme.typography.titleLarge) }
            items(proposal.changes, key = { it.before.id }) { change ->
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(change.before.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlanTime("Antes", change.before.timeRange(), Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            PlanTime(
                                "Propuesto",
                                if (change.type == ReplanningChangeType.SKIP) "Omitir · opcional" else change.after.timeRange(),
                                Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(9.dp))
                            Text("Impacto", style = MaterialTheme.typography.titleMedium)
                        }
                        proposal.summary.forEach { Text("• $it") }
                    }
                }
            }
            if (proposal.requiresProtectedConfirmation) {
                item {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.errorContainer) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Lock, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("La única alternativa usaría tiempo protegido. No lo hemos tocado.")
                        }
                    }
                }
            }
            if (proposal.unresolved.isNotEmpty()) {
                item {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Necesita revisión", style = MaterialTheme.typography.titleMedium)
                            }
                            proposal.unresolved.forEach { Text("• $it") }
                        }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f)) { Text("Conservar plan") }
                    Button(onClick = onAccept, enabled = proposal.canApply, modifier = Modifier.weight(1f)) { Text("Aplicar cambios") }
                }
            }
        }
    }
}

@Composable
private fun PlanTime(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}
