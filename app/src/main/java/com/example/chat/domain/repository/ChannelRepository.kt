package com.example.chat.domain.repository

import com.example.chat.Resource
import com.example.chat.domain.model.Channel
import kotlinx.coroutines.flow.Flow

interface ChannelRepository {

    fun getChannels(): Flow<List<Channel>>

    suspend fun addChannel(name: String): Resource<Unit>
}