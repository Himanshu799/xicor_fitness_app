package com.example.xicor_fitness_app



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.xicor_fitness_app.ui.theme.XicorFitnessAppTheme

import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore
import com.example.xicor_fitness_app.repository.ClientRepository
import com.example.xicor_fitness_app.viewmodel.ClientViewModelFactory
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModelFactory
import com.example.xicor_fitness_app.repository.WorkoutRepository
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel
import com.example.xicor_fitness_app.viewmodel.CalendarViewModelFactory


import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.xicor_fitness_app.ui.theme.XicorFitnessAppTheme
import com.example.xicor_fitness_app.BottomNavBar
import com.example.xicor_fitness_app.NavigationGraph
import kotlinx.coroutines.flow.collectLatest
import java.util.concurrent.TimeUnit


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClientFitnessApp(application)
        }
    }
}

@Composable
fun ClientFitnessApp(application: android.app.Application) {
    val context = application.applicationContext
    val settingsDataStore = remember { SettingsDataStore(context) }
    val isDarkMode by settingsDataStore.darkMode.collectAsState(initial = false)

    XicorFitnessAppTheme(darkTheme = isDarkMode) {
        val navController = rememberNavController()

        // Build Room database and repository manually
        val database = AppDatabase.getDatabase(context)

        val clientRepository = ClientRepository(database.clientDao())
        val workoutRepository = WorkoutRepository(database.workoutDao())

        // ViewModel factories
        val clientVMFactory = ClientViewModelFactory(clientRepository)
        val calendarVMFactory = CalendarViewModelFactory(clientRepository)
        val workoutVMFactory = WorkoutViewModelFactory(workoutRepository)

        // ViewModels
        val clientViewModel: ClientViewModel = viewModel(factory = clientVMFactory)
        val calendarViewModel: CalendarViewModel = viewModel(factory = calendarVMFactory)
        val workoutViewModel: WorkoutViewModel = viewModel(factory = workoutVMFactory)

        scheduleAppointmentNotifications(context)

        val bottomNavItems = listOf(
            BottomNavItem("clients", "Clients", Icons.Default.AccountBox),
            BottomNavItem("calendar", "Calendar", Icons.Default.DateRange),
            BottomNavItem("schedule/1", "Schedule", Icons.Default.Home),
            BottomNavItem("settings", "Settings", Icons.Default.Settings)
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = { BottomNavBar(navController, bottomNavItems) }
        ) { innerPadding ->
            NavigationGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
                clientViewModel = clientViewModel,
                calendarViewModel = calendarViewModel,
                workoutViewModel = workoutViewModel
            )
        }
    }
}

fun scheduleAppointmentNotifications(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
        .setRequiresBatteryNotLow(true)
        .build()

    val periodicWork = PeriodicWorkRequestBuilder<AppointmentNotificationWorker>(15, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "appointment_notification_worker",
        ExistingPeriodicWorkPolicy.KEEP,
        periodicWork
    )

    val immediateWork = OneTimeWorkRequestBuilder<AppointmentNotificationWorker>()
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context).enqueue(immediateWork)
}

