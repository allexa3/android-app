package com.example.androidproject.chatScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ChatDesignMode {
    DESIGN_1,
    DESIGN_2,
    BOTH_DESIGNS
}

class ChatViewModel : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()

    var designMode by mutableStateOf(ChatDesignMode.DESIGN_1)
        private set

    private var nextId = 1
    private var automatedCounter = 1
    private var started = false

    fun startAutomatedMessages() {
        if (started) return
        started = true
        viewModelScope.launch {
            while (true) {
                addMessage(
                    sender = "Computer",
                    text = "Automated message: $automatedCounter",
                    isComputer = true
                )
                automatedCounter++
                delay(10_000L) // Every 10 seconds as seen in screenshots
            }
        }
    }

    fun sendUserMessage(username: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        addMessage(
            sender = username.ifBlank { "User" },
            text = trimmed,
            isComputer = false
        )
    }

    private fun addMessage(sender: String, text: String, isComputer: Boolean) {
        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
        val message = ChatMessage(
            id = nextId++,
            sender = sender,
            text = text,
            timestamp = formatter.format(Date()),
            isComputer = isComputer
        )
        // Insert at index 0 so newest messages appear at the top
        messages.add(0, message)
    }

    fun toggleStar(messageId: Int) {
        val index = messages.indexOfFirst { it.id == messageId }
        if (index != -1) {
            val current = messages[index]
            messages[index] = current.copy(isStarred = !current.isStarred)
        }
    }

    fun setDesign(mode: ChatDesignMode) {
        designMode = mode
    }
}