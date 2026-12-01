package com.sdu.izdesdu.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sdu.izdesdu.R
import com.sdu.izdesdu.domain.model.WeatherSyncRunStatus
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import com.sdu.izdesdu.presentation.weather.labelRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@get:StringRes
val WeatherSyncWorkState.labelRes: Int
    get() = when (this) {
        WeatherSyncWorkState.IDLE -> R.string.sync_state_idle
        WeatherSyncWorkState.ENQUEUED -> R.string.sync_state_enqueued
        WeatherSyncWorkState.RUNNING -> R.string.sync_state_running
        WeatherSyncWorkState.SUCCEEDED -> R.string.sync_state_succeeded
        WeatherSyncWorkState.FAILED -> R.string.sync_state_failed
        WeatherSyncWorkState.CANCELLED -> R.string.sync_state_cancelled
    }

val WeatherSyncWorkState.isInProgress: Boolean
    get() = this == WeatherSyncWorkState.ENQUEUED || this == WeatherSyncWorkState.RUNNING

fun formatSyncTime(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
    val format = SimpleDateFormat("HH:mm", Locale.getDefault())
    format.timeZone = timeZone
    return format.format(Date(epochMillis))
}

fun formatSignedTemperature(temperatureC: Int): String =
    if (temperatureC > 0) "+$temperatureC°" else "$temperatureC°"

@Composable
fun lastSyncSummary(snapshot: WeatherSyncSnapshot): String {
    val time = snapshot.lastSyncEpochMillis?.let { formatSyncTime(it) }
        ?: return stringResource(R.string.sync_last_never)
    return when (snapshot.lastStatus) {
        WeatherSyncRunStatus.NEVER -> stringResource(R.string.sync_last_never)
        WeatherSyncRunStatus.FAILED -> stringResource(R.string.sync_last_failed, time)
        WeatherSyncRunStatus.SUCCESS -> {
            val temperature = snapshot.lastTemperatureC?.let(::formatSignedTemperature)
            val condition = snapshot.lastCondition?.let { stringResource(it.labelRes()) }
            val weather = listOfNotNull(temperature, condition).joinToString(", ")
            stringResource(R.string.sync_last_success, time, weather)
        }
    }
}
