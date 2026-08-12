package com.helus.weeklytracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF315E54),
    onPrimary = Color.White,
    secondary = Color(0xFF51645E),
    tertiary = Color(0xFF66587B),
    surface = Color(0xFFF7FAF7),
    surfaceVariant = Color(0xFFDCE5E0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9BD0C1),
    secondary = Color(0xFFB6CCC4),
    tertiary = Color(0xFFD0BFE8),
    surface = Color(0xFF101513),
    surfaceVariant = Color(0xFF3E4945),
)

@Composable
fun WeeklyTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
