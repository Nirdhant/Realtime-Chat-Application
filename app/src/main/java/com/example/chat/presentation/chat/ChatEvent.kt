package com.example.chat.presentation.chat

import android.net.Uri

sealed interface ChatEvent {
    data class OnSentMessage(val text: String): ChatEvent

    data class StartListening(
        val channelId: String
        ) : ChatEvent

    object SendMessage : ChatEvent
    object ShowAttachmentMenu : ChatEvent
    data class SendImage(val imageUri: Uri) : ChatEvent
}