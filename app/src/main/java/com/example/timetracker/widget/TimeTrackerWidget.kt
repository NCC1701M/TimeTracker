package com.example.timetracker.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.timetracker.MainActivity
import com.example.timetracker.TimeTrackerApplication
import com.example.timetracker.data.Event
import com.example.timetracker.util.calculateTimeDifference
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

class TimeTrackerWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    companion object {
        private const val TAG = "TimeTrackerWidget"
        val EVENT_ID_KEY = intPreferencesKey("event_id")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        Log.d(TAG, "provideGlance: Session started for id: $id")
        val repository = (context.applicationContext as TimeTrackerApplication).container.eventsRepository
        
        provideContent {
            val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
            val eventId = prefs[EVENT_ID_KEY] ?: -1
            Log.d(TAG, "provideContent: eventId = $eventId")
            
            val event by produceState<Event?>(initialValue = null, eventId) {
                if (eventId != -1) {
                    repository.getEventStream(eventId).collectLatest {
                        Log.d(TAG, "produceState: Received event: ${it?.label}")
                        value = it
                    }
                } else {
                    value = null
                }
            }

            GlanceTheme {
                val backgroundColor = GlanceTheme.colors.background.getColor(androidx.glance.LocalContext.current)
                val translucentBackground = backgroundColor.copy(alpha = 0.75f)

                Box(
                    modifier = GlanceModifier.fillMaxSize()
                        .background(translucentBackground)
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        eventId == -1 -> {
                            Text(
                                text = "Ereignis wählen", 
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        event == null -> {
                            Text(
                                text = "Laden...", 
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 14.sp
                                )
                            )
                        }
                        else -> {
                            WidgetContent(event!!)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun WidgetContent(event: Event) {
        val diff = calculateTimeDifference(event, System.currentTimeMillis())
        
        Column(
            modifier = GlanceModifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = GlanceModifier.defaultWeight())
                
                if (event.showYears) {
                    TimeUnitColumn(diff.years, "Jahre")
                }
                if (event.showMonths) {
                    TimeUnitColumn(diff.months, "Monate")
                }
                if (event.showDays) {
                    TimeUnitColumn(diff.days, "Tage")
                }
                if (event.showHours) {
                    TimeUnitColumn(diff.hours, "Stunden")
                }
                if (event.showMinutes) {
                    TimeUnitColumn(diff.minutes, "Minuten")
                }
                
                Spacer(modifier = GlanceModifier.defaultWeight())
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            val prefix = if (diff.isPast) "seit " else "bis "
            Text(
                text = "$prefix ${event.label}",
                style = TextStyle(
                    fontSize = 14.sp, 
                    fontWeight = FontWeight.Normal,
                    color = GlanceTheme.colors.onSurface
                )
            )
        }
    }

    @Composable
    private fun TimeUnitColumn(value: Long, label: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = GlanceModifier.padding(horizontal = 4.dp)) {
            Text(
                text = String.format(Locale.getDefault(), "%02d", value),
                style = TextStyle(
                    fontSize = 24.sp, 
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.onSurface
                )
            )
            Text(
                text = label, 
                style = TextStyle(
                    fontSize = 10.sp,
                    color = GlanceTheme.colors.onSurfaceVariant
                )
            )
        }
    }
}
