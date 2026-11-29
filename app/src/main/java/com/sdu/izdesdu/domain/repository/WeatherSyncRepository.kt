package com.sdu.izdesdu.domain.repository

import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import kotlinx.coroutines.flow.Flow

interface WeatherSyncRepository {
    val syncSnapshot: Flow<WeatherSyncSnapshot>
    suspend fun setAutoSyncEnabled(enabled: Boolean)
    suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long)
    suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long)
}
