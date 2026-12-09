package com.minimal.launcher.data

import com.minimal.launcher.domain.WeatherCity
import com.minimal.launcher.domain.Weather
import com.minimal.launcher.domain.WeatherCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

data class CitySuggestion(val city: WeatherCity, val region: String)

class WeatherRepository {

    private var cachedFor: WeatherCity? = null
    private var cached: Weather? = null
    private var cachedAt = 0L

    suspend fun searchCities(name: String): List<CitySuggestion>? = withContext(Dispatchers.IO) {
        runCatching {
            val query = URLEncoder.encode(name.trim(), "UTF-8")
            val body = get("https://geocoding-api.open-meteo.com/v1/search?count=$SUGGESTION_COUNT&name=$query")
            json.decodeFromString(GeocodingResponse.serializer(), body).results.map { result ->
                CitySuggestion(
                    city = WeatherCity(result.name, result.latitude, result.longitude),
                    region = listOfNotNull(result.admin1, result.country).distinct().joinToString(", "),
                )
            }
        }.getOrNull()
    }

    suspend fun current(city: WeatherCity): Weather? = withContext(Dispatchers.IO) {
        val fresh = cachedFor == city && System.currentTimeMillis() - cachedAt < CACHE_MILLIS
        if (fresh) return@withContext cached
        runCatching {
            val body = get(
                "https://api.open-meteo.com/v1/forecast?latitude=${city.latitude}&longitude=${city.longitude}" +
                    "&current=temperature_2m,weather_code,is_day",
            )
            val current = json.decodeFromString(ForecastResponse.serializer(), body).current
            Weather(
                temperature = current.temperature.roundToInt(),
                condition = WeatherCondition.fromCode(current.weatherCode),
                isDay = current.isDay != 0,
            )
        }.getOrNull()?.also {
            cachedFor = city
            cached = it
            cachedAt = System.currentTimeMillis()
        }
    }

    private fun get(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    @Serializable
    private data class GeocodingResponse(val results: List<GeocodingResult> = emptyList())

    @Serializable
    private data class GeocodingResult(
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val admin1: String? = null,
        val country: String? = null,
    )

    @Serializable
    private data class ForecastResponse(val current: Current)

    @Serializable
    private data class Current(
        @SerialName("temperature_2m") val temperature: Double,
        @SerialName("weather_code") val weatherCode: Int,
        @SerialName("is_day") val isDay: Int = 1,
    )

    private companion object {
        const val SUGGESTION_COUNT = 8
        const val CACHE_MILLIS = 30 * 60 * 1000L
        const val TIMEOUT_MILLIS = 10_000
        val json = Json { ignoreUnknownKeys = true }
    }
}
