package com.example.xicor_fitness_app.ui.screens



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
import com.example.xicor_fitness_app.utils.formatTime
import com.example.xicor_fitness_app.utils.notifyWorkoutFinished
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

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

    val completedSessions by workoutViewModel.sessions.collectAsState()
    LaunchedEffect(Unit) {
        workoutViewModel.loadSessions(clientId)
    }

    val matchingSession = completedSessions.find { it.exerciseName == formattedName }
    val isPreviouslyCompleted = matchingSession?.exerciseDoneTrue == true
    val completedDuration = matchingSession?.durationInSeconds ?: 0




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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    //first item
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Image(
                                    painter = rememberAsyncImagePainter(exerciseInfo!!.gifUrl),
                                    contentDescription = "Exercise GIF",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(250.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text("Exercise Details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                                Spacer(modifier = Modifier.height(8.dp))
                                DetailRow("Name", exerciseInfo!!.name)
                                DetailRow("Target Muscle", exerciseInfo!!.target)
                                DetailRow("Body Part", exerciseInfo!!.bodyPart)
                                DetailRow("Equipment", exerciseInfo!!.equipment)

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Instructions", style = MaterialTheme.typography.titleSmall)

                                Spacer(modifier = Modifier.height(4.dp))
                                exerciseInfo!!.instructions.forEach { line ->
                                    Text(
                                        text = "• $line",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    //second item
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Workout Time",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = formatTime(if (isPreviouslyCompleted) completedDuration else durationInSeconds),
                                    style = MaterialTheme.typography.displaySmall,
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                if (isPreviouslyCompleted) {
                                    Button(
                                        onClick = { /* no-op */ },
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(
                                            disabledContainerColor = Color(0xFF00C853),
                                            disabledContentColor = Color.White
                                        )
                                    ) {
                                        Text("Done Exercise")
                                    }
                                } else {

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
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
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

                                                    val dateFormat = SimpleDateFormat(
                                                        "yyyy-MM-dd",
                                                        Locale.getDefault()
                                                    )
                                                    val currentDate = dateFormat.format(Date())

                                                    val session = WorkoutSession(
                                                        clientId = clientId,
                                                        exerciseName = formattedName,
                                                        durationInSeconds = durationInSeconds,
                                                        date = currentDate,
                                                        exerciseDoneTrue = true
                                                    )

                                                    Log.d(
                                                        "WorkoutLogger",
                                                        "Stored session: $session"
                                                    )
                                                    workoutViewModel.addSession(session)
                                                    notifyWorkoutFinished(
                                                        context,
                                                        formattedName,
                                                        durationInSeconds
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFD32F2F),
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Text("Stop")
                                            }
                                        }


                                        isCompleted -> {
                                            LaunchedEffect(Unit) {
                                                delay(5000)
                                                navController.popBackStack()
                                            }

                                            Button(
                                                onClick = { /* no-op */ },
                                                enabled = false,
                                                colors = ButtonDefaults.buttonColors(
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
                    //Third item
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            var showTimerSetup by remember { mutableStateOf(false) }
                            var minutesInput by remember { mutableStateOf("") }
                            var secondsInput by remember { mutableStateOf("") }
                            var countdownTime by remember { mutableStateOf(0) }
                            var timerRunning by remember { mutableStateOf(false) }
                            var isCompleted by remember { mutableStateOf(false) }
                            var job by remember { mutableStateOf<Job?>(null) }
                            val scope = rememberCoroutineScope()

                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Custom Timer",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { showTimerSetup = !showTimerSetup },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("Go for Timer")
                                }

                                if (showTimerSetup) {
                                    Spacer(modifier = Modifier.height(20.dp))

                                    if (!timerRunning && !isCompleted) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = minutesInput,
                                                onValueChange = { minutesInput = it.filter { char -> char.isDigit() } },
                                                label = { Text("Minutes") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = secondsInput,
                                                onValueChange = { secondsInput = it.filter { char -> char.isDigit() } },
                                                label = { Text("Seconds") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Button(
                                            onClick = {
                                                val minutes = minutesInput.toIntOrNull() ?: 0
                                                val seconds = secondsInput.toIntOrNull() ?: 0
                                                countdownTime = minutes * 60 + seconds
                                                if (countdownTime > 0) {
                                                    timerRunning = true
                                                    job = scope.launch {
                                                        while (countdownTime > 0) {
                                                            delay(1000)
                                                            countdownTime--
                                                        }
                                                        // TIMER COMPLETED
                                                        timerRunning = false
                                                        isCompleted = true

                                                        // Same as your item 2: notify and save session
                                                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                        val currentDate = dateFormat.format(Date())

                                                        val session = WorkoutSession(
                                                            clientId = clientId, // assuming you have it in scope
                                                            exerciseName = "Custom Timer", // or give custom name if you want
                                                            durationInSeconds = (minutes * 60 + seconds),
                                                            date = currentDate,
                                                            exerciseDoneTrue = true
                                                        )

                                                        Log.d("WorkoutLogger", "Stored session (Custom Timer): $session")
                                                        workoutViewModel.addSession(session)

                                                        notifyWorkoutFinished(
                                                            context,
                                                            "Custom Timer",
                                                            (minutes * 60 + seconds)
                                                        )
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF00C853),
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text("Start")
                                        }
                                    }

                                    if (timerRunning) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = String.format("%02d:%02d", countdownTime / 60, countdownTime % 60),
                                            style = MaterialTheme.typography.displaySmall,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }

                                    if (isCompleted) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = { /* no-op */ },
                                            enabled = false,
                                            colors = ButtonDefaults.buttonColors(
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


                    //end third item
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
        .addHeader("x-rapidapi-key", "ce127f70f6mshd3f938de983940bp12234ejsn4d14b32a4544")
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


@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:", style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
