package com.example.lemonpieapp.ui.viewmodels

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.Settings
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.PlannedExercise
import com.example.lemonpieapp.domain.RESUME_MILLIS
import com.example.lemonpieapp.domain.SetResult
import com.example.lemonpieapp.domain.Squeeze
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.domain.areComparableTo
import com.example.lemonpieapp.domain.canResume
import com.example.lemonpieapp.domain.result
import com.example.lemonpieapp.domain.step
import com.example.lemonpieapp.rest.RestAlarm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.Serializable
import javax.inject.Inject

sealed interface WorkoutState {
    data object Loading : WorkoutState

    /** La serie que se está por anotar, con los valores que muestra la pantalla. */
    data class Training(
        val exerciseId: Int,
        val exerciseName: String,
        val setNumber: Int,
        val totalSets: Int,
        /** Null si el ejercicio se hace sin peso o si falta elegirlo. */
        val weight: Weight?,
        /** Los pesos que se pueden elegir, de menor a mayor. */
        val weights: List<Weight>,
        val reps: Int,
        val targetReps: Int,
        val isUnilateral: Boolean,
        /** La serie anterior, si falló y por eso esta empieza con menos peso. */
        val failedSet: SetResult? = null
    ) : WorkoutState {
        /** La primera vez no hay de dónde sacar el peso, así que se pregunta. */
        val mustChooseWeight: Boolean get() = weight == null && weights.isNotEmpty()
    }

    data object Finished : WorkoutState
}

/**
 * Un descanso en curso. Guarda la hora en que termina, y no los segundos que faltan, para que
 * siga siendo exacto si la app pasa a segundo plano. Las horas son de [SystemClock.elapsedRealtime].
 */
