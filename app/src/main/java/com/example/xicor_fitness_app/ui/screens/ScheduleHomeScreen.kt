package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel
import com.example.xicor_fitness_app.viewmodel.CalendarViewModelFactory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun ScheduleHomeScreen(
    calendarViewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory.Factory),
    workoutViewModel: WorkoutViewModel,
    navController: NavController
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Today's Schedule", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(calendarViewModel.fetchAppointmentsForToday()) { appointment ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            // Navigate to the ExerciseDetailScreen with the selected appointment's exercises
                            navController.navigate(
                                "exercise_detail_screen/${
                                    appointment.exercises.joinToString(
                                        ","
                                    )
                                }"
                            )
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(appointment.client, style = MaterialTheme.typography.titleLarge)
                        Text("Time: ${appointment.startTime} - ${appointment.endTime}")
                        Text("Exercises: ${appointment.exercises.joinToString()}")
                    }
                }
            }
        }
    }
}
