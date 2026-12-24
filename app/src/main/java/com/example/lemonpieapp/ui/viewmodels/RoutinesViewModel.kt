package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.WeekDay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Una rutina con lo que hay que hacer en ella. */
data class RoutinePlan(val routine: Routine, val exercises: List<RoutineExerciseWithExercise>)

@HiltViewModel
class RoutinesViewModel @Inject constructor(private val repository: LemonPieRepository) : ViewModel() {

    /** Null mientras se lee la base. */
    val routines: StateFlow<List<Routine>?> = repository.routines.asState(viewModelScope, null)

    fun create(name: String, onDone: (Int) -> Unit) {
        viewModelScope.launch { onDone(repository.createNewRoutine(name.trim())) }
    }
}

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    savedState: SavedStateHandle
) : ViewModel() {

    private val routineId: Int = checkNotNull(savedState["routineId"])

    /** Null mientras se lee la base y después de borrarla. */
    val plan: StateFlow<RoutinePlan?> =
        combine(repository.routines, repository.getExercisesWithDetailsForRoutine(routineId)) { routines, exercises ->
            routines.find { it.id == routineId }?.let { RoutinePlan(it, exercises) }
        }.asState(viewModelScope, null)

    private val _openId = MutableStateFlow<Int?>(null)

    /** El ejercicio que muestra sus controles. Uno recién agregado se abre solo. */
    val openId: StateFlow<Int?> = _openId

    private val editedName = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { editedName.filterNotNull().collect { repository.renameRoutine(routineId, it) } }
        viewModelScope.launch {
            var known: Set<Int>? = null
            repository.getExercisesWithDetailsForRoutine(routineId).collect { exercises ->
                val ids = exercises.map { it.routineExercise.id }.toSet()
                known?.let { before -> (ids - before).firstOrNull()?.let { _openId.value = it } }
                known = ids
            }
        }
    }

    fun toggleOpen(id: Int) = _openId.update { if (it == id) null else id }

    fun close() {
        _openId.value = null
    }

    fun rename(name: String) {
        if (name.isNotBlank()) editedName.value = name.trim()
    }

    fun toggleDay(day: WeekDay) {
        viewModelScope.launch { repository.toggleWeekDay(routineId, day) }
    }

    fun changeSets(id: Int, change: Int) {
        viewModelScope.launch { repository.changeTargetSets(id, change) }
    }

    fun changeReps(id: Int, change: Int) {
        viewModelScope.launch { repository.changeTargetReps(id, change) }
    }

    fun reorder(ids: List<Int>) {
        viewModelScope.launch { repository.reorderExercises(ids) }
    }

    fun remove(exercise: RoutineExercise) {
        viewModelScope.launch { repository.removeFromRoutine(exercise) }
    }

    fun restore(exercise: RoutineExercise) {
        viewModelScope.launch { repository.restoreToRoutine(exercise) }
    }

    fun delete(onDone: () -> Unit) {
        val routine = plan.value?.routine ?: return
        viewModelScope.launch {
            repository.removeRoutine(routine)
            onDone()
        }
    }
}
