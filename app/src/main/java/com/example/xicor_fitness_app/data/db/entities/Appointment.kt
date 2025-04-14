package com.example.xicor_fitness_app.data.db.entities

import java.time.LocalDate
import java.time.LocalTime

data class Appointment(
    val client: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now(),
    val exercises: List<String> = emptyList()
)