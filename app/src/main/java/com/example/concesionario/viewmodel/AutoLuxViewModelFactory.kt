package com.example.concesionario.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.concesionario.data.local.AppDatabase
import com.example.concesionario.data.remote.api.AutoLuxApi
import com.example.concesionario.data.remote.api.OpenMeteoApi
import com.example.concesionario.data.repository.FavoriteRepository
import com.example.concesionario.data.remote.repository.RemoteTestDriveRepository
import com.example.concesionario.data.remote.repository.PereiraWeatherRepository
import com.example.concesionario.data.repository.FinanceSimulationRepository

class AutoLuxViewModelFactory(
    private val database: AppDatabase,
    val userId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when {
            modelClass.isAssignableFrom(FavoriteViewModel::class.java) -> {
                FavoriteViewModel(
                    FavoriteRepository(database.favoriteDao(), userId)
                ) as T
            }

            modelClass.isAssignableFrom(RemoteTestDriveViewModel::class.java) -> {
                RemoteTestDriveViewModel(
                    RemoteTestDriveRepository(AutoLuxApi.testDrives, userId)
                ) as T
            }

            modelClass.isAssignableFrom(PereiraWeatherViewModel::class.java) -> {
                PereiraWeatherViewModel(
                    PereiraWeatherRepository(OpenMeteoApi.forecast)
                ) as T
            }

            modelClass.isAssignableFrom(FinanceSimulationViewModel::class.java) -> {
                FinanceSimulationViewModel(
                    FinanceSimulationRepository(database.financeSimulationDao(), userId)
                ) as T
            }

            else -> throw IllegalArgumentException(
                "ViewModel desconocido: ${modelClass.name}"
            )
        }
    }
}
