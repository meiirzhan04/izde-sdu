package com.sdu.izdesdu.presentation.weather

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WeatherScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val syncSnapshot by viewModel.syncSnapshot.collectAsStateWithLifecycle()

    WeatherScreenContent(
        uiState = uiState,
        syncSnapshot = syncSnapshot,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}
