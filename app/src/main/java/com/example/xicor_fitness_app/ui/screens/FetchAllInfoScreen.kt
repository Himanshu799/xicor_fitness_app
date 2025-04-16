package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel


@Composable
fun FetchAllInfoScreen(
    clientId: Int,
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel
) {
    val clientList by clientViewModel.clients.collectAsState()
    val workoutSessions by workoutViewModel.getSessionsForClient(clientId).collectAsState(initial = emptyList())
    val client = clientList.find { it.id == clientId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Full Client Data", style = MaterialTheme.typography.headlineSmall)

        client?.let {
            Text("Name: ${it.name}")
            Text("Age: ${it.age}")
            Text("Email: ${it.email}")
            Text("Phone: ${it.phone}")
            Text("Goal: ${it.goal}")
            Text("Fitness Level: ${it.fitnessLevel}")
            Text("Weight: ${it.weight} kg")
            Text("Height: ${it.height} cm")
            Text("Address: ${it.address}")
            Text("Date Joined: ${it.dateJoined}")
            Text("Medical History: ${it.history}")
        } ?: Text("Client not found.")

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        Text("Workout History", style = MaterialTheme.typography.titleMedium)

        if (workoutSessions.isEmpty()) {
            Text("No workouts recorded.")
        } else {
            workoutSessions.forEach { session ->
                Text("•${session.exerciseDoneTrue} ${session.exerciseName} - ${session.durationInSeconds}s on ${session.date}")
            }
        }
    }
}
