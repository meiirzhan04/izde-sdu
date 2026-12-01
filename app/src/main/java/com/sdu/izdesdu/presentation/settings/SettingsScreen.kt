package com.sdu.izdesdu.presentation.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var syncAfterPermission by rememberSaveable { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Sync runs even if the user said no: only the notification is skipped.
        if (syncAfterPermission) {
            syncAfterPermission = false
            viewModel.onSyncWeatherNow()
        }
    }

    fun needsNotificationPermission() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED

    SettingsScreenContent(
        settings = state.settings,
        syncSnapshot = state.syncSnapshot,
        syncWorkState = state.syncWorkState,
        onBack = onBack,
        onDarkThemeChanged = viewModel::onDarkThemeChanged,
        onSortOrderSelected = viewModel::onSortOrderSelected,
        onAutoSyncChanged = { enabled ->
            viewModel.onAutoSyncChanged(enabled)
            if (enabled && needsNotificationPermission()) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onSyncWeatherNow = {
            if (needsNotificationPermission()) {
                syncAfterPermission = true
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onSyncWeatherNow()
            }
        }
    )
}
