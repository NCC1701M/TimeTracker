package com.example.timetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.timetracker.data.Event
import com.example.timetracker.ui.theme.TimeTrackerTheme
import com.example.timetracker.util.calculateTimeDifference
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    onAddEventClick: () -> Unit,
    viewModel: EventViewModel
) {
    val events by viewModel.events.collectAsState()
    val currentTime by viewModel.currentTime.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TimeTracker") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddEventClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Event")
            }
        }
    ) { innerPadding ->
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Keine Ereignisse. Füge eins hinzu!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(events, key = { it.id }) { event ->
                    val scope = rememberCoroutineScope()
                    EventItem(
                        event = event,
                        currentTime = currentTime,
                        onDelete = {
                            scope.launch {
                                viewModel.deleteEvent(event)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EventItem(
    event: Event,
    currentTime: Long,
    onDelete: () -> Unit
) {
    val diff = calculateTimeDifference(event, currentTime)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Löschen",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    if (event.showYears && (diff.years > 0)) {
                        TimeUnitColumn(diff.years, "Jahre")
                    }
                    if (event.showMonths && (diff.months > 0)) {
                        TimeUnitColumn(diff.months, "Monate")
                    }
                    if (event.showDays && (diff.days > 0 || (!event.showYears && !event.showMonths))) {
                        TimeUnitColumn(diff.days, "Tage")
                    }
                    if (event.showHours) {
                        TimeUnitColumn(diff.hours, "Stunden")
                    }
                    if (event.showMinutes) {
                        TimeUnitColumn(diff.minutes, "Minuten")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val prefix = if (diff.isPast) "seit " else "bis "
                Text(
                    text = "$prefix ${event.label}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun TimeUnitColumn(value: Long, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 12.dp)
    ) {
        Text(
            text = String.format(Locale.getDefault(), "%02d", value),
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Light,
                fontSize = 48.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun EventItemPreview() {
    TimeTrackerTheme {
        EventItem(
            event = Event(
                label = "Mein Ereignis",
                targetDateTime = System.currentTimeMillis() + 11520000000L, // ~133 days
                showDays = true,
                showHours = true,
                showMinutes = true
            ),
            currentTime = System.currentTimeMillis(),
            onDelete = {}
        )
    }
}
