package com.example.lemonpieapp.ui.viewmodels

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface WorkoutState {
    data object Loading : WorkoutState

    /** La serie que se está por anotar, con los valores que muestra la pantalla. */
    data class Training(
        val exerciseId: Int,
        val exerciseName: String,
        val setNumber: Int,
        val totalSets: Int,
        /** Null si el ejercicio se hace sin peso. */
        val weight: Double?,
        val reps: Int,
        val isUnilateral: Boolean
    ) : WorkoutState

    data object Finished : WorkoutState
}

/**
 * Un descanso en curso. Guarda la hora en que termina, y no los segundos que faltan, para que
 * siga siendo exacto si la app pasa a segundo plano. Las horas son de [SystemClock.elapsedRealtime].
 */
data class Rest(val endsAt: Long, val totalMillis: Long)

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    savedState: SavedStateHandle
) : ViewModel() {

    private val routineId: Int = checkNotNull(savedState["routineId"])

    /** Null hasta anotar la primera serie: abrir el entrenamiento y salir no deja nada guardado. */
    private var sessionId: Int? = null

    /** Todas las series de la rutina, una detrás de otra. */
    private var plan: List<PlannedSet> = emptyList()
    private var position = 0
    private var weight = INITIAL_WEIGHT
    private var lastSaved: SetRecord? = null
    private var isCorrecting = false
    private var isSaving = false

    private val _state = MutableStateFlow<WorkoutState>(WorkoutState.Loading)
    val state: StateFlow<WorkoutState> = _state

    private val _rest = MutableStateFlow<Rest?>(null)
    val rest: StateFlow<Rest?> = _rest

    init {
        viewModelScope.launch {
            val loadTypes = repository.equipmentTypes.first().associate { it.id to it.loadType }
            plan = repository.getExercisesWithDetailsForRoutine(routineId).first().flatMap { item ->
                val usesWeight = loadTypes[item.exercise.equipmentTypeId] != LoadType.BODYWEIGHT
                (1..item.routineExercise.targetSets).map { PlannedSet(item, it, usesWeight) }
            }
            showCurrentSet()
        }
    }

    fun changeWeight(steps: Int) = edit { copy(weight = weight?.let { (it + steps * WEIGHT_STEP).coerceAtLeast(0.0) }) }

    fun changeReps(steps: Int) = edit { copy(reps = (reps + steps).coerceAtLeast(0)) }

    /** Anota la serie que se ve y empieza el descanso. Ignora un segundo toque mientras guarda. */
    fun saveSet(rir: Int) {
        val shown = _state.value as? WorkoutState.Training ?: return
        if (isSaving || _rest.value != null) return
        isSaving = true
        val weightUsed = shown.weight ?: 0.0
        shown.weight?.let { weight = it }

        viewModelScope.launch {
            val corrected = lastSaved?.takeIf { isCorrecting }
            if (corrected != null) {
                lastSaved = corrected.copy(weightUsed = weightUsed, repsCompleted = shown.reps, rir = rir)
                    .also { repository.updateSetRecord(it) }
                isCorrecting = false
            } else {
                val session = sessionId ?: repository.createWorkoutSession(routineId).also { sessionId = it }
                lastSaved = repository.insertSetRecord(
                    SetRecord(
                        sessionId = session,
                        exerciseId = shown.exerciseId,
                        setNumber = shown.setNumber,
                        targetReps = plan[position].exercise.routineExercise.targetReps,
                        weightUsed = weightUsed,
                        unit = WeightUnit.KG, // La pantalla todavía registra solo en kg
                        repsCompleted = shown.reps,
                        rir = rir
                    )
                )
            }
            position++
            if (position == plan.size) sessionId?.let { repository.finishWorkoutSession(it) }
            showCurrentSet()
            isSaving = false
            if (position < plan.size) startRest()
        }
    }

    /** Vuelve a la serie recién anotada, con sus valores, para guardarla otra vez. */
    fun correctLastSet() {
        val record = lastSaved ?: return
        position--
        isCorrecting = true
        showCurrentSet(record.repsCompleted)
        _rest.value = null
    }

    fun changeRest(seconds: Int) = _rest.update { rest ->
        val now = SystemClock.elapsedRealtime()
        rest?.copy(endsAt = (rest.endsAt + seconds * 1000).coerceAtLeast(now))
            ?.let { it.copy(totalMillis = maxOf(it.totalMillis, it.endsAt - now)) }
    }

    fun endRest() {
        _rest.value = null
    }

    private fun startRest() {
        _rest.value = Rest(SystemClock.elapsedRealtime() + REST_MILLIS, REST_MILLIS)
    }

    private fun showCurrentSet(reps: Int? = null) {
        val set = plan.getOrNull(position)
        _state.value = if (set == null) WorkoutState.Finished else WorkoutState.Training(
            exerciseId = set.exercise.exercise.id,
            exerciseName = set.exercise.exercise.name,
            setNumber = set.number,
            totalSets = set.exercise.routineExercise.targetSets,
            weight = weight.takeIf { set.usesWeight },
            reps = reps ?: set.exercise.routineExercise.targetReps,
            isUnilateral = set.exercise.exercise.isUnilateral
        )
    }

    private fun edit(change: WorkoutState.Training.() -> WorkoutState.Training) =
        _state.update { if (it is WorkoutState.Training) it.change() else it }

    private data class PlannedSet(val exercise: RoutineExerciseWithExercise, val number: Int, val usesWeight: Boolean)

    private companion object {
        // Provisionales hasta que el motor proponga el peso y el descanso se elija en Ajustes.
        const val INITIAL_WEIGHT = 60.0
        const val WEIGHT_STEP = 2.5
        const val REST_MILLIS = 90_000L
    }
}
