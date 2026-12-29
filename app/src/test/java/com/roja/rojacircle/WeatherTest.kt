package com.roja.rojacircle

import com.roja.rojacircle.data.CityNotFoundException
import com.roja.rojacircle.data.FakeAiRepository
import com.roja.rojacircle.data.RojaCircleRepository
import com.roja.rojacircle.data.WeatherIntent
import com.roja.rojacircle.data.WeatherService
import com.roja.rojacircle.data.formatWeatherReply
import com.roja.rojacircle.data.weatherCodeDescription
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class WeatherTest {

    // Sample Open-Meteo responses (shape matches the real API).
    private val geocodingJson = """
        {"results":[{"name":"Greer","latitude":34.93873,"longitude":-82.22706,
        "country":"United States","admin1":"South Carolina"}]}
    """.trimIndent()

    private val forecastJson = """
        {"current":{"temperature_2m":48.3,"relative_humidity_2m":65,
        "apparent_temperature":40.8,"is_day":1,"weather_code":0,
        "wind_speed_10m":10.9},
        "daily":{"temperature_2m_max":[48.7],"temperature_2m_min":[34.9],
        "precipitation_probability_max":[1]}}
    """.trimIndent()

    private fun fakeService(): WeatherService = WeatherService { url ->
        when {
            url.contains("geocoding-api") -> geocodingJson
            url.contains("api.open-meteo.com") -> forecastJson
            else -> throw IOException("Unexpected URL: $url")
        }
    }

    // ------------------------------------------------------------ intent

    @Test
    fun `weather questions are detected`() {
        assertTrue(WeatherIntent.isWeatherQuestion("Weather in Greer"))
        assertTrue(WeatherIntent.isWeatherQuestion("What is the weather today?"))
        assertTrue(WeatherIntent.isWeatherQuestion("Will it rain tomorrow?"))
        assertFalse(WeatherIntent.isWeatherQuestion("Suggest a good movie"))
    }

    @Test
    fun `city is extracted from weather questions`() {
        assertEquals("Greer", WeatherIntent.extractCity("Weather in Greer"))
        assertEquals("New York", WeatherIntent.extractCity("Weather in New York?"))
        assertEquals(
            "Greer",
            WeatherIntent.extractCity("What is the weather in Greer today?")
        )
        assertEquals("Dallas", WeatherIntent.extractCity("temperature in Dallas"))
    }

    @Test
    fun `no city returns null instead of guessing`() {
        assertNull(WeatherIntent.extractCity("What is the weather today?"))
        assertNull(WeatherIntent.extractCity("How is the weather?"))
    }

    // ------------------------------------------------------------ service

    @Test
    fun `service parses live weather response`() = runTest {
        val report = fakeService().currentWeather("Greer")
        assertEquals("Greer", report.placeName)
        assertEquals("South Carolina", report.region)
        assertEquals(48.3, report.temperatureF, 0.001)
        assertEquals(65, report.humidityPercent)
        assertEquals(48.7, report.highF!!, 0.001)
        assertEquals(1, report.rainChancePercent)
    }

    @Test
    fun `unknown city throws CityNotFound`() = runTest {
        val service = WeatherService { """{"generationtime_ms":0.1}""" }
        try {
            service.currentWeather("Xyzabc")
            fail("Expected CityNotFoundException")
        } catch (e: CityNotFoundException) {
            assertEquals("Xyzabc", e.city)
        }
    }

    @Test
    fun `reply formatting is friendly and honest`() = runTest {
        val reply = formatWeatherReply(fakeService().currentWeather("Greer"))
        assertTrue(reply.contains("Weather in Greer, South Carolina, United States"))
        assertTrue(reply.contains("48°F"))
        assertTrue(reply.contains("sunny and clear"))
        assertTrue(reply.contains("Rain chance 1%"))
        assertTrue(reply.contains("Open-Meteo"))
    }

    @Test
    fun `weather codes become simple words`() {
        assertEquals("rain", weatherCodeDescription(63, isDay = true))
        assertEquals("clear night", weatherCodeDescription(0, isDay = false))
        assertEquals("thunderstorm", weatherCodeDescription(95, isDay = true))
    }

    // ------------------------------------------------------------ routing

    private fun repository(service: WeatherService = fakeService()) =
        RojaCircleRepository(
            weatherService = service,
            demoRepository = FakeAiRepository(replyDelayMillis = 0)
        )

    @Test
    fun `weather question with city returns live reply`() = runTest {
        val reply = repository().replyTo("Weather in Greer").text
        assertTrue(reply.contains("Weather in Greer"))
        assertTrue(reply.contains("48°F"))
    }

    @Test
    fun `weather without city asks which city, then accepts the answer`() =
        runTest {
            val repo = repository()
            val ask = repo.replyTo("What is the weather today?").text
            assertTrue(ask.contains("Which city?"))
            val reply = repo.replyTo("Greer").text
            assertTrue(reply.contains("Weather in Greer"))
        }

    @Test
    fun `last city is remembered for later weather questions`() = runTest {
        val repo = repository()
        repo.replyTo("Weather in Greer").text
        val reply = repo.replyTo("What is the weather today?").text
        assertTrue(reply.contains("Weather in Greer"))
    }

    @Test
    fun `city not found gives honest reply, no fake weather`() = runTest {
        val repo = repository(WeatherService { """{"generationtime_ms":0.1}""" })
        val reply = repo.replyTo("Weather in Xyzabc").text
        assertTrue(reply.contains("couldn't find"))
        assertFalse(reply.contains("°F"))
    }

    @Test
    fun `network failure gives honest reply, no fake weather`() = runTest {
        val repo = repository(
            WeatherService { throw IOException("No connection") }
        )
        val reply = repo.replyTo("Weather in Greer").text
        assertTrue(reply.contains("couldn't reach the weather service"))
        assertFalse(reply.contains("°F"))
    }

    @Test
    fun `weather reply carries data for the weather card`() = runTest {
        val reply = repository().replyTo("Weather in Greer")
        assertEquals("Greer", reply.weather?.placeName)
        assertEquals(48.3, reply.weather!!.temperatureF, 0.001)
    }

    @Test
    fun `other topics still use demo replies`() = runTest {
        val reply = repository().replyTo("How is the traffic?").text
        assertTrue(reply.contains("live traffic"))
        assertTrue(reply.contains("later"))
    }
}
