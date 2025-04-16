package com.example.xicor_fitness_app.repository

import com.example.xicor_fitness_app.data.db.dao.AppointmentDao
import com.example.xicor_fitness_app.data.db.entities.Appointment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class OfflineAppointmentRepository(private val appointmentDao: AppointmentDao) :
    AppointmentRepository {
    override fun getAllAppointmentsStream(): Flow<List<Appointment>> = appointmentDao.getAllAppointments()

    override fun getAppointmentsFromDateStream(date: LocalDate): Flow<List<Appointment>> = appointmentDao.getAppointmentsFromDate(date)

    override fun getAppointmentsFromClientStream(client: String): Flow<List<Appointment>> = appointmentDao.getAppointmentsFromClient(client)

    override fun getAppointmentStream(id: Int): Flow<Appointment?> = appointmentDao.getItem(id)

    override suspend fun insertAppointment(item: Appointment) = appointmentDao.insert(item)

    override suspend fun deleteAppointment(item: Appointment) = appointmentDao.delete(item)

    override suspend fun updateAppointment(item: Appointment) = appointmentDao.update(item)
}