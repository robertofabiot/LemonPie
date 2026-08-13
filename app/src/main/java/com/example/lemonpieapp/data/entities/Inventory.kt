package com.example.lemonpieapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory",
    foreignKeys = [
        ForeignKey(entity = EquipmentType::class, parentColumns = ["id"], childColumns = ["equipmentTypeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = GymProfile::class, parentColumns = ["id"], childColumns = ["gymProfileId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [
        Index(value = ["equipmentTypeId"]),
        Index(value = ["gymProfileId"])
    ]
)
data class Inventory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gymProfileId: Int,
    val equipmentTypeId: Int,
    val weightValue: Float,
    val unit: String = "kg"
)