package com.example.xicor_fitness_app.repository

import androidx.lifecycle.LiveData
import com.example.xicor_fitness_app.data.db.dao.ClientDao
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.data.db.entities.Client
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ClientRepository(private val clientDao: ClientDao) {

    fun getClients(): Flow<List<Client>> = clientDao.getAllClients()

    suspend fun addClient(client: Client) {
        clientDao.insertClient(client)
    }

    suspend fun deleteClient(client: Client) {
        clientDao.deleteClient(client)
    }

    fun getClientById(clientId: Int): LiveData<Client> {
        return clientDao.getClientById(clientId)
    }

    suspend fun updateClient(client: Client) {
        clientDao.updateClient(client)
    }

    suspend fun getAppointments(): List<Appointment> {
        return getClients().first().flatMap { it.appointments }
    }

    suspend fun getTodaysAppointments(): List<Appointment> {
        return getAppointments().filter { it.date == LocalDate.now() }
    }

}

