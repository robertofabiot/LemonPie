package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.RoutineExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val routineId: Int = checkNotNull(savedStateHandle["routineId"])

    var currentSessionId: Int = -1
        private set

    // --- ESTADOS PARA LA INTERFAZ ---
    private var workoutExercises: List<RoutineExercise> = emptyList()
    private var currentExerciseIndex = 0

    // Observables que la UI leerá para actualizar la pantalla
    private val _currentExercise = MutableStateFlow<RoutineExercise?>(null)
    val currentExercise: StateFlow<RoutineExercise?> = _currentExercise

    private val _currentSetNumber = MutableStateFlow(1)
    val currentSetNumber: StateFlow<Int> = _currentSetNumber

    init {
        viewModelScope.launch {
            // 1. Creamos la sesión en la base de datos
            currentSessionId = repository.createWorkoutSession(routineId)

            // 2. Cargamos los ejercicios de esta rutina
            workoutExercises = repository.getExercisesForRoutine(routineId)

            // 3. Colocamos el primer ejercicio en el estado observable
            if (workoutExercises.isNotEmpty()) {
                _currentExercise.value = workoutExercises[currentExerciseIndex]
            }
        }
    }

    // Ya no recibimos routineExerciseId ni setNumber desde la UI, el ViewModel los gestiona
    fun saveSetRecord(weight: Double, reps: Int, rir: Int) {
        val exerciseToSave = _currentExercise.value ?: return
        if (currentSessionId == -1) return

        viewModelScope.launch {
            val setNum = _currentSetNumber.value

            val newSet = SetRecord(
                sessionId = currentSessionId,
                routineExerciseId = exerciseToSave.id,
                setNumber = setNum,
                weightUsed = weight,
                repsCompleted = reps,
                hitFailure = (rir == 0)
            )
            repository.insertSetRecord(newSet)

            // Revisamos cuántas series tiene configurado este ejercicio en particular
            if (setNum < exerciseToSave.targetSets) {
                // Siguiente serie del mismo ejercicio
                _currentSetNumber.value = setNum + 1
            } else {
                // Se completaron las series definidas, pasamos al siguiente ejercicio
                currentExerciseIndex++
                if (currentExerciseIndex < workoutExercises.size) {
                    _currentExercise.value = workoutExercises[currentExerciseIndex]
                    _currentSetNumber.value = 1 // Reiniciamos el contador a la serie 1
                } else {
                    _currentExercise.value = null
                }
            }
        }
    }
}