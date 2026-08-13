package com.helus.weeklytracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduledBlockStatus

fun categoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "work" -> Icons.Rounded.Work
    "directions_car" -> Icons.Rounded.DirectionsCar
    "bedtime" -> Icons.Rounded.Bedtime
    "fitness_center" -> Icons.Rounded.FitnessCenter
    "favorite" -> Icons.Rounded.Favorite
    "groups" -> Icons.Rounded.Groups
    "family_restroom" -> Icons.Rounded.FamilyRestroom
    "home" -> Icons.Rounded.Home
    "palette" -> Icons.Rounded.Palette
    "movie" -> Icons.Rounded.Movie
    "self_improvement" -> Icons.Rounded.SelfImprovement
    "restaurant" -> Icons.Rounded.Restaurant
    "school" -> Icons.Rounded.School
    "health_and_safety" -> Icons.Rounded.HealthAndSafety
    else -> Icons.Rounded.Category
}

fun categoryIconForName(name: String): ImageVector = categoryIcon(
    when (name) {
        "Work" -> "work"
        "Commute" -> "directions_car"
        "Sleep" -> "bedtime"
        "Gym" -> "fitness_center"
        "Partner" -> "favorite"
        "Friends" -> "groups"
        "Family" -> "family_restroom"
        "Home" -> "home"
        "Hobbies" -> "palette"
        "Entertainment" -> "movie"
        "Personal Time" -> "self_improvement"
        "Food" -> "restaurant"
        "Study" -> "school"
        "Health" -> "health_and_safety"
        else -> "category"
    },
)

fun categoryLabel(name: String): String = when (name) {
    "Work" -> "Trabajo"
    "Commute" -> "Traslado"
    "Sleep" -> "Sueño"
    "Gym" -> "Ejercicio"
    "Partner" -> "Pareja"
    "Friends" -> "Amigos"
    "Family" -> "Familia"
    "Home" -> "Casa"
    "Hobbies" -> "Hobbies"
    "Entertainment" -> "Entretenimiento"
    "Personal Time" -> "Tiempo personal"
    "Food" -> "Comida"
    "Study" -> "Estudio"
    "Health" -> "Salud"
    else -> name
}

@Composable
fun CategoryGlyph(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(42.dp),
        shape = CircleShape,
        color = color.copy(alpha = 0.15f),
        contentColor = color,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.padding(10.dp))
    }
}

@Composable
fun StatusPill(block: ScheduleBlock) {
    val text = when (block.status) {
        ScheduledBlockStatus.COMPLETED -> "Hecho"
        ScheduledBlockStatus.SKIPPED -> "Omitido"
        ScheduledBlockStatus.ACTIVE -> "Ahora"
        ScheduledBlockStatus.CANCELLED -> "Cancelado"
        ScheduledBlockStatus.PLANNED -> null
    } ?: return
    val color = when (block.status) {
        ScheduledBlockStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        ScheduledBlockStatus.ACTIVE -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(shape = CircleShape, color = color.copy(alpha = 0.14f), contentColor = color) {
        Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
    }
}

@Composable
fun SectionTitle(title: String, action: (@Composable () -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}
