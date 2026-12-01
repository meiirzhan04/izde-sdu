package com.sdu.izdesdu.data.work

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class WorkManagerWeatherSyncScheduler(
    private val workManager: WorkManager
) : WeatherSyncScheduler {

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    override fun setPeriodicSync(enabled: Boolean) {
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<WeatherSyncWorker>(
                PERIODIC_INTERVAL_MINUTES,
                TimeUnit.MINUTES
            )
                .setConstraints(networkConstraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

            workManager.enqueueUniquePeriodicWork(
                PERIODIC_SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            workManager.cancelUniqueWork(PERIODIC_SYNC_WORK_NAME)
        }
    }

    override fun triggerImmediateSync() {
        val request = OneTimeWorkRequestBuilder<WeatherSyncWorker>()
            .setConstraints(networkConstraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        workManager.enqueueUniqueWork(
            IMMEDIATE_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    override fun observeImmediateSyncState(): Flow<WeatherSyncWorkState> =
        workManager.getWorkInfosForUniqueWorkFlow(IMMEDIATE_SYNC_WORK_NAME)
            .map { workInfos -> workInfos.toWeatherSyncWorkState() }
            .distinctUntilChanged()

    companion object {
        const val PERIODIC_SYNC_WORK_NAME = "campus_weather_periodic_sync"
        const val IMMEDIATE_SYNC_WORK_NAME = "campus_weather_immediate_sync"
        const val PERIODIC_INTERVAL_MINUTES = 15L
    }
}
