package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentType::class,
            parentColumns = ["id"],
            childColumns = ["equipmentTypeId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["equipmentTypeId"])]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val equipmentTypeId: Int,
    /** En un ejercicio unilateral se anotan las repeticiones del lado que hizo menos. */
    val isUnilateral: Boolean = false,
    val isArchived: Boolean = false
)
