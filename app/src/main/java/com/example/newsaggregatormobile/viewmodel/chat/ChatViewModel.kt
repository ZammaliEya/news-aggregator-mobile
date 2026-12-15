package com.example.newsaggregatormobile.viewmodel.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.ChatRequest
import com.example.newsaggregatormobile.data.model.ChatSource
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val sources: List<ChatSource> = emptyList(),
    val loading: Boolean = false
)

class ChatViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private var nextId = 0L

    fun ask(questionId: String, label: String, categoryIds: List<String>) {
        if (_busy.value) return
        _busy.value = true

        val userId = nextId++
        val loadingId = nextId++
        _messages.value = _messages.value +
                ChatMessage(userId, label, fromUser = true) +
                ChatMessage(loadingId, "", fromUser = false, loading = true)

        viewModelScope.launch {
            val reply = try {
                val response = RetrofitClient.articlesApi.chat(ChatRequest(questionId, categoryIds))
                ChatMessage(loadingId, response.answer, fromUser = false, sources = response.sources)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ChatMessage(
                    loadingId,
                    "L'assistant est indisponible pour le moment. Vérifiez que le backend et Ollama sont lancés, puis réessayez.",
                    fromUser = false
                )
            }
            _messages.value = _messages.value.map { if (it.id == loadingId) reply else it }
            _busy.value = false
        }
    }
}