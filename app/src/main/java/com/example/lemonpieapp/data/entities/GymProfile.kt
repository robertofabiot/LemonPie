package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "gym_profiles")
data class GymProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isActive: Boolean = false,
    val unitSystem: UnitSystem = UnitSystem.HYBRID
)
