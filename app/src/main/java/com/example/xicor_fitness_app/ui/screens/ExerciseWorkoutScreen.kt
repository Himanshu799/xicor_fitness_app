package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExerciseWorkoutScreen(exerciseName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Exercise Info", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        Text("Exercise: $exerciseName", style = MaterialTheme.typography.titleMedium)

        // Placeholder info (You can later pull real data from an API or local DB)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Description:", style = MaterialTheme.typography.titleSmall)
        Text(
            "This is a sample description of the exercise \"$exerciseName\". You can later replace this with real details like muscles involved, reps, form tips, etc.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
