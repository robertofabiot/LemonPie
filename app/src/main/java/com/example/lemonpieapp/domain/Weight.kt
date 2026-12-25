package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.WeightUnit

const val KG_PER_LB = 0.45359237

/** Un peso en la unidad en que está marcado, o una cantidad de placas. */
data class Weight(val value: Double, val unit: WeightUnit) {
    /** Lo que se compara en los cálculos: los kilos, o cuántas placas. */
    val load: Double get() = if (unit == WeightUnit.LB) value * KG_PER_LB else value

    /** Nadie sabe cuántos kilos son 5 placas, así que solo se comparan con otras placas. */
    fun isComparableTo(other: Weight): Boolean = (unit == WeightUnit.STACK) == (other.unit == WeightUnit.STACK)

    fun convertedTo(target: WeightUnit): Weight = when (target) {
        unit -> this
        WeightUnit.KG -> Weight(load, target)
        WeightUnit.LB -> Weight(value / KG_PER_LB, target)
        WeightUnit.STACK -> error("Un peso no se puede pasar a placas")
    }
}
