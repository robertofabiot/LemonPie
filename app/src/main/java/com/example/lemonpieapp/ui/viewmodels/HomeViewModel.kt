package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Una rutina con lo que hay que hacer en ella. */
data class RoutinePlan(val routine: Routine, val exercises: List<RoutineExerciseWithExercise>)

data class HomeState(val routines: List<Routine>, val chosen: RoutinePlan?)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {

    /** Null mientras se lee la base, para no mostrar por un instante que no hay rutinas. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeState?> =
        combine(repository.routines, savedState.getStateFlow<Int?>(CHOSEN, null)) { routines, id ->
            routines to routines.find { it.id == id }
        }.flatMapLatest { (routines, routine) ->
            if (routine == null) flowOf(HomeState(routines, null))
            else repository.getExercisesWithDetailsForRoutine(routine.id).map { HomeState(routines, RoutinePlan(routine, it)) }
        }.asState(viewModelScope, null)

    fun choose(routine: Routine) {
        savedState[CHOSEN] = routine.id
    }

    private companion object {
        const val CHOSEN = "chosenRoutineId"
    }
}
