package com.sdu.izdesdu.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdu.izdesdu.domain.model.UserSettings
import com.sdu.izdesdu.domain.usecase.GetUserSettingsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(getUserSettingsUseCase: GetUserSettingsUseCase) : ViewModel() {
    val settings: StateFlow<UserSettings?> = getUserSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
