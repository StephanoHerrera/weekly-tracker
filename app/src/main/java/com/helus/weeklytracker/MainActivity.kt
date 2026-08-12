package com.helus.weeklytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.helus.weeklytracker.ui.ScheduleViewModel
import com.helus.weeklytracker.ui.WeeklyTrackerApp
import com.helus.weeklytracker.ui.theme.WeeklyTrackerTheme

class MainActivity : ComponentActivity() {
    private val scheduleViewModel: ScheduleViewModel by viewModels {
        val app = application as WeeklyTrackerApplication
        ScheduleViewModel.factory(app.container.scheduleRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeeklyTrackerTheme {
                WeeklyTrackerApp(scheduleViewModel)
            }
        }
    }
}
