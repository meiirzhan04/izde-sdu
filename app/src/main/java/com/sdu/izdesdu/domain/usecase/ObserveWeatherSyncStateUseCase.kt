package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler
import kotlinx.coroutines.flow.Flow

class ObserveWeatherSyncStateUseCase(
    private val scheduler: WeatherSyncScheduler
) {
    operator fun invoke(): Flow<WeatherSyncWorkState> = scheduler.observeImmediateSyncState()
}
