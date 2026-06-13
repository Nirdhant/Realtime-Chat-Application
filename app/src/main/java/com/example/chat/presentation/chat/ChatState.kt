package com.example.chat.presentation.chat

import com.example.chat.domain.model.Message

data class ChatState(
    val currentUserId: String= "",
    val sentMessage: String = "",
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isUploadingImage: Boolean = false,
    val isAttachmentMenuOpen: Boolean = false
)
