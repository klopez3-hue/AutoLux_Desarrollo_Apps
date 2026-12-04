package com.example.concesionario.data.repository

import com.example.concesionario.data.local.FavoriteDao
import com.example.concesionario.data.local.FavoriteEntity
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(
    private val favoriteDao: FavoriteDao,
    private val userId: String
) {

    val allFavorites: Flow<List<FavoriteEntity>> =
        favoriteDao.getAllFavorites(userId)

    fun isFavorite(vehicleId: Int): Flow<Boolean> {
        return favoriteDao.isFavorite(vehicleId, userId)
    }

    suspend fun addFavorite(vehicleId: Int) {
        favoriteDao.addFavorite(
            FavoriteEntity(vehicleId = vehicleId, userId = userId)
        )
    }

    suspend fun removeFavorite(vehicleId: Int) {
        favoriteDao.removeFavorite(vehicleId, userId)
    }
}
