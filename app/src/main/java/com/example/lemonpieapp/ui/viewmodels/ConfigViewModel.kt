package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.EquipmentType
import com.example.lemonpieapp.data.entities.GymProfile
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfigViewModel @Inject constructor(
    private val repository: LemonPieRepository
) : ViewModel() {

    private val _gymProfiles = MutableStateFlow<List<GymProfile>>(emptyList())
    val gymProfiles: StateFlow<List<GymProfile>> = _gymProfiles.asStateFlow()

    private val _activeProfile = MutableStateFlow<GymProfile?>(null)
    val activeProfile: StateFlow<GymProfile?> = _activeProfile.asStateFlow()

    private val _inventoryList = MutableStateFlow<List<Inventory>>(emptyList())
    val inventoryList: StateFlow<List<Inventory>> = _inventoryList.asStateFlow()

    private val _equipmentTypes = MutableStateFlow<List<EquipmentType>>(emptyList())
    val equipmentTypes: StateFlow<List<EquipmentType>> = _equipmentTypes.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllGymProfiles().collectLatest { profiles ->
                _gymProfiles.value = profiles
                val active = profiles.find { it.isActive }
                _activeProfile.value = active

                active?.let { loadInventoryForProfile(it.id) }
            }
        }
        viewModelScope.launch {
            repository.equipmentTypes.collectLatest { types ->
                _equipmentTypes.value = types
            }
        }
    }

    private fun loadInventoryForProfile(profileId: Int) {
        viewModelScope.launch {
            repository.getInventoryForProfile(profileId).collectLatest {
                _inventoryList.value = it
            }
        }
    }

    fun addGymProfile(name: String, unitSystem: String = "HYBRID") {
        viewModelScope.launch {
            repository.createGymProfile(name, unitSystem)
        }
    }
    
    fun addEquipmentType(name: String, acceptsPlates: Boolean) {
        viewModelScope.launch {
            repository.addEquipmentType(name, acceptsPlates)
        }
    }

    fun setActiveProfile(profileId: Int) {
        viewModelScope.launch {
            repository.setActiveProfile(profileId)
        }
    }
    
    fun deleteGymProfile(profile: GymProfile) {
        viewModelScope.launch {
            repository.deleteGymProfile(profile)
        }
    }

    fun addInventory(equipmentTypeId: Int, weightValue: Float, unit: String) {
        val currentProfileId = _activeProfile.value?.id ?: return
        viewModelScope.launch {
            repository.addInventory(
                Inventory(
                    gymProfileId = currentProfileId,
                    equipmentTypeId = equipmentTypeId,
                    weightValue = weightValue,
                    unit = unit
                )
            )
        }
    }

    fun deleteInventory(inventory: Inventory) {
        viewModelScope.launch {
            repository.deleteInventory(inventory)
        }
    }
}
