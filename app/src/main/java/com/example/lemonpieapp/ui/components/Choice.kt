package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.LemonInk
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk

private val ChoicePadding = 16.dp

/** Opciones de las que se elige una. Ninguna cambia de lugar: solo se pinta la elegida. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Choice(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(modifier.bleed(ChoicePadding).selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, text) -> ChoiceItem(text, value == selected) { onSelect(value) } }
    }
}

@Composable
private fun ChoiceItem(text: String, isSelected: Boolean, onSelect: () -> Unit) {
    val fill by animateColorAsState(if (isSelected) Lemon else Lemon.copy(alpha = 0f), Motion.quick(), label = "fondo")
    val ink by animateColorAsState(if (isSelected) LemonInk else SoftInk, Motion.quick(), label = "texto")
    val size by animateFloatAsState(if (isSelected) 1f else 0.8f, Motion.bounce(), label = "tamaño")
    Box(
        Modifier.pressable(onClick = onSelect).semantics { selected = isSelected },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.matchParentSize().graphicsLayer { scaleX = size; scaleY = size }.background(fill, CircleShape))
        Box(Modifier.heightIn(min = 48.dp).padding(horizontal = ChoicePadding), contentAlignment = Alignment.Center) {
            Text(text, color = ink, style = MaterialTheme.typography.titleLarge)
        }
    }
}