data class Rest(val endsAt: Long, val totalMillis: Long) : Serializable

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    private val settings: Settings,
    private val alarm: RestAlarm,
    private val savedState: SavedStateHandle
) : ViewModel() {

    private val routineId: Int = checkNotNull(savedState["routineId"])

    /** Null hasta anotar la primera serie: abrir el entrenamiento y salir no deja nada guardado. */
    private var sessionId: Int? = null

    /** Todas las series de la rutina, una detrás de otra. */
    private var plan: List<PlannedSet> = emptyList()

    /** Las series ya anotadas en esta sesión, en orden. */
    private val records = mutableListOf<SetRecord>()

    /** La serie ya anotada que se está corrigiendo. */
    private var correcting: SetRecord? = null

    /** La primera serie sin anotar, o la que se corrige. Null al terminar. */
    private val current: PlannedSet?
        get() = correcting?.let { record -> plan.find { it.matches(record) } } ?: plan.find { records.none(it::matches) }

    private var isSaving = false

    private val _state = MutableStateFlow<WorkoutState>(WorkoutState.Loading)
    val state: StateFlow<WorkoutState> = _state

    /** Se guarda aparte para que siga corriendo si el sistema cierra la app a mitad del descanso. */
    private val _rest = MutableStateFlow(savedState.get<Rest>(REST)?.takeIf { it.endsAt > SystemClock.elapsedRealtime() })
    val rest: StateFlow<Rest?> = _rest

    init {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val open = repository.getSessionsSince(now - RESUME_MILLIS).first().find { it.routineId == routineId && it.canResume(now) }
            if (open != null) {
                sessionId = open.id
                records += repository.getSets(open)
            }
            plan = repository.getPlan(routineId, open).first().flatMap { exercise ->
                (1..exercise.item.routineExercise.targetSets).map { PlannedSet(exercise, it) }
            }
            // La app se cerró justo antes de terminar, o se quitó de la rutina lo que faltaba.
            if (open != null && current == null) repository.finishWorkoutSession(open.id)
            showCurrentSet()
        }
    }

    fun chooseWeight(chosen: Weight) = edit { copy(weight = chosen) }

    /** Pasa al siguiente peso que hay en el gimnasio. */
    fun changeWeight(up: Boolean) = edit { copy(weight = weight?.let { weights.step(it, up) }) }

    fun changeReps(steps: Int) = edit { copy(reps = (reps + steps).coerceAtLeast(0)) }

    /** Anota la serie que se ve y empieza el descanso. Ignora un segundo toque mientras guarda. */
    fun saveSet(rir: Int) {
        val shown = _state.value as? WorkoutState.Training ?: return
        if (isSaving || _rest.value != null || shown.mustChooseWeight) return
        isSaving = true
        viewModelScope.launch {
            val corrected = correcting
            val record = SetRecord(
                id = corrected?.id ?: 0,
                sessionId = sessionId ?: repository.createWorkoutSession(routineId).also { sessionId = it },
                exerciseId = shown.exerciseId,
                setNumber = shown.setNumber,
                targetReps = shown.targetReps,
                weightUsed = shown.weight?.value ?: 0.0,
                unit = shown.weight?.unit ?: WeightUnit.KG,
                repsCompleted = shown.reps,
                rir = rir
            )
            if (corrected == null) {
                records += repository.insertSetRecord(record)
            } else {
                repository.updateSetRecord(record)
                records[records.indexOf(corrected)] = record
                correcting = null
            }
            if (shown.weights.isEmpty()) {
                repository.progressTargetReps(routineId, records.filter { it.exerciseId == shown.exerciseId })
            }
            val isFinished = current == null
            if (isFinished) repository.finishWorkoutSession(record.sessionId)
            showCurrentSet()
            isSaving = false
            if (!isFinished) startRest()
        }
    }

    /** Vuelve a la serie recién anotada, con sus valores, para guardarla otra vez. */
    fun correctLastSet() {
        correcting = records.lastOrNull() ?: return
        showCurrentSet()
        setRest(null)
    }

    fun changeRest(seconds: Int) {
        val rest = _rest.value ?: return
        val now = SystemClock.elapsedRealtime()
        val endsAt = (rest.endsAt + seconds * 1000).coerceAtLeast(now)
        setRest(Rest(endsAt, maxOf(rest.totalMillis, endsAt - now)))
    }

    fun endRest() = setRest(null)

    /** Solo la primera vez: si dice que no, no se insiste. */
    fun shouldAskForNotices(): Boolean = settings.askOnceForNotices()

    /** Al salir a mitad de un descanso ya no hay nada que avisar. */
    fun leave() = alarm.cancel()

    private fun startRest() {
        val millis = settings.restSeconds.value * 1000L
        setRest(Rest(SystemClock.elapsedRealtime() + millis, millis))
    }

    private fun describeNext(): String =
        current?.let { "${it.planned.item.exercise.name}, serie ${it.number} de ${it.planned.item.routineExercise.targetSets}" }.orEmpty()

    private fun setRest(rest: Rest?) {
        val before = _rest.value
        if (rest != null) alarm.schedule(rest.endsAt, describeNext())
        // Si terminó solo, el aviso está por salir y no hay que quitarlo.
        else if (before != null && before.endsAt > SystemClock.elapsedRealtime()) alarm.cancel()
        savedState[REST] = rest
        _rest.value = rest
    }

    private fun showCurrentSet() {
        val set = current
        if (set == null) {
            _state.value = WorkoutState.Finished
            return
        }
        val (exercise, target) = set.planned.item.run { exercise to routineExercise }
        val weights = set.planned.weights
        val done = records.filter { it.exerciseId == exercise.id }
        // El objetivo sin peso ya puede haber subido en la rutina, pero para la próxima vez.
        val targetReps = done.firstOrNull()?.targetReps ?: target.targetReps
        // Si el equipo dejó de medirse igual a mitad del entrenamiento, el peso anterior ya no dice nada.
        val last = done.lastOrNull().takeIf { correcting == null }?.result?.takeIf { weights.areComparableTo(it.weight) }
        val weight = correcting?.result?.weight
            ?: last?.let { Squeeze.nextSetWeight(it, targetReps, weights) }
            ?: set.planned.weight
        _state.value = WorkoutState.Training(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = set.number,
            totalSets = target.targetSets,
            weight = weight.takeIf { weights.isNotEmpty() },
            weights = weights,
            reps = correcting?.repsCompleted ?: targetReps,
            targetReps = targetReps,
            isUnilateral = exercise.isUnilateral,
            failedSet = last.takeIf { it?.weight != weight }
        )
    }

    private fun edit(change: WorkoutState.Training.() -> WorkoutState.Training) =
        _state.update { if (it is WorkoutState.Training) it.change() else it }

    private data class PlannedSet(val planned: PlannedExercise, val number: Int) {
        fun matches(record: SetRecord) = record.exerciseId == planned.item.exercise.id && record.setNumber == number
    }

    private companion object {
        const val REST = "rest"
    }
}
