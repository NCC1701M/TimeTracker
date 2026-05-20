package com.example.timetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val label: String,
    val targetDateTime: Long,
    val showYears: Boolean = false,
    val showMonths: Boolean = false,
    val showDays: Boolean = true,
    val showHours: Boolean = true,
    val showMinutes: Boolean = true
)
