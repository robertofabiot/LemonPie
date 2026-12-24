package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.entities.WorkoutSession
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.NextRoutine
import com.example.lemonpieapp.domain.PlannedExercise
import com.example.lemonpieapp.domain.RESUME_MILLIS
import com.example.lemonpieapp.domain.canResume
import com.example.lemonpieapp.domain.nextRoutine
import com.example.lemonpieapp.domain.startOfDay
import com.example.lemonpieapp.domain.weekDayOf
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** La rutina que se muestra, con lo que toca en cada ejercicio. */
data class TodayPlan(
    val routine: Routine,
    val exercises: List<PlannedExercise>,
    /** Si quedó a medias y se puede seguir. */
    val isStarted: Boolean
)

data class HomeState(
    val routines: List<Routine>,
    /** La rutina elegida a mano o, si no se eligió ninguna, la que quedó a medias o la del día. */
    val chosen: TodayPlan?,
    /** La próxima que toca. Null si ninguna rutina tiene días asignados. */
    val next: NextRoutine?
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {

    private val now = MutableStateFlow(0L)

    init {
        refresh()
    }

    /** Null mientras se lee la base, para no mostrar por un instante que no hay rutinas. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeState?> =
        now.flatMapLatest { now ->
            combine(
                repository.routines, savedState.getStateFlow<Int?>(CHOSEN, null), repository.getSessionsSince(now - RESUME_MILLIS)
            ) { routines, chosenId, sessions -> home(now, routines, chosenId, sessions) }.flatMapLatest { it }
        }.asState(viewModelScope, null)

    private fun home(now: Long, routines: List<Routine>, chosenId: Int?, sessions: List<WorkoutSession>): Flow<HomeState> {
        val today = weekDayOf(now)
        val open = sessions.filter { it.canResume(now) }
        val routine = routines.find { it.id == chosenId }
            ?: open.firstNotNullOfOrNull { session -> routines.find { it.id == session.routineId } }
            ?: routines.find { today.isIn(it.weekDays) }
        val home = HomeState(routines, null, nextRoutine(routines, today))
        if (routine == null) return flowOf(home)
        val session = open.find { it.routineId == routine.id }
        return repository.getPlan(routine.id, session).map { home.copy(chosen = TodayPlan(routine, it, isStarted = session != null)) }
    }

    fun choose(routine: Routine) {
        savedState[CHOSEN] = routine.id
    }

    /** Al volver a la app: si ya es otro día, muestra lo que toca hoy. */
    fun refresh(now: Long = System.currentTimeMillis()) {
        // El día se guarda para que, si se cierra la app, mañana no siga la elección de hoy.
        val today = startOfDay(now)
        if (today != savedState.get<Long>(DAY)) {
            savedState[DAY] = today
            savedState[CHOSEN] = null
        }
        this.now.value = now
    }

    private companion object {
        const val DAY = "day"
        const val CHOSEN = "chosenRoutineId"
    }
}
