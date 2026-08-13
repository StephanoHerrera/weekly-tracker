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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
            .verticalScroll(rememberScrollState())
            .padding(
                start = 18.dp,
                top = contentPadding.calculateTopPadding() + 18.dp,
                end = 18.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
        Text("Preferencias que cuidan tu descanso y hacen ejecutable el plan.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        SettingsCard(Icons.Rounded.Bedtime, "Sueño") {
            SettingLine("Hora objetivo", "23:30")
            SettingLine("Despertar", "06:30")
            SettingLine("Mínimo aceptable", "6 h 30 min")
        }
        SettingsCard(Icons.Rounded.Notifications, "Recordatorios") {
            Text("Recibe avisos para prepararte, salir o iniciar una actividad. Siempre se derivan de tu agenda.")
            if (notificationsGranted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Notificaciones activas", color = MaterialTheme.colorScheme.primary)
                }
            } else {
                Button(onClick = onRequestNotifications) { Text("Activar notificaciones") }
            }
        }
        SettingsCard(Icons.Rounded.DarkMode, "Apariencia") {
            SettingLine("Tema", "Según el sistema")
            Text("La interfaz conserva contraste y jerarquía tanto en modo claro como oscuro.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingsCard(Icons.Rounded.PrivacyTip, "Privacidad") {
            Text("Tu rutina permanece en este dispositivo. Sin cuenta, nube, analítica ni permiso de ubicación.")
        }
    }
}

@Composable
private fun SettingsCard(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
                    Icon(icon, contentDescription = null, modifier = Modifier.padding(9.dp))
                }
                Spacer(Modifier.width(11.dp))
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            content()
        }
    }
}

@Composable
private fun SettingLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
