package com.example.xicor_fitness_app.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xicor_fitness_app.data.db.entities.Client
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.viewmodel.CalendarUIState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.foundation.clickable
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun CalendarScreen(
    calendarViewModel: CalendarViewModel = viewModel(),
    clientViewModel: ClientViewModel
) {
    val calendarUIState by calendarViewModel.uiState.collectAsState()
    val appointmentsForDate = calendarViewModel.getAppointments()



    val clientList by clientViewModel.clients.collectAsState()

    LaunchedEffect(clientList) {
        calendarViewModel.updateClientList(clientList)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Appointment Calendar", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            item {
                Calendar(
                    selectedDate = calendarUIState.selectedDate,
                    onDateSelected = { calendarViewModel.onDateSelected(it) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }

            if (calendarUIState.dateSelected) {
                item {
                    Text("Appointments on ${calendarUIState.selectedDate}", style = MaterialTheme.typography.titleMedium)
                }

                items(appointmentsForDate) { appointment ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = appointment.client, style = MaterialTheme.typography.titleMedium)
                                Text(text = "Time: ${appointment.startTime} - ${appointment.endTime}")
                                Text(text = "Exercises: ${appointment.exercises.joinToString()}")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = { calendarViewModel.removeAppointment(appointment) },
                                modifier = Modifier.alignByBaseline()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }

                if (!calendarViewModel.beforeToday()) {
                    item {
                        Button(onClick = { calendarViewModel.dialogOn() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Set Appointment")
                        }
                    }
                }
            } else {
                item {
                    Text("Please select a date.", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        if (calendarUIState.showDialog) {
            SetAppointmentDialog(
                onDismiss = { calendarViewModel.dialogOff() },
                onConfirm = {
                    calendarViewModel.addAppointment()
                    calendarViewModel.dialogOff()
                },
                calendarViewModel = calendarViewModel,
                calendarUIState = calendarUIState,
                clientList = clientList
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Calendar(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val dateState = rememberDatePickerState()

    LaunchedEffect(dateState.selectedDateMillis) {
        dateState.selectedDateMillis?.let { millis ->
            val selected = Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            if (selected != selectedDate) {
                onDateSelected(selected)
            }
        }
    }

    DatePicker(state = dateState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetAppointmentDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    calendarViewModel: CalendarViewModel,
    calendarUIState: CalendarUIState,
    clientList: List<Client>
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    if (calendarUIState.showStartPicker) {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                calendarViewModel.updateStartTime(hour, minute)
                calendarViewModel.toggleStartPicker(false)
            },
            calendarViewModel.getHour(calendarUIState.startTime),
            calendarViewModel.getMinutes(calendarUIState.startTime),
            true
        ).apply {
            setOnCancelListener {
                calendarViewModel.toggleStartPicker(false)
            }
        }.show()
    }

    if (calendarUIState.showEndPicker) {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                calendarViewModel.updateEndTime(hour, minute)
                calendarViewModel.toggleEndPicker(false)
            },
            calendarViewModel.getHour(calendarUIState.endTime),
            calendarViewModel.getMinutes(calendarUIState.endTime),
            true
        ).apply {
            setOnCancelListener {
                calendarViewModel.toggleStartPicker(false)
            }
        }.show()
    }

    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SnackbarHost(hostState = snackbarHostState)
                }

                item {
                    Text("New Appointment", style = MaterialTheme.typography.titleMedium)
                }

                // Client dropdown
                item {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = calendarUIState.selectedClient?.name ?: "Select Client",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Client") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            clientList.forEach { client ->
                                DropdownMenuItem(
                                    text = { Text(client.name) },
                                    onClick = {
                                        calendarViewModel.selectClient(client)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Time buttons
                item {
                    Button(
                        onClick = { calendarViewModel.toggleStartPicker(true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Time: ${calendarUIState.startTime}")
                    }
                }

                item {
                    Button(
                        onClick = { calendarViewModel.toggleEndPicker(true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("End Time: ${calendarUIState.endTime}")
                    }
                }

                // Exercise selection label
                item {
                    Text("Select Exercises", style = MaterialTheme.typography.labelLarge)
                }

                // Exercises as multiple items
                items(calendarUIState.availableExercises) { exercise ->
                    val isSelected = calendarUIState.exerciseList.contains(exercise)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected) {
                                    val index = calendarUIState.exerciseList.indexOf(exercise)
                                    if (index != -1) calendarViewModel.removeExercise(index)
                                } else {
                                    calendarViewModel.addExercise(exercise)
                                }
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = {
                                if (isSelected) {
                                    val index = calendarUIState.exerciseList.indexOf(exercise)
                                    if (index != -1) calendarViewModel.removeExercise(index)
                                } else {
                                    calendarViewModel.addExercise(exercise)
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(exercise, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // Action buttons
                item {
                    Row {
                        Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val start = calendarViewModel.getHour(calendarUIState.startTime) * 60 +
                                        calendarViewModel.getMinutes(calendarUIState.startTime)
                                val end = calendarViewModel.getHour(calendarUIState.endTime) * 60 +
                                        calendarViewModel.getMinutes(calendarUIState.endTime)

                                when {
                                    calendarUIState.selectedClient == null -> {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Please select a client.")
                                        }
                                    }

                                    calendarViewModel.beforeNow() -> {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Cannot set appointments in the past.")
                                        }
                                    }

                                    start >= end -> {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Start time must be before end time.")
                                        }
                                    }

                                    calendarUIState.exerciseList.isEmpty() -> {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Please select at least one exercise.")
                                        }
                                    }

                                    else -> {
                                        onConfirm()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

}
