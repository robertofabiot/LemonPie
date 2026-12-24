package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfigViewModel @Inject constructor(
    private val repository: LemonPieRepository
) : ViewModel() {

    val gymProfiles: StateFlow<List<GymProfile>> =
        repository.getAllGymProfiles().asState(emptyList())

    val activeProfile: StateFlow<GymProfile?> =
        gymProfiles.map { profiles -> profiles.find { it.isActive } }.asState(null)

    // flatMapLatest deja de leer el gimnasio anterior apenas cambia el activo.
    @OptIn(ExperimentalCoroutinesApi::class)
    val inventoryList: StateFlow<List<Inventory>> =
        activeProfile
            .map { it?.id }
            .distinctUntilChanged()
            .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.getInventoryForProfile(id) }
            .asState(emptyList())

    val equipmentTypes: StateFlow<List<EquipmentType>> =
        repository.equipmentTypes.asState(emptyList())

    fun addGymProfile(name: String, unitSystem: UnitSystem) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createGymProfile(name.trim(), unitSystem) }
    }

    fun addEquipmentType(name: String, acceptsPlates: Boolean) {
        val loadType = if (acceptsPlates) LoadType.PLATE_LOADED else LoadType.DIRECT
        viewModelScope.launch { repository.addEquipmentType(name.trim(), loadType) }
    }

    fun setActiveProfile(profileId: Int) {
        viewModelScope.launch { repository.setActiveProfile(profileId) }
    }

    fun deleteGymProfile(profile: GymProfile) {
        viewModelScope.launch { repository.deleteGymProfile(profile) }
    }

    fun addInventory(equipmentTypeId: Int, weightValue: Double, unit: WeightUnit) {
        val profileId = activeProfile.value?.id ?: return
        viewModelScope.launch {
            repository.addInventory(
                Inventory(
                    gymProfileId = profileId,
                    equipmentTypeId = equipmentTypeId,
                    weightValue = weightValue,
                    unit = unit
                )
            )
        }
    }

    fun deleteInventory(inventory: Inventory) {
        viewModelScope.launch { repository.deleteInventory(inventory) }
    }

    private fun <T> Flow<T>.asState(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)
}
