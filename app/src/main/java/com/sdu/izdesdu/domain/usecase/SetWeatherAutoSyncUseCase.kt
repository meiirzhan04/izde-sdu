package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler

class SetWeatherAutoSyncUseCase(
    private val repository: WeatherSyncRepository,
    private val scheduler: WeatherSyncScheduler
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.setAutoSyncEnabled(enabled)
        scheduler.setPeriodicSync(enabled)
    }
}
