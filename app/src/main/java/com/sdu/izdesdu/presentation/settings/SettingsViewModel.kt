package com.sdu.izdesdu.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdu.izdesdu.domain.model.PlaceSortOrder
import com.sdu.izdesdu.domain.usecase.GetUserSettingsUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncSnapshotUseCase
import com.sdu.izdesdu.domain.usecase.ObserveWeatherSyncStateUseCase
import com.sdu.izdesdu.domain.usecase.SetDarkThemeUseCase
import com.sdu.izdesdu.domain.usecase.SetPlaceSortOrderUseCase
import com.sdu.izdesdu.domain.usecase.SetWeatherAutoSyncUseCase
import com.sdu.izdesdu.domain.usecase.TriggerImmediateWeatherSyncUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    getSettings: GetUserSettingsUseCase,
    observeSyncSnapshot: ObserveWeatherSyncSnapshotUseCase,
    observeSyncState: ObserveWeatherSyncStateUseCase,
    private val setDarkTheme: SetDarkThemeUseCase,
    private val setPlaceSortOrder: SetPlaceSortOrderUseCase,
    private val setWeatherAutoSync: SetWeatherAutoSyncUseCase,
    private val triggerImmediateWeatherSync: TriggerImmediateWeatherSyncUseCase
) : ViewModel() {
    val uiState = combine(getSettings(), observeSyncSnapshot(), observeSyncState(), ::SettingsUiState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    fun onDarkThemeChanged(enabled: Boolean) {
        viewModelScope.launch { setDarkTheme(enabled) }
    }

    fun onSortOrderSelected(order: PlaceSortOrder) {
        viewModelScope.launch { setPlaceSortOrder(order) }
    }

    fun onAutoSyncChanged(enabled: Boolean) {
        viewModelScope.launch { setWeatherAutoSync(enabled) }
    }

    fun onSyncWeatherNow() {
        triggerImmediateWeatherSync()
    }
}
