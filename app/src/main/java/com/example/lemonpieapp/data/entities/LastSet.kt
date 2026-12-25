package com.example.lemonpieapp.data.entities

import androidx.room.Embedded

/** Una serie de la última sesión en que se hizo su ejercicio. */
data class LastSet(
    @Embedded val record: SetRecord,
    /** Si esa sesión fue la primera en que se hizo el ejercicio, contando aparte las de placas. */
    val wasFirstTime: Boolean
)
