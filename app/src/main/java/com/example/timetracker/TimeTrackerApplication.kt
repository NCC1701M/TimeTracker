package com.example.timetracker

import android.app.Application
import com.example.timetracker.data.AppContainer
import com.example.timetracker.data.AppDataContainer

class TimeTrackerApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}
