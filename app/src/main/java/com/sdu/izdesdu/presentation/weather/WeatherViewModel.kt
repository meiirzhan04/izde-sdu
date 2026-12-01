package com.sdu.izdesdu.presentation.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.toWeatherErrorType
import com.sdu.izdesdu.domain.usecase.GetCampusWeatherUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncSnapshotUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.EmptyCoroutineContext

class WeatherViewModel(
    private val getCampusWeatherUseCase: GetCampusWeatherUseCase,
    observeWeatherSyncSnapshotUseCase: ObserveWeatherSyncSnapshotUseCase? = null,
    private val dispatcher: CoroutineDispatcher? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _syncSnapshot = MutableStateFlow(WeatherSyncSnapshot())
    val syncSnapshot: StateFlow<WeatherSyncSnapshot> = _syncSnapshot.asStateFlow()

    private var loadJob: Job? = null

    init {
        if (observeWeatherSyncSnapshotUseCase != null) {
            viewModelScope.launch(dispatcher ?: EmptyCoroutineContext) {
                observeWeatherSyncSnapshotUseCase().collect { _syncSnapshot.value = it }
            }
        }
        loadWeather()
    }

    fun loadWeather() {
        loadJob?.cancel()
        _uiState.value = WeatherUiState.Loading
        loadJob = viewModelScope.launch(dispatcher ?: EmptyCoroutineContext) {
            getCampusWeatherUseCase().fold(
                onSuccess = { weather ->
                    _uiState.value = if (weather == null || weather.hourly.isEmpty()) {
                        WeatherUiState.Empty
                    } else {
                        WeatherUiState.Success(weather)
                    }
                },
                onFailure = { throwable ->
                    _uiState.value = WeatherUiState.Error(throwable.toWeatherErrorType())
                }
            )
        }
    }

    fun retry() {
        loadWeather()
    }
}
