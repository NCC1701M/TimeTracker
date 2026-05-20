package com.example.timetracker.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object EventList : Destination

    @Serializable
    data object AddEvent : Destination
}
