package com.example.lemonpieapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.ui.components.Choice
import com.example.lemonpieapp.ui.components.ConfirmDelete
import com.example.lemonpieapp.ui.components.IconAction
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.PromptPage
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.Title
import com.example.lemonpieapp.ui.components.TitleField
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.ExerciseViewModel
import com.example.lemonpieapp.ui.viewmodels.ExercisesViewModel

fun exerciseKey(id: Int) = "ejercicio-$id"

@Composable
fun ExercisesScreen(
    onBack: () -> Unit,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit,
    viewModel: ExercisesViewModel = hiltViewModel()
) {
    val exercises by viewModel.exercises.collectAsState()
    ExerciseListPage("Mis ejercicios", exercises, "Toca + para crear el primero.", onBack, onOpen, onCreate)
}

/** Elige qué ejercicio agregar a una rutina. */
@Composable
fun AddExerciseScreen(onBack: () -> Unit, onCreate: () -> Unit, viewModel: ExercisesViewModel = hiltViewModel()) {
    val exercises by viewModel.exercises.collectAsState()
    // El elegido ya está en la rutina, pero sigue en la lista para que su nombre viaje desde ahí.
    var listWhenChosen by remember { mutableStateOf<List<Exercise>?>(null) }
    ExerciseListPage(
        "Agregar ejercicio", listWhenChosen ?: exercises, "Toca + para crear un ejercicio nuevo.", onBack,
        onOpen = { id ->
            if (listWhenChosen == null) {
                listWhenChosen = exercises
                viewModel.addToRoutine(id, onBack)
            }
        },
        onCreate
    )
}

@Composable
private fun ExerciseListPage(
    title: String,
    exercises: List<Exercise>?,
    emptyText: String,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit
) {
    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        action = { IconAction(LemonIcons.Plus, "Crear ejercicio", onCreate, Modifier.offset(x = 11.dp)) }
    ) {
        Title(title, Modifier.padding(top = 12.dp))
        if (exercises?.isEmpty() == true) SoftText(emptyText, Modifier.padding(top = 8.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 16.dp, bottom = PageFade)) {
            items(exercises.orEmpty(), key = { it.id }) { exercise ->
                ListRow(exercise.name, Modifier.animateItem(), sharedKey = exerciseKey(exercise.id)) { onOpen(exercise.id) }
            }
        }
    }
}

@Composable
fun NewExerciseScreen(onBack: () -> Unit, onCreated: () -> Unit, viewModel: ExercisesViewModel = hiltViewModel()) {
    val equipment by viewModel.equipment.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var equipmentId by rememberSaveable { mutableStateOf<Int?>(null) }
    var isUnilateral by rememberSaveable { mutableStateOf(false) }
    PromptPage(
        value = name,
        onValueChange = { name = it },
        placeholder = "Nombre",
        confirm = "Crear ejercicio",
        isValid = name.isNotBlank() && equipmentId != null,
        onConfirm = { equipmentId?.let { viewModel.create(name, it, isUnilateral, onCreated) } },
        onBack = onBack
    ) { ExerciseOptions(equipment, equipmentId, { equipmentId = it }, isUnilateral, { isUnilateral = it }) }
}

/** Un ejercicio. No hay botón de guardar: cada cambio se guarda al hacerlo. */
@Composable
fun ExerciseScreen(onBack: () -> Unit, viewModel: ExerciseViewModel = hiltViewModel()) {
    val state = rememberLast(viewModel.state.collectAsState().value)
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        bottom = { if (state != null) TextAction("Borrar ejercicio", { isDeleting = true }, color = SoftInk) }
    ) {
        if (state == null) return@Page
        val exercise = state.exercise
        TitleField(exercise.id, exercise.name, viewModel::rename, "Nombre del ejercicio", exerciseKey(exercise.id))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = PageFade)) {
            ExerciseOptions(
                state.equipment, exercise.equipmentTypeId, viewModel::setEquipment, exercise.isUnilateral, viewModel::setUnilateral
            )
        }
    }
    if (isDeleting && state != null) {
        ConfirmDelete(
            question = "¿Borrar ${state.exercise.name}?",
            detail = "También se quita de tus rutinas. Los entrenamientos que ya hiciste se conservan.",
            onConfirm = { viewModel.delete(onBack) },
            onDismiss = { isDeleting = false }
        )
    }
}

@Composable
private fun ColumnScope.ExerciseOptions(
    equipment: List<EquipmentType>,
    equipmentId: Int?,
    onEquipment: (Int) -> Unit,
    isUnilateral: Boolean,
    onUnilateral: (Boolean) -> Unit
) {
    Choice(equipment.map { it.id to it.label }, equipmentId, { if (it != null) onEquipment(it) }, Modifier.padding(top = 20.dp))
    Choice(
        listOf(false to "Los dos lados", true to "Un lado por vez"), isUnilateral, onUnilateral, Modifier.padding(top = 28.dp)
    )
    AnimatedContent(
        advice(equipment.find { it.id == equipmentId }, isUnilateral),
        Modifier.fillMaxWidth().padding(top = 16.dp),
        transitionSpec = { fadeIn(Motion.page()) togetherWith fadeOut(Motion.quick()) },
        label = "explicación"
    ) { SoftText(it) }
}

private val EquipmentType.label: String
    get() = if (loadType == LoadType.BODYWEIGHT) "Sin peso" else name

/** Qué se anota en cada serie, que es donde es fácil equivocarse. */
private fun advice(equipment: EquipmentType?, isUnilateral: Boolean): String {
    val weight = when {
        equipment == null -> null
        equipment.loadType == LoadType.PLATE_LOADED -> "Anota el peso total, con barra y discos."
        equipment.loadType == LoadType.BODYWEIGHT -> "Progresa sumando repeticiones."
        equipment.name.contains("mancuerna", ignoreCase = true) -> "Anota el peso de una mancuerna."
        else -> null
    }
    val reps = if (isUnilateral) "Cuenta las repeticiones del lado que hizo menos." else null
    return listOfNotNull(weight, reps).joinToString(" ")
}
