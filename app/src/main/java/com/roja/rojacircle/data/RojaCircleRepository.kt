package com.roja.rojacircle.data

import java.io.IOException

/**
 * The main reply source for RojaCircle.
 *
 * - Weather questions get **live** weather from [WeatherService]
 *   (Open-Meteo, free, no API key).
 * - Every other topic still uses the honest local demo replies in
 *   [FakeAiRepository] until those live services are connected.
 *
 * It remembers the last city asked about, so after "Weather in Greer"
 * a later "What is the weather today?" reuses Greer and says so.
 * If no city is known yet, it asks which city — it never guesses.
 */
class RojaCircleRepository(
    private val weatherService: WeatherService = WeatherService(),
    private val demoRepository: AiRepository = FakeAiRepository()
) : AiRepository {

    private var lastCity: String? = null
    private var waitingForCity: Boolean = false

    override suspend fun replyTo(userMessage: String): ChatReply {
        val text = userMessage.trim()

        // The previous reply asked "which city?" and this short message
        // is probably the answer, e.g. just "Greer".
        if (waitingForCity && !WeatherIntent.isWeatherQuestion(text) &&
            looksLikeCityName(text)
        ) {
            waitingForCity = false
            return weatherReplyFor(text)
        }
        waitingForCity = false

        if (!WeatherIntent.isWeatherQuestion(text)) {
            return demoRepository.replyTo(userMessage)
        }

        val city = WeatherIntent.extractCity(text) ?: lastCity
        if (city == null) {
            waitingForCity = true
            return ChatReply(
                "I can check live weather for you 🌦️ Which city?\n\n" +
                    "For example, type \"Weather in Greer\" or " +
                    "\"Weather in New York\"."
            )
        }
        return weatherReplyFor(city)
    }

    private suspend fun weatherReplyFor(city: String): ChatReply {
        return try {
            val report = weatherService.currentWeather(city)
            lastCity = report.placeName
            ChatReply(formatWeatherReply(report), weather = report)
        } catch (e: CityNotFoundException) {
            ChatReply(
                "I couldn't find a place called \"${e.city}\" 🌦️\n\n" +
                    "Please check the spelling, or try a nearby bigger city — " +
                    "for example, \"Weather in Greer\"."
            )
        } catch (e: IOException) {
            ChatReply(
                "I tried to check live weather, but I couldn't reach the " +
                    "weather service 🌦️\n\n" +
                    "Please check your internet connection and ask again. " +
                    "I don't want to guess and give you wrong information."
            )
        }
    }

    /** A short message of letters/spaces only, like "Greer" or "New York". */
    private fun looksLikeCityName(text: String): Boolean =
        text.isNotEmpty() &&
            text.split(Regex("\\s+")).size <= 4 &&
            text.all { it.isLetter() || it == ' ' || it == '-' || it == '\'' || it == '.' }
}
