package com.example.lemonpieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lemonpieapp.ui.screens.ConfigScreen
import com.example.lemonpieapp.ui.screens.HomeScreen
import com.example.lemonpieapp.ui.screens.WorkoutScreen

import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {
    // Este controlador es el encargado de cambiar de pantalla
    val navController = rememberNavController()

    // NavHost es el contenedor donde se dibujan las pantallas
    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                onRoutineSelected = { routineId ->
                    navController.navigate("workout/$routineId")
                },
                onNavigateConfig = {
                    navController.navigate("config")
                }
            )
        }

        composable(
            route = "workout/{routineId}",
            arguments = listOf(navArgument("routineId") { type = NavType.IntType })
        ) {
            WorkoutScreen(
                onNavigateHome = {
                    // Limpia el historial de pantallas y vuelve a "home"
                    navController.popBackStack("home", inclusive = false)
                }
            )
        }

        composable("config") {
            ConfigScreen()
        }
    }
}