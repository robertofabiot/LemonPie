package com.example.lemonpieapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.domain.describeWeekDays
import com.example.lemonpieapp.ui.components.ConfirmDelete
import com.example.lemonpieapp.ui.components.IconAction
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.PromptPage
import com.example.lemonpieapp.ui.components.RollingNumber
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.StepAction
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.TitleField
import com.example.lemonpieapp.ui.components.UndoNotice
import com.example.lemonpieapp.ui.components.WeekDayPicker
import com.example.lemonpieapp.ui.components.bleed
import com.example.lemonpieapp.ui.components.pressable
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.components.rememberReorderState
import com.example.lemonpieapp.ui.components.reorderHandle
import com.example.lemonpieapp.ui.components.reorderItem
import com.example.lemonpieapp.ui.components.sharedName
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.RoutineViewModel
import com.example.lemonpieapp.ui.viewmodels.RoutinesViewModel

private fun routineKey(id: Int) = "rutina-$id"

@Composable
fun RoutinesScreen(
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit,
    onOpenExercises: () -> Unit,
    viewModel: RoutinesViewModel = hiltViewModel()
) {
    val routines by viewModel.routines.collectAsState()
    Page(hasTabs = true) {
        TabTitle("Rutinas") { IconAction(LemonIcons.Plus, "Crear rutina", onCreate, Modifier.offset(x = 11.dp)) }
        if (routines?.isEmpty() == true) SoftText("Toca + para crear la primera.", Modifier.padding(top = 8.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 16.dp, bottom = PageFade)) {
            items(routines.orEmpty(), key = { it.id }) { routine ->
                val days = describeWeekDays(routine.weekDays)
                ListRow(routine.name, Modifier.animateItem(), days, routineKey(routine.id)) { onOpen(routine.id) }
            }
            if (routines != null) {
                item(key = "ejercicios") {
                    ListRow("Mis ejercicios", Modifier.animateItem().padding(top = 32.dp), onClick = onOpenExercises)
                }
            }
        }
    }
}

@Composable
fun NewRoutineScreen(onBack: () -> Unit, onCreated: (Int) -> Unit, viewModel: RoutinesViewModel = hiltViewModel()) {
    var name by rememberSaveable { mutableStateOf("") }
    PromptPage(
        value = name,
        onValueChange = { name = it },
        placeholder = "Nombre",
        confirm = "Crear rutina",
        isValid = name.isNotBlank(),
        onConfirm = { viewModel.create(name, onCreated) },
        onBack = onBack
    )
}

/** Una rutina. No hay botón de guardar: cada cambio se guarda al hacerlo. */
@Composable
fun RoutineScreen(onBack: () -> Unit, onAddExercise: () -> Unit, viewModel: RoutineViewModel = hiltViewModel()) {
    // Al borrarla, su nombre sigue a la vista mientras la pantalla se va.
    val plan = rememberLast(viewModel.plan.collectAsState().value)
    val openId by viewModel.openId.collectAsState()
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var removed by remember { mutableStateOf<RoutineExerciseWithExercise?>(null) }

    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        bottom = {
            val last = rememberLast(removed)
            AnimatedVisibility(
                removed != null,
                enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
                exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
            ) {
                // Mientras el aviso se va, un segundo toque ya no encuentra nada que devolver.
                if (last != null) UndoNotice("Quitaste ${last.exercise.name}.", {
                    removed?.let { viewModel.restore(it.routineExercise) }
                    removed = null
                })
            }
            if (plan != null) TextAction("Borrar rutina", { isDeleting = true }, color = SoftInk)
        }
    ) {
        if (plan == null) return@Page
        TitleField(plan.routine.id, plan.routine.name, viewModel::rename, "Nombre de la rutina", routineKey(plan.routine.id))
        WeekDayPicker(plan.routine.weekDays, viewModel::toggleDay, Modifier.padding(top = 12.dp))
        ExerciseList(plan.exercises, openId, viewModel, onAddExercise, onRemove = {
            viewModel.remove(it.routineExercise)
            removed = it
        })
    }
    if (isDeleting && plan != null) {
        ConfirmDelete(
            question = "¿Borrar ${plan.routine.name}?",
            detail = "Los entrenamientos que ya hiciste se conservan.",
            onConfirm = { viewModel.delete(onBack) },
            onDismiss = { isDeleting = false }
        )
    }
}

