package com.sdu.izdesdu.domain.model

enum class WeatherSyncRunStatus {
    NEVER,
    SUCCESS,
    FAILED
}

enum class WeatherSyncWorkState {
    IDLE,
    ENQUEUED,
    RUNNING,
    SUCCEEDED,
    FAILED,
    CANCELLED
}

data class WeatherSyncSnapshot(
    val isAutoSyncEnabled: Boolean = false,
    val lastSyncEpochMillis: Long? = null,
    val lastTemperatureC: Int? = null,
    val lastCondition: WeatherCondition? = null,
    val lastStatus: WeatherSyncRunStatus = WeatherSyncRunStatus.NEVER,
    val lastError: WeatherErrorType? = null
)
