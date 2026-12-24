package com.example.lemonpieapp.ui.components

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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Lemon

/** Tocar una opción anota la serie: es el único paso para guardarla. */
@Composable
fun ReserveChoice(modifier: Modifier, onSave: (Int, Offset) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Column(modifier) {
        SoftText("¿Cuántas más podías hacer?")
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), Arrangement.spacedBy(18.dp)) {
            listOf("0", "1", "2", "3+").forEachIndexed { rir, text ->
                var center by remember { mutableStateOf(Offset.Unspecified) }
                Box(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .onGloballyPositioned { center = it.boundsInRoot().center }
                        .pressable(pressedScale = 0.88f) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSave(rir, center)
                        }
                        .semantics { contentDescription = "Podía hacer $text más. Anotar serie" }
                        .background(Lemon, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(text, Modifier.clearAndSetSemantics {}, color = Ink, style = MaterialTheme.typography.titleLarge) }
            }
        }
    }
}
