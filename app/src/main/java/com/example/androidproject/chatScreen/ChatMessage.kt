package com.example.androidproject.chatScreen

data class ChatMessage(
    val id: Int,
    val sender: String,
    val text: String,
    val timestamp: String,
    val isComputer: Boolean,
    val isStarred: Boolean = false
)