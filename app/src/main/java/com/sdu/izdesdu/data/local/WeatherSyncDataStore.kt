package com.sdu.izdesdu.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherCondition
import com.sdu.izdesdu.domain.model.WeatherErrorType
import com.sdu.izdesdu.domain.model.WeatherSyncRunStatus
import com.sdu.izdesdu.domain.model.WeatherSyncSnapshot
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.weatherSyncDataStore by preferencesDataStore(name = "izde_weather_sync")

private val autoSyncEnabledKey = booleanPreferencesKey("is_auto_sync_enabled")
private val lastSyncEpochMillisKey = longPreferencesKey("last_sync_epoch_millis")
private val lastTemperatureCKey = intPreferencesKey("last_temperature_c")
private val lastConditionKey = stringPreferencesKey("last_condition")
private val lastStatusKey = stringPreferencesKey("last_status")
private val lastErrorKey = stringPreferencesKey("last_error")

class WeatherSyncDataStore internal constructor(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.weatherSyncDataStore)

    val syncSnapshot: Flow<WeatherSyncSnapshot> = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map { preferences ->
        WeatherSyncSnapshot(
            isAutoSyncEnabled = preferences[autoSyncEnabledKey] ?: false,
            lastSyncEpochMillis = preferences[lastSyncEpochMillisKey],
            lastTemperatureC = preferences[lastTemperatureCKey],
            lastCondition = WeatherCondition.entries.find { it.name == preferences[lastConditionKey] },
            lastStatus = WeatherSyncRunStatus.entries.find { it.name == preferences[lastStatusKey] }
                ?: WeatherSyncRunStatus.NEVER,
            lastError = WeatherErrorType.entries.find { it.name == preferences[lastErrorKey] }
        )
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        store.edit { preferences ->
            preferences[autoSyncEnabledKey] = enabled
        }
    }

    suspend fun recordSyncSuccess(weather: CampusWeather, syncedAtMillis: Long) {
        store.edit { preferences ->
            preferences[lastSyncEpochMillisKey] = syncedAtMillis
            preferences[lastTemperatureCKey] = weather.temperatureC
            preferences[lastConditionKey] = weather.condition.name
            preferences[lastStatusKey] = WeatherSyncRunStatus.SUCCESS.name
            preferences.remove(lastErrorKey)
        }
    }

    suspend fun recordSyncFailure(errorType: WeatherErrorType, attemptedAtMillis: Long) {
        store.edit { preferences ->
            preferences[lastSyncEpochMillisKey] = attemptedAtMillis
            preferences[lastStatusKey] = WeatherSyncRunStatus.FAILED.name
            preferences[lastErrorKey] = errorType.name
        }
    }
}
