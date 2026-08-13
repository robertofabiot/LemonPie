package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment_types")
data class EquipmentType(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isBilateral: Boolean = false,
    val acceptsPlates: Boolean = false
)