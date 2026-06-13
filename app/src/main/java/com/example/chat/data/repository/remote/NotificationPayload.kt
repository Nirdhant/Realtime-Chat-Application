package com.example.chat.data.repository.remote


data class NotificationRequest(
    val topic: String,
    val title: String,
    val body: String
)

data class NotificationResponse(
    val success: Boolean,
    val error: String? = null
)