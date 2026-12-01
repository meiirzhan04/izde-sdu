package com.sdu.izdesdu.presentation.settings

import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherSyncRunStatus
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class FakeWeatherSyncRepository : WeatherSyncRepository {
    override val syncSnapshot = MutableStateFlow(WeatherSyncSnapshot())

    override suspend fun setAutoSyncEnabled(enabled: Boolean) {
        syncSnapshot.update { it.copy(isAutoSyncEnabled = enabled) }
    }

    override suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long) {
        syncSnapshot.update {
            it.copy(
                lastSyncEpochMillis = syncedAtMillis,
                lastTemperatureC = weather.temperatureC,
                lastCondition = weather.condition,
                lastStatus = WeatherSyncRunStatus.SUCCESS,
                lastError = null
            )
        }
    }

    override suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long) {
        syncSnapshot.update {
            it.copy(
                lastSyncEpochMillis = attemptedAtMillis,
                lastStatus = WeatherSyncRunStatus.FAILED,
                lastError = errorType
            )
        }
    }
}

internal class FakeWeatherSyncScheduler : WeatherSyncScheduler {
    val workState = MutableStateFlow(WeatherSyncWorkState.IDLE)
    val periodicSyncCalls = mutableListOf<Boolean>()
    var immediateSyncCount = 0

    override fun setPeriodicSync(enabled: Boolean) {
        periodicSyncCalls += enabled
    }

    override fun triggerImmediateSync() {
        immediateSyncCount++
    }

    override fun observeImmediateSyncState() = workState
}
