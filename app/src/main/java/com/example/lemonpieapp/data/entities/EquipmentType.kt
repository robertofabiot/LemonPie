package com.example.lemonpieapp.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** Cómo se arma el peso de un equipo a partir del inventario del gimnasio. */
enum class LoadType {
    /** El peso se elige directo: de una lista, como en las mancuernas, o por cantidad de placas. */
    DIRECT,

    /** El peso es la barra más discos iguales a cada lado. */
    PLATE_LOADED,

    /** Los discos que se cargan en los equipos [PLATE_LOADED]. */
    PLATES,

    /** Sin peso: no tiene inventario y progresa en repeticiones. */
    BODYWEIGHT
}

@Serializable
@Entity(tableName = "equipment_types")
data class EquipmentType(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val loadType: LoadType = LoadType.DIRECT,
    /** Borrado, pero todavía lo nombra algún ejercicio del historial. */
    @ColumnInfo(defaultValue = "0") val isArchived: Boolean = false
)
