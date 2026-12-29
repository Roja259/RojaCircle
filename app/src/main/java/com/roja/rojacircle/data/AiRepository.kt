package com.roja.rojacircle.data

/**
 * Abstraction over "where chat replies come from".
 *
 * [RojaCircleRepository] is the main implementation: live weather from
 * Open-Meteo, plus local demo replies for other topics. Later, more
 * live services and a real AI model can implement this same interface
 * without changing the ViewModel or UI.
 */
interface AiRepository {
    suspend fun replyTo(userMessage: String): ChatReply
}
