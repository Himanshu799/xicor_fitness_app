package com.example.xicor_fitness_app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.xicor_fitness_app.startTimerNotification
import com.example.xicor_fitness_app.viewmodel.ExerciseViewModel

@Composable
fun ExerciseDetailScreen(
    exercises: List<String>,
    exerciseViewModel: ExerciseViewModel = viewModel(),
    context: Context = LocalContext.current
) {
    val exerciseUIState by exerciseViewModel.uiState.collectAsState()

    LaunchedEffect(exercises) {
        exercises.forEach { exerciseName ->
            val exerciseId = exerciseName.split(":").last().trim()
            exerciseViewModel.fetchExerciseDetails(exerciseId)
        }
    }
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        items(exercises) { exerciseName ->
            val exerciseId = exerciseName.split(":").last().trim()
            val exercise = exerciseUIState.exercises[exerciseId]

            if (exercise != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleLarge)
                        Text("Target: ${exercise.targetMuscles.joinToString()}")
                        Text("Equipment: ${exercise.equipments.joinToString()}")
                        //Image(
                        //    painter = rememberImagePainter(exercise.gifUrl),
                        //    contentDescription = null,
                        //    modifier = Modifier
                        //        .fillMaxWidth()
                        //        .height(200.dp)
                        //)
                        Spacer(Modifier.height(8.dp))
                        Text("Instructions:", style = MaterialTheme.typography.titleMedium)
                        exercise.instructions.forEach { step ->
                            Text("• $step")
                        }

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = exerciseUIState.durationText,
                            onValueChange = { exerciseViewModel.setDurationText(it) },
                            label = { Text("Timer (seconds)") },
                            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                exerciseViewModel.syncDurationToExercise(exerciseId)
                                startTimerNotification(
                                    context = context,
                                    durationInSeconds = exercise.duration,
                                    title = "Time's up!",
                                    message = "${exercise.name} completed!"
                                )
                            },
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Start Timer")
                            Spacer(Modifier.width(8.dp))
                            Text("Start Timer")
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = {}
            ) {
                Text("Finished Exercises")
            }
        }
    }

}