@Composable
private fun ColumnScope.ExerciseList(
    exercises: List<RoutineExerciseWithExercise>,
    openId: Int?,
    viewModel: RoutineViewModel,
    onAdd: () -> Unit,
    onRemove: (RoutineExerciseWithExercise) -> Unit
) {
    // Mientras se arrastra, el orden cambia solo en la pantalla. Se guarda al soltar.
    var shown by remember(exercises) { mutableStateOf(exercises) }
    fun ids() = shown.map { it.routineExercise.id }
    fun move(from: Int, to: Int) {
        shown = shown.toMutableList().apply { add(to, removeAt(from)) }
    }

    val reorder = rememberReorderState(
        order = ::ids, onLift = viewModel::close, onMove = ::move, onDrop = { viewModel.reorder(ids()) }
    )
    LazyColumn(Modifier.weight(1f), reorder.list, contentPadding = PaddingValues(top = 20.dp, bottom = PageFade)) {
        itemsIndexed(shown, key = { _, item -> item.routineExercise.id }) { index, item ->
            val id = item.routineExercise.id
            // El que está en el aire sigue al dedo. Los demás se corren animados para hacerle lugar.
            val placement = if (reorder.lifted == id) Modifier else Modifier.animateItem()
            ExerciseEditor(
                item,
                isOpen = openId == id,
                modifier = placement.reorderItem(reorder, id),
                rowModifier = if (shown.size < 2) Modifier else Modifier.reorderHandle(reorder, id).semantics {
                    customActions = listOfNotNull(
                        moveAction("Subir", index > 0) { move(index, index - 1); viewModel.reorder(ids()) },
                        moveAction("Bajar", index < shown.lastIndex) { move(index, index + 1); viewModel.reorder(ids()) }
                    )
                },
                // Soltarlo después de arrastrarlo no cuenta como un toque.
                onToggle = { if (reorder.lifted == null) viewModel.toggleOpen(id) },
                onSets = { viewModel.changeSets(id, it) },
                onReps = { viewModel.changeReps(id, it) },
                onRemove = { onRemove(item) }
            )
        }
        item(key = "agregar") {
            TextAction("Agregar ejercicio", onAdd, Modifier.animateItem().padding(top = 8.dp))
        }
        if (shown.size >= 2) {
            item(key = "ayuda") {
                SoftText("Mantén presionado un ejercicio para moverlo.", Modifier.animateItem().padding(top = 12.dp))
            }
        }
    }
}

/** Para mover un ejercicio con un lector de pantalla, donde no se puede arrastrar. */
private fun moveAction(label: String, isPossible: Boolean, action: () -> Unit) =
    if (isPossible) CustomAccessibilityAction(label) { action(); true } else null

/** Un ejercicio de la rutina. Al tocarlo muestra debajo sus series y repeticiones. */
@Composable
private fun ExerciseEditor(
    item: RoutineExerciseWithExercise,
    isOpen: Boolean,
    modifier: Modifier,
    rowModifier: Modifier,
    onToggle: () -> Unit,
    onSets: (Int) -> Unit,
    onReps: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            rowModifier
                .fillMaxWidth()
                .pressable(pressedScale = 0.97f, onClick = onToggle)
                .heightIn(min = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                Text(item.exercise.name, Modifier.sharedName(exerciseKey(item.exercise.id)), style = MaterialTheme.typography.titleLarge)
            }
            AnimatedContent(
                isOpen,
                transitionSpec = { fadeIn(Motion.page()) togetherWith fadeOut(Motion.quick()) using SizeTransform(clip = false) },
                contentAlignment = Alignment.CenterEnd,
                label = "dato"
            ) { if (it) TextAction("Quitar", onRemove, color = SoftInk) else SoftText(item.goal) }
        }
        AnimatedVisibility(
            isOpen,
            enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
            exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
        ) { GoalEditor(item.routineExercise, onSets, onReps) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalEditor(goal: RoutineExercise, onSets: (Int) -> Unit, onReps: (Int) -> Unit) {
    FlowRow(Modifier.bleed(14.dp).padding(bottom = 12.dp)) {
        SmallStepper(goal.targetSets, "series", onSets)
        Box(Modifier.width(20.dp).height(48.dp), contentAlignment = Alignment.Center) { SoftText("×") }
        SmallStepper(goal.targetReps, "repeticiones", onReps)
    }
}

@Composable
private fun SmallStepper(value: Int, name: String, onStep: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepAction(LemonIcons.Minus, "Menos $name", { onStep(-1) }, iconSize = 20.dp)
        Box(Modifier.widthIn(min = 28.dp), contentAlignment = Alignment.Center) {
            RollingNumber("$value", value.toDouble(), MaterialTheme.typography.titleLarge)
        }
        StepAction(LemonIcons.Plus, "Más $name", { onStep(1) }, iconSize = 20.dp)
    }
}
