package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.domain.WeightBlock
import com.example.lemonpieapp.ui.components.Confirm
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.ReserveChoice
import com.example.lemonpieapp.ui.components.SetNumbers
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.Title
import com.example.lemonpieapp.ui.components.pressable
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.components.sharedName
import com.example.lemonpieapp.ui.formatDate
import com.example.lemonpieapp.ui.formatDay
import com.example.lemonpieapp.ui.formatMonth
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.HistoryViewModel
import com.example.lemonpieapp.ui.viewmodels.PastWorkoutViewModel
import com.example.lemonpieapp.ui.viewmodels.SetViewModel

private fun workoutKey(id: Int) = "entrenamiento-$id"
private fun doneExerciseKey(id: Int) = "hecho-$id"
private fun doneRepsKey(setId: Int) = "hechas-$setId"

/** Los entrenamientos hechos. El mes en curso no lleva título: se da por entendido. */
@Composable
fun HistoryScreen(onOpen: (Int) -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val months by viewModel.months.collectAsState()
    Page(hasTabs = true) {
        TabTitle("Historial")
        if (months?.isEmpty() == true) SoftText("Aquí van a aparecer tus entrenamientos.", Modifier.padding(top = 8.dp))
        val thisMonth = formatMonth(System.currentTimeMillis())
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 16.dp, bottom = PageFade)) {
            months.orEmpty().forEach { (month, workouts) ->
                if (month != thisMonth) item(month) { SoftText(month, Modifier.animateItem().padding(top = 28.dp, bottom = 4.dp)) }
                items(workouts, key = { it.id }) { workout ->
                    ListRow(workout.routineName, Modifier.animateItem(), formatDay(workout.startedAt), workoutKey(workout.id)) { onOpen(workout.id) }
                }
            }
        }
    }
}

@Composable
fun PastWorkoutScreen(onBack: () -> Unit, onOpenSet: (Int) -> Unit, viewModel: PastWorkoutViewModel = hiltViewModel()) {
    val detail = rememberLast(viewModel.detail.collectAsState().value)
    Page(navigation = LemonIcons.Back, onNavigation = onBack) {
        if (detail == null) return@Page
        val (workout, blocks) = detail
        Title(workout.routineName, Modifier.padding(top = 12.dp).sharedName(workoutKey(workout.id)))
        SoftText(formatDate(workout.startedAt), Modifier.padding(top = 8.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 4.dp, bottom = PageFade)) {
            items(blocks, key = { it.sets.first().id }) { BlockRow(it, Modifier.animateItem(), onOpenSet) }
        }
    }
}

/** Series con el mismo peso: arriba las repeticiones y abajo la reserva de cada una. Se tocan para corregirlas. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlockRow(block: WeightBlock, modifier: Modifier, onOpenSet: (Int) -> Unit) {
    val weightStyle = MaterialTheme.typography.bodyLarge
    Column(modifier.fillMaxWidth().padding(top = if (block.isFirst) 26.dp else 4.dp)) {
        if (block.isFirst) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f).alignByBaseline()) {
                    Text(block.exercise.name, Modifier.sharedName(doneExerciseKey(block.exercise.id)), style = MaterialTheme.typography.titleLarge)
                }
                block.weight?.let { Text(formatWeight(it), Modifier.alignByBaseline(), style = weightStyle) }
            }
        }
        Row(Modifier.padding(top = 2.dp).semantics { isTraversalGroup = true }, verticalAlignment = Alignment.Bottom) {
            FlowRow(Modifier.weight(1f)) { block.sets.forEach { set -> SetCell(set) { onOpenSet(set.id) } } }
            Column(Modifier.padding(bottom = 3.dp), horizontalAlignment = Alignment.End) {
                // Un cambio de peso va a la altura de sus repeticiones, y se lee antes que ellas.
                if (!block.isFirst) block.weight?.let {
                    val lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                    Text(formatWeight(it), Modifier.semantics { traversalIndex = -1f }, style = weightStyle.copy(lineHeight = lineHeight))
                }
                SoftText("RIR", Modifier.clearAndSetSemantics {})
            }
        }
    }
}

@Composable
private fun SetCell(set: SetRecord, onOpen: () -> Unit) {
    val reserve = if (set.rir == 3) "3+" else "${set.rir}"
    Column(
        Modifier
            .pressable(pressedScale = 0.85f, onClick = onOpen)
            .clearAndSetSemantics {
                contentDescription = "${set.repsCompleted} repeticiones, RIR $reserve"
                onClick("Corregir") { onOpen(); true }
            }
            .widthIn(min = 56.dp)
            .heightIn(min = 52.dp),
        Arrangement.Center
    ) {
        Text("${set.repsCompleted}", Modifier.sharedName(doneRepsKey(set.id)), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal))
        SoftText(reserve)
    }
}

@Composable
fun SetScreen(onBack: () -> Unit, onWorkoutDeleted: () -> Unit, viewModel: SetViewModel = hiltViewModel()) {
    val state by viewModel.correction.collectAsState()
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        action = { TextAction("Borrar serie", { isDeleting = true }, color = SoftInk, style = MaterialTheme.typography.bodyLarge) }
    ) {
        val correction = state ?: return@Page
        val (exercise, record) = correction
        SetNumbers(
            correction.weight, record.repsCompleted, exercise.isUnilateral, viewModel::changeWeight, viewModel::changeReps,
            repsModifier = Modifier.sharedName(doneRepsKey(record.id)),
            title = { Title(exercise.name, Modifier.padding(top = 14.dp).sharedName(doneExerciseKey(exercise.id))) }
        ) { ReserveChoice(record.rir) { rir, _ -> viewModel.setReserve(rir) } }
    }
    val isOnly = state?.isOnly == true
    if (isDeleting) {
        Confirm(
            question = "¿Borrar esta serie?",
            detail = if (isOnly) "Es la única, así que también se borra el entrenamiento." else "El próximo peso se calcula sin ella.",
            onConfirm = { viewModel.delete(if (isOnly) onWorkoutDeleted else onBack) },
            onDismiss = { isDeleting = false }
        )
    }
}
