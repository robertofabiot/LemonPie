package com.example.lemonpieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lemonpieapp.ui.screens.ConfigScreen
import com.example.lemonpieapp.ui.screens.HomeScreen
import com.example.lemonpieapp.ui.screens.WorkoutScreen

@Composable
fun AppNavigation() {
    // Este controlador es el encargado de cambiar de pantalla
    val navController = rememberNavController()

    // NavHost es el contenedor donde se dibujan las pantallas
    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                onRoutineSelected = { routineId ->
                    // En el futuro, pasaremos este routineId a la siguiente pantalla
                    navController.navigate("workout")
                }
            )
        }

        composable("workout") {
            WorkoutScreen()
        }

        composable("config") {
            ConfigScreen()
        }
    }
}