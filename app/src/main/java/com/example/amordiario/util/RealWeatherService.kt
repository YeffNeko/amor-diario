package com.example.amordiario.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class RealWeatherData(
    val cityLabel: String,
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val conditionLabel: String,
    val weatherEmoji: String,
    val isDay: Boolean
)

object RealWeatherService {

    suspend fun fetchWeatherByCoords(
        latitude: Double,
        longitude: Double,
        cityLabel: String
    ): RealWeatherData? = withContext(Dispatchers.IO) {
        try {
            val urlStr = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,is_day" +
                "&timezone=auto"
            val jsonText = httpGetText(urlStr) ?: return@withContext null
            val root = JSONObject(jsonText)
            val current = root.optJSONObject("current") ?: return@withContext null

            val temp = current.optDouble("temperature_2m", 0.0)
            val apparent = current.optDouble("apparent_temperature", temp)
            val humidity = current.optInt("relative_humidity_2m", 0)
            val wind = current.optDouble("wind_speed_10m", 0.0)
            val code = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1
            val (emoji, label) = mapWmoWeatherCode(code, isDay)

            RealWeatherData(
                cityLabel = cityLabel,
                temperatureC = temp,
                apparentTempC = apparent,
                humidityPct = humidity,
                windKmh = wind,
                conditionLabel = label,
                weatherEmoji = emoji,
                isDay = isDay
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun geocodeCity(cityQuery: String): Triple<Double, Double, String>? = withContext(Dispatchers.IO) {
        val clean = cityQuery.trim()
        if (clean.length < 2) return@withContext null
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val urlStr = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=es&format=json"
            val jsonText = httpGetText(urlStr) ?: return@withContext null
            val root = JSONObject(jsonText)
            val results = root.optJSONArray("results") ?: return@withContext null
            if (results.length() == 0) return@withContext null
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val name = first.optString("name", clean)
            val country = first.optString("country", "")
            val fullLabel = if (country.isNotBlank()) "$name, $country" else name
            Triple(lat, lon, fullLabel)
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGetText(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as? HttpURLConnection) ?: return null
        return try {
            conn.requestMethod = "GET"
            conn.connectTimeout = 8_000
            conn.readTimeout = 8_000
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun mapWmoWeatherCode(code: Int, isDay: Boolean): Pair<String, String> {
        return when (code) {
            0 -> (if (isDay) "☀️" else "🌙") to "Despejado"
            1, 2 -> (if (isDay) "🌤️" else "🌙") to "Poco nublado"
            3 -> "☁️" to "Nublado"
            45, 48 -> "🌫️" to "Neblina"
            51, 53, 55, 56, 57 -> "🌦️" to "Llovizna"
            61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️" to "Lluvia"
            71, 73, 75, 77, 85, 86 -> "❄️" to "Nieve"
            95, 96, 99 -> "⛈️" to "Tormenta"
            else -> (if (isDay) "🌤️" else "🌙") to "Clima actual"
        }
    }
}
