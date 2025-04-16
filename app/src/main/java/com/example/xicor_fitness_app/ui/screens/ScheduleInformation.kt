package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun ScheduleInformation(
    clientName: String,
    startTime: String,
    endTime: String,
    exercises: List<String>,
    clientId: Int,
    navController: NavHostController
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Appointment Details", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        Text("Client: $clientName", style = MaterialTheme.typography.titleMedium)
        Text("Start Time: $startTime", style = MaterialTheme.typography.bodyLarge)
        Text("End Time: $endTime", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(24.dp))
        Text("Exercises", style = MaterialTheme.typography.titleMedium)

        if (exercises.isEmpty()) {
            Text("No exercises selected.", style = MaterialTheme.typography.bodyMedium)
        } else {
            exercises.forEach { exercise ->
                val encodedExercise = URLEncoder.encode(exercise, StandardCharsets.UTF_8.name())
                OutlinedButton(
                    onClick = {
                        navController.navigate("exerciseDetail/$encodedExercise/$clientId/$clientName/$startTime/$endTime")

                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(exercise)
                }
            }
        }
    }
}
