package com.sdu.izdesdu.data.repository

import com.sdu.izdesdu.data.local.WeatherSyncDataStore
import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import kotlinx.coroutines.flow.Flow

class WeatherSyncRepositoryImpl(
    private val dataStore: WeatherSyncDataStore
) : WeatherSyncRepository {
    override val syncSnapshot: Flow<WeatherSyncSnapshot> = dataStore.syncSnapshot

    override suspend fun setAutoSyncEnabled(enabled: Boolean) {
        dataStore.setAutoSyncEnabled(enabled)
    }

    override suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long) {
        dataStore.recordSyncSuccess(weather, syncedAtMillis)
    }

    override suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long) {
        dataStore.recordSyncFailure(errorType, attemptedAtMillis)
    }
}
