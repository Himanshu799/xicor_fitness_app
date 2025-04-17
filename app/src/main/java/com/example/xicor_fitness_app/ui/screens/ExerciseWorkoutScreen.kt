package com.example.xicor_fitness_app.ui.screens

//package com.example.xicor_fitness_app.viewmodel.WorkoutViewModel


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.xicor_fitness_app.data.db.entities.WorkoutSession
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import com.example.xicor_fitness_app.formatTime
import com.example.xicor_fitness_app.notifyWorkoutFinished
import com.example.xicor_fitness_app.vibrate
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

data class ExerciseInfo(
    val gifUrl: String,
    val name: String,
    val target: String,
    val bodyPart: String,
    val equipment: String,
    val difficulty: String,
    val instructions: List<String>
)

@Composable
fun ExerciseWorkoutScreen(
    exerciseName: String,
    clientId: Int,
    workoutViewModel: WorkoutViewModel,
    navController: NavHostController,
    clientName: String,         // Add this
    startTime: String,          // Add this
    endTime: String,
    allExercises: List<String>
) {
    val formattedName = exerciseName.replace("+", " ")
    var exerciseInfo by remember { mutableStateOf<ExerciseInfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Timer states
    var durationInSeconds by rememberSaveable { mutableStateOf(0) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }

    var job by remember { mutableStateOf<Job?>(null) }
    var isCompleted by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()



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

    LaunchedEffect(timerRunning, isCompleted) {
        if (timerRunning && !isCompleted && job == null) {
            job = scope.launch {
                while (isActive) {
                    delay(1000)
                    durationInSeconds++
                }
            }
        }
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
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
                text = "Exercise Info",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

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

                        exerciseInfo!!.instructions.forEach { line ->
                            Text(
                                text = "• $line",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }


                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))


                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Workout Timer", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = formatTime(durationInSeconds),
                                    style = MaterialTheme.typography.displaySmall,
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                when {
                                    !timerRunning && !isCompleted -> {
                                        Button(
                                            onClick = {
                                                timerRunning = true
                                                job = scope.launch {
                                                    while (isActive) {
                                                        delay(1000)
                                                        durationInSeconds++
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary, // blue/purple-ish
                                                contentColor = MaterialTheme.colorScheme.onPrimary // usually white
                                            )
                                        ) {
                                            Text("Start")
                                        }
                                    }

                                    timerRunning && !isCompleted -> {
                                        Button(
                                            onClick = {
                                                timerRunning = false
                                                job?.cancel()
                                                job = null
                                                isCompleted = true


                                                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                val currentDate = dateFormat.format(Date())

                                                val session = WorkoutSession(
                                                    clientId = clientId,
                                                    exerciseName = formattedName,
                                                    durationInSeconds = durationInSeconds,
                                                    date = currentDate,
                                                    exerciseDoneTrue = true
                                                )

                                                Log.d("WorkoutLogger", "Stored session for clientId: $clientId | Exercise: $formattedName | Duration: ${durationInSeconds}s | Date: $currentDate")
                                                workoutViewModel.addSession(session)

                                                notifyWorkoutFinished(context = context, exerciseName = formattedName, durationInSeconds = durationInSeconds)
                                                vibrate(context)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFD32F2F), // Vibrant Orange
                                                contentColor = Color.White
                                            )

                                        ) {
                                            Text("Stop")
                                        }
                                    }

                                    isCompleted -> {
                                        val encodedExercises = java.net.URLEncoder.encode(allExercises.joinToString(","), "UTF-8")


                                        LaunchedEffect(Unit) {
                                            delay(5000)
                                            navController.popBackStack()
                                        }
                                        Button(
                                            onClick = { /* no-op */ },
                                            enabled = false,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF00C853), // bright green
                                                contentColor = Color.White,
                                                disabledContainerColor = Color(0xFF00C853),
                                                disabledContentColor = Color.White
                                            )

                                        ) {
                                            Text("Done Exercise")
                                        }
                                    }
                                }
                            }
                        }

                    }
                }
            }
            else -> Text("No info found for this exercise.")
        }

    }

    DisposableEffect(Unit) {
        onDispose {
            job?.cancel()
        }
    }

}

suspend fun fetchExerciseDetails(name: String): ExerciseInfo = withContext(Dispatchers.IO) {
    val client = OkHttpClient()

    val request = Request.Builder()
        .url("https://exercisedb.p.rapidapi.com/exercises/name/${name.lowercase()}")
        .get()
        .addHeader("x-rapidapi-key", "7086f3dd30msh219160b6495f253p1ae983jsnd6ae27767502")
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
        instructions = json.optJSONArray("instructions")?.let { array ->
            List(array.length()) { index -> array.getString(index) }
        } ?: emptyList()
    )
}
