package com.example.concesionario.data.local

import androidx.room.Entity

@Entity(
    tableName = "favorites",
    primaryKeys = ["vehicleId", "userId"]
)
data class FavoriteEntity(
    val vehicleId: Int,
    val userId: String,
    val addedAt: Long = System.currentTimeMillis()
)
