package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.WeightUnit

const val KG_PER_LB = 0.45359237

/** Un peso en la unidad en que está marcado. */
data class Weight(val value: Double, val unit: WeightUnit) {
    /** Lo que se compara en los cálculos: los kilos. */
    val load: Double get() = if (unit == WeightUnit.KG) value else value * KG_PER_LB

    fun convertedTo(target: WeightUnit): Weight = when (target) {
        unit -> this
        WeightUnit.KG -> Weight(load, target)
        WeightUnit.LB -> Weight(value / KG_PER_LB, target)
    }
}
