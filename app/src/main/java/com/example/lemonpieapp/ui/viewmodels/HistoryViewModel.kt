package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.PastWorkout
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.ui.formatMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(repository: LemonPieRepository) : ViewModel() {

    /** Los entrenamientos por mes, del más nuevo al más viejo. Null mientras se lee la base. */
    val months: StateFlow<Map<String, List<PastWorkout>>?> =
        repository.pastWorkouts.map { workouts -> workouts.groupBy { formatMonth(it.startedAt) } }.asState(viewModelScope, null)
}
