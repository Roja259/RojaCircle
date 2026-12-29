package com.roja.rojacircle.data

import java.util.UUID

enum class Sender { USER, AI }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val sender: Sender,
    val timestampMillis: Long = System.currentTimeMillis(),
    /** Set when this message is a live weather reply; UI shows a weather card. */
    val weather: WeatherReport? = null
)

/** A reply from the repository: text, plus live weather data when present. */
data class ChatReply(
    val text: String,
    val weather: WeatherReport? = null
)
