package com.roja.rojacircle

import com.roja.rojacircle.data.AiRepository
import com.roja.rojacircle.data.ChatReply
import com.roja.rojacircle.data.Sender
import com.roja.rojacircle.ui.chat.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sending a message appends user then AI message`() = runTest(dispatcher) {
        val viewModel = ChatViewModel(
            aiRepository = object : AiRepository {
                override suspend fun replyTo(userMessage: String) = ChatReply("Echo: $userMessage")
            }
        )

        viewModel.onInputChange("Hello")
        viewModel.sendMessage()
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages
        assertEquals(Sender.USER, messages[messages.lastIndex - 1].sender)
        assertEquals("Echo: Hello", messages.last().text)
        assertEquals(false, viewModel.uiState.value.isAiTyping)
    }
}
