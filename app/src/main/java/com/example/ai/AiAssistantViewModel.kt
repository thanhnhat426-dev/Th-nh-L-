package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompressorCatalog
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val partialText: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiAssistantViewModel : ViewModel() {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(CompressorCatalog.KNOWLEDGE_BASE_SYSTEM_PROMPT)
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (never MINIMAL)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Xin chào! Tôi là Trợ lý AI chung cho toàn bộ Thư viện thiết bị Máy tàu biển. Bạn có thể hỏi về Máy nén khí chính Yanmar 2T – Mitsubishi 11 kW (đã số hóa đầy đủ) hoặc bất kỳ thiết bị nào trong Thư viện như Động cơ Diesel chính, Máy chưng cất nước ngọt, Thiết bị phân ly dầu-nước OWS, Bơm ly tâm, Máy lọc dầu, Bộ trao đổi nhiệt, Nồi hơi phụ."
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendQuestion(
        question: String,
        equipmentScopeLabel: String? = null,
        respondInEnglish: Boolean = false
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _uiState.value is AiUiState.Loading || _uiState.value is AiUiState.Streaming) {
            return
        }

        val promptForModel = buildString {
            if (respondInEnglish) {
                append("[Language: Answer clearly in English using standard marine engineering terminology.]\n")
            }
            if (!equipmentScopeLabel.isNullOrBlank()) {
                append("[Ngữ cảnh thiết bị trong Thư viện / Equipment Context: $equipmentScopeLabel]\n")
            }
            append(trimmed)
        }

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        _messages.value = _messages.value + userMsg
        _uiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val historySnapshot = chatHistory.toList()
                val fullReply = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(promptForModel).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = AiUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }

                if (fullReply.isNotBlank()) {
                    chatHistory.add(content("user") { text(promptForModel) })
                    chatHistory.add(content("model") { text(fullReply) })
                    _messages.value = _messages.value + ChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = fullReply
                    )
                    _uiState.value = AiUiState.Idle
                } else {
                    _uiState.value = AiUiState.Error(
                        if (respondInEnglish) "The AI model returned an empty response. Please try again."
                        else "Mô hình AI trả về phản hồi rỗng. Vui lòng thử lại."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI streaming timed out after fallback attempt", e)
                _uiState.value = AiUiState.Error(
                    if (respondInEnglish) "AI response timed out. Please try again."
                    else "Hết thời gian chờ phản hồi từ AI. Vui lòng thử lại."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _uiState.value = AiUiState.Error(
                    e.localizedMessage ?: if (respondInEnglish) {
                        "Unable to reach AI Assistant. Please check network or App Check."
                    } else {
                        "Không thể kết nối Trợ lý AI. Vui lòng kiểm tra mạng hoặc App Check."
                    }
                )
            }
        }
    }

    fun clearChat(isEnglish: Boolean = false) {
        chatHistory.clear()
        _messages.value = listOf(
            ChatMessage(
                id = "welcome_${System.currentTimeMillis()}",
                isUser = false,
                text = if (isEnglish) {
                    "Session cleared. Which marine engineering equipment in the Faculty Library would you like to ask about?"
                } else {
                    "Đã làm mới phiên hỏi đáp. Bạn muốn hỏi về thiết bị nào trong Thư viện Khoa Máy tàu biển?"
                }
            )
        )
        _uiState.value = AiUiState.Idle
    }

    fun dismissError() {
        if (_uiState.value is AiUiState.Error) {
            _uiState.value = AiUiState.Idle
        }
    }
}
