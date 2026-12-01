package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler

class TriggerImmediateWeatherSyncUseCase(
    private val scheduler: WeatherSyncScheduler
) {
    operator fun invoke() {
        scheduler.triggerImmediateSync()
    }
}
