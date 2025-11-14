package com.example.smartcitizenconnect.ui.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.utils.GeminiFAQHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel for AI Chatbot
 */
class ChatbotViewModel : ViewModel() {
    
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val faqHelper = GeminiFAQHelper()
    private val dateFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    
    fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            text = """
                👋 Hello! I'm your AI Assistant for Citizen Connect.
                
                I can help you with:
                • How to submit complaints
                • Tracking complaint status
                • Understanding response times
                • Available complaint categories
                • General app usage
                
                Ask me anything!
            """.trimIndent(),
            isUser = false,
            timestamp = getCurrentTime()
        )
        _messages.value = listOf(welcomeMessage)
    }
    
    fun sendMessage(userMessage: String) {
        viewModelScope.launch {
            try {
                android.util.Log.d("ChatbotViewModel", "Sending message: $userMessage")
                
                // Add user message
                val userChatMessage = ChatMessage(
                    text = userMessage,
                    isUser = true,
                    timestamp = getCurrentTime()
                )
                _messages.value = _messages.value + userChatMessage
                android.util.Log.d("ChatbotViewModel", "User message added. Total messages: ${_messages.value.size}")
                
                // Show loading
                _isLoading.value = true
                android.util.Log.d("ChatbotViewModel", "Loading set to true")
                
                // Get AI response
                android.util.Log.d("ChatbotViewModel", "Calling faqHelper.getAnswer()")
                val aiResponse = faqHelper.getAnswer(userMessage)
                android.util.Log.d("ChatbotViewModel", "AI Response received: $aiResponse")
                
                // Add AI message
                val aiChatMessage = ChatMessage(
                    text = aiResponse,
                    isUser = false,
                    timestamp = getCurrentTime()
                )
                _messages.value = _messages.value + aiChatMessage
                android.util.Log.d("ChatbotViewModel", "AI message added. Total messages: ${_messages.value.size}")
                
            } catch (e: Exception) {
                android.util.Log.e("ChatbotViewModel", "Error sending message", e)
                _error.value = "Failed to get response. Please try again."
                
                // Add error message to chat
                val errorMessage = ChatMessage(
                    text = "Sorry, I'm having trouble connecting right now. Please try again in a moment.",
                    isUser = false,
                    timestamp = getCurrentTime()
                )
                _messages.value = _messages.value + errorMessage
                
            } finally {
                _isLoading.value = false
                android.util.Log.d("ChatbotViewModel", "Loading set to false")
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    private fun getCurrentTime(): String {
        return dateFormat.format(Date())
    }
}

/**
 * Data class for chat messages
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String
)
