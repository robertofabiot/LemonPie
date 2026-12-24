package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.WeekDay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutinesViewModel @Inject constructor(private val repository: LemonPieRepository) : ViewModel() {

    /** Null mientras se lee la base. */
    val routines: StateFlow<List<Routine>?> = repository.routines.asState(viewModelScope, null)

    fun create(name: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createNewRoutine(name.trim())
            onDone()
        }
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

    private val editedName = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { editedName.filterNotNull().collect { repository.renameRoutine(routineId, it) } }
    }

    fun rename(name: String) {
        if (name.isNotBlank()) editedName.value = name.trim()
    }

    fun toggleDay(day: WeekDay) {
        viewModelScope.launch { repository.toggleWeekDay(routineId, day) }
    }

    fun delete(onDone: () -> Unit) {
        val routine = plan.value?.routine ?: return
        viewModelScope.launch {
            repository.removeRoutine(routine)
            onDone()
        }
    }
}
