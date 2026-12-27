package com.roja.rojacircle.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roja.rojacircle.data.AiRepository
import com.roja.rojacircle.data.ChatMessage
import com.roja.rojacircle.data.FakeAiRepository
import com.roja.rojacircle.data.Sender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "Hello! 👋 I'm RojaCircle. Ask me about weather, films, " +
                "traffic, news, places, food, or music — or just chat " +
                "about your day. Tap a suggestion below to start.",
            sender = Sender.AI
        )
    ),
    val input: String = "",
    val isAiTyping: Boolean = false
) {
    val canSend: Boolean get() = input.isNotBlank() && !isAiTyping
}

/**
 * MVVM: the Compose screen only renders [uiState] and forwards events here.
 * All chat logic (send, typing state, clear) lives in this ViewModel, and
 * replies come through [AiRepository] so a real AI API can replace the fake
 * one later without touching UI code.
 */
class ChatViewModel(
    private val aiRepository: AiRepository = FakeAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChange(value: String) {
        _uiState.update { it.copy(input = value) }
    }

    fun sendMessage() {
        val text = _uiState.value.input.trim()
        if (text.isEmpty() || _uiState.value.isAiTyping) return
        send(text)
    }

    fun sendSuggestion(text: String) {
        if (_uiState.value.isAiTyping) return
        send(text)
    }

    private fun send(text: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages + ChatMessage(text = text, sender = Sender.USER),
                input = "",
                isAiTyping = true
            )
        }
        viewModelScope.launch {
            val reply = runCatching { aiRepository.replyTo(text) }
                .getOrElse { "Sorry, something went wrong. Please try again." }
            _uiState.update { state ->
                state.copy(
                    messages = state.messages + ChatMessage(text = reply, sender = Sender.AI),
                    isAiTyping = false
                )
            }
        }
    }

    fun clearChat() {
        _uiState.value = ChatUiState()
    }

    companion object {
        /** One-tap starters for everyday questions and friendly chat. */
        val suggestions = listOf(
            "Hi RojaCircle, let's chat",
            "What is the weather today?",
            "Suggest a good movie",
            "How is the traffic?",
            "Tell me today's news",
            "Places to visit near me",
            "Tell me a joke",
            "What can you do?"
        )
    }
}
