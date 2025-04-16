package com.example.xicor_fitness_app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: LocalDate,
    val client: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val exercises: String
)