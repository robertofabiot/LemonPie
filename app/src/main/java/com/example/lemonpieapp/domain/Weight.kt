package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.WeightUnit

const val KG_PER_LB = 0.45359237

/** Un peso en la unidad en que está marcado. Los cálculos siempre comparan en [kg]. */
data class Weight(val value: Double, val unit: WeightUnit) {
    val kg: Double get() = if (unit == WeightUnit.KG) value else value * KG_PER_LB

    fun convertedTo(target: WeightUnit): Weight = when (target) {
        unit -> this
        WeightUnit.KG -> Weight(kg, target)
        WeightUnit.LB -> Weight(value / KG_PER_LB, target)
    }
}
