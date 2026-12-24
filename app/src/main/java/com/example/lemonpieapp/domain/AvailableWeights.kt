package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import kotlin.math.floor
import kotlin.math.roundToInt

/** Tope de las combinaciones de barra y discos, porque no se registra cuántos discos hay. */
private const val MAX_LOAD_KG = 500.0

/** Dos pesos a menos de esta distancia son el mismo: solo los separan los decimales. */
private const val SAME_KG = 1e-6

/** Las combinaciones se suman en milésimas, para no arrastrar errores de decimales. */
private const val SCALE = 1000

/**
 * Pesos que se pueden armar con un equipo, de menor a mayor.
 *
 * @param own pesos cargados para el equipo: las mancuernas, los pasos de la polea o las barras.
 * @param plates discos del gimnasio. Solo cuentan en equipos [LoadType.PLATE_LOADED].
 */
fun availableWeights(loadType: LoadType, own: List<Weight>, plates: List<Weight>): List<Weight> = when (loadType) {
    LoadType.DIRECT, LoadType.PLATES -> own
    LoadType.PLATE_LOADED -> barLoads(own, plates)
    LoadType.BODYWEIGHT -> emptyList()
}.distinct().sortedBy { it.kg }

/** Pesos para cuando el gimnasio no tiene ninguno cargado de ese equipo, así igual se puede entrenar. */
fun genericWeights(units: UnitSystem): List<Weight> =
    if (units == UnitSystem.LB) (1..120).map { Weight(it * 5.0, WeightUnit.LB) }
    else (1..120).map { Weight(it * 2.5, WeightUnit.KG) }

/** El peso que sigue a [current] hacia arriba o hacia abajo, aunque [current] no esté en la lista. */
fun List<Weight>.step(current: Weight, up: Boolean): Weight =
    (if (up) firstOrNull { it.kg > current.kg + SAME_KG } else lastOrNull { it.kg < current.kg - SAME_KG }) ?: current

private fun barLoads(bars: List<Weight>, plates: List<Weight>): List<Weight> {
    // Una prensa o similar puede no tener barra: el peso es solo el de los discos.
    val bases = bars.ifEmpty { plates.map { it.unit }.distinct().map { Weight(0.0, it) } }
    return bases.flatMap { base ->
        val side = platesFor(base.unit, plates)
        sideLoads(side, maxPerSide = (Weight(MAX_LOAD_KG, WeightUnit.KG).convertedTo(base.unit).value - base.value) / 2)
            .map { Weight(((base.value + 2 * it) * SCALE).roundToInt() / SCALE.toDouble(), base.unit) }
    }.filter { it.value > 0 }
}

/** Los discos en la unidad de la barra. Si no hay ninguno, los de la otra unidad convertidos. */
private fun platesFor(unit: WeightUnit, plates: List<Weight>): List<Double> =
    plates.filter { it.unit == unit }.ifEmpty { plates }.map { it.convertedTo(unit).value }

/** Todas las sumas de discos que caben en un lado, incluida la de no poner ninguno. */
private fun sideLoads(plates: List<Double>, maxPerSide: Double): List<Double> {
    val reachable = BooleanArray(floor(maxPerSide * SCALE).toInt().coerceAtLeast(0) + 1)
    reachable[0] = true
    plates.map { (it * SCALE).roundToInt() }.filter { it > 0 }.forEach { plate ->
        for (sum in plate until reachable.size) if (reachable[sum - plate]) reachable[sum] = true
    }
    return reachable.indices.filter { reachable[it] }.map { it / SCALE.toDouble() }
}
