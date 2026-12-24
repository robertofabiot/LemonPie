package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.RoutineExerciseWithExercise
import com.example.lemonpieapp.data.entities.SetRecord
import com.example.lemonpieapp.data.entities.WeightUnit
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
    private var workoutExercises: List<RoutineExerciseWithExercise> = emptyList()
    private var currentExerciseIndex = 0

    private val _currentExercise = MutableStateFlow<RoutineExerciseWithExercise?>(null)
    val currentExercise: StateFlow<RoutineExerciseWithExercise?> = _currentExercise

    private val _currentSetNumber = MutableStateFlow(1)
    val currentSetNumber: StateFlow<Int> = _currentSetNumber

    init {
        viewModelScope.launch {
            currentSessionId = repository.createWorkoutSession(routineId)

            // Usamos la nueva función que trae los nombres
            workoutExercises = repository.getExercisesWithDetailsForRoutine(routineId)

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
                exerciseId = exerciseToSave.exercise.id,
                setNumber = setNum,
                targetReps = exerciseToSave.routineExercise.targetReps,
                weightUsed = weight,
                unit = WeightUnit.KG, // La pantalla todavía registra solo en kg
                repsCompleted = reps,
                rir = rir
            )
            repository.insertSetRecord(newSet)

            // Revisamos cuántas series tiene configurado este ejercicio en particular
            if (setNum < exerciseToSave.routineExercise.targetSets) {
                // Siguiente serie del mismo ejercicio
                _currentSetNumber.value = setNum + 1
            } else {
                // Se completaron las series definidas, pasamos al siguiente ejercicio
                currentExerciseIndex++
                if (currentExerciseIndex < workoutExercises.size) {
                    _currentExercise.value = workoutExercises[currentExerciseIndex]
                    _currentSetNumber.value = 1 // Reiniciamos el contador a la serie 1
                } else {
                    repository.finishWorkoutSession(currentSessionId)
                    _currentExercise.value = null
                }
            }
        }
    }
}