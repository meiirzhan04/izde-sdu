package com.sdu.izdesdu.presentation.settings

import com.sdu.izdesdu.domain.model.UserSettings
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val syncSnapshot: WeatherSyncSnapshot = WeatherSyncSnapshot(),
    val syncWorkState: WeatherSyncWorkState = WeatherSyncWorkState.IDLE
)
