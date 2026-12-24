package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.Exercise
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

/** Los equipos con los que se puede hacer un ejercicio. Los discos sueltos no cuentan: van en una barra. */
private fun LemonPieRepository.exerciseEquipment(): Flow<List<EquipmentType>> =
    equipmentTypes.map { types -> types.filter { it.loadType != LoadType.PLATES } }

/** Los ejercicios del usuario. */
@HiltViewModel
class ExercisesViewModel @Inject constructor(
    private val repository: LemonPieRepository
) : ViewModel() {

    private val alphabetical = compareBy<Exercise, String>(Collator.getInstance(Locale("es"))) { it.name }

    /** Null mientras se lee la base. */
    val exercises: StateFlow<List<Exercise>?> = repository.exercises.map { it.sortedWith(alphabetical) }
        .asState(viewModelScope, null)

    val equipment: StateFlow<List<EquipmentType>> = repository.exerciseEquipment().asState(viewModelScope, emptyList())

    fun create(name: String, equipmentTypeId: Int, isUnilateral: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createExercise(name.trim(), equipmentTypeId, isUnilateral)
            onDone()
        }
    }
}

data class ExerciseState(val exercise: Exercise, val equipment: List<EquipmentType>)

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    savedState: SavedStateHandle
) : ViewModel() {

    private val exerciseId: Int = checkNotNull(savedState["exerciseId"])

    /** Null mientras se lee la base y después de borrarlo. */
    val state: StateFlow<ExerciseState?> = combine(repository.exercises, repository.exerciseEquipment()) { all, equipment ->
        all.find { it.id == exerciseId }?.let { ExerciseState(it, equipment) }
    }.asState(viewModelScope, null)

    private val editedName = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { editedName.filterNotNull().collect { repository.renameExercise(exerciseId, it) } }
    }

    fun rename(name: String) {
        if (name.isNotBlank()) editedName.value = name.trim()
    }

    fun setEquipment(equipmentTypeId: Int) {
        viewModelScope.launch { repository.setExerciseEquipment(exerciseId, equipmentTypeId) }
    }

    fun setUnilateral(isUnilateral: Boolean) {
        viewModelScope.launch { repository.setExerciseUnilateral(exerciseId, isUnilateral) }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.removeExercise(exerciseId)
            onDone()
        }
    }
}
