package com.example.chat.presentation.home

sealed interface HomeEvent {

    data class ShowAddChannelDialog(val show: Boolean) : HomeEvent
    data class NewChannelNameChanged(val name: String) : HomeEvent
    data class SearchQueryChanged(val query: String) : HomeEvent
    object AddChannel : HomeEvent

}
