package com.example.xicor_fitness_app.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.xicor_fitness_app.ClientApplication

object CalendarViewModelFactory {
    val Factory = viewModelFactory {
        initializer {
            CalendarViewModel(clientApplication().container.appointmentRepository, clientApplication().container.clientRepository)
        }
    }
}

fun CreationExtras.clientApplication(): ClientApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as ClientApplication)