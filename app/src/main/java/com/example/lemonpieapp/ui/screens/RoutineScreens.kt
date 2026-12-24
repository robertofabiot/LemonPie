package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.domain.describeWeekDays
import com.example.lemonpieapp.ui.components.ConfirmDelete
import com.example.lemonpieapp.ui.components.IconAction
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.PromptPage
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.TitleField
import com.example.lemonpieapp.ui.components.WeekDayPicker
import com.example.lemonpieapp.ui.components.rememberLast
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
fun RoutineScreen(onBack: () -> Unit, viewModel: RoutineViewModel = hiltViewModel()) {
    // Al borrarla, su nombre sigue a la vista mientras la pantalla se va.
    val plan = rememberLast(viewModel.plan.collectAsState().value)
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        bottom = { if (plan != null) TextAction("Borrar rutina", { isDeleting = true }, color = SoftInk) }
    ) {
        if (plan == null) return@Page
        TitleField(plan.routine.id, plan.routine.name, viewModel::rename, "Nombre de la rutina", routineKey(plan.routine.id))
        WeekDayPicker(plan.routine.weekDays, viewModel::toggleDay, Modifier.padding(top = 12.dp))
        if (plan.exercises.isEmpty()) SoftText("Esta rutina no tiene ejercicios.", Modifier.padding(top = 8.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 16.dp, bottom = PageFade)) {
            items(plan.exercises, key = { it.routineExercise.id }) { ListRow(it.exercise.name, detail = it.goal) }
        }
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
