package com.example.xicor_fitness_app.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xicor_fitness_app.data.db.entities.Client
import com.example.xicor_fitness_app.viewmodel.CalendarViewModelFactory
import com.example.xicor_fitness_app.viewmodel.CalendarUIState
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun CalendarScreen(
    calendarViewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory.Factory),
    ) {
    val calendarUIState by calendarViewModel.uiState.collectAsState()
    val appointmentsForDate = calendarViewModel.getAppointments()

    val datePickerState = calendarViewModel.provideDatePickerState(calendarUIState.selectedDate)

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            calendarViewModel.onDateMillisSelected(millis)
        }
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
                DatePicker(state = datePickerState)
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (calendarUIState.dateSelected) {
                item {
                    Text(
                        "Appointments on ${calendarUIState.selectedDate}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(appointmentsForDate) { appointment ->
                    Card (
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                calendarViewModel.onAppointmentClick(appointment)
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = appointment.client,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Time: ${appointment.startTime} - ${appointment.endTime}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Exercises: ${appointment.exercises.joinToString()}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (calendarViewModel.isFutureAppointment(appointment)) {
                                Button(
                                    onClick = {
                                        calendarViewModel.confirmDelete(appointment)
                                    },
                                    modifier = Modifier.alignByBaseline()
                                ) {
                                    Icon(Icons.Default.Delete, "Delete")
                                }
                            }
                        }
                    }
                }
                if (!calendarViewModel.beforeToday()) {
                    item {
                        Button(
                            onClick = { calendarViewModel.dialogOn() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Set Appointment")
                        }
                    }
                }
            } else {
                item {
                    Text(
                        "Please select a date.",
                        style = MaterialTheme.typography.titleMedium
                    )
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
                clientList = calendarUIState.availableClients
            )
        }

        if (calendarUIState.showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { calendarViewModel.dismissDeleteDialog() },
                title = { Text("Confirm Delete") },
                text = { Text("Are you sure you want to delete this appointment?") },
                confirmButton = {
                    Button(onClick = { calendarViewModel.deleteConfirmed() }) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    Button(onClick = { calendarViewModel.dismissDeleteDialog() }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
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

    if (calendarUIState.showStartPicker) {
        TimePickerDialog(
            context,
            { _, hour: Int, minute: Int ->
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
            { _, hour: Int, minute: Int ->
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
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text("New Appointment", style = MaterialTheme.typography.titleMedium)

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = calendarUIState.expanded,
                    onExpandedChange = { calendarViewModel.toggleExpanded(!calendarUIState.expanded) }
                ) {
                    OutlinedTextField(
                        value = calendarUIState.clientQuery,
                        onValueChange = { calendarViewModel.onClientQueryChange(it) },
                        label = { Text("Client Name") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = calendarUIState.expanded)
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            .fillMaxWidth()
                    )

                    val filteredClients = clientList.filter {
                        it.name.contains(calendarUIState.clientQuery, ignoreCase = true)
                    }

                    ExposedDropdownMenu(
                        expanded = calendarUIState.expanded && filteredClients.isNotEmpty(),
                        onDismissRequest = { calendarViewModel.toggleExpanded(false) }
                    ) {
                        filteredClients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text(client.name) },
                                onClick = { calendarViewModel.selectClient(client) }
                            )
                        }
                    }
                }

                Button(
                    onClick = { calendarViewModel.toggleStartPicker(true) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Start Time: ${calendarUIState.startTime}")
                }

                Button(
                    onClick = { calendarViewModel.toggleEndPicker(true) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("End Time: ${calendarUIState.endTime}")
                }

                ExposedDropdownMenuBox(
                    expanded = calendarUIState.exerciseExpanded && calendarUIState.availableExercises.isNotEmpty(),
                    onExpandedChange = { expanded ->
                        calendarViewModel.toggleExerciseExpanded(expanded)
                    }
                ) {
                    OutlinedTextField(
                        value = calendarUIState.exercise,
                        onValueChange = { calendarViewModel.exerciseChange(it) },
                        label = { Text("Add Exercise") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(calendarUIState.exerciseExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        modifier = Modifier.heightIn(max = 200.dp),
                        expanded = calendarUIState.exerciseExpanded && calendarUIState.availableExercises.isNotEmpty(),
                        onDismissRequest = { calendarViewModel.toggleExerciseExpanded(false) }
                    ) {
                        calendarUIState.availableExercises.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion) },
                                onClick = {
                                    calendarViewModel.selectExercise(suggestion)
                                    calendarViewModel.addExercise()
                                }
                            )
                        }
                    }
                }


                LazyColumn {
                    itemsIndexed(calendarUIState.exerciseList) { index, exercise ->
                        Card (
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exercise,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(
                                    onClick = {
                                        calendarViewModel.removeExercise(index)
                                    },
                                    modifier = Modifier.alignByBaseline()
                                ) {
                                    Icon(Icons.Default.Delete, "Delete")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row {
                    Button(onClick = { onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
