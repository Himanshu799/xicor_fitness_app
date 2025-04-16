package com.example.xicor_fitness_app.data.db.entities

import com.example.xicor_fitness_app.data.db.entities.Appointment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val dateJoined: String,
    val address: String,
    val phone: String,
    val goal: String,
    val email: String,
    val height: Float,
    val weight: Float,
    val appointments: List<Appointment> = emptyList()
)
