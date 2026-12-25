package com.example.lemonpieapp.domain

import com.example.lemonpieapp.data.entities.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SqueezeTest {

    private fun kg(value: Double) = Weight(value, WeightUnit.KG)
    private fun lb(value: Double) = Weight(value, WeightUnit.LB)

    /** De 2,5 en 2,5 hasta 150 kg. */
    private val gym = (1..60).map { kg(it * 2.5) }

    /** Series como "10@2": repeticiones y RIR. */
    private fun sets(weight: Weight, vararg results: String) = results.map {
        val (reps, rir) = it.split("@").map(String::toInt)
        SetResult(weight, reps, rir)
    }

    private fun next(weight: Double, target: Int, vararg results: String) =
        Squeeze.nextSessionWeight(sets(kg(weight), *results), target, gym)

    // --- Ejemplos de LemonPieAlgorithm.md ---

    @Test
    fun `caso A, cumplir con margen sube 5 por ciento`() {
        assertEquals(kg(85.0), next(80.0, 10, "10@2"))
        assertEquals(kg(85.0), Squeeze.nextSessionWeight(sets(kg(80.0), "10@2"), 10, listOf(kg(82.5), kg(85.0), kg(87.5))))
    }

    @Test
    fun `caso B, cumplir al limite sube 2,5 por ciento`() = assertEquals(kg(82.5), next(80.0, 10, "10@0"))

    @Test
    fun `caso C, faltar 1 o 2 repeticiones mantiene`() {
        assertEquals(kg(80.0), next(80.0, 10, "9@0"))
        assertEquals(kg(80.0), next(80.0, 10, "8@0"))
    }

    @Test
    fun `caso D, faltar mas de 2 baja 10 por ciento`() = assertEquals(kg(70.0), next(80.0, 10, "6@0"))

    @Test
    fun `las tres sesiones del ejemplo completo`() {
        assertEquals(kg(85.0), next(80.0, 10, "10@2", "10@1", "10@0"))
        assertEquals(kg(85.0), next(85.0, 10, "10@0", "9@0", "8@0"))
        assertEquals(kg(87.5), next(85.0, 10, "10@0", "10@0", "10@0"))
    }

    @Test
    fun `la fatiga normal no baja el peso ni en la sesion ni en la siguiente`() {
        sets(kg(65.0), "10@0", "8@0", "7@0", "7@0").forEach {
            assertEquals(kg(65.0), Squeeze.nextSetWeight(it, 10, gym))
        }
        assertEquals(kg(65.0), next(65.0, 10, "10@0", "8@0", "7@0", "7@0"))
    }

    @Test
    fun `una serie fallida baja al siguiente peso disponible`() =
        assertEquals(kg(62.5), Squeeze.nextSetWeight(SetResult(kg(65.0), 4, 0), 10, gym))

    // --- Decisiones del plan de cierre ---

    @Test
    fun `cumplir siempre sube al siguiente peso real`() {
        assertEquals(kg(22.5), next(20.0, 8, "8@0", "8@0", "8@0"))
        assertEquals(kg(5.0), next(2.5, 12, "12@0"))
    }

    @Test
    fun `reducir siempre baja aunque el mas cercano sea el mismo peso`() =
        assertEquals(kg(7.5), next(10.0, 10, "6@0"))

    @Test
    fun `cuenta el promedio y no la peor serie`() {
        assertEquals(kg(62.5), next(60.0, 10, "12@0", "10@0", "8@0"))
        assertEquals(kg(60.0), next(60.0, 10, "10@0", "10@0", "9@0"))
        // Promedio 7,67: faltan mas de 2 repeticiones.
        assertEquals(kg(52.5), next(60.0, 10, "8@0", "8@0", "7@0"))
    }

    @Test
    fun `quedarse lejos del objetivo con margen mantiene`() = assertEquals(kg(80.0), next(80.0, 10, "6@3"))

    @Test
    fun `solo cuentan las series con el peso inicial`() {
        val afterFailedSet = sets(kg(60.0), "4@0") + sets(kg(57.5), "10@2", "10@2")
        assertEquals(kg(52.5), Squeeze.nextSessionWeight(afterFailedSet, 10, gym))
    }

    @Test
    fun `la primera vez cuenta el ultimo peso y no el de tanteo`() {
        val lookingForWeight = sets(kg(20.0), "10@3") + sets(kg(30.0), "10@2", "10@1")
        assertEquals(kg(32.5), Squeeze.nextSessionWeight(lookingForWeight, 10, gym, wasFirstTime = true))
        assertEquals(kg(22.5), Squeeze.nextSessionWeight(lookingForWeight, 10, gym))
    }

    // --- Casos limite ---

    @Test
    fun `sin historial o sin inventario no propone nada`() {
        assertNull(Squeeze.nextSessionWeight(emptyList(), 10, gym))
        assertNull(Squeeze.nextSessionWeight(sets(kg(80.0), "10@0"), 10, emptyList()))
    }

    @Test
    fun `en los extremos del inventario se queda en el ultimo peso`() {
        assertEquals(kg(150.0), next(150.0, 10, "10@3"))
        assertEquals(kg(2.5), next(2.5, 10, "5@0"))
        assertEquals(kg(2.5), Squeeze.nextSetWeight(SetResult(kg(2.5), 1, 0), 10, gym))
        assertEquals(kg(60.0), Squeeze.nextSetWeight(SetResult(kg(60.0), 1, 0), 10, emptyList()))
    }

    @Test
    fun `al cambiar de gimnasio usa los pesos que hay ahi`() {
        val home = listOf(kg(10.0), kg(16.0), kg(24.0))
        assertEquals(kg(16.0), Squeeze.nextSessionWeight(sets(kg(17.5), "9@0"), 10, home))
        assertEquals(kg(24.0), Squeeze.nextSessionWeight(sets(kg(17.5), "10@0"), 10, home))
        assertEquals(kg(24.0), Squeeze.nextSessionWeight(sets(kg(40.0), "10@0"), 10, home))
        // A la misma distancia de dos pesos gana el menor.
        assertEquals(kg(16.0), Squeeze.nextSessionWeight(sets(kg(20.0), "9@0"), 10, home))
    }

    @Test
    fun `convierte entre kilos y libras`() {
        val pounds = listOf(40.0, 45.0, 50.0, 55.0).map(::lb)
        // 20 kg son 44,1 lb: mantener da 45 y subir a 20,5 kg (45,2 lb) da 50.
        assertEquals(lb(45.0), Squeeze.nextSessionWeight(sets(kg(20.0), "9@0"), 10, pounds))
        assertEquals(lb(50.0), Squeeze.nextSessionWeight(sets(kg(20.0), "10@0"), 10, pounds))
        assertEquals(kg(22.5), Squeeze.nextSessionWeight(sets(lb(45.0), "10@0"), 10, gym))
    }

    @Test
    fun `20 kg y 45 lb cuentan como el mismo peso al bajar por una serie fallida`() {
        val mixed = listOf(kg(17.5), kg(20.0), lb(45.0))
        assertEquals(kg(17.5), Squeeze.nextSetWeight(SetResult(lb(45.0), 3, 0), 10, mixed))
        val onePoundSteps = listOf(lb(2.0), lb(3.0))
        assertEquals(lb(2.0), Squeeze.nextSetWeight(SetResult(lb(3.0), 3, 0), 10, onePoundSteps))
    }

    @Test
    fun `la mitad exacta del objetivo no es una serie fallida`() {
        assertEquals(false, Squeeze.isFailedSet(reps = 5, targetReps = 10))
        assertEquals(true, Squeeze.isFailedSet(reps = 4, targetReps = 10))
        assertEquals(true, Squeeze.isFailedSet(reps = 7, targetReps = 15))
        assertEquals(false, Squeeze.isFailedSet(reps = 8, targetReps = 15))
    }

    @Test
    fun `los porcentajes exactos no se pasan por decimales`() {
        // 100 x 1,025 y 100 x 0,9 no son exactos en binario.
        assertEquals(kg(102.5), next(100.0, 5, "5@0"))
        assertEquals(kg(105.0), next(100.0, 5, "5@1"))
        assertEquals(kg(90.0), next(100.0, 5, "2@0"))
    }

    // --- Ejercicios sin peso ---

    @Test
    fun `sin peso progresa una repeticion cuando cumple`() {
        assertEquals(9, Squeeze.nextTargetReps(listOf(8, 8, 8), 8))
        assertEquals(9, Squeeze.nextTargetReps(listOf(10, 8, 6), 8))
        assertEquals(8, Squeeze.nextTargetReps(listOf(8, 8, 7), 8))
        assertNull(Squeeze.nextTargetReps(emptyList(), 8))
    }

    @Test
    fun `con placas sube y baja de a una`() {
        fun plates(value: Int) = Weight(value.toDouble(), WeightUnit.STACK)
        val stack = (1..12).map(::plates)
        fun next(from: Int, reps: Int, rir: Int) = Squeeze.nextSessionWeight(List(3) { SetResult(plates(from), reps, rir) }, 10, stack)

        assertEquals(plates(6), next(from = 5, reps = 10, rir = 2))
        assertEquals(plates(6), next(from = 5, reps = 10, rir = 0))
        assertEquals(plates(5), next(from = 5, reps = 9, rir = 0))
        assertEquals(plates(4), next(from = 5, reps = 6, rir = 0))
        assertEquals(plates(12), next(from = 12, reps = 10, rir = 2))
        assertEquals(plates(1), next(from = 1, reps = 2, rir = 0))
        assertEquals(plates(4), Squeeze.nextSetWeight(SetResult(plates(5), 4, 0), 10, stack))
    }
}
