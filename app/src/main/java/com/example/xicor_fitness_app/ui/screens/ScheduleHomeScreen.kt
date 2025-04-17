package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.clickable
import androidx.navigation.NavHostController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import android.util.Log
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.repository.WorkoutRepository
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModelFactory


import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


@Composable
fun ScheduleHomeScreen(
    calendarViewModel: CalendarViewModel = viewModel(),
    clientViewModel: ClientViewModel,
    navController: NavHostController
) {
    val calendarUIState by calendarViewModel.uiState.collectAsState()
    val appointmentsForDate = calendarViewModel.getAppointments()
    val clientList by clientViewModel.clients.collectAsState()

    val context = LocalContext.current.applicationContext
    val workoutDao = AppDatabase.getDatabase(context).workoutDao()
    val workoutRepository = WorkoutRepository(workoutDao)
    val workoutViewModel: WorkoutViewModel = viewModel(
        factory = WorkoutViewModelFactory(workoutRepository)
    )

    val scope = rememberCoroutineScope()


    // Sync client list into ViewModel
    LaunchedEffect(clientList, calendarUIState.selectedDate) {
        calendarViewModel.updateClientList(clientList)

        clientList.forEach { client ->
            Log.d("ClientLogger", "👤 Client ID: ${client.id}, Name: ${client.name}")

            // Launch coroutine to fetch workout sessions
            scope.launch {
                val sessions = workoutViewModel.sessions.value
                    .filter { it.clientId == client.id }

                if (sessions.isEmpty()) {
                    Log.d("ClientLogger", "📭 No workouts found for ${client.name}")
                } else {
                    sessions.forEach { session ->
                        Log.d(
                            "WorkoutLogger",
                            "💪 Workout for ${client.name}: ${session.exerciseName} for ${session.durationInSeconds}s on ${session.date}"
                        )
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Schedule Overview", style = MaterialTheme.typography.titleLarge)
        }

        item {
            CalendarDatePickerTab(
                selectedDate = calendarUIState.selectedDate,
                onDateSelected = { calendarViewModel.onDateSelected(it) }
            )
        }

        if (calendarUIState.dateSelected) {
            item {
                Text("Appointments on ${calendarUIState.selectedDate}", style = MaterialTheme.typography.titleMedium)
            }

            if (appointmentsForDate.isEmpty()) {
                item {
                    Text("No appointments found.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(appointmentsForDate) { appointment ->
                    val matchingClient = clientList.find { it.name == appointment.client }
                    val clientId = matchingClient?.id ?: -1
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val exString = URLEncoder.encode(
                                    appointment.exercises.joinToString(","),
                                    StandardCharsets.UTF_8.name()
                                )
                                navController.navigate(
                                    "scheduleInfo/${appointment.client}/${appointment.startTime}/${appointment.endTime}/$exString/$clientId"
                                )
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Client: ${appointment.client}", style = MaterialTheme.typography.titleMedium)
                            Text("Time: ${appointment.startTime} - ${appointment.endTime}")
                            Text("Exercises: ${appointment.exercises.joinToString()}")
                        }
                    }
                }
            }
        } else {
            item {
                Text("Please select a date.", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDatePickerTab(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    )

    OutlinedButton(
        onClick = { showDatePicker = true },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Text("Selected Date: $selectedDate")
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            onDateSelected(pickedDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
