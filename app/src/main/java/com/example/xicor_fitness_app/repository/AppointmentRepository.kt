package com.example.xicor_fitness_app.repository

import com.example.xicor_fitness_app.data.db.entities.Appointment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface AppointmentRepository {
    fun getAllAppointmentsStream(): Flow<List<Appointment>>

    fun getAppointmentsFromDateStream(date: LocalDate): Flow<List<Appointment>>

    fun getAppointmentsFromClientStream(client: String): Flow<List<Appointment>>

    fun getAppointmentStream(id: Int): Flow<Appointment?>

    suspend fun insertAppointment(item: Appointment)

    suspend fun deleteAppointment(item: Appointment)

    suspend fun updateAppointment(item: Appointment)
}
