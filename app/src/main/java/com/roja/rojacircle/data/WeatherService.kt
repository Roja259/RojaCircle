package com.roja.rojacircle.data

import com.google.gson.JsonParser
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One live weather reading for a place, ready to show in chat. */
data class WeatherReport(
    val placeName: String,
    val region: String?,
    val country: String?,
    val temperatureF: Double,
    val feelsLikeF: Double,
    val humidityPercent: Int,
    val windMph: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val highF: Double?,
    val lowF: Double?,
    val rainChancePercent: Int?
)

/** The place name could not be found by the geocoding service. */
class CityNotFoundException(val city: String) : Exception("City not found: $city")

/**
 * Live weather from Open-Meteo (https://open-meteo.com).
 *
 * Open-Meteo is free and needs no API key or account. Two calls are made:
 * 1. Geocoding: turn a city name like "Greer" into latitude/longitude.
 * 2. Forecast: get the current weather for those coordinates.
 *
 * [fetchJson] is a parameter so unit tests can supply sample JSON
 * instead of using the real network.
 */
class WeatherService(
    private val fetchJson: suspend (String) -> String = { url -> httpGet(url) }
) {

    suspend fun currentWeather(cityQuery: String): WeatherReport {
        val place = findPlace(cityQuery)
        val forecastUrl = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature," +
            "is_day,weather_code,wind_speed_10m" +
            "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
            "&temperature_unit=fahrenheit&wind_speed_unit=mph" +
            "&timezone=auto&forecast_days=1"

        val root = JsonParser.parseString(fetchJson(forecastUrl)).asJsonObject
        val current = root.getAsJsonObject("current")
            ?: throw IOException("Weather service returned no current weather")
        val daily = root.getAsJsonObject("daily")

        return WeatherReport(
            placeName = place.name,
            region = place.region,
            country = place.country,
            temperatureF = current.get("temperature_2m").asDouble,
            feelsLikeF = current.get("apparent_temperature").asDouble,
            humidityPercent = current.get("relative_humidity_2m").asInt,
            windMph = current.get("wind_speed_10m").asDouble,
            weatherCode = current.get("weather_code").asInt,
            isDay = current.get("is_day").asInt == 1,
            highF = daily?.firstDouble("temperature_2m_max"),
            lowF = daily?.firstDouble("temperature_2m_min"),
            rainChancePercent = daily?.firstInt("precipitation_probability_max")
        )
    }

    private data class Place(
        val name: String,
        val region: String?,
        val country: String?,
        val latitude: Double,
        val longitude: Double
    )

    private suspend fun findPlace(cityQuery: String): Place {
        val encoded = URLEncoder.encode(cityQuery.trim(), "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=$encoded&count=1&language=en&format=json"
        val root = JsonParser.parseString(fetchJson(url)).asJsonObject
        val results = root.getAsJsonArray("results")
        if (results == null || results.size() == 0) {
            throw CityNotFoundException(cityQuery.trim())
        }
        val first = results[0].asJsonObject
        return Place(
            name = first.get("name").asString,
            region = first.optionalString("admin1"),
            country = first.optionalString("country"),
            latitude = first.get("latitude").asDouble,
            longitude = first.get("longitude").asDouble
        )
    }

    private fun com.google.gson.JsonObject.optionalString(key: String): String? =
        get(key)?.takeIf { !it.isJsonNull }?.asString

    private fun com.google.gson.JsonObject.firstDouble(key: String): Double? =
        getAsJsonArray(key)?.takeIf { it.size() > 0 && !it[0].isJsonNull }?.get(0)?.asDouble

    private fun com.google.gson.JsonObject.firstInt(key: String): Int? =
        getAsJsonArray(key)?.takeIf { it.size() > 0 && !it[0].isJsonNull }?.get(0)?.asInt

    companion object {
        /** Plain HTTPS GET with timeouts; runs on the IO dispatcher. */
        suspend fun httpGet(url: String): String = withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                connection.requestMethod = "GET"
                if (connection.responseCode !in 200..299) {
                    throw IOException("HTTP ${connection.responseCode} from weather service")
                }
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
    }
}

/** Turns a [WeatherReport] into a friendly chat reply. */
fun formatWeatherReply(report: WeatherReport): String {
    val place = listOfNotNull(report.placeName, report.region, report.country)
        .joinToString(", ")
    val lines = mutableListOf<String>()
    lines += "🌦️ Weather in $place"
    lines += "Now: ${report.temperatureF.roundToInt()}°F, " +
        "${weatherCodeDescription(report.weatherCode, report.isDay)}. " +
        "Feels like ${report.feelsLikeF.roundToInt()}°F."
    if (report.highF != null && report.lowF != null) {
        var today = "Today: high ${report.highF.roundToInt()}°F, " +
            "low ${report.lowF.roundToInt()}°F."
        if (report.rainChancePercent != null) {
            today += " Rain chance ${report.rainChancePercent}%."
        }
        lines += today
    }
    lines += "Humidity ${report.humidityPercent}% • " +
        "Wind ${report.windMph.roundToInt()} mph"
    lines += "(Live weather from Open-Meteo)"
    return lines.joinToString("\n")
}

/** WMO weather codes used by Open-Meteo, in simple words. */
fun weatherCodeDescription(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "sunny and clear" else "clear night"
    1 -> "mostly clear"
    2 -> "partly cloudy"
    3 -> "cloudy"
    45, 48 -> "foggy"
    51, 53, 55 -> "light drizzle"
    56, 57 -> "freezing drizzle"
    61 -> "light rain"
    63 -> "rain"
    65 -> "heavy rain"
    66, 67 -> "freezing rain"
    71 -> "light snow"
    73 -> "snow"
    75 -> "heavy snow"
    77 -> "snow grains"
    80 -> "light rain showers"
    81 -> "rain showers"
    82 -> "heavy rain showers"
    85, 86 -> "snow showers"
    95 -> "thunderstorm"
    96, 99 -> "thunderstorm with hail"
    else -> "changing conditions"
}

/**
 * Understands weather questions in chat, for example:
 * "Weather in Greer", "What is the weather today?", "Temperature in New York?"
 */
object WeatherIntent {

    private val weatherWords = listOf(
        "weather", "forecast", "temperature", "rain", "raining",
        "sunny", "snow", "cold outside", "hot outside",
        "how hot", "how cold"
    )

    fun isWeatherQuestion(message: String): Boolean {
        val text = message.lowercase()
        return weatherWords.any { text.contains(it) }
    }

    /**
     * Pulls the city name out of a weather question, or returns null
     * when the user did not name a city ("What is the weather today?").
     */
    fun extractCity(message: String): String? {
        val text = message.trim().trimEnd('?', '.', '!')

        // "weather in Greer", "forecast for New York", "temperature at Dallas"
        val inPattern = Regex(
            "(?i)\\b(?:in|at|for)\\s+([A-Za-z][A-Za-z .'-]*)$"
        )
        inPattern.find(text)?.let { match ->
            cleanCity(match.groupValues[1])?.let { return it }
        }

        // "Weather Greer" — city right after the word weather/forecast.
        val afterPattern = Regex("(?i)\\b(?:weather|forecast)\\s+([A-Za-z][A-Za-z .'-]*)$")
        afterPattern.find(text)?.let { match ->
            cleanCity(match.groupValues[1])?.let { return it }
        }

        return null
    }

    /** Removes time words like "today" and rejects empty/non-city leftovers. */
    private fun cleanCity(raw: String): String? {
        var city = raw.trim()
        val stopWords = listOf(
            "today", "tomorrow", "now", "please", "tonight",
            "this morning", "this evening", "right now"
        )
        for (stop in stopWords) {
            if (city.lowercase().endsWith(" $stop")) {
                city = city.dropLast(stop.length + 1).trim()
            }
        }
        val lower = city.lowercase()
        if (city.isEmpty() || lower in stopWords ||
            lower in listOf("the", "my city", "here", "outside")
        ) {
            return null
        }
        return city
    }
}
