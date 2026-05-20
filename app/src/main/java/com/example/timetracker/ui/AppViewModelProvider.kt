package com.example.timetracker.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.timetracker.TimeTrackerApplication
import com.example.timetracker.ui.screens.EventViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            EventViewModel(timeTrackerApplication().container.eventsRepository)
        }
    }
}

fun CreationExtras.timeTrackerApplication(): TimeTrackerApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TimeTrackerApplication)
