package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Lo que ocupa cada peso, y lo que se corren los vecinos para dejar lugar al elegido. */
private val Slot = 62.dp
private val Spread = 38.dp

/**
 * Una rueda para elegir un peso entre los que hay. El del centro es el elegido y se ve enorme;
 * los demás se achican al alejarse. Tocar uno lo lleva al centro.
 *
 * @param chosenKey el peso elegido viaja hasta el lugar con la misma clave en la pantalla siguiente.
 */
@Composable
fun WeightWheel(
    weights: List<Weight>,
    onChange: (Weight) -> Unit,
    numberHeight: Dp,
    modifier: Modifier = Modifier,
    chosenKey: String? = null
) {
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val change by rememberUpdatedState(onChange)
    val chosen by remember { derivedStateOf { state.layoutInfo.run { visibleItemsInfo.minByOrNull { abs(distance(it)) }?.index ?: 0 } } }
    LaunchedEffect(weights) {
        snapshotFlow { chosen }.collectIndexed { i, index ->
            if (i > 0) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            weights.getOrNull(index)?.let(change)
        }
    }
    // Con kg y lb mezclados, el número solo no alcanza para saber cuál es.
    val isMixed = weights.distinctBy { it.unit }.size > 1

    BoxWithConstraints(modifier) {
        val texts = remember(weights) { weights.map { if (isMixed) formatWeight(it) else formatWeight(it.value) } }
        val style = numberStyle(texts.maxBy { it.length }, numberHeight, maxWidth)
        val near = MaterialTheme.typography.headlineLarge.fontSize.value / style.fontSize.value
        val far = MaterialTheme.typography.titleLarge.fontSize.value / style.fontSize.value
        LazyColumn(
            Modifier.fillMaxSize(),
            state,
            contentPadding = PaddingValues(vertical = (maxHeight - Slot) / 2),
            flingBehavior = rememberSnapFlingBehavior(state)
        ) {
            itemsIndexed(texts) { index, text ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(Slot)
                        .clickable(remember { MutableInteractionSource() }, indication = null) {
                            scope.launch { state.animateScrollToItem(index) }
                        }
                        .semantics(mergeDescendants = true) {
                            contentDescription = formatWeight(weights[index])
                            selected = index == chosen
                        }
                        .graphicsLayer {
                            val offset = state.layoutInfo.run { visibleItemsInfo.find { it.index == index }?.let(::distance) } ?: 0f
                            val away = abs(offset)
                            scaleX = if (away < 1f) lerp(1f, near, away) else lerp(near, far, (away - 1f).coerceAtMost(1f))
                            scaleY = scaleX
                            translationY = Spread.toPx() * offset.coerceIn(-1f, 1f)
                            // Se desvanece antes de llegar al borde, donde se vería cortado.
                            val edge = state.layoutInfo.viewportSize.height / 2f - abs(offset * size.height + translationY)
                            alpha = ((edge - 14.dp.toPx()) / 24.dp.toPx()).coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            // El número es más alto que su lugar: así no se recorta al desvanecerse.
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    val color by animateColorAsState(if (index == chosen) Ink else SoftInk, Motion.quick(), label = "color")
                    Text(
                        text,
                        Modifier
                            .clearAndSetSemantics {}
                            .wrapContentSize(Alignment.CenterStart, unbounded = true)
                            .sharedName(chosenKey.takeIf { index == chosen }),
                        color = color, style = style, maxLines = 1, softWrap = false
                    )
                }
            }
        }
    }
}

/** A cuántos lugares del centro está un peso. Negativo si está más arriba. */
private fun LazyListLayoutInfo.distance(item: LazyListItemInfo): Float {
    val center = (viewportStartOffset + viewportEndOffset) / 2f
    return (item.offset + item.size / 2f - center) / item.size
}
