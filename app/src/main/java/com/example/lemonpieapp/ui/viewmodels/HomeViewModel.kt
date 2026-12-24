package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.PlannedExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** La rutina que se muestra, con lo que toca en cada ejercicio. */
data class TodayPlan(val routine: Routine, val exercises: List<PlannedExercise>)

data class HomeState(val routines: List<Routine>, val chosen: TodayPlan?)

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
            else repository.getPlan(routine.id).map { HomeState(routines, TodayPlan(routine, it)) }
        }.asState(viewModelScope, null)

    fun choose(routine: Routine) {
        savedState[CHOSEN] = routine.id
    }

    private companion object {
        const val CHOSEN = "chosenRoutineId"
    }
}
