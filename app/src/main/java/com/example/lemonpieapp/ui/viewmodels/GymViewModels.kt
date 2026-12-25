package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.Settings
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import com.example.lemonpieapp.domain.Weight
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    private val settings: Settings
) : ViewModel() {

    val restSeconds: StateFlow<Int> = settings.restSeconds

    fun changeRest(steps: Int) = settings.changeRest(steps)

    /** Null mientras se lee la base. */
    val gyms: StateFlow<List<GymProfile>?> = repository.getAllGymProfiles().asState(viewModelScope, null)

    fun create(name: String, units: UnitSystem, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createGymProfile(name.trim(), units)
            onDone()
        }
    }
}

/** Cómo se elige el peso de un equipo. */
enum class EquipmentKind { FIXED, WITH_PLATES, STACK }

/**
 * Un equipo y los pesos que hay de él en el gimnasio, de menor a mayor.
 *
 * @param stack cuántas placas tiene, o null si sus pesos están marcados.
 * @param usedBy los ejercicios que se hacen con él. Mientras haya alguno, no se puede borrar.
 */
data class Equipment(val type: EquipmentType, val weights: List<Inventory>, val stack: Int?, val usedBy: List<String>) {
    val kind: EquipmentKind
        get() = when {
            type.loadType == LoadType.PLATE_LOADED -> EquipmentKind.WITH_PLATES
            stack != null -> EquipmentKind.STACK
            else -> EquipmentKind.FIXED
        }
}

data class GymState(val gym: GymProfile, val equipment: List<Equipment>)

/** Un gimnasio con su inventario. Lo comparten su pantalla, la de los pesos y las de agregar. */
@HiltViewModel
class GymViewModel @Inject constructor(
    private val repository: LemonPieRepository,
    savedState: SavedStateHandle
) : ViewModel() {

    private val gymId: Int = checkNotNull(savedState["gymId"])

    /** Null mientras se lee la base y después de borrarlo. Los equipos sin peso no aparecen. */
    val state: StateFlow<GymState?> = combine(
        repository.getAllGymProfiles(),
        repository.getInventoryForProfile(gymId),
        repository.equipmentTypes,
        repository.exercises
    ) { gyms, inventory, types, exercises ->
        val (stacks, marked) = inventory.partition { it.unit == WeightUnit.STACK }
        val weights = marked.sortedBy { Weight(it.weightValue, it.unit).load }.groupBy { it.equipmentTypeId }
        gyms.find { it.id == gymId }?.let { gym ->
            GymState(gym, types.filter { it.loadType != LoadType.BODYWEIGHT }.map { type ->
                Equipment(
                    type = type,
                    weights = weights[type.id].orEmpty(),
                    stack = stacks.find { it.equipmentTypeId == type.id }?.weightValue?.toInt(),
                    usedBy = exercises.filter { it.equipmentTypeId == type.id }.map { it.name }
                )
            })
        }
    }.asState(viewModelScope, null)

    private val editedName = MutableStateFlow<String?>(null)
    private val editedEquipment = MutableStateFlow<Pair<Int, String>?>(null)

    init {
        // Guarda los cambios de a uno y en orden, aunque se escriba rápido.
        viewModelScope.launch { editedName.filterNotNull().collect { repository.renameGymProfile(gymId, it) } }
        viewModelScope.launch { editedEquipment.filterNotNull().collect { (id, name) -> repository.renameEquipmentType(id, name) } }
    }

    fun rename(name: String) {
        if (name.isNotBlank()) editedName.value = name.trim()
    }

    fun setUnits(units: UnitSystem) {
        viewModelScope.launch { repository.setUnitSystem(gymId, units) }
    }

    fun use() {
        viewModelScope.launch { repository.setActiveProfile(gymId) }
    }

    fun delete(onDone: () -> Unit) {
        val gym = state.value?.gym ?: return
        viewModelScope.launch {
            repository.deleteGymProfile(gym)
            onDone()
        }
    }

    fun addWeight(equipmentTypeId: Int, value: Double, unit: WeightUnit, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addInventory(
                Inventory(gymProfileId = gymId, equipmentTypeId = equipmentTypeId, weightValue = value, unit = unit)
            )
            onDone()
        }
    }

    fun removeWeight(weight: Inventory) {
        viewModelScope.launch { repository.deleteInventory(weight) }
    }

    // --- Equipo. Es el mismo en todos los gimnasios: en cada uno cambian los pesos, o si se cuentan placas. ---

    fun addEquipment(name: String, kind: EquipmentKind, onDone: () -> Unit) {
        viewModelScope.launch {
            val id = repository.addEquipmentType(name.trim(), kind.loadType)
            if (kind == EquipmentKind.STACK) repository.countStack(gymId, id)
            onDone()
        }
    }

    fun renameEquipment(equipmentTypeId: Int, name: String) {
        if (name.isNotBlank()) editedEquipment.value = equipmentTypeId to name.trim()
    }

    fun setKind(equipment: Equipment, kind: EquipmentKind) {
        if (kind == equipment.kind) return
        viewModelScope.launch {
            if (kind == EquipmentKind.STACK) repository.countStack(gymId, equipment.type.id)
            else repository.stopCountingStack(gymId, equipment.type.id, kind.loadType)
        }
    }

    fun changeStack(equipmentTypeId: Int, change: Int) {
        viewModelScope.launch { repository.changeStack(gymId, equipmentTypeId, change) }
    }

    private val EquipmentKind.loadType: LoadType
        get() = if (this == EquipmentKind.WITH_PLATES) LoadType.PLATE_LOADED else LoadType.DIRECT

    fun deleteEquipment(equipmentTypeId: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.removeEquipmentType(equipmentTypeId)
            onDone()
        }
    }
}
