package com.helus.weeklytracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    notificationsGranted: Boolean,
    onRequestNotifications: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Sleep", style = MaterialTheme.typography.titleLarge)
        Text("Bedtime target · 23:30")
        Text("Wake target · 06:30")
        Text("Minimum acceptable sleep · 6 h 30 min")
        Text("Reminders", style = MaterialTheme.typography.titleLarge)
        Text("Weekly Tracker can notify you when it is time to prepare, leave, or start a scheduled block. Reminders are derived from your saved schedule.")
        if (notificationsGranted) {
            Text("Notifications enabled", color = MaterialTheme.colorScheme.primary)
        } else {
            Button(onClick = onRequestNotifications) { Text("Enable notifications") }
        }
        Text("Privacy", style = MaterialTheme.typography.titleLarge)
        Text("Your routine is stored locally. No account, cloud service, analytics, or location permission is used.")
        Text("Appearance", style = MaterialTheme.typography.titleLarge)
        Text("Weekly Tracker follows the system light or dark theme.")
    }
}
