package com.sdu.izdesdu.domain.repository

import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import kotlinx.coroutines.flow.Flow

interface WeatherSyncScheduler {
    fun setPeriodicSync(enabled: Boolean)
    fun triggerImmediateSync()
    fun observeImmediateSyncState(): Flow<WeatherSyncWorkState>
}
