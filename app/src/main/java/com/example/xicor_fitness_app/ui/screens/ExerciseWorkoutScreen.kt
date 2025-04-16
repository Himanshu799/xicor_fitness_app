package com.example.xicor_fitness_app.ui.screens

//package com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import android.util.Log

import java.text.SimpleDateFormat
import java.util.*
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import com.example.xicor_fitness_app.data.db.entities.WorkoutSession


data class ExerciseInfo(
    val gifUrl: String,
    val name: String,
    val target: String,
    val bodyPart: String,
    val equipment: String,
    val difficulty: String,
    val instructions: String
)

@Composable
fun ExerciseWorkoutScreen(
    exerciseName: String,
    clientId: Int,
    workoutViewModel: WorkoutViewModel
) {
    val formattedName = exerciseName.replace("+", " ")
    var exerciseInfo by remember { mutableStateOf<ExerciseInfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Timer states
    var durationInSeconds by remember { mutableStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(formattedName) {
        isLoading = true
        errorMessage = null
        try {
            exerciseInfo = fetchExerciseDetails(formattedName)
        } catch (e: Exception) {
            errorMessage = "Failed to load exercise info: ${e.localizedMessage}"
        } finally {
            isLoading = false
        }
    }

    fun formatTime(totalSeconds: Int): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val secs = totalSeconds % 60
        return String.format("%02d Hr: %02d Min: %02d Sec", hours, minutes, secs)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Exercise Info", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        Text("Exercise: $formattedName", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading -> CircularProgressIndicator()
            errorMessage != null -> Text(errorMessage ?: "Unknown error", color = MaterialTheme.colorScheme.error)
            exerciseInfo != null -> {
                LazyColumn {
                    item {
                        Image(
                            painter = rememberAsyncImagePainter(exerciseInfo!!.gifUrl),
                            contentDescription = "Exercise GIF",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Name: ${exerciseInfo!!.name}", style = MaterialTheme.typography.titleMedium)
                        Text("Target Muscle: ${exerciseInfo!!.target}")
                        Text("Body Part: ${exerciseInfo!!.bodyPart}")
                        Text("Equipment: ${exerciseInfo!!.equipment}")
                        Text("Difficulty: ${exerciseInfo!!.difficulty}")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Instructions:", style = MaterialTheme.typography.titleSmall)
                        Text(exerciseInfo!!.instructions)
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Timer", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = formatTime(durationInSeconds),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row {
                            Button(
                                onClick = {
                                    if (!timerRunning) {
                                        timerRunning = true
                                        job = CoroutineScope(Dispatchers.Main).launch {
                                            while (isActive) {
                                                delay(1000)
                                                durationInSeconds++
                                            }
                                        }
                                    }
                                },
                                enabled = !timerRunning,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Start")
                            }

                            Button(
                                onClick = {
                                    timerRunning = false
                                    job?.cancel()

                                    // Format current date
                                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    val currentDate = dateFormat.format(Date())

                                    // Create and insert WorkoutSession
                                    val session = WorkoutSession(
                                        clientId = clientId,
                                        exerciseName = formattedName,
                                        durationInSeconds = durationInSeconds,
                                        date = currentDate
                                    )
                                    Log.d("WorkoutLogger", " Stored session for clientId: $clientId | Exercise: $formattedName | Duration: ${durationInSeconds}s | Date: $currentDate")
                                    workoutViewModel.addSession(session)
                                },
                                enabled = timerRunning,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Stop")
                            }


                        }
                    }
                }
            }
            else -> Text("No info found for this exercise.")
        }
    }
}

suspend fun fetchExerciseDetails(name: String): ExerciseInfo = withContext(Dispatchers.IO) {
    val client = OkHttpClient()

    val request = Request.Builder()
        .url("https://exercisedb.p.rapidapi.com/exercises/name/${name.lowercase()}")
        .get()
        .addHeader("x-rapidapi-key", "18adb9af7bmsh83f0bbced42febep1cb226jsnb36856c6d4ef")
        .addHeader("x-rapidapi-host", "exercisedb.p.rapidapi.com")
        .build()

    val response = client.newCall(request).execute()

    if (!response.isSuccessful) {
        if (response.code == 404) throw Exception("No official info found for \"$name\". Try a simpler name.")
        else throw Exception("HTTP ${response.code} - ${response.message}")
    }

    val responseBody = response.body?.string() ?: throw Exception("Empty response body")
    val jsonArray = JSONArray(responseBody)

    if (jsonArray.length() == 0) throw Exception("No exercise data found")

    val json = jsonArray.getJSONObject(0)

    return@withContext ExerciseInfo(
        gifUrl = json.getString("gifUrl"),
        name = json.getString("name"),
        target = json.getString("target"),
        bodyPart = json.getString("bodyPart"),
        equipment = json.getString("equipment"),
        difficulty = json.optString("difficulty"),
        instructions = json.optString("instructions")
    )
}
