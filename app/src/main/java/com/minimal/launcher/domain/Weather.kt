package com.minimal.launcher.domain

enum class WeatherCondition(val label: String) {
    CLEAR("Clear"),
    CLOUDY("Cloudy"),
    FOG("Fog"),
    DRIZZLE("Drizzle"),
    RAIN("Rain"),
    SNOW("Snow"),
    SHOWERS("Showers"),
    SNOW_SHOWERS("Snow showers"),
    STORM("Storm"),
    UNKNOWN("");

    companion object {
        fun fromCode(code: Int) = when (code) {
            0 -> CLEAR
            1, 2, 3 -> CLOUDY
            45, 48 -> FOG
            in 51..57 -> DRIZZLE
            in 61..67 -> RAIN
            in 71..77 -> SNOW
            in 80..82 -> SHOWERS
            85, 86 -> SNOW_SHOWERS
            in 95..99 -> STORM
            else -> UNKNOWN
        }
    }
}

data class Weather(val temperature: Int, val condition: WeatherCondition, val isDay: Boolean) {
    val temperatureText get() = "$temperature°"
    val text get() = "$temperatureText ${condition.label}".trim()
}
