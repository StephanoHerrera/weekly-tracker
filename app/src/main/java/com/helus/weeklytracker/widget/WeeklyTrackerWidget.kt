package com.helus.weeklytracker.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceTheme
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.helus.weeklytracker.MainActivity
import com.helus.weeklytracker.WeeklyTrackerApplication
import com.helus.weeklytracker.domain.WidgetState
import com.helus.weeklytracker.domain.WidgetStateCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class WeeklyTrackerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as WeeklyTrackerApplication
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val blocks = app.container.scheduleRepository.getBetween(
            today.atStartOfDay(zone).toInstant(),
            today.plusDays(1).atStartOfDay(zone).toInstant(),
        )
        val state = WidgetStateCalculator().calculate(blocks, Instant.now())
        provideContent {
            GlanceTheme {
                WeeklyTrackerWidgetContent(context, state)
            }
        }
    }
}

class WeeklyTrackerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeeklyTrackerWidget()
}

@Composable
private fun WeeklyTrackerWidgetContent(context: Context, state: WidgetState) {
    val background = if (state.hasConflict) GlanceTheme.colors.errorContainer else GlanceTheme.colors.widgetBackground
    val foreground = if (state.hasConflict) GlanceTheme.colors.onErrorContainer else GlanceTheme.colors.onSurface
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(background)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
            .padding(16.dp),
    ) {
        Text(state.headline, style = TextStyle(color = foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold))
        Spacer(GlanceModifier.height(4.dp))
        Text(state.detail, style = TextStyle(color = foreground, fontSize = 14.sp))
        state.nextLine?.let {
            Spacer(GlanceModifier.height(8.dp))
            Text(it, style = TextStyle(color = foreground, fontSize = 13.sp))
        }
    }
}
