package com.example.xicor_fitness_app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int,
    val exerciseName: String,
    val durationInSeconds: Int,
    val date: String,
    val exerciseDoneTrue: Boolean = false
)