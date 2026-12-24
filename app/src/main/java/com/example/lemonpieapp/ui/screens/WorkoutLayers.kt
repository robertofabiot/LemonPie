package com.example.lemonpieapp.ui.screens

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.R
import com.example.lemonpieapp.ui.components.IconAction
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.PageMargin
import com.example.lemonpieapp.ui.components.RollingNumber
import com.example.lemonpieapp.ui.components.SystemIconsOnLemon
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.Title
import com.example.lemonpieapp.ui.components.circleReveal
import com.example.lemonpieapp.ui.components.numberStyle
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.formatClock
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.LemonInk
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.OnLemon
import com.example.lemonpieapp.ui.theme.Paper
import com.example.lemonpieapp.ui.viewmodels.Rest
import com.example.lemonpieapp.ui.viewmodels.WorkoutState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.exp

/** El descanso: el amarillo llena la pantalla y baja a medida que pasa el tiempo. */
@Composable
fun RestLayer(
    rest: Rest?,
    next: WorkoutState.Training?,
    from: Offset,
    onExit: () -> Unit,
    onCorrect: () -> Unit,
    onChange: (Int) -> Unit,
    onEnd: () -> Unit
) {
    val shown = rememberLast(rest)
    AnimatedVisibility(rest != null, enter = EnterTransition.None, exit = ExitTransition.None) {
        val reveal by transition.animateFloat({ tween(Motion.REVEAL, easing = Motion.Ease) }, "aparición") {
            if (it == EnterExitState.PreEnter) 0f else 1f
        }
        val drain by transition.animateFloat({ tween(Motion.PAGE, easing = LinearEasing) }, "vaciado") {
            if (it == EnterExitState.PostExit) 1f else 0f
        }
        if (shown != null) {
            RestContent(shown, next, isRunning = rest != null, from, { reveal }, { drain }, onExit, onCorrect, onChange, onEnd)
        }
    }
}

@Composable
private fun RestContent(
    rest: Rest,
    next: WorkoutState.Training?,
    isRunning: Boolean,
    from: Offset,
    reveal: () -> Float,
    drain: () -> Float,
    onExit: () -> Unit,
    onCorrect: () -> Unit,
    onChange: (Int) -> Unit,
    onEnd: () -> Unit
) {
    val current by rememberUpdatedState(rest)
    val end by rememberUpdatedState(onEnd)
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var level by remember { mutableFloatStateOf(rest.levelAt(now)) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            withInfiniteAnimationFrameMillis {
                val frame = SystemClock.elapsedRealtime()
                // Sigue de cerca al tiempo real, para que sumar o quitar segundos no dé un salto.
                val follow = 1f - exp(-(frame - now) / 90f)
                level += (current.levelAt(frame) - level) * follow
                now = frame
            }
            if (now >= current.endsAt) {
                end()
                break
            }
        }
    }
    // Redondea hacia arriba: el reloj llega a 0:00 justo cuando termina.
    val seconds by remember { derivedStateOf { ((current.endsAt - now + 999) / 1000).coerceAtLeast(0) } }

    val reachesTop by remember { derivedStateOf { level > 0.98f } }
    val reachesBottom by remember { derivedStateOf { level > 0.02f } }
    SystemIconsOnLemon(top = isRunning && reachesTop, bottom = isRunning && reachesBottom)

    val paper = Paper
    val lemon = Lemon
    val lemonInk = LemonInk
    /** Hasta dónde llega el amarillo, desde abajo. */
    fun DrawScope.lemonHeight() = size.height * level * (1f - Motion.Ease.transform(drain()))
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures {} } // La capa de abajo no recibe toques
            .circleReveal(from, reveal)
            .drawBehind {
                // Al terminar se va primero el texto, después el fondo, y el amarillo baja todo el tiempo.
                drawRect(paper, alpha = ((0.6f - drain()) * 3f).coerceIn(0f, 1f))
                val height = lemonHeight()
                drawRect(lemon, Offset(0f, size.height - height), Size(size.width, height))
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .graphicsLayer {
                    alpha = ((reveal() - 0.45f) * 2.5f).coerceIn(0f, 1f) * (1f - drain() * 4f).coerceIn(0f, 1f)
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    // El borde del amarillo pasa por detrás de las letras: la parte que queda sobre él cambia de color.
                    val height = lemonHeight()
                    drawRect(lemonInk, Offset(0f, size.height - height), Size(size.width, height), blendMode = BlendMode.SrcAtop)
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth().height(48.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                IconAction(LemonIcons.Close, "Salir del entrenamiento", onExit, Modifier.offset(x = (-12).dp))
                TextAction("Corregir serie", onCorrect)
            }
            Spacer(Modifier.weight(0.42f))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val text = formatClock(seconds)
                RollingNumber(
                    text, seconds.toDouble(), numberStyle(text, 120.dp, maxWidth).copy(color = Ink),
                    Modifier.offset(x = (-4).dp), isClock = true
                )
            }
            val action = MaterialTheme.typography.titleLarge
            Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(32.dp)) {
                TextAction("− 30 s", { onChange(-30) }, style = action)
                TextAction("+ 30 s", { onChange(30) }, style = action)
            }
            Spacer(Modifier.weight(0.58f))
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Text(next?.let { nextText(it) }.orEmpty(), Modifier.weight(1f), color = Ink, style = MaterialTheme.typography.bodyLarge)
                TextAction("Saltar", onEnd, style = action)
            }
        }
    }
}

private fun nextText(next: WorkoutState.Training) =
    if (next.setNumber == 1) "Sigue ${next.exerciseName}" else "Sigue la serie ${next.setNumber} de ${next.totalSets}"

private fun Rest.levelAt(now: Long): Float =
    if (totalMillis <= 0) 0f else ((endsAt - now).toFloat() / totalMillis).coerceIn(0f, 1f)

/** El final: el amarillo ya no baja y aparece el pastel. */
@Composable
fun FinishLayer(isVisible: Boolean, from: Offset, onDone: () -> Unit) {
    AnimatedVisibility(isVisible, enter = EnterTransition.None, exit = ExitTransition.None) {
        val reveal by transition.animateFloat({ tween(Motion.REVEAL, easing = Motion.Ease) }, "aparición") {
            if (it == EnterExitState.PreEnter) 0f else 1f
        }
        val title = remember { Animatable(0f) }
        val pie = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            delay(220)
            launch { title.animateTo(1f, Motion.page()) }
            delay(120)
            pie.animateTo(1f, Motion.bounce())
        }
        SystemIconsOnLemon(top = true, bottom = true)
        OnLemon {
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures {} }
                    .circleReveal(from) { reveal }
                    .background(Lemon),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(start = PageMargin, end = PageMargin, top = 36.dp, bottom = 24.dp)
                ) {
                    Title(
                        "You deserve\na LemonPie!",
                        Modifier.graphicsLayer { alpha = title.value; translationY = (1f - title.value) * 24.dp.toPx() }
                    )
                    Image(
                        painterResource(R.drawable.lemon_pie), contentDescription = null,
                        Modifier
                            .weight(1f)
                            .align(Alignment.CenterHorizontally)
                            .widthIn(max = 280.dp)
                            .graphicsLayer {
                                alpha = (pie.value * 3f).coerceIn(0f, 1f)
                                scaleX = 0.4f + 0.6f * pie.value
                                scaleY = scaleX
                                rotationZ = (1f - pie.value) * -18f
                            }
                    )
                    TextAction("Listo", onDone, Modifier.align(Alignment.End), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
