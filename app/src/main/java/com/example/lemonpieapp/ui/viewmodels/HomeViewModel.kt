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
import java.io.Serializable
import javax.inject.Inject

/** La rutina que se muestra, con lo que toca en cada ejercicio. */
data class TodayPlan(
    val routine: Routine,
    val exercises: List<PlannedExercise>,
    /** Si quedó a medias y se puede seguir. */
    val isStarted: Boolean
)

/** La rutina elegida a mano, y cuándo. */
private data class Choice(val routineId: Int, val at: Long) : Serializable

data class HomeState(
    val routines: List<Routine>,
    /** La rutina elegida a mano o, si no se eligió ninguna, la que quedó a medias o la del día. */
    val chosen: TodayPlan?,
    /** La próxima que toca. Null si ninguna rutina tiene días asignados. */
    val next: NextRoutine?,
    /** Si hoy ya se terminó un entrenamiento. */
    val isDone: Boolean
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
                repository.routines,
                savedState.getStateFlow<Choice?>(CHOICE, null),
                repository.getSessionsSince(minOf(startOfDay(now), now - RESUME_MILLIS))
            ) { routines, choice, sessions -> home(now, routines, choice, sessions) }.flatMapLatest { it }
        }.asState(viewModelScope, null)

    private fun home(now: Long, routines: List<Routine>, choice: Choice?, sessions: List<WorkoutSession>): Flow<HomeState> {
        val today = weekDayOf(now)
        val open = sessions.filter { it.canResume(now) }
        val done = sessions.filter { it.finishedAt != null && it.finishedAt >= startOfDay(now) }
        fun isDone(routine: Routine, since: Long = 0) = done.any { it.routineId == routine.id && it.finishedAt!! > since }

        // Una rutina terminada deja de mostrarse, salvo que se la vuelva a elegir.
        val routine = routines.find { it.id == choice?.routineId && !isDone(it, since = choice.at) }
            ?: open.firstNotNullOfOrNull { session -> routines.find { it.id == session.routineId } }
            ?: routines.find { today.isIn(it.weekDays) && !isDone(it) }
        val home = HomeState(routines, null, nextRoutine(routines, today), isDone = done.isNotEmpty())
        if (routine == null) return flowOf(home)
        val session = open.find { it.routineId == routine.id }
        return repository.getPlan(routine.id, session).map { home.copy(chosen = TodayPlan(routine, it, isStarted = session != null)) }
    }

    fun choose(routine: Routine) {
        savedState[CHOICE] = Choice(routine.id, System.currentTimeMillis())
    }

    /** Al volver a la app: si ya es otro día, muestra lo que toca hoy. */
    fun refresh(now: Long = System.currentTimeMillis()) {
        // El día se guarda para que, si se cierra la app, mañana no siga la elección de hoy.
        val today = startOfDay(now)
        if (today != savedState.get<Long>(DAY)) {
            savedState[DAY] = today
            savedState[CHOICE] = null
        }
        this.now.value = now
    }

    private companion object {
        const val DAY = "day"
        const val CHOICE = "choice"
    }
}
