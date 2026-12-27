package com.roja.rojacircle.data

/**
 * Abstraction over "where AI replies come from".
 *
 * v1 uses [FakeAiRepository] so the app runs with no API key and no network.
 * Later, a real implementation (e.g. Gemini / OpenAI via Retrofit) can
 * implement this same interface without changing the ViewModel or UI.
 */
interface AiRepository {
    suspend fun replyTo(userMessage: String): String
}
