package com.roja.rojacircle

import com.roja.rojacircle.data.FakeAiRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAiRepositoryTest {

    private fun repository() = FakeAiRepository(replyDelayMillis = 0)

    @Test
    fun `greeting starts friendly chat`() = runTest {
        val reply = repository().replyTo("Hi RojaCircle, let's chat").text
        assertTrue(reply.contains("Hello"))
        assertTrue(reply.contains("weather"))
        assertTrue(reply.contains("film"))
    }

    @Test
    fun `words containing hi do not trigger greeting`() = runTest {
        val reply = repository().replyTo("Which thing is this?").text
        assertFalse(reply.startsWith("Hello"))
    }

    @Test
    fun `weather fallback asks for a city`() = runTest {
        val reply = repository().replyTo("What is the weather today?").text
        assertTrue(reply.contains("live weather"))
        assertTrue(reply.contains("Weather in Greer"))
    }

    @Test
    fun `traffic explains live data needs a service later`() = runTest {
        val reply = repository().replyTo("How is the traffic?").text
        assertTrue(reply.contains("live traffic"))
        assertTrue(reply.contains("later"))
    }

    @Test
    fun `news explains it cannot read todays news yet`() = runTest {
        val reply = repository().replyTo("Tell me today's news").text
        assertTrue(reply.contains("news"))
        assertTrue(reply.contains("later version"))
    }

    @Test
    fun `movie suggestion asks about taste`() = runTest {
        val reply = repository().replyTo("Suggest a good movie").text
        assertTrue(reply.contains("Movie"))
        assertTrue(reply.contains("comedy"))
    }

    @Test
    fun `places asks for city and mood`() = runTest {
        val reply = repository().replyTo("Places to visit near me").text
        assertTrue(reply.contains("city"))
        assertTrue(reply.contains("later version"))
    }

    @Test
    fun `what can you do lists everyday topics`() = runTest {
        val reply = repository().replyTo("What can you do?").text
        assertTrue(reply.contains("Weather"))
        assertTrue(reply.contains("Traffic"))
        assertTrue(reply.contains("News"))
        assertTrue(reply.contains("Places"))
    }

    @Test
    fun `joke returns a joke`() = runTest {
        val reply = repository().replyTo("Tell me a joke").text
        assertTrue(reply.contains("joke"))
    }

    @Test
    fun `unknown prompt explains demo mode and offers topics`() = runTest {
        val reply = repository().replyTo("Explain quantum physics please").text
        assertTrue(reply.contains("demo reply"))
        assertTrue(reply.contains("weather"))
        assertTrue(reply.contains("traffic"))
    }
}
