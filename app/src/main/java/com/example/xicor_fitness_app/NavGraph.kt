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
import com.example.xicor_fitness_app.ui.screens.ExerciseDetailScreen
import com.example.xicor_fitness_app.ui.screens.EditClientScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel
) {
    NavHost(navController = navController, startDestination = "clients", modifier = modifier) {
        composable("calendar") { CalendarScreen() }

        composable("clients") {
            ClientListScreen(viewModel = clientViewModel, navController = navController)
        }
        composable("schedule") {
            ScheduleHomeScreen(
                workoutViewModel = workoutViewModel,
                navController = navController
            )
        }
        composable("exercise_detail_screen/{exercises}") { backStackEntry ->
            val exercises = backStackEntry.arguments?.getString("exercises")?.split(",") ?: emptyList()
            ExerciseDetailScreen(exercises = exercises)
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
