package com.sdu.izdesdu.data.work

import androidx.work.WorkInfo
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState

fun WorkInfo.State.toWeatherSyncWorkState(): WeatherSyncWorkState = when (this) {
    WorkInfo.State.ENQUEUED,
    WorkInfo.State.BLOCKED -> WeatherSyncWorkState.ENQUEUED
    WorkInfo.State.RUNNING -> WeatherSyncWorkState.RUNNING
    WorkInfo.State.SUCCEEDED -> WeatherSyncWorkState.SUCCEEDED
    WorkInfo.State.FAILED -> WeatherSyncWorkState.FAILED
    WorkInfo.State.CANCELLED -> WeatherSyncWorkState.CANCELLED
}

fun List<WorkInfo>.toWeatherSyncWorkState(): WeatherSyncWorkState {
    if (isEmpty()) return WeatherSyncWorkState.IDLE
    val prioritized = firstOrNull { it.state == WorkInfo.State.RUNNING }
        ?: firstOrNull { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
        ?: first()
    return prioritized.state.toWeatherSyncWorkState()
}
