package com.example.lemonpieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemonpieapp.data.entities.Routine
import com.example.lemonpieapp.data.repository.LemonPieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: LemonPieRepository
) : ViewModel() {

    private val _routines = MutableStateFlow<List<Routine>>(emptyList())
    val routines: StateFlow<List<Routine>> = _routines

    init {
        loadRoutines()
    }

    private fun loadRoutines() {
        viewModelScope.launch {
            var dbRoutines = repository.getAllRoutines()
            if (dbRoutines.isEmpty()) {
                repository.seedDatabase()
                dbRoutines = repository.getAllRoutines()
            }
            _routines.value = dbRoutines
        }
    }

    fun addRoutine(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createNewRoutine(name)
            loadRoutines()
        }
    }

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            repository.deleteRoutine(routine)
            loadRoutines() //
        }
    }
}