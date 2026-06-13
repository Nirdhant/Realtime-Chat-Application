package com.example.chat.domain.repository

import android.net.Uri
import com.example.chat.Resource
import com.example.chat.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getMessages(channelID: String): Flow<List<Message>>
    suspend fun sendMessage(channelID: String, message: Message): Resource<Unit>
    suspend fun uploadImage(imageUri: Uri): Resource<String>
    suspend fun sendNotification(channelID: String, title: String, body: String): Resource<Unit>
}