package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.compose.ui.Alignment

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon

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

    // Load completed exercises on first composition
    LaunchedEffect(clientId) {
        val result = workoutViewModel.getCompletedExerciseNames(clientId)
        completedExercises.clear()
        completedExercises.addAll(result.map { it.lowercase() }) // for case-insensitive match
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // All sections are now scrollable items

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Appointment Details",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }


        item {
            Text("Client: $clientName", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Text("Start Time: $startTime", style = MaterialTheme.typography.bodyLarge)
        }

        item {
            Text("End Time: $endTime", style = MaterialTheme.typography.bodyLarge)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Exercises", style = MaterialTheme.typography.titleMedium)
        }

        if (exercises.isEmpty()) {
            item {
                Text("No exercises selected.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(exercises) { exercise ->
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
                    Text(
                        text = exercise,
                        fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
