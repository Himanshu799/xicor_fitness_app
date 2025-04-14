package com.example.xicor_fitness_app.network

import retrofit2.http.GET
import retrofit2.http.Query

interface ExerciseDbApi {
    @GET("exercises")
    suspend fun getExercises(@Query("category") category: String): List<String>
}
