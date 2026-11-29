package com.sdu.izdesdu.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.toWeatherErrorType
import com.sdu.izdesdu.domain.repository.WeatherRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository

class WeatherSyncWorker(
    appContext: Context,
    params: WorkerParameters,
    private val weatherRepository: WeatherRepository,
    private val syncRepository: WeatherSyncRepository,
    private val weatherNotifier: WeatherNotifier,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val result = weatherRepository.getCampusWeather()
        val now = currentTimeMillis()

        if (result.isSuccess) {
            val weather = result.getOrNull()
            return if (weather != null) {
                syncRepository.recordSyncSuccess(weather, now)
                weatherNotifier.notifyWeatherSynced(weather)
                Result.success()
            } else {
                syncRepository.recordSyncFailure(WeatherErrorType.UNKNOWN, now)
                Result.failure()
            }
        }

        val errorType = result.exceptionOrNull()?.toWeatherErrorType() ?: WeatherErrorType.UNKNOWN
        syncRepository.recordSyncFailure(errorType, now)
        val isRetryable = errorType == WeatherErrorType.NETWORK || errorType == WeatherErrorType.TIMEOUT
        return if (isRetryable && runAttemptCount < MAX_RETRY_ATTEMPTS) {
            Result.retry()
        } else {
            Result.failure()
        }
    }

    companion object {
        const val MAX_RETRY_ATTEMPTS = 2
    }
}
