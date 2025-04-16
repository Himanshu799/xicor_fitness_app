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
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.repository.ClientRepository
import com.example.xicor_fitness_app.viewmodel.ClientViewModelFactory
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModelFactory
import com.example.xicor_fitness_app.repository.WorkoutRepository
import android.content.Context
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import android.Manifest



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        enableEdgeToEdge()
        setContent {
            ClientFitnessApp(application)
        }
    }

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            // Optional: Inform user why it's important
            TODO()
        }
    }
}

@Composable
fun ClientFitnessApp(application: Application) {
    XicorFitnessAppTheme {
        val navController = rememberNavController()
        scheduleAppointmentNotifications(LocalContext.current)

        // Build Room database and repository manually
        val context = application.applicationContext
        val database = AppDatabase.getDatabase(context)

        val clientRepository = ClientRepository(database.clientDao())
        val workoutRepository = WorkoutRepository(database.workoutDao())

        // ViewModel factories
        val clientVMFactory = ClientViewModelFactory(clientRepository)
        val workoutVMFactory = WorkoutViewModelFactory(workoutRepository)

        // ViewModels
        val clientViewModel: ClientViewModel = viewModel(factory = clientVMFactory)
        val workoutViewModel: WorkoutViewModel = viewModel(factory = workoutVMFactory)


        val bottomNavItems = listOf(
            BottomNavItem("clients", "Clients", Icons.Default.AccountBox),
            BottomNavItem("calendar", "Calendar", Icons.Default.DateRange),
            BottomNavItem("schedule", "Schedule", Icons.Default.Home),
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
                workoutViewModel = workoutViewModel
            )
        }
    }
}

fun scheduleAppointmentNotifications(context: Context) {
    val request = PeriodicWorkRequestBuilder<AppointmentNotificationWorker>(
        15, TimeUnit.MINUTES
    ).build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "CheckAppointments",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}