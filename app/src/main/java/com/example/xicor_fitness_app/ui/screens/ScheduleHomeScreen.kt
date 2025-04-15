package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.data.db.entities.Appointment
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleHomeScreen(
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel,
    clientId: Int
) {
    val context = LocalContext.current
    val clients by clientViewModel.clients.collectAsState()

    val selectedClient = clients.find { it.id == clientId }

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val appointmentsForDate = selectedClient
        ?.appointments
        ?.filter { it.date == selectedDate }
        ?: emptyList()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
        Text("View Appointments", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        // 👇 New Rectangular Date Picker Tab
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Selected Date: $selectedDate")
        }

        if (showDatePicker) {
            DatePickerDialog(onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        showDatePicker = false
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showDatePicker = false
                    }) {
                        Text("Cancel")
                    }
                }
            ) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = selectedDate
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                )
                DatePicker(
                    state = datePickerState
                )

                LaunchedEffect(datePickerState.selectedDateMillis) {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val newDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        if (newDate != selectedDate) {
                            selectedDate = newDate
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Appointments on $selectedDate", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (appointmentsForDate.isEmpty()) {
            Text("No appointments found.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn {
                items(appointmentsForDate) { appointment ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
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
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            val newDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
            if (newDate != selectedDate) {
                onDateChange(newDate)
            }
        }
    }

    DatePicker(state = datePickerState)
}
