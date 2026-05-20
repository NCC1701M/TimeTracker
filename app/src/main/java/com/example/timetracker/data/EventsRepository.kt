package com.example.timetracker.data

import kotlinx.coroutines.flow.Flow

interface EventsRepository {
    fun getAllEventsStream(): Flow<List<Event>>
    fun getEventStream(id: Int): Flow<Event?>
    suspend fun insertEvent(event: Event)
    suspend fun deleteEvent(event: Event)
    suspend fun updateEvent(event: Event)
}

class OfflineEventsRepository(private val eventDao: EventDao) : EventsRepository {
    override fun getAllEventsStream(): Flow<List<Event>> = eventDao.getAllEvents()
    override fun getEventStream(id: Int): Flow<Event?> = eventDao.getEventById(id)
    override suspend fun insertEvent(event: Event) {
        eventDao.insertEvent(event)
    }
    override suspend fun deleteEvent(event: Event) = eventDao.deleteEvent(event)
    override suspend fun updateEvent(event: Event) = eventDao.updateEvent(event)
}
