package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.NextRoutine
import com.example.lemonpieapp.domain.PlannedExercise
import com.example.lemonpieapp.domain.nextRoutine
import com.example.lemonpieapp.domain.startOfDay
import com.example.lemonpieapp.domain.weekDayOf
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

data class HomeState(
    val routines: List<Routine>,
    /** La rutina elegida a mano o, si no se eligió ninguna, la del día. */
    val chosen: TodayPlan?,
    /** La próxima que toca. Null si ninguna rutina tiene días asignados. */
    val next: NextRoutine?
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {

    /** El día que se muestra. Se guarda para que, si se cierra la app, mañana no siga la elección de hoy. */
    private val day = savedState.getStateFlow(DAY, startOfDay(System.currentTimeMillis()))

    /** Null mientras se lee la base, para no mostrar por un instante que no hay rutinas. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeState?> =
        combine(repository.routines, savedState.getStateFlow<Int?>(CHOSEN, null), day) { routines, id, day ->
            val today = weekDayOf(day)
            val routine = routines.find { it.id == id } ?: routines.find { today.isIn(it.weekDays) }
            val home = HomeState(routines, null, nextRoutine(routines, today))
            if (routine == null) flowOf(home)
            else repository.getPlan(routine.id).map { home.copy(chosen = TodayPlan(routine, it)) }
        }.flatMapLatest { it }.asState(viewModelScope, null)

    fun choose(routine: Routine) {
        savedState[CHOSEN] = routine.id
    }

    /** Al volver a la app: si ya es otro día, muestra lo que toca hoy. */
    fun refresh(now: Long = System.currentTimeMillis()) {
        val today = startOfDay(now)
        if (today != day.value) {
            savedState[DAY] = today
            savedState[CHOSEN] = null
        }
    }

    private companion object {
        const val DAY = "day"
        const val CHOSEN = "chosenRoutineId"
    }
}
