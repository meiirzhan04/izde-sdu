package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import kotlinx.coroutines.flow.Flow

class ObserveWeatherSyncSnapshotUseCase(
    private val repository: WeatherSyncRepository
) {
    operator fun invoke(): Flow<WeatherSyncSnapshot> = repository.syncSnapshot
}
