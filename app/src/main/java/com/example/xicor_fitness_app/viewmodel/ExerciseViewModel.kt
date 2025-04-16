package com.example.xicor_fitness_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class UIExercise(
    val exerciseId: String,
    val name: String,
    val gifUrl: String,
    val instructions: List<String>,
    val targetMuscles: List<String>,
    val bodyParts: List<String>,
    val equipments: List<String>,
    val secondaryMuscles: List<String>,
    var duration: Int = 60  // in seconds, default 1 minute
)


data class ExerciseUIState(
    val exercises: Map<String, UIExercise> = emptyMap(),
    val durationText: String = "60"
)

class ExerciseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUIState())
    val uiState: StateFlow<ExerciseUIState> = _uiState

    private val exercisesMap = mutableMapOf<String, UIExercise>()

    fun setDurationText(newValue: String) {
        if (newValue.all { it.isDigit() }) {
            _uiState.update { it.copy(durationText = newValue) }
        }
    }

    fun syncDurationToExercise(exerciseId: String) {
        val duration = _uiState.value.durationText.toIntOrNull() ?: return

        val updatedExercises = _uiState.value.exercises.toMutableMap()
        updatedExercises[exerciseId]!!.duration = duration

        _uiState.update { it.copy(exercises = updatedExercises) }
    }


    // Fetch exercise details by ID
    fun fetchExerciseDetails(exerciseId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()

                val request = Request.Builder()
                    .url("https://exercisedb-api.vercel.app/api/v1/exercises/$exerciseId")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val responseBodyStr = response.body()?.string() ?: return@use
                        val json = JSONObject(responseBodyStr)

                        if (json.optBoolean("success", false)) {
                            val data = json.getJSONObject("data")
                            val exercise = UIExercise(
                                exerciseId = data.getString("exerciseId"),
                                name = data.getString("name"),
                                gifUrl = data.getString("gifUrl"),
                                instructions = (0 until data.getJSONArray("instructions").length()).map {
                                    data.getJSONArray("instructions").getString(it)
                                },
                                targetMuscles = (0 until data.getJSONArray("targetMuscles").length()).map {
                                    data.getJSONArray("targetMuscles").getString(it)
                                },
                                bodyParts = (0 until data.getJSONArray("bodyParts").length()).map {
                                    data.getJSONArray("bodyParts").getString(it)
                                },
                                equipments = (0 until data.getJSONArray("equipments").length()).map {
                                    data.getJSONArray("equipments").getString(it)
                                },
                                secondaryMuscles = (0 until data.getJSONArray("secondaryMuscles").length()).map {
                                    data.getJSONArray("secondaryMuscles").getString(it)
                                },
                                duration = 60
                            )

                            exercisesMap[exerciseId] = exercise
                            _uiState.update { currentState ->
                                currentState.copy(
                                    exercises = exercisesMap
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
