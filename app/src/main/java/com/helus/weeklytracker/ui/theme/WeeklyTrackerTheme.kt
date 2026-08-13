package com.helus.weeklytracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172321)
private val Teal = Color(0xFF146B64)
private val Apricot = Color(0xFFF1A45B)
private val Violet = Color(0xFF7067A8)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2F1EB),
    onPrimaryContainer = Color(0xFF0B3935),
    secondary = Color(0xFF9B5C23),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE2C4),
    onSecondaryContainer = Color(0xFF4C2A0B),
    tertiary = Violet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE9E4FF),
    onTertiaryContainer = Color(0xFF302B58),
    background = Color(0xFFF7F5F0),
    onBackground = Ink,
    surface = Color(0xFFFFFCF7),
    onSurface = Ink,
    surfaceVariant = Color(0xFFE9E5DD),
    onSurfaceVariant = Color(0xFF5B625F),
    outline = Color(0xFF7B817E),
    outlineVariant = Color(0xFFD2CEC6),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFDAD4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF73D8CC),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF0C4F49),
    onPrimaryContainer = Color(0xFFA8F2E9),
    secondary = Color(0xFFFFB873),
    onSecondary = Color(0xFF512B07),
    secondaryContainer = Color(0xFF6E3D12),
    onSecondaryContainer = Color(0xFFFFDCC0),
    tertiary = Color(0xFFCBC3FF),
    onTertiary = Color(0xFF36305F),
    tertiaryContainer = Color(0xFF4D4778),
    onTertiaryContainer = Color(0xFFE9E4FF),
    background = Color(0xFF101513),
    onBackground = Color(0xFFE8ECE8),
    surface = Color(0xFF161C1A),
    onSurface = Color(0xFFE8ECE8),
    surfaceVariant = Color(0xFF3F4744),
    onSurfaceVariant = Color(0xFFC0C8C4),
    outline = Color(0xFF8A928E),
    outlineVariant = Color(0xFF3F4744),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF8C1D18),
)

private val WeeklyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val WeeklyTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 42.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 31.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun WeeklyTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = WeeklyTypography,
        shapes = WeeklyShapes,
        content = content,
    )
}

val WeeklyApricot = Apricot
