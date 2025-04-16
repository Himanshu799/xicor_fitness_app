package com.example.xicor_fitness_app.data

import android.content.Context
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.repository.AppointmentRepository
import com.example.xicor_fitness_app.repository.ClientRepository
import com.example.xicor_fitness_app.repository.OfflineAppointmentRepository

interface AppContainer {
    val appointmentRepository: AppointmentRepository
    val clientRepository: ClientRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val appointmentRepository: AppointmentRepository by lazy {
        OfflineAppointmentRepository(AppDatabase.getDatabase(context).appointmentDao())
    }

    override val clientRepository: ClientRepository by lazy {
        ClientRepository(AppDatabase.getDatabase(context).clientDao())
    }
}