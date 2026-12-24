package com.example.lemonpieapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lemonpieapp.rest.RestNotice
import com.example.lemonpieapp.ui.navigation.AppNavigation
import com.example.lemonpieapp.ui.theme.LemonPieAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Los íconos del sistema van siempre oscuros, porque la app es clara también en modo oscuro.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)

        setContent {
            LemonPieAppTheme { AppNavigation() }
        }
    }

    override fun onStart() {
        super.onStart()
        isVisible = true
        RestNotice.hide(this)
    }

    override fun onStop() {
        super.onStop()
        isVisible = false
    }

    companion object {
        /** Si la app está a la vista. Entonces el fin del descanso ya se ve y no hace falta avisar. */
        var isVisible = false
            private set
    }
}
