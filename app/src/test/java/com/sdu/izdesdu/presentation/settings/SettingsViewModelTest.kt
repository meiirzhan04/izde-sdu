package com.sdu.izdesdu.presentation.settings

import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.PlaceSortOrder
import com.sdu.izdesdu.domain.model.UserSettings
import com.sdu.izdesdu.domain.model.WeatherCondition
import com.sdu.izdesdu.domain.model.WeatherSyncRunStatus
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.domain.usecase.GetUserSettingsUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncSnapshotUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncStateUseCase
import com.sdu.izdesdu.domain.usecase.SetDarkThemeUseCase
import com.sdu.izdesdu.domain.usecase.SetPlaceSortOrderUseCase
import com.sdu.izdesdu.domain.usecase.SetWeatherAutoSyncUseCase
import com.sdu.izdesdu.domain.usecase.TriggerImmediateWeatherSyncUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @Test
    fun changingOnePreferencePreservesTheOtherAndNewViewModelsReadBoth() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeSettingsRepository()
            val syncRepository = FakeWeatherSyncRepository()
            val scheduler = FakeWeatherSyncScheduler()
            fun openSettings() = SettingsViewModel(
                GetUserSettingsUseCase(repository),
                ObserveWeatherSyncSnapshotUseCase(syncRepository),
                ObserveWeatherSyncStateUseCase(scheduler),
                SetDarkThemeUseCase(repository),
                SetPlaceSortOrderUseCase(repository),
                SetWeatherAutoSyncUseCase(syncRepository, scheduler),
                TriggerImmediateWeatherSyncUseCase(scheduler)
            )
            val model = openSettings()
            runCurrent()
            assertEquals(UserSettings(), model.uiState.value.settings)
            model.onDarkThemeChanged(true)
            model.onSortOrderSelected(PlaceSortOrder.TITLE_ASC)
            runCurrent()
            val expected = UserSettings(true, PlaceSortOrder.TITLE_ASC)
            assertEquals(expected, repository.settings.value)
            val reopened = openSettings()
            runCurrent()
            assertEquals(expected, reopened.uiState.value.settings)
            reopened.onDarkThemeChanged(false)
            runCurrent()
            assertEquals(expected.copy(isDarkTheme = false), model.uiState.value.settings)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Setup {
        val settingsRepository = FakeSettingsRepository()
        val syncRepository = FakeWeatherSyncRepository()
        val scheduler = FakeWeatherSyncScheduler()
        val viewModel = SettingsViewModel(
            GetUserSettingsUseCase(settingsRepository),
            ObserveWeatherSyncSnapshotUseCase(syncRepository),
            ObserveWeatherSyncStateUseCase(scheduler),
            SetDarkThemeUseCase(settingsRepository),
            SetPlaceSortOrderUseCase(settingsRepository),
            SetWeatherAutoSyncUseCase(syncRepository, scheduler),
            TriggerImmediateWeatherSyncUseCase(scheduler)
        )
    }

    @Test
    fun onAutoSyncChanged_savesFlagAndSchedulesPeriodicWork() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val setup = Setup()
            runCurrent()
            assertFalse(setup.viewModel.uiState.value.syncSnapshot.isAutoSyncEnabled)

            setup.viewModel.onAutoSyncChanged(true)
            runCurrent()
            assertTrue(setup.viewModel.uiState.value.syncSnapshot.isAutoSyncEnabled)

            setup.viewModel.onAutoSyncChanged(false)
            runCurrent()
            assertFalse(setup.viewModel.uiState.value.syncSnapshot.isAutoSyncEnabled)
            assertEquals(listOf(true, false), setup.scheduler.periodicSyncCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun onSyncWeatherNow_startsImmediateWork() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val setup = Setup()
            runCurrent()

            setup.viewModel.onSyncWeatherNow()
            setup.viewModel.onSyncWeatherNow()
            runCurrent()

            assertEquals(2, setup.scheduler.immediateSyncCount)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun syncSnapshotAndWorkState_flowIntoUiState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val setup = Setup()
            runCurrent()
            assertEquals(WeatherSyncSnapshot(), setup.viewModel.uiState.value.syncSnapshot)
            assertEquals(WeatherSyncWorkState.IDLE, setup.viewModel.uiState.value.syncWorkState)

            setup.scheduler.workState.value = WeatherSyncWorkState.ENQUEUED
            runCurrent()
            assertEquals(WeatherSyncWorkState.ENQUEUED, setup.viewModel.uiState.value.syncWorkState)

            setup.scheduler.workState.value = WeatherSyncWorkState.RUNNING
            runCurrent()
            assertEquals(WeatherSyncWorkState.RUNNING, setup.viewModel.uiState.value.syncWorkState)

            setup.syncRepository.recordSyncSuccess(sampleWeather, syncedAtMillis = 1_000L)
            setup.scheduler.workState.value = WeatherSyncWorkState.SUCCEEDED
            runCurrent()
            val state = setup.viewModel.uiState.value
            assertEquals(WeatherSyncWorkState.SUCCEEDED, state.syncWorkState)
            assertEquals(WeatherSyncRunStatus.SUCCESS, state.syncSnapshot.lastStatus)
            assertEquals(1_000L, state.syncSnapshot.lastSyncEpochMillis)
            assertEquals(16, state.syncSnapshot.lastTemperatureC)
            assertEquals(UserSettings(), state.settings)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private val sampleWeather = CampusWeather(
        temperatureC = 16,
        feelsLikeC = 14,
        windSpeedKmh = 7,
        humidityPercent = 40,
        condition = WeatherCondition.CLEAR,
        iconUrl = "",
        isDay = true,
        updatedTime = "14:20",
        hourly = emptyList()
    )
}
