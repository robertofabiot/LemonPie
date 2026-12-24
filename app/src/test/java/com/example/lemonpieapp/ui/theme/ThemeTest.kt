package com.example.lemonpieapp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private fun assertReadable(name: String, text: Color, background: Color, minimum: Float) {
        val contrast = contrast(text, background)
        assertTrue("$name: $contrast", contrast >= minimum)
    }

    @Test
    fun `todo se lee en los dos modos`() {
        fun check(mode: String, colors: ColorScheme) {
            assertReadable("$mode, texto", colors.onBackground, colors.background, 7f)
            assertReadable("$mode, texto suave", colors.onSurfaceVariant, colors.background, 4.5f)
            assertReadable("$mode, sobre amarillo", colors.onSecondary, colors.secondary, 7f)
            assertReadable("$mode, pregunta", colors.onSurface, colors.surfaceContainerHigh, 7f)
            assertReadable("$mode, detalle de la pregunta", colors.onSurfaceVariant, colors.surfaceContainerHigh, 4.5f)
        }
        check("claro", LightColors)
        check("oscuro", DarkColors)
    }
}
