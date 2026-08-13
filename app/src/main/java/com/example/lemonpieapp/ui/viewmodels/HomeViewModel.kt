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

    // Variable de estado que la UI observará. Empieza vacía.
    private val _routines = MutableStateFlow<List<Routine>>(emptyList())
    val routines: StateFlow<List<Routine>> = _routines

    init {
        // Al instanciar el ViewModel, cargamos las rutinas inmediatamente
        loadRoutines()
    }

    private fun loadRoutines() {
        viewModelScope.launch {
            var dbRoutines = repository.getAllRoutines()

            // Si la base de datos está vacía, plantamos la semilla
            if (dbRoutines.isEmpty()) {
                repository.seedDatabase()
                // Volvemos a leer después de plantar
                dbRoutines = repository.getAllRoutines()
            }

            // Actualizamos la variable de estado con los datos reales
            _routines.value = dbRoutines
        }
    }
}