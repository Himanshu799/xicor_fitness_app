package com.example.xicor_fitness_app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.xicor_fitness_app.ui.screens.CalendarScreen
import com.example.xicor_fitness_app.ui.screens.ClientListScreen
import com.example.xicor_fitness_app.ui.screens.ScheduleHomeScreen
import com.example.xicor_fitness_app.ui.screens.SettingsScreen
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.xicor_fitness_app.ui.screens.ClientDetailScreen
import com.example.xicor_fitness_app.ui.screens.EditClientScreen
import com.example.xicor_fitness_app.ui.screens.ScheduleInformation
import com.example.xicor_fitness_app.ui.screens.ExerciseWorkoutScreen
import com.example.xicor_fitness_app.ui.screens.FetchAllInfoScreen
import android.app.Application
import androidx.compose.ui.platform.LocalContext
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.repository.ClientRepository
import com.example.xicor_fitness_app.viewmodel.ClientViewModelFactory
import com.example.xicor_fitness_app.repository.WorkoutRepository
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModelFactory


import com.example.xicor_fitness_app.ui.screens.CalendarScreen
import com.example.xicor_fitness_app.viewmodel.CalendarViewModel

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.xicor_fitness_app.viewmodel.CalendarViewModelFactory
import java.net.URLDecoder



@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel
) {
    NavHost(navController = navController, startDestination = "clients", modifier = modifier) {
        composable("calendar") {
            val context = LocalContext.current.applicationContext as Application
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModelFactory(context)
            )

            CalendarScreen(
                calendarViewModel = calendarViewModel,
                clientViewModel = clientViewModel
            )
        }


        composable("clients") {
            ClientListScreen(viewModel = clientViewModel, navController = navController)
        }
        composable(
            route = "schedule/{clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.IntType })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getInt("clientId") ?: -1

            val context = LocalContext.current.applicationContext as Application
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModelFactory(context)
            )

            ScheduleHomeScreen(
                calendarViewModel = calendarViewModel,
                clientViewModel = clientViewModel,
                navController = navController,
            )

        }

        composable(
            route = "scheduleInfo/{clientName}/{startTime}/{endTime}/{exercises}/{clientId}",
            arguments = listOf(
                navArgument("clientName") { type = NavType.StringType },
                navArgument("startTime") { type = NavType.StringType },
                navArgument("endTime") { type = NavType.StringType },
                navArgument("exercises") { type = NavType.StringType },
                navArgument("clientId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val clientName = backStackEntry.arguments?.getString("clientName") ?: ""
            val startTime = backStackEntry.arguments?.getString("startTime") ?: ""
            val endTime = backStackEntry.arguments?.getString("endTime") ?: ""
            val exercises = URLDecoder.decode(backStackEntry.arguments?.getString("exercises") ?: "", "UTF-8").split(",")
            val clientId = backStackEntry.arguments?.getInt("clientId") ?: -1

            ScheduleInformation(
                clientName = clientName,
                startTime = startTime,
                endTime = endTime,
                exercises = exercises,
                clientId = clientId,
                navController = navController,
                workoutViewModel = workoutViewModel
            )
        }

        composable(
            route = "exerciseDetail/{exercise}/{clientId}/{clientName}/{startTime}/{endTime}/{exercises}",
            arguments = listOf(
                navArgument("exercise") { type = NavType.StringType },
                navArgument("clientId") { type = NavType.IntType },
                navArgument("clientName") { type = NavType.StringType },
                navArgument("startTime") { type = NavType.StringType },
                navArgument("endTime") { type = NavType.StringType },
                navArgument("exercises") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val exercise = backStackEntry.arguments?.getString("exercise") ?: ""
            val clientId = backStackEntry.arguments?.getInt("clientId") ?: -1
            val clientName = backStackEntry.arguments?.getString("clientName") ?: ""
            val startTime = backStackEntry.arguments?.getString("startTime") ?: ""
            val endTime = backStackEntry.arguments?.getString("endTime") ?: ""
            val allExercisesEncoded = backStackEntry.arguments?.getString("exercises") ?: ""
            val allExercises = java.net.URLDecoder.decode(allExercisesEncoded, "UTF-8").split(",")


            ExerciseWorkoutScreen(
                exerciseName = exercise,
                clientId = clientId,
                workoutViewModel = workoutViewModel,
                navController = navController,
                clientName = clientName,
                startTime = startTime,
                endTime = endTime,
                allExercises = allExercises
            )
        }


        composable("fetchAllInfo/{clientId}") { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId")?.toIntOrNull() ?: return@composable

            val context = LocalContext.current
            val clientDao = AppDatabase.getDatabase(context).clientDao()
            val workoutDao = AppDatabase.getDatabase(context).workoutDao()

            val clientRepository = ClientRepository(clientDao)
            val workoutRepository = WorkoutRepository(workoutDao)

            val clientViewModel: ClientViewModel = viewModel(factory = ClientViewModelFactory(clientRepository))
            val workoutViewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModelFactory(workoutRepository))

            FetchAllInfoScreen(
                clientId = clientId,
                clientViewModel = clientViewModel,
                workoutViewModel = workoutViewModel
            )
        }






        composable("settings") {
            SettingsScreen()
        }

        composable(
            route = "clientDetails/{clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.IntType })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getInt("clientId") ?: -1
            ClientDetailScreen(
                clientViewModel = clientViewModel,
                clientId = clientId,
                onBack = { navController.popBackStack() },
                onEdit = {
                    // Example: navigate to edit screen with clientId
                    navController.navigate("clientEdit/${it.id}")
                }
            )
        }

        composable(
            route = "clientEdit/{clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.IntType })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getInt("clientId") ?: -1
            EditClientScreen(
                clientId = clientId,
                clientViewModel = clientViewModel,
                onBack = { navController.popBackStack() }
            )
        }


    }
}
