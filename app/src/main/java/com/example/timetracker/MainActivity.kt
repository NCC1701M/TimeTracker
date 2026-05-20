package com.example.timetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.timetracker.ui.AppViewModelProvider
import com.example.timetracker.ui.Destination
import com.example.timetracker.ui.screens.AddEventScreen
import com.example.timetracker.ui.screens.EventListScreen
import com.example.timetracker.ui.theme.TimeTrackerTheme

class MainActivity : ComponentActivity() {
    @Suppress("UNCHECKED_CAST")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimeTrackerTheme {
                val backStack = rememberNavBackStack(Destination.EventList) as NavBackStack<Destination>
                
                NavDisplay(
                    backStack = backStack,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    entryDecorators = listOf(
                        rememberViewModelStoreNavEntryDecorator()
                    ),
                    entryProvider = entryProvider {
                        entry<Destination.EventList> {
                            EventListScreen(
                                onAddEventClick = { backStack.add(Destination.AddEvent) },
                                viewModel = viewModel(factory = AppViewModelProvider.Factory)
                            )
                        }
                        entry<Destination.AddEvent> {
                            AddEventScreen(
                                onBack = { backStack.removeAt(backStack.lastIndex) },
                                viewModel = viewModel(factory = AppViewModelProvider.Factory)
                            )
                        }
                    }
                )
            }
        }
    }
}
