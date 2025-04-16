package com.example.xicor_fitness_app.data.db.dao

import androidx.room.*
import com.example.xicor_fitness_app.data.db.entities.Appointment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE date = :date")
    fun getAppointmentsFromDate(date: LocalDate): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE client = :client")
    fun getAppointmentsFromClient(client: String): Flow<List<Appointment>>

    @Query("SELECT * from appointments WHERE id = :id")
    fun getItem(id: Int): Flow<Appointment>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(appointment: Appointment)

    @Delete
    suspend fun delete(appointment: Appointment)

    @Update
    suspend fun update(appointment: Appointment)
}
