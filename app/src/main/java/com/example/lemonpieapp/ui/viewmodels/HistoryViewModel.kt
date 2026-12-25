package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.PastWorkout
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.domain.WeightBlock
import com.example.lemonpieapp.domain.areComparableTo
import com.example.lemonpieapp.domain.genericWeights
import com.example.lemonpieapp.domain.result
import com.example.lemonpieapp.domain.step
import com.example.lemonpieapp.domain.weightBlocks
import com.example.lemonpieapp.ui.formatMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(repository: LemonPieRepository) : ViewModel() {

    /** Los entrenamientos por mes, del más nuevo al más viejo. Null mientras se lee la base. */
    val months: StateFlow<Map<String, List<PastWorkout>>?> =
        repository.pastWorkouts.map { workouts -> workouts.groupBy { formatMonth(it.startedAt) } }.asState(viewModelScope, null)
}

/** Un entrenamiento con lo que se hizo en él. */
data class WorkoutDetail(val workout: PastWorkout, val blocks: List<WeightBlock>)

@HiltViewModel
class PastWorkoutViewModel @Inject constructor(repository: LemonPieRepository, savedState: SavedStateHandle) : ViewModel() {

    private val sessionId: Int = checkNotNull(savedState["sessionId"])

    /** Null mientras se lee la base. */
    val detail: StateFlow<WorkoutDetail?> =
        combine(repository.pastWorkouts, repository.getSetsWithExercise(sessionId)) { workouts, sets ->
            workouts.find { it.id == sessionId }?.let { WorkoutDetail(it, weightBlocks(sets)) }
        }.asState(viewModelScope, null)
}

/** Una serie ya hecha que se está corrigiendo. */
data class SetCorrection(
    val exercise: Exercise,
    val record: SetRecord,
    /** Los pesos que se pueden elegir, de menor a mayor. */
    val weights: List<Weight>,
    /** Si es la única serie del entrenamiento. */
    val isOnly: Boolean
) {
    /** Null si la serie se hizo sin peso. */
    val weight: Weight? get() = record.result.weight.takeIf { it.value > 0 }
}

/** No hay botón de guardar: cada cambio se guarda al hacerlo. */
@HiltViewModel
class SetViewModel @Inject constructor(private val repository: LemonPieRepository, savedState: SavedStateHandle) : ViewModel() {

    private val setId: Int = checkNotNull(savedState["setId"])

    private val _correction = MutableStateFlow<SetCorrection?>(null)

    /** Null mientras se lee la base. */
    val correction: StateFlow<SetCorrection?> = _correction

    init {
        viewModelScope.launch {
            val (record, exercise) = repository.getSetWithExercise(setId) ?: return@launch
            val done = record.result.weight
            // Si se midió distinto que ahora, en placas o en kilos, se corrige en lo que se anotó.
            val available = repository.getWeights(exercise.equipmentTypeId).let { if (it.areComparableTo(done)) it else genericWeights(done.unit) }
            // El peso anotado puede no existir en el gimnasio de ahora, y tiene que poder volverse a él.
            val weights = (available + done).distinct().sortedBy { it.load }
            _correction.value = SetCorrection(exercise, record, weights, isOnly = repository.getSetsWithExercise(record.sessionId).first().size == 1)
        }
    }

    fun changeWeight(up: Boolean) = correct {
        val weight = weights.step(record.result.weight, up)
        record.copy(weightUsed = weight.value, unit = weight.unit)
    }

    fun changeReps(up: Boolean) = correct { record.copy(repsCompleted = (record.repsCompleted + if (up) 1 else -1).coerceAtLeast(0)) }

    fun setReserve(rir: Int) = correct { record.copy(rir = rir) }

    fun delete(onDone: () -> Unit) {
        val record = _correction.value?.record ?: return
        viewModelScope.launch {
            repository.deleteSet(record)
            onDone()
        }
    }

    private fun correct(change: SetCorrection.() -> SetRecord) {
        val before = _correction.value ?: return
        val record = before.change()
        if (record == before.record) return
        _correction.value = before.copy(record = record)
        viewModelScope.launch { repository.correctSet(record) }
    }
}
