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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    LaunchedEffect(Unit) { if (proposal == null) onGenerate(60) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            end = 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Work finishes one hour late", style = MaterialTheme.typography.headlineSmall)
            Text("Nothing changes until you accept the proposal.")
        }
        if (proposal == null) {
            item { Text("Calculating proposal…") }
        } else {
            item { Text("Current plan → Proposed plan", style = MaterialTheme.typography.titleMedium) }
            items(proposal.changes, key = { it.before.id }) { change ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(change.before.title, fontWeight = FontWeight.SemiBold)
                        Text("Before · ${change.before.timeRange()}")
                        Text(
                            if (change.type == ReplanningChangeType.SKIP) "Proposed · Skip (optional)" else "Proposed · ${change.after.timeRange()}",
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Impact", style = MaterialTheme.typography.titleMedium)
                    proposal.summary.forEach { Text("• $it") }
                }
            }
            if (proposal.requiresProtectedConfirmation) {
                item {
                    Text("Protected time is required for any further adjustment. It has not been used.", color = MaterialTheme.colorScheme.error)
                }
            }
            if (proposal.unresolved.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Needs review", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        proposal.unresolved.forEach { Text("• $it") }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f)) { Text("Keep current") }
                    Button(onClick = onAccept, enabled = proposal.canApply, modifier = Modifier.weight(1f)) { Text("Accept") }
                }
            }
        }
    }
}

