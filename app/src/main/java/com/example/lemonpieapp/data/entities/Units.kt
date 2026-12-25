package com.example.lemonpieapp.data.entities

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb"),

    /** Las placas de una polea o máquina sin números: no se sabe cuánto pesan, solo cuántas son. */
    STACK("placas")
}

/** Unidades que admite un gimnasio. [HYBRID] mezcla pesos en kg y lb. */
enum class UnitSystem {
    KG,
    LB,
    HYBRID
}
