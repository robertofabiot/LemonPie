package com.example.lemonpieapp.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Las preferencias de la app. Son pocas y sueltas, así que no van en la base. */
@Singleton
class Settings @Inject constructor(@ApplicationContext context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _restSeconds = MutableStateFlow(preferences.getInt(REST, DEFAULT_REST))

    /** Cuánto se descansa entre series. */
    val restSeconds: StateFlow<Int> = _restSeconds

    fun changeRest(steps: Int) {
        _restSeconds.value = (_restSeconds.value + steps * REST_STEP).coerceIn(REST_STEP, MAX_REST)
        preferences.edit().putInt(REST, _restSeconds.value).apply()
    }

    private companion object {
        const val REST = "restSeconds"
        const val DEFAULT_REST = 90
        const val REST_STEP = 15
        const val MAX_REST = 600
    }
}
