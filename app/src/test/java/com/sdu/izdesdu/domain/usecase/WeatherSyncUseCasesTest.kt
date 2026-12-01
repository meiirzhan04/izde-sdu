package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherCondition
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherSyncRunStatus
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.domain.repository.WeatherSyncRepository
import com.sdu.izdesdu.domain.repository.WeatherSyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherSyncUseCasesTest {

    @Test
    fun setWeatherAutoSync_whenEnabled_persistsFlagAndEnablesPeriodicSync() = runTest {
        val repository = FakeWeatherSyncRepository()
        val scheduler = FakeWeatherSyncScheduler()
        val useCase = SetWeatherAutoSyncUseCase(repository, scheduler)

        useCase(true)

        assertTrue(repository.snapshotState.value.isAutoSyncEnabled)
        assertEquals(listOf(true), scheduler.periodicSyncCalls)
    }

    @Test
    fun setWeatherAutoSync_whenDisabled_persistsFlagAndCancelsPeriodicSync() = runTest {
        val repository = FakeWeatherSyncRepository()
        val scheduler = FakeWeatherSyncScheduler()
        val useCase = SetWeatherAutoSyncUseCase(repository, scheduler)

        useCase(true)
        useCase(false)

        assertFalse(repository.snapshotState.value.isAutoSyncEnabled)
        assertEquals(listOf(true, false), scheduler.periodicSyncCalls)
    }

    @Test
    fun triggerImmediateWeatherSync_delegatesToScheduler() {
        val scheduler = FakeWeatherSyncScheduler()
        val useCase = TriggerImmediateWeatherSyncUseCase(scheduler)

        useCase()

        assertEquals(1, scheduler.immediateTriggerCount)
    }

    @Test
    fun observeWeatherSyncSnapshot_emitsUpdatesFromRepository() = runTest {
        val repository = FakeWeatherSyncRepository()
        val useCase = ObserveWeatherSyncSnapshotUseCase(repository)

        assertEquals(WeatherSyncSnapshot(), useCase().first())

        val updated = WeatherSyncSnapshot(
            isAutoSyncEnabled = true,
            lastSyncEpochMillis = 1_795_950_000_000L,
            lastTemperatureC = 16,
            lastCondition = WeatherCondition.PARTLY_CLOUDY,
            lastStatus = WeatherSyncRunStatus.SUCCESS,
            lastError = null
        )
        repository.snapshotState.value = updated

        assertEquals(updated, useCase().first())
    }

    @Test
    fun observeWeatherSyncState_emitsUpdatesFromScheduler() = runTest {
        val scheduler = FakeWeatherSyncScheduler()
        val useCase = ObserveWeatherSyncStateUseCase(scheduler)

        assertEquals(WeatherSyncWorkState.IDLE, useCase().first())

        scheduler.workState.value = WeatherSyncWorkState.RUNNING
        assertEquals(WeatherSyncWorkState.RUNNING, useCase().first())

        scheduler.workState.value = WeatherSyncWorkState.SUCCEEDED
        assertEquals(WeatherSyncWorkState.SUCCEEDED, useCase().first())
    }

    private class FakeWeatherSyncRepository : WeatherSyncRepository {
        val snapshotState = MutableStateFlow(WeatherSyncSnapshot())
        override val syncSnapshot: Flow<WeatherSyncSnapshot> = snapshotState

        override suspend fun setAutoSyncEnabled(enabled: Boolean) {
            snapshotState.value = snapshotState.value.copy(isAutoSyncEnabled = enabled)
        }

        override suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long) {
            snapshotState.value = snapshotState.value.copy(
                lastSyncEpochMillis = syncedAtMillis,
                lastTemperatureC = weather.temperatureC,
                lastCondition = weather.condition,
                lastStatus = WeatherSyncRunStatus.SUCCESS,
                lastError = null
            )
        }

        override suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long) {
            snapshotState.value = snapshotState.value.copy(
                lastSyncEpochMillis = attemptedAtMillis,
                lastStatus = WeatherSyncRunStatus.FAILED,
                lastError = errorType
            )
        }
    }

    private class FakeWeatherSyncScheduler : WeatherSyncScheduler {
        val periodicSyncCalls = mutableListOf<Boolean>()
        var immediateTriggerCount = 0
        val workState = MutableStateFlow(WeatherSyncWorkState.IDLE)

        override fun setPeriodicSync(enabled: Boolean) {
            periodicSyncCalls += enabled
        }

        override fun triggerImmediateSync() {
            immediateTriggerCount++
        }

        override fun observeImmediateSyncState(): Flow<WeatherSyncWorkState> = workState
    }
}
