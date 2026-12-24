package com.example.lemonpieapp.ui

/** Lee un peso escrito a mano, con coma o punto decimal. Devuelve null si no es un peso válido. */
fun parseWeight(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }
