package com.example.lemonpieapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.rest.RestNotice
import com.example.lemonpieapp.ui.components.LemonButton
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.LocalPageScope
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.ReserveChoice
import com.example.lemonpieapp.ui.components.RollingNumber
import com.example.lemonpieapp.ui.components.SetNumbers
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.Title
import com.example.lemonpieapp.ui.components.WeightWheel
import com.example.lemonpieapp.ui.components.numberHeight
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.components.sharedName
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.WorkoutState
import com.example.lemonpieapp.ui.viewmodels.WorkoutViewModel
import kotlinx.coroutines.delay

/**
 * El entrenamiento. La serie, el descanso y el final son capas de una misma pantalla: el círculo
 * que se toca al anotar crece hasta ser el fondo de la capa siguiente.
 */
@Composable
fun WorkoutScreen(onExit: () -> Unit, viewModel: WorkoutViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val rest by viewModel.rest.collectAsState()
    val training = rememberLast(state as? WorkoutState.Training)
    val isFinished = state is WorkoutState.Finished
    // La serie siguiente se pone debajo recién cuando el descanso ya la tapa.
    var shown by remember { mutableStateOf(training) }
    LaunchedEffect(training, rest == null) {
        if (rest != null) delay(Motion.REVEAL.toLong())
        shown = training
    }
    var tapped by remember { mutableStateOf(Offset.Unspecified) }
    val exit = { viewModel.leave(); onExit() }
    BackHandler(onBack = exit)
    AskForNotices(isResting = rest != null, viewModel::shouldAskForNotices)

    Box(Modifier.fillMaxSize()) {
        // Mientras otra capa la tapa, un lector de pantalla tampoco debe encontrarla.
        val covered = if (rest != null || isFinished) Modifier.clearAndSetSemantics {} else Modifier
        TrainingLayer(
            shown, exit, viewModel::chooseWeight, viewModel::changeWeight, { up -> viewModel.changeReps(if (up) 1 else -1) },
            onSave = { rir, center -> tapped = center; viewModel.saveSet(rir) },
            modifier = covered
        )
        RestLayer(
            rest, training, tapped,
            onExit = exit,
            onCorrect = viewModel::correctLastSet,
            onChange = viewModel::changeRest,
            onEnd = viewModel::endRest
        )
        FinishLayer(isFinished, tapped, exit)
    }
}

/** En el primer descanso pide permiso para avisar cuando termine. Se pregunta una sola vez. */
@Composable
private fun AskForNotices(isResting: Boolean, shouldAsk: () -> Boolean) {
    val context = LocalContext.current
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(isResting) {
        if (!isResting || RestNotice.canShow(context) || !shouldAsk()) return@LaunchedEffect
        delay(Motion.REVEAL.toLong())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
private fun TrainingLayer(
    set: WorkoutState.Training?,
    onExit: () -> Unit,
    onChoose: (Weight) -> Unit,
    onWeight: (Boolean) -> Unit,
    onReps: (Boolean) -> Unit,
    onSave: (Int, Offset) -> Unit,
    modifier: Modifier
) {
    Page(
        modifier,
        navigation = LemonIcons.Close,
        navigationLabel = "Salir del entrenamiento",
        onNavigation = onExit,
        action = { if (set?.mustChooseWeight == false) SetCounter(set.setNumber, set.totalSets) }
    ) {
        if (set == null) return@Page
        AnimatedContent(
            set,
            contentKey = { it.mustChooseWeight },
            transitionSpec = { fadeIn(Motion.pageAfter(Motion.NAME_TRAVEL)) togetherWith fadeOut(Motion.quick()) },
            label = "serie"
        ) { shown ->
            CompositionLocalProvider(LocalPageScope provides this) {
                if (shown.mustChooseWeight) FirstWeight(shown, onChoose)
                else SetNumbers(
                    shown.weight, shown.reps, shown.isUnilateral, onWeight, onReps,
                    weightModifier = Modifier.sharedName(weightKey(shown)),
                    title = { ExerciseTitle(shown) },
                    note = { FailedSetNote(shown) }
                ) { ReserveChoice(onChoose = onSave) }
            }
        }
    }
}

private fun titleKey(set: WorkoutState.Training) = "serie-${set.exerciseId}"
private fun weightKey(set: WorkoutState.Training) = "peso-${set.exerciseId}"

/** La primera vez que se hace un ejercicio, el peso lo elige quien entrena. */
@Composable
private fun FirstWeight(set: WorkoutState.Training, onChoose: (Weight) -> Unit) {
    var chosen by remember(set.exerciseId) { mutableStateOf(set.weights.first()) }
    BoxWithConstraints {
        val numberHeight = numberHeight(maxHeight)
        Column(Modifier.fillMaxSize().padding(bottom = 24.dp)) {
            ExerciseTitle(set)
            val what = if (chosen.unit == WeightUnit.STACK) "con cuántas placas" else "con qué peso"
            SoftText("Primera vez: elige $what empezar.", Modifier.padding(top = 8.dp))
            WeightWheel(set.weights, { chosen = it }, numberHeight, Modifier.weight(1f).fillMaxWidth(), weightKey(set))
            LemonButton("Empezar con ${formatWeight(chosen)}", { onChoose(chosen) })
        }
    }
}

@Composable
private fun SetCounter(number: Int, total: Int) {
    val style = MaterialTheme.typography.bodyLarge.copy(color = SoftInk)
    Row(Modifier.clearAndSetSemantics { contentDescription = "Serie $number de $total" }) {
        Text("Serie ", style = style)
        RollingNumber("$number", number.toDouble(), style)
        Text(" de $total", style = style)
    }
}

@Composable
private fun ExerciseTitle(set: WorkoutState.Training) {
    AnimatedContent(
        set,
        Modifier.fillMaxWidth().padding(top = 14.dp),
        transitionSpec = {
            (slideInHorizontally(Motion.page()) { it / 4 } + fadeIn(Motion.page())) togetherWith
                (slideOutHorizontally(Motion.page()) { -it / 4 } + fadeOut(Motion.quick()))
        },
        contentKey = { it.exerciseId },
        label = "ejercicio"
    ) { shown -> Title(shown.exerciseName, Modifier.sharedName(titleKey(shown))) }
}

/** Por qué bajó el peso. Se va si se vuelve al de antes. */
@Composable
private fun FailedSetNote(set: WorkoutState.Training) {
    val failed = set.failedSet?.takeIf { set.weight != null && set.weight.load < it.weight.load }
    val shown = rememberLast(failed)
    AnimatedVisibility(
        failed != null,
        enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
        exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
    ) {
        if (shown != null) {
            SoftText(
                "Bajó de ${formatWeight(shown.weight.value)}: hiciste ${shown.reps} de ${set.targetReps}.",
                Modifier.padding(top = 4.dp)
            )
        }
    }
}
