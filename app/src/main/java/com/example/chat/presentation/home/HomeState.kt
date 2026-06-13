package com.example.chat.presentation.home

import com.example.chat.domain.model.Channel

data class HomeState(
    val channels: List<Channel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val openAddChannelDialog: Boolean = false,
    val searchQuery: String = "",
    val newChannelName: String=""
)
