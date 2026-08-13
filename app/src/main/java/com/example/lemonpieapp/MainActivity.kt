package com.example.lemonpieapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import com.example.lemonpieapp.ui.navigation.AppNavigation
import com.example.lemonpieapp.ui.theme.LemonPieAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Esto permite que la app se dibuje de borde a borde de la pantalla,
        // dándole un aspecto moderno debajo de la barra de estado y navegación.
        enableEdgeToEdge()

        setContent {
            // Envolvemos todo en nuestro tema oscuro personalizado
            LemonPieAppTheme {
                // Surface actúa como el lienzo base. Le decimos que ocupe toda la pantalla
                // y que se pinte con el color 'background' que definimos en el Theme (MidnightViolet)
                androidx.compose.material3.Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}