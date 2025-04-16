package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import kotlinx.coroutines.launch

@Composable
fun ScheduleInformation(
    clientName: String,
    startTime: String,
    endTime: String,
    exercises: List<String>,
    clientId: Int,
    navController: NavHostController,
    workoutViewModel: WorkoutViewModel
) {
    val completedExercises = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()


    // Load completed exercises
    LaunchedEffect(clientId) {
        val result = workoutViewModel.getCompletedExerciseNames(clientId)
        completedExercises.clear()
        completedExercises.addAll(result.map { it.lowercase() }) // case-insensitive match
    }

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
                val encodedAllExercises = URLEncoder.encode(exercises.joinToString(","), StandardCharsets.UTF_8.name())
                val isCompleted = completedExercises.contains(exercise.lowercase())
                OutlinedButton(
                    onClick = {
                        navController.navigate("exerciseDetail/$encodedExercise/$clientId/$clientName/$startTime/$endTime/$encodedAllExercises")

                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isCompleted) Color(0xFF00C853) else Color.Transparent,
                        contentColor = if (isCompleted) Color.White else MaterialTheme.colorScheme.primary
                    ),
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
