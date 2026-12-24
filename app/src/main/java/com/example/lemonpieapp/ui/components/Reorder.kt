package com.example.lemonpieapp.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.Paper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Qué tan rápido se desliza la lista al arrastrar algo fuera de ella. */
private const val EDGE_SPEED = 0.15f

/**
 * Cambia el orden de una lista arrastrando sus elementos después de mantenerlos presionados.
 * Los elementos que se ordenan van primero en la lista y su clave es su id.
 */
@Stable
class ReorderState internal constructor(
    val list: LazyListState,
    private val scope: CoroutineScope,
    private val haptics: HapticFeedback
) {
    internal var order: () -> List<Int> = { emptyList() }
    internal var onLift: () -> Unit = {}
    internal var onMove: (from: Int, to: Int) -> Unit = { _, _ -> }
    internal var onDrop: () -> Unit = {}

    /** El elemento que está en el aire, también mientras baja a su lugar. */
    var lifted by mutableStateOf<Int?>(null)
        private set
    internal var isHeld by mutableStateOf(false)
        private set

    // Dónde estaba al levantarlo y cuánto se movió el dedo desde entonces.
    private var start = 0
    private var distance by mutableFloatStateOf(0f)
    private var landing: Job? = null

    private fun current(): LazyListItemInfo? = list.layoutInfo.visibleItemsInfo.find { it.key == lifted }

    /** Cuánto se dibuja corrido respecto del lugar que ocupa ahora en la lista. */
    internal fun offset(): Float = current()?.let { start + distance - it.offset } ?: 0f

    internal fun lift(id: Int) {
        val item = list.layoutInfo.visibleItemsInfo.find { it.key == id } ?: return
        landing?.cancel()
        start = item.offset
        distance = 0f
        lifted = id
        isHeld = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onLift()
    }

    internal fun drag(change: Float) {
        distance += change
        val item = current() ?: return
        val ids = order()
        // Después de un cambio, espera a que la lista se acomode antes de comparar otra vez.
        if (ids.getOrNull(item.index) != lifted) return

        val top = start + distance
        val target = list.layoutInfo.visibleItemsInfo.find { other ->
            val middle = other.offset + other.size / 2f
            other.index in ids.indices &&
                ((other.index < item.index && top < middle) || (other.index > item.index && top + item.size > middle))
        } ?: return

        // La lista se ancla a su primer elemento: sin esto, al moverlo se deslizaría con él.
        if (minOf(item.index, target.index) == list.firstVisibleItemIndex) {
            list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onMove(item.index, target.index)
    }

    internal suspend fun scrollAtEdges() {
        val item = current() ?: return
        val top = start + distance
        val view = list.layoutInfo
        val bottomEdge = view.viewportEndOffset - view.afterContentPadding
        val outside = when {
            top < 0 -> top
            top + item.size > bottomEdge -> top + item.size - bottomEdge
            else -> return
        }
        if (list.scrollBy(outside * EDGE_SPEED) != 0f) drag(0f)
    }

    internal fun drop() {
        if (!isHeld) return
        isHeld = false
        onDrop()
        landing = scope.launch {
            animate(offset(), 0f, animationSpec = Motion.settle()) { value, _ ->
                distance = value - start + (current()?.offset ?: 0)
            }
            lifted = null
        }
    }
}

/**
 * @param order los ids en el orden que se ve ahora.
 * @param onMove cambia de posición un elemento en la pantalla.
 * @param onDrop guarda el orden al soltar.
 */
@Composable
fun rememberReorderState(
    order: () -> List<Int>,
    onLift: () -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onDrop: () -> Unit
): ReorderState {
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val state = remember(list, scope, haptics) { ReorderState(list, scope, haptics) }
    SideEffect {
        state.order = order
        state.onLift = onLift
        state.onMove = onMove
        state.onDrop = onDrop
    }
    LaunchedEffect(state.isHeld) {
        while (state.isHeld) {
            withFrameNanos {}
            state.scrollAtEdges()
        }
    }
    return state
}

/** Lo que se mueve al arrastrar. */
@Composable
fun Modifier.reorderItem(state: ReorderState, id: Int): Modifier {
    val isLifted = state.lifted == id
    val scale by animateFloatAsState(if (isLifted && state.isHeld) 1.03f else 1f, Motion.settle(), label = "levantado")
    val paper = Paper
    return this
        .zIndex(if (isLifted) 1f else 0f)
        .graphicsLayer {
            translationY = if (isLifted) state.offset() else 0f
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0.5f)
        }
        .drawBehind { if (isLifted) drawRect(paper) }
}

/** La parte de un elemento desde la que se lo arrastra. */
fun Modifier.reorderHandle(state: ReorderState, id: Int): Modifier = pointerInput(state, id) {
    detectDragGesturesAfterLongPress(
        onDragStart = { state.lift(id) },
        onDragEnd = state::drop,
        onDragCancel = state::drop
    ) { change, amount ->
        change.consume()
        state.drag(amount.y)
    }
}
