package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk

/** Opciones de las que se elige una. La elegida se ensancha y se pinta. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Choice(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    // Alinea el texto de la primera opción, y no su borde, con el resto de la pantalla.
    val inset by animateDpAsState(if (options.first().first == selected) 0.dp else (-10).dp, Motion.settle(), label = "margen")
    FlowRow(modifier.offset { IntOffset(inset.roundToPx(), 0) }.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, text) ->
            val isSelected = value == selected
            val fill by animateColorAsState(if (isSelected) Lemon else Lemon.copy(alpha = 0f), Motion.quick(), label = "fondo")
            val ink by animateColorAsState(if (isSelected) Ink else SoftInk, Motion.quick(), label = "texto")
            val side by animateDpAsState(if (isSelected) 18.dp else 10.dp, Motion.settle(), label = "ancho")
            Box(
                Modifier
                    .pressable { onSelect(value) }
                    .semantics { this.selected = isSelected }
                    .background(fill, CircleShape)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = side),
                contentAlignment = Alignment.Center
            ) {
                Text(text, color = ink, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
