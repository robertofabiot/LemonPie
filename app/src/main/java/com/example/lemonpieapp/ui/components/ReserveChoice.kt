package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.LemonInk
import com.example.lemonpieapp.ui.theme.Motion

/**
 * Las repeticiones que quedaban en reserva.
 *
 * @param chosen la opción pintada, al corregir una serie. Si es null se pintan todas, porque
 * tocar cualquiera anota la serie: es el único paso para guardarla.
 */
@Composable
fun ReserveChoice(chosen: Int? = null, onChoose: (Int, Offset) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Column {
        SoftText("¿Cuántas más podías hacer?")
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), Arrangement.spacedBy(18.dp)) {
            listOf("0", "1", "2", "3+").forEachIndexed { rir, text ->
                val isFilled = chosen == null || chosen == rir
                val alpha by animateFloatAsState(if (isFilled) 1f else 0f, Motion.quick(), label = "fondo")
                val size by animateFloatAsState(if (isFilled) 1f else 0.8f, Motion.bounce(), label = "tamaño")
                val ink by animateColorAsState(if (isFilled) LemonInk else Ink, Motion.quick(), label = "texto")
                var center by remember { mutableStateOf(Offset.Unspecified) }
                Box(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .onGloballyPositioned { center = it.boundsInRoot().center }
                        .pressable(pressedScale = 0.88f) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onChoose(rir, center)
                        }
                        .semantics {
                            contentDescription = "Podía hacer $text más" + if (chosen == null) ". Anotar serie" else ""
                            if (chosen != null) selected = isFilled
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .graphicsLayer { scaleX = size; scaleY = size; this.alpha = alpha }
                            .background(Lemon, CircleShape)
                    )
                    Text(text, Modifier.clearAndSetSemantics {}, color = ink, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
