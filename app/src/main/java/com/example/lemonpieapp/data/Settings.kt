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

    /** Lo que solo vale en este teléfono: Android no lo incluye en su copia automática. */
    private val device = context.getSharedPreferences("device", Context.MODE_PRIVATE)

    private val _restSeconds = MutableStateFlow(preferences.getInt(REST, DEFAULT_REST))

    /** Cuánto se descansa entre series. */
    val restSeconds: StateFlow<Int> = _restSeconds

    fun changeRest(steps: Int) = setRest(_restSeconds.value + steps * REST_STEP)

    fun setRest(seconds: Int) {
        _restSeconds.value = seconds.coerceIn(REST_STEP, MAX_REST)
        preferences.edit().putInt(REST, _restSeconds.value).apply()
    }

    /** Si todavía no se pidió permiso para mostrar avisos. Al consultarlo queda pedido. */
    fun askOnceForNotices(): Boolean {
        val isFirst = !device.getBoolean(ASKED_NOTICES, false)
        if (isFirst) device.edit().putBoolean(ASKED_NOTICES, true).apply()
        return isFirst
    }

    private companion object {
        const val ASKED_NOTICES = "askedNotices"
        const val REST = "restSeconds"
        const val DEFAULT_REST = 90
        const val REST_STEP = 15
        const val MAX_REST = 600
    }
}
