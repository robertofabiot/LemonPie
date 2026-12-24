package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.LemonInk
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/** Responde al dedo hundiéndose un poco, en lugar de dibujar una onda encima. */
@Composable
fun Modifier.pressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    origin: TransformOrigin = TransformOrigin.Center,
    source: MutableInteractionSource = remember { MutableInteractionSource() },
    onClick: () -> Unit
): Modifier {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(source, pressedScale) {
        source.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> scale.animateTo(pressedScale, tween(90))
                // Un toque muy corto también termina de hundirse antes de volver.
                is PressInteraction.Release -> {
                    scale.animateTo(pressedScale, tween(50))
                    scale.animateTo(1f, Motion.bounce())
                }
                is PressInteraction.Cancel -> scale.animateTo(1f, Motion.settle())
            }
        }
    }
    return this
        .graphicsLayer { scaleX = scale.value; scaleY = scale.value; transformOrigin = origin }
        .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

private val FromStart = TransformOrigin(0f, 0.5f)

/** El botón principal. Hay uno por pantalla como mucho. */
@Composable
fun LemonButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val fill by animateColorAsState(if (enabled) Lemon else Lemon.copy(alpha = 0.3f), Motion.quick(), label = "fondo")
    val ink by animateColorAsState(if (enabled) LemonInk else SoftInk, Motion.quick(), label = "texto")
    Box(
        modifier
            .fillMaxWidth()
            .pressable(enabled = enabled, pressedScale = 0.96f, onClick = onClick)
            .background(fill, CircleShape)
            .heightIn(min = 64.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = ink, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Ink,
    style: TextStyle = MaterialTheme.typography.labelLarge
) {
    Box(modifier.pressable(onClick = onClick).heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
        Text(text, color = color, style = style)
    }
}

@Composable
fun IconAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, iconSize: Dp = 26.dp) {
    Box(modifier.size(48.dp).pressable(pressedScale = 0.8f, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = Ink, modifier = Modifier.size(iconSize))
    }
}

/** Botón de más o menos: un toque da un paso y mantenerlo presionado repite cada vez más rápido. */
@Composable
fun StepAction(icon: ImageVector, label: String, onStep: () -> Unit, modifier: Modifier = Modifier, iconSize: Dp = 30.dp) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val step by rememberUpdatedState {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onStep()
    }
    var repeated by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        repeated = false
        if (!pressed) return@LaunchedEffect
        delay(420)
        repeated = true
        var pause = 170L
        while (true) {
            step()
            delay(pause)
            pause = (pause * 9 / 10).coerceAtLeast(55)
        }
    }
    // Al soltar después de repetir, el toque final no cuenta como otro paso.
    Box(
        modifier.size(48.dp).pressable(pressedScale = 0.75f, source = source) { if (!repeated) step() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Ink, modifier = Modifier.size(iconSize))
    }
}

/** Un valor que se cambia donde se lee, con un botón a cada lado. */
@Composable
fun SmallStepper(value: Int, name: String, onStep: (Int) -> Unit, text: String = "$value") {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepAction(LemonIcons.Minus, "Menos $name", { onStep(-1) }, iconSize = 20.dp)
        Box(Modifier.widthIn(min = 28.dp), contentAlignment = Alignment.Center) {
            RollingNumber(text, value.toDouble(), MaterialTheme.typography.titleLarge)
        }
        StepAction(LemonIcons.Plus, "Más $name", { onStep(1) }, iconSize = 20.dp)
    }
}

/** Una línea de una lista: el nombre a la izquierda y un dato suave a la derecha. */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    detail: String = "",
    sharedKey: String? = null,
    onClick: (() -> Unit)? = null
) {
    val touch = if (onClick == null) Modifier else Modifier.pressable(pressedScale = 0.96f, origin = FromStart, onClick = onClick)
    Row(
        modifier.fillMaxWidth().then(touch).heightIn(min = 56.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f)) {
            Text(title, Modifier.sharedName(sharedKey), style = MaterialTheme.typography.titleLarge)
        }
        if (detail.isNotEmpty()) {
            Text(
                detail, Modifier.widthIn(max = 190.dp),
                color = SoftInk, textAlign = TextAlign.End, style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
