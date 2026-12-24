package com.example.lemonpieapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.domain.NextRoutine
import com.example.lemonpieapp.domain.PlannedExercise
import com.example.lemonpieapp.domain.WeekDay
import com.example.lemonpieapp.ui.components.LemonButton
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.LocalPageScope
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.components.Title
import com.example.lemonpieapp.ui.components.pressable
import com.example.lemonpieapp.ui.components.sharedName
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.HomeState
import com.example.lemonpieapp.ui.viewmodels.HomeViewModel
import com.example.lemonpieapp.ui.viewmodels.TodayPlan

/** Hoy: la rutina del día, lista para empezar. Si no hay ninguna asignada, pregunta cuál. */
@Composable
fun HomeScreen(
    onStart: (Int) -> Unit,
    onOpenRoutine: (Int) -> Unit,
    onCreateRoutine: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    AnimatedContent(
        targetState = state,
        contentKey = { it?.chosen != null },
        transitionSpec = { fadeIn(Motion.pageAfter(Motion.NAME_TRAVEL)) togetherWith fadeOut(Motion.quick()) },
        label = "hoy"
    ) { home ->
        CompositionLocalProvider(LocalPageScope provides this) {
            when {
                home == null -> Page(hasTabs = true) {}
                home.chosen == null -> RoutinePicker(home, viewModel::choose, onCreateRoutine)
                else -> ChosenRoutine(home.routines, home.chosen, viewModel::choose, onStart, onOpenRoutine)
            }
        }
    }
}

private fun homeKey(routine: Routine) = "hoy-${routine.id}"

@Composable
private fun RoutinePicker(home: HomeState, onChoose: (Routine) -> Unit, onCreate: () -> Unit) {
    if (home.routines.isEmpty()) {
        Page(hasTabs = true, bottom = { LemonButton("Crear rutina", onCreate) }) {
            TabTitle("Aún no tienes rutinas")
            SoftText("Crea la primera para empezar a entrenar.", Modifier.padding(top = 8.dp))
        }
        return
    }
    Page(hasTabs = true) {
        val isFree = home.isDone || home.next != null
        TabTitle(if (home.isDone) "Listo por hoy" else if (isFree) "Hoy no toca" else "¿Qué entrenas hoy?")
        home.next?.let { SoftText(describeNext(it), Modifier.padding(top = 8.dp)) }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(top = 16.dp, bottom = PageFade),
            verticalArrangement = Arrangement.Bottom
        ) {
            if (isFree) item { SoftText("Entrenar igual", Modifier.padding(bottom = 8.dp)) }
            items(home.routines, key = { it.id }) { routine ->
                ListRow(routine.name, Modifier.animateItem(), sharedKey = homeKey(routine)) { onChoose(routine) }
            }
        }
    }
}

private fun describeNext(next: NextRoutine): String {
    val day = when (next.daysAhead) {
        1 -> "Mañana"
        WeekDay.entries.size -> "El próximo ${next.day.full}"
        else -> "El ${next.day.full}"
    }
    return "$day toca ${next.routine.name}."
}

@Composable
private fun ChosenRoutine(
    routines: List<Routine>,
    plan: TodayPlan,
    onChoose: (Routine) -> Unit,
    onStart: (Int) -> Unit,
    onOpen: (Int) -> Unit
) {
    var isMenuOpen by rememberSaveable { mutableStateOf(false) }
    val others = routines.filter { it.id != plan.routine.id }
    val arrow by animateFloatAsState(if (isMenuOpen) 180f else 0f, Motion.settle(), label = "flecha")
    val dim by animateFloatAsState(if (isMenuOpen) 0.3f else 1f, Motion.quick(), label = "atenuado")

    Page(
        hasTabs = true,
        bottom = {
            if (plan.exercises.isEmpty()) LemonButton("Agregar ejercicios", { onOpen(plan.routine.id) })
            else LemonButton(if (plan.isStarted) "Seguir" else "Empezar", { onStart(plan.routine.id) })
        }
    ) {
        Row(
            Modifier
                .padding(top = 20.dp)
                .pressable(enabled = others.isNotEmpty(), pressedScale = 0.97f) { isMenuOpen = !isMenuOpen }
                .heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                plan.routine,
                Modifier.weight(1f, fill = false),
                transitionSpec = {
                    (slideInVertically(Motion.settle()) { it / 2 } + fadeIn(Motion.quick())) togetherWith
                        (slideOutVertically(Motion.settle()) { -it / 2 } + fadeOut(Motion.quick()))
                },
                contentKey = { it.id },
                label = "rutina"
            ) { Title(it.name, Modifier.sharedName(homeKey(it))) }
            if (others.isNotEmpty()) {
                Icon(LemonIcons.Down, if (isMenuOpen) "Cerrar" else "Elegir otra rutina", Modifier.rotate(arrow), tint = SoftInk)
            }
        }
        AnimatedVisibility(
            isMenuOpen,
            enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
            exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
        ) {
            Column(Modifier.padding(top = 4.dp, bottom = 12.dp)) {
                others.forEach { routine ->
                    ListRow(routine.name) {
                        isMenuOpen = false
                        onChoose(routine)
                    }
                }
            }
        }
        AnimatedContent(
            plan,
            Modifier.weight(1f).alpha(dim),
            transitionSpec = {
                (slideInVertically(Motion.page()) { it / 24 } + fadeIn(Motion.page())) togetherWith fadeOut(Motion.quick())
            },
            contentKey = { it.routine.id },
            label = "ejercicios"
        ) { shown ->
            if (shown.exercises.isEmpty()) {
                SoftText("Esta rutina no tiene ejercicios.", Modifier.fillMaxWidth().padding(top = 8.dp))
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 8.dp, bottom = PageFade)) {
                    items(shown.exercises, key = { it.item.routineExercise.id }) { ExerciseRow(it) }
                }
            }
        }
    }
}

@Composable
private fun ExerciseRow(planned: PlannedExercise) {
    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f)) {
            Text(planned.item.exercise.name, style = MaterialTheme.typography.titleLarge)
            SoftText(planned.item.goal, Modifier.padding(top = 2.dp))
        }
        // La primera vez no hay peso todavía: se elige al empezar.
        planned.weight?.let { Text(formatWeight(it), style = MaterialTheme.typography.titleLarge) }
    }
}

/** Series por repeticiones: "4 × 10". */
val RoutineExerciseWithExercise.goal: String
    get() = "${routineExercise.targetSets} × ${routineExercise.targetReps}"
