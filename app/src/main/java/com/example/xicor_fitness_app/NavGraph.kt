package com.example.xicor_fitness_app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.clientfitnesstracker.ui.screens.CalendarScreen
import com.example.clientfitnesstracker.ui.screens.ClientListScreen
import com.example.clientfitnesstracker.ui.screens.ScheduleHomeScreen
import com.example.clientfitnesstracker.ui.screens.SettingsScreen
import com.example.clientfitnesstracker.viewmodel.ClientViewModel
import com.example.clientfitnesstracker.viewmodel.WorkoutViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.clientfitnesstracker.ui.screens.ClientDetailScreen
import com.example.clientfitnesstracker.ui.screens.EditClientScreen

import com.example.clientfitnesstracker.ui.screens.CalendarScreen
import com.example.clientfitnesstracker.viewmodel.CalendarViewModel
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel
) {
    NavHost(navController = navController, startDestination = "clients", modifier = modifier) {
        composable("calendar") {
            val calendarViewModel: CalendarViewModel = viewModel()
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
            ScheduleHomeScreen(
                clientViewModel = clientViewModel,
                workoutViewModel = workoutViewModel,
                clientId = clientId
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
