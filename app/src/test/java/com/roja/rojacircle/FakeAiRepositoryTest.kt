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
        val reply = repository().replyTo("Hi RojaCircle, let's chat")
        assertTrue(reply.contains("Hello"))
        assertTrue(reply.contains("weather"))
        assertTrue(reply.contains("film"))
    }

    @Test
    fun `words containing hi do not trigger greeting`() = runTest {
        val reply = repository().replyTo("Which thing is this?")
        assertFalse(reply.startsWith("Hello"))
    }

    @Test
    fun `weather explains live data needs a service later`() = runTest {
        val reply = repository().replyTo("What is the weather today?")
        assertTrue(reply.contains("live weather"))
        assertTrue(reply.contains("later"))
    }

    @Test
    fun `traffic explains live data needs a service later`() = runTest {
        val reply = repository().replyTo("How is the traffic?")
        assertTrue(reply.contains("live traffic"))
        assertTrue(reply.contains("later"))
    }

    @Test
    fun `news explains it cannot read todays news yet`() = runTest {
        val reply = repository().replyTo("Tell me today's news")
        assertTrue(reply.contains("news"))
        assertTrue(reply.contains("later version"))
    }

    @Test
    fun `movie suggestion asks about taste`() = runTest {
        val reply = repository().replyTo("Suggest a good movie")
        assertTrue(reply.contains("Movie"))
        assertTrue(reply.contains("comedy"))
    }

    @Test
    fun `places asks for city and mood`() = runTest {
        val reply = repository().replyTo("Places to visit near me")
        assertTrue(reply.contains("city"))
        assertTrue(reply.contains("later version"))
    }

    @Test
    fun `what can you do lists everyday topics`() = runTest {
        val reply = repository().replyTo("What can you do?")
        assertTrue(reply.contains("Weather"))
        assertTrue(reply.contains("Traffic"))
        assertTrue(reply.contains("News"))
        assertTrue(reply.contains("Places"))
    }

    @Test
    fun `joke returns a joke`() = runTest {
        val reply = repository().replyTo("Tell me a joke")
        assertTrue(reply.contains("joke"))
    }

    @Test
    fun `unknown prompt explains demo mode and offers topics`() = runTest {
        val reply = repository().replyTo("Explain quantum physics please")
        assertTrue(reply.contains("demo reply"))
        assertTrue(reply.contains("weather"))
        assertTrue(reply.contains("traffic"))
    }
}
