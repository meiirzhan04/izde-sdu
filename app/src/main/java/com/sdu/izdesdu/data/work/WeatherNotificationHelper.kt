package com.sdu.izdesdu.data.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sdu.izdesdu.MainActivity
import com.sdu.izdesdu.R
import com.sdu.izdesdu.domain.model.CampusWeather
import com.sdu.izdesdu.domain.model.WeatherCondition

class WeatherNotificationHelper(
    context: Context
) : WeatherNotifier {

    private val appContext = context.applicationContext

    @SuppressLint("MissingPermission")
    override fun notifyWeatherSynced(weather: CampusWeather) {
        ensureNotificationChannel()
        if (!canPostNotifications()) return

        val temperature = formatSignedTemperature(weather.temperatureC)
        val conditionLabel = appContext.getString(weather.condition.conditionLabelRes())
        val advice = appContext.getString(weather.condition.walkAdviceRes(weather.temperatureC))

        val title = appContext.getString(
            R.string.weather_sync_notification_title,
            temperature,
            conditionLabel
        )
        val body = appContext.getString(
            R.string.weather_sync_notification_text,
            advice,
            weather.updatedTime
        )

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            OPEN_APP_REQUEST_CODE,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionState = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return NotificationManagerCompat.from(appContext).areNotificationsEnabled()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = appContext.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            appContext.getString(R.string.weather_sync_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = appContext.getString(R.string.weather_sync_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    private fun formatSignedTemperature(temperatureC: Int): String =
        if (temperatureC > 0) "+${temperatureC}°" else "${temperatureC}°"

    @StringRes
    private fun WeatherCondition.conditionLabelRes(): Int = when (this) {
        WeatherCondition.CLEAR -> R.string.weather_cond_clear
        WeatherCondition.PARTLY_CLOUDY -> R.string.weather_cond_partly_cloudy
        WeatherCondition.CLOUDY -> R.string.weather_cond_cloudy
        WeatherCondition.FOG -> R.string.weather_cond_fog
        WeatherCondition.DRIZZLE -> R.string.weather_cond_drizzle
        WeatherCondition.RAIN -> R.string.weather_cond_rain
        WeatherCondition.SNOW -> R.string.weather_cond_snow
        WeatherCondition.SHOWERS -> R.string.weather_cond_showers
        WeatherCondition.THUNDERSTORM -> R.string.weather_cond_thunderstorm
    }

    @StringRes
    private fun WeatherCondition.walkAdviceRes(temperatureC: Int): Int = when {
        this == WeatherCondition.THUNDERSTORM -> R.string.weather_advice_thunderstorm
        this == WeatherCondition.RAIN || this == WeatherCondition.SHOWERS || this == WeatherCondition.DRIZZLE ->
            R.string.weather_advice_rain
        this == WeatherCondition.SNOW -> R.string.weather_advice_snow
        this == WeatherCondition.FOG -> R.string.weather_advice_fog
        temperatureC <= 5 -> R.string.weather_advice_cold
        this == WeatherCondition.CLEAR -> R.string.weather_advice_clear
        else -> R.string.weather_advice_cloudy
    }

    companion object {
        const val CHANNEL_ID = "campus_weather_sync"
        private const val NOTIFICATION_ID = 1001
        private const val OPEN_APP_REQUEST_CODE = 1001
    }
}
