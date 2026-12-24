package com.example.lemonpieapp.ui

import java.math.BigDecimal
import java.math.RoundingMode

/** Lee un peso escrito a mano, con coma o punto decimal. Devuelve null si no es un peso válido. */
fun parseWeight(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }

/** Un peso como se lee en la app: con coma y sin ceros de más. */
fun formatWeight(value: Double): String =
    BigDecimal(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.', ',')
