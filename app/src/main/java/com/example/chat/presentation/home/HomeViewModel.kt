package com.example.chat.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.domain.repository.ChannelRepository
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val channelRepository: ChannelRepository,
    private val firebaseMessaging: FirebaseMessaging
) : ViewModel() {

    //stateIn functionality whiles shared subscribed
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        getChannels()
    }

    private fun getChannels() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            channelRepository.getChannels().collect { channelsList ->
                _state.value = _state.value.copy(
                    channels = channelsList,
                    isLoading = false
                )
                channelsList.forEach { channel ->
                        firebaseMessaging.subscribeToTopic(channel.id)
                }
            }
        }
    }
    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.AddChannel -> {
                addChannel()
            }

            is HomeEvent.NewChannelNameChanged -> {
                _state.value = _state.value.copy(newChannelName = event.name)
            }
            is HomeEvent.SearchQueryChanged ->{
                _state.value = _state.value.copy(searchQuery = event.query)
            }
            is HomeEvent.ShowAddChannelDialog -> {
                _state.value = _state.value.copy(openAddChannelDialog = event.show)
                if (!event.show && _state.value.newChannelName.isNotBlank()){
                    _state.value = _state.value.copy(newChannelName = "")
                }
            }
        }
    }
    private fun addChannel() {
        val name = _state.value.newChannelName
        if (name.isBlank()) return
        viewModelScope.launch {
            channelRepository.addChannel(name)
            _state.value = _state.value.copy(
                openAddChannelDialog = false,
                newChannelName = ""
            )
        }
    }
}