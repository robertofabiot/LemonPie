package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.repository.LemonPieRepository // Importación corregida
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: LemonPieRepository
) : ViewModel() {

    // Añadimos setNumber y ajustamos los nombres para que coincidan con tu Entidad
    fun saveSetRecord(sessionId: Int, routineExerciseId: Int, setNumber: Int, weight: Double, reps: Int, rir: Int) {
        viewModelScope.launch {
            val newSet = SetRecord(
                sessionId = sessionId,
                routineExerciseId = routineExerciseId,
                setNumber = setNumber,
                weightUsed = weight,
                repsCompleted = reps,
                hitFailure = (rir == 0) // Si el RIR es 0, marcamos el fallo absoluto como verdadero
            )
            repository.insertSetRecord(newSet)
        }
    }
}