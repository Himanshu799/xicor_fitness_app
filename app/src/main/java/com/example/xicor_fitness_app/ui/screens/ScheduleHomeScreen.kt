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


@Composable
fun ScheduleHomeScreen(
    calendarViewModel: CalendarViewModel = viewModel(),
    clientViewModel: ClientViewModel,
    navController: NavHostController
) {
    val calendarUIState by calendarViewModel.uiState.collectAsState()
    val appointmentsForDate = calendarViewModel.getAppointments()
    val clientList by clientViewModel.clients.collectAsState()


    // Sync client list into ViewModel
    LaunchedEffect(clientList) {
        calendarViewModel.updateClientList(clientList)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Schedule Overview", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        CalendarDatePickerTab(
            selectedDate = calendarUIState.selectedDate,
            onDateSelected = { calendarViewModel.onDateSelected(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (calendarUIState.dateSelected) {
            Text("Appointments on ${calendarUIState.selectedDate}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (appointmentsForDate.isEmpty()) {
                Text("No appointments found.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(appointmentsForDate) { appointment ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    val exString = URLEncoder.encode(appointment.exercises.joinToString(","), StandardCharsets.UTF_8.name())
                                    navController.navigate(
                                        "scheduleInfo/${appointment.client}/${appointment.startTime}/${appointment.endTime}/$exString"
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
            }
        } else {
            Text("Please select a date.", style = MaterialTheme.typography.titleMedium)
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
