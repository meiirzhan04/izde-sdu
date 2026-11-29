package com.sdu.izdesdu.data.work

import android.content.Context
import android.content.ContextWrapper
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.HourlyWeather
import com.sdu.izdesdu.domain.model.WeatherCondition
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherException
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.repository.WeatherRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherSyncWorkerTest {

    private val sampleWeather = CampusWeather(
        temperatureC = 14,
        feelsLikeC = 12,
        windSpeedKmh = 8,
        humidityPercent = 46,
        condition = WeatherCondition.CLEAR,
        iconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
        isDay = true,
        updatedTime = "14:20",
        hourly = listOf(
            HourlyWeather(
                timeLabel = "14:00",
                temperatureC = 14,
                condition = WeatherCondition.CLEAR,
                iconUrl = "https://openweathermap.org/img/wn/01d@2x.png"
            )
        )
    )

    @Test
    fun doWork_onSuccess_recordsSnapshotNotifiesAndReturnsSuccess() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.success(sampleWeather),
            syncRepository = syncRepo,
            notifier = notifier
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals(sampleWeather, syncRepo.recordedSuccessWeather)
        assertEquals(FIXED_TIME_MILLIS, syncRepo.recordedSuccessTime)
        assertNull(syncRepo.recordedFailureType)
        assertEquals(listOf(sampleWeather), notifier.notifiedWeathers)
    }

    @Test
    fun doWork_onNetworkErrorOnFirstAttempt_recordsFailureAndReturnsRetry() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.failure(IOException("offline")),
            syncRepository = syncRepo,
            notifier = notifier,
            runAttemptCount = 0
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
        assertEquals(WeatherErrorType.NETWORK, syncRepo.recordedFailureType)
        assertEquals(FIXED_TIME_MILLIS, syncRepo.recordedFailureTime)
        assertEquals(emptyList<CampusWeather>(), notifier.notifiedWeathers)
    }

    @Test
    fun doWork_onTimeoutErrorBelowRetryLimit_recordsFailureAndReturnsRetry() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.failure(SocketTimeoutException("timeout")),
            syncRepository = syncRepo,
            notifier = notifier,
            runAttemptCount = 1
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
        assertEquals(WeatherErrorType.TIMEOUT, syncRepo.recordedFailureType)
        assertEquals(FIXED_TIME_MILLIS, syncRepo.recordedFailureTime)
        assertEquals(emptyList<CampusWeather>(), notifier.notifiedWeathers)
    }

    @Test
    fun doWork_onNetworkErrorWhenRetryLimitReached_recordsFailureAndReturnsFailure() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.failure(IOException("offline")),
            syncRepository = syncRepo,
            notifier = notifier,
            runAttemptCount = WeatherSyncWorker.MAX_RETRY_ATTEMPTS
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.failure(), result)
        assertEquals(WeatherErrorType.NETWORK, syncRepo.recordedFailureType)
        assertEquals(FIXED_TIME_MILLIS, syncRepo.recordedFailureTime)
        assertEquals(emptyList<CampusWeather>(), notifier.notifiedWeathers)
    }

    @Test
    fun doWork_onServerErrorOnFirstAttempt_recordsFailureAndReturnsFailure() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.failure(WeatherException(WeatherErrorType.SERVER)),
            syncRepository = syncRepo,
            notifier = notifier,
            runAttemptCount = 0
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.failure(), result)
        assertEquals(WeatherErrorType.SERVER, syncRepo.recordedFailureType)
        assertEquals(emptyList<CampusWeather>(), notifier.notifiedWeathers)
    }

    @Test
    fun doWork_onNullWeatherResponse_recordsUnknownFailureAndReturnsFailure() = runTest {
        val syncRepo = FakeWeatherSyncRepository()
        val notifier = FakeWeatherNotifier()
        val worker = createWorker(
            weatherResult = Result.success(null),
            syncRepository = syncRepo,
            notifier = notifier
        )

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.failure(), result)
        assertNull(syncRepo.recordedSuccessWeather)
        assertEquals(WeatherErrorType.UNKNOWN, syncRepo.recordedFailureType)
        assertEquals(FIXED_TIME_MILLIS, syncRepo.recordedFailureTime)
        assertEquals(emptyList<CampusWeather>(), notifier.notifiedWeathers)
    }

    private fun createWorker(
        weatherResult: Result<CampusWeather?>,
        syncRepository: WeatherSyncRepository,
        notifier: WeatherNotifier,
        runAttemptCount: Int = 0
    ): WeatherSyncWorker {
        val weatherRepository = object : WeatherRepository {
            override suspend fun getCampusWeather(): Result<CampusWeather?> = weatherResult
        }
        return TestListenableWorkerBuilder<WeatherSyncWorker>(FakeAppContext())
            .setRunAttemptCount(runAttemptCount)
            .setWorkerFactory(
                object : WorkerFactory() {
                    override fun createWorker(
                        appContext: Context,
                        workerClassName: String,
                        workerParameters: WorkerParameters
                    ): ListenableWorker = WeatherSyncWorker(
                        appContext = appContext,
                        params = workerParameters,
                        weatherRepository = weatherRepository,
                        syncRepository = syncRepository,
                        weatherNotifier = notifier,
                        currentTimeMillis = { FIXED_TIME_MILLIS }
                    )
                }
            )
            .build()
    }

    private class FakeAppContext : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this
    }

    private class FakeWeatherSyncRepository : WeatherSyncRepository {
        override val syncSnapshot: Flow<WeatherSyncSnapshot> = MutableStateFlow(WeatherSyncSnapshot())
        var recordedSuccessWeather: CampusWeather? = null
        var recordedSuccessTime: Long? = null
        var recordedFailureType: WeatherErrorType? = null
        var recordedFailureTime: Long? = null

        override suspend fun setAutoSyncEnabled(enabled: Boolean) = Unit

        override suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long) {
            recordedSuccessWeather = weather
            recordedSuccessTime = syncedAtMillis
        }

        override suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long) {
            recordedFailureType = errorType
            recordedFailureTime = attemptedAtMillis
        }
    }

    private class FakeWeatherNotifier : WeatherNotifier {
        val notifiedWeathers = mutableListOf<CampusWeather>()

        override fun notifyWeatherSynced(weather: CampusWeather) {
            notifiedWeathers += weather
        }
    }

    private companion object {
        const val FIXED_TIME_MILLIS = 1_795_950_000_000L
    }
}
