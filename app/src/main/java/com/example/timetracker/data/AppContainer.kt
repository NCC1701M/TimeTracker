package com.example.timetracker.data

import android.content.Context

interface AppContainer {
    val eventsRepository: EventsRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val eventsRepository: EventsRepository by lazy {
        OfflineEventsRepository(AppDatabase.getDatabase(context).eventDao())
    }
}
