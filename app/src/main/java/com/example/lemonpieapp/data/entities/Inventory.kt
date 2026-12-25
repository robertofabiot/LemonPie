package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * Un peso que existe en un gimnasio. No guarda cantidades: se asume que hay suficientes.
 * Con [WeightUnit.STACK] es una sola fila, y [weightValue] es cuántas placas tiene el equipo.
 */
@Serializable
@Entity(
    tableName = "inventory",
    foreignKeys = [
        ForeignKey(entity = EquipmentType::class, parentColumns = ["id"], childColumns = ["equipmentTypeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = GymProfile::class, parentColumns = ["id"], childColumns = ["gymProfileId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [
        Index(value = ["equipmentTypeId"]),
        Index(value = ["gymProfileId", "equipmentTypeId", "weightValue", "unit"], unique = true)
    ]
)
data class Inventory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gymProfileId: Int,
    val equipmentTypeId: Int,
    val weightValue: Double,
    val unit: WeightUnit = WeightUnit.KG
)
