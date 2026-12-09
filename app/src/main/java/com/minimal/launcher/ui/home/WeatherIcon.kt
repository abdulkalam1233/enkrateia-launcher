package com.minimal.launcher.ui.home

import androidx.annotation.DrawableRes
import com.minimal.launcher.R
import com.minimal.launcher.domain.Weather
import com.minimal.launcher.domain.WeatherCondition

@DrawableRes
fun Weather.iconRes(): Int? = when (condition) {
    WeatherCondition.CLEAR -> if (isDay) R.drawable.ic_weather_sun else R.drawable.ic_weather_moon
    WeatherCondition.CLOUDY -> R.drawable.ic_weather_cloud
    WeatherCondition.FOG -> R.drawable.ic_weather_fog
    WeatherCondition.DRIZZLE -> R.drawable.ic_weather_drizzle
    WeatherCondition.RAIN, WeatherCondition.SHOWERS -> R.drawable.ic_weather_rain
    WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS -> R.drawable.ic_weather_snow
    WeatherCondition.STORM -> R.drawable.ic_weather_storm
    WeatherCondition.UNKNOWN -> null
}
