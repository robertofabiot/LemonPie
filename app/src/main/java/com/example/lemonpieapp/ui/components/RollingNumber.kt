package com.example.lemonpieapp.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.example.lemonpieapp.ui.theme.Motion

private data class Digit(val char: Char?, val value: Double)

/** Espacios que siempre existen, para que un dígito nuevo también entre animado. */
private const val MIN_SLOTS = 6

/**
 * Un número cuyos dígitos ruedan al cambiar: hacia arriba si [value] sube y hacia abajo si baja.
 * Solo se mueven los que cambian.
 *
 * @param isClock da el mismo ancho a los dígitos de los segundos, para que no se muevan de lado.
 */
@Composable
fun RollingNumber(
    text: String,
    value: Double,
    style: TextStyle,
    modifier: Modifier = Modifier,
    isClock: Boolean = false
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val digitWidth = remember(style, density, isClock) {
        if (!isClock) null
        else with(density) { ('0'..'9').maxOf { measurer.measure(it.toString(), style).size.width }.toDp() }
    }
    Row(modifier.clearAndSetSemantics { this.text = AnnotatedString(text) }) {
        repeat(maxOf(MIN_SLOTS, text.length)) { index ->
            AnimatedContent(
                targetState = Digit(text.getOrNull(index), value),
                contentKey = { it.char },
                transitionSpec = {
                    val direction = if (targetState.value >= initialState.value) 1 else -1
                    (slideInVertically(Motion.settle()) { direction * it / 2 } + fadeIn(Motion.quick())) togetherWith
                        (slideOutVertically(Motion.settle()) { -direction * it / 2 } + fadeOut(Motion.quick())) using
                        SizeTransform(clip = false) { _, _ -> Motion.settle() }
                },
                label = "dígito"
            ) { digit ->
                val isSeconds = index > text.indexOf(':') && digit.char?.isDigit() == true
                val slot = if (digitWidth != null && isSeconds) Modifier.width(digitWidth) else Modifier
                Box(slot, contentAlignment = Alignment.Center) {
                    Text(digit.char?.toString().orEmpty(), style = style, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

/** El tamaño que entra en el ancho disponible. No crece con la letra del sistema: ya es enorme. */
@Composable
fun numberStyle(text: String, height: Dp, maxWidth: Dp): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val base = MaterialTheme.typography.displayLarge
    return remember(text.length, height, maxWidth, density) {
        with(density) {
            val style = base.copy(fontSize = height.toSp())
            val widest = measurer.measure(text.map { if (it.isDigit()) '0' else it }.joinToString(""), style).size.width
            val scale = (maxWidth.toPx() * 0.96f / widest).coerceAtMost(1f)
            style.copy(fontSize = height.toSp() * scale)
        }
    }
}
