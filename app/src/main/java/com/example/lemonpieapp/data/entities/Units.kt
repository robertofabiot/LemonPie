package com.example.lemonpieapp.data.entities

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb")
}

/** Unidades que admite un gimnasio. [HYBRID] mezcla pesos en kg y lb. */
enum class UnitSystem {
    KG,
    LB,
    HYBRID
}
