package com.example.timetracker.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.timetracker.TimeTrackerApplication
import com.example.timetracker.ui.theme.TimeTrackerTheme
import kotlinx.coroutines.launch

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    companion object {
        private const val TAG = "WidgetConfigActivity"
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the result to CANCELED. This will cause the widget host to cancel
        // out of the widget placement if the user presses the back button.
        setResult(RESULT_CANCELED)

        // Find the widget id from the intent.
        val intent = intent
        val extras = intent.extras
        if (extras != null) {
            appWidgetId = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
            )
        }

        Log.d(TAG, "onCreate: appWidgetId = $appWidgetId")

        // If this activity was started with an invalid widget ID, finish with an error.
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            Log.e(TAG, "Invalid appWidgetId")
            finish()
            return
        }

        setContent {
            TimeTrackerTheme {
                val repository = (application as TimeTrackerApplication).container.eventsRepository
                val events by repository.getAllEventsStream().collectAsState(initial = emptyList())
                val scope = rememberCoroutineScope()

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("Ereignis für Widget wählen") },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                ) { innerPadding ->
                    if (events.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Text("Keine Ereignisse vorhanden.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(events) { event ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch {
                                                try {
                                                    val manager = GlanceAppWidgetManager(this@WidgetConfigActivity)
                                                    // Standard way to get GlanceId from appWidgetId
                                                    val glanceId = manager.getGlanceIdBy(appWidgetId)
                                                    
                                                    Log.d(TAG, "Saving eventId ${event.id} for appWidgetId $appWidgetId (glanceId: $glanceId)")
                                                    
                                                    // Use the explicit state definition and ID
                                                    updateAppWidgetState(
                                                        context = this@WidgetConfigActivity,
                                                        definition = PreferencesGlanceStateDefinition,
                                                        glanceId = glanceId
                                                    ) { prefs ->
                                                        val mutablePrefs = prefs.toMutablePreferences()
                                                        mutablePrefs[TimeTrackerWidget.EVENT_ID_KEY] = event.id
                                                        mutablePrefs
                                                    }
                                                    
                                                    // Verification read
                                                    val verifyPrefs = getAppWidgetState(
                                                        context = this@WidgetConfigActivity,
                                                        definition = PreferencesGlanceStateDefinition,
                                                        glanceId = glanceId
                                                    )
                                                    Log.d(TAG, "Persistence verified. eventId in DataStore: ${verifyPrefs[TimeTrackerWidget.EVENT_ID_KEY]}")

                                                    // Explicitly trigger update for THIS widget
                                                    TimeTrackerWidget().update(this@WidgetConfigActivity, glanceId)
                                                    
                                                    val resultValue = Intent().apply {
                                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                                    }
                                                    setResult(RESULT_OK, resultValue)
                                                    finish()
                                                } catch (e: Exception) {
                                                    Log.e(TAG, "Error in configuration flow", e)
                                                    setResult(RESULT_CANCELED)
                                                    finish()
                                                }
                                            }
                                        }
                                ) {
                                    Text(
                                        text = event.label,
                                        modifier = Modifier.padding(16.dp),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
