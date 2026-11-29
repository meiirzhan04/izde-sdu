package com.sdu.izdesdu.data.work

import com.sdu.izdesdu.domain.model.CampusWeather

interface WeatherNotifier {
    fun notifyWeatherSynced(weather: CampusWeather)
}
