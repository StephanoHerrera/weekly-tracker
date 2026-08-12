package com.helus.weeklytracker

import android.app.Application
import com.helus.weeklytracker.data.AppContainer

class WeeklyTrackerApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this).also { it.start() }
    }
}

