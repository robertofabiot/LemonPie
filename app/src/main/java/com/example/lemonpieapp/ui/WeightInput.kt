package com.example.lemonpieapp.ui

import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.domain.Weight
import java.math.BigDecimal
import java.math.RoundingMode

/** Lee un peso escrito a mano, con coma o punto decimal. Devuelve null si no es un peso válido. */
fun parseWeight(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }

/** Un peso como se lee en la app: con coma y sin ceros de más. */
fun formatWeight(value: Double): String =
    BigDecimal(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.', ',')

/** Un peso con su unidad: "62,5 kg" o "1 placa". El espacio no deja que la unidad quede sola en otra línea. */
fun formatWeight(weight: Weight): String = "${formatWeight(weight.value)}\u00A0${weight.unitLabel}"

val Weight.unitLabel: String get() = if (unit == WeightUnit.STACK && value == 1.0) "placa" else unit.label
