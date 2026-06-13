package com.example.chat.presentation.chat

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.Resource
import com.example.chat.domain.model.Message
import com.example.chat.domain.repository.MessageRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
    private val firebaseAuth: FirebaseAuth,
    private val firebaseMessaging: FirebaseMessaging
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private var currentChannelId: String? = null

    init {
        _state.value = _state.value.copy(
            currentUserId = firebaseAuth.currentUser?.uid?:""
        )
    }

    fun onEvent(event: ChatEvent){
        when (event) {
            is ChatEvent.StartListening -> {
                listenForMessages(event.channelId)
                firebaseMessaging.subscribeToTopic(event.channelId)
            }
            is ChatEvent.OnSentMessage -> {
                _state.value = _state.value.copy(sentMessage = event.text)
            }
            is ChatEvent.SendMessage -> {
                sendMessage()
            }

            is ChatEvent.SendImage -> {
                sendImageMessage(event.imageUri)
            }
            ChatEvent.ShowAttachmentMenu -> {
                _state.value = _state.value.copy(
                    isAttachmentMenuOpen = !_state.value.isAttachmentMenuOpen
                )
            }
        }
    }
    private fun listenForMessages(channelID: String) {
       if (currentChannelId == channelID) return
        currentChannelId = channelID

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            messageRepository.getMessages(channelID).collect { listOfMessages ->
                _state.value = _state.value.copy(
                    messages = listOfMessages,
                    isLoading = false
                )
            }
        }
    }

    fun sendMessage() {
        val channelID = currentChannelId ?: return
        val currentUser = firebaseAuth.currentUser ?: return
        val text = _state.value.sentMessage

        if (text.isBlank()) return

        val senderName = currentUser.displayName ?: currentUser.email ?: "Unknown User"

        val message = Message(
            senderId = currentUser.uid,
            message = text.trim(),
            createdAt = System.currentTimeMillis(),
            senderName = senderName,
            imageUrl = null
        )
        _state.value = _state.value.copy(sentMessage = "")

        viewModelScope.launch {
            val result=messageRepository.sendMessage(channelID, message)
            if (result is Resource.Success) {
                val notifResult = messageRepository.sendNotification(
                    channelID,
                    senderName,
                    body = text.trim()
                )
                if (notifResult is Resource.Error) {
                    Log.e("ChatViewModel", "Error sending notification: ${notifResult.message}")
                }
            }
            else if (result is Resource.Error){
                _state.value = _state.value.copy(
                    errorMessage = result.message
                )
                Log.e("ChatViewModel", "Error sending message: ${result.message}")
            }
        }
    }
    private fun sendImageMessage(imageUri: Uri) {
        val channelID = currentChannelId ?: return
        val currentUser = firebaseAuth.currentUser ?: return
        val senderName = currentUser.displayName ?: currentUser.email ?: "Unknown User"


        viewModelScope.launch {
            _state.value = _state.value.copy(
                isUploadingImage = true,
                isAttachmentMenuOpen = false
            )

            when (val result = messageRepository.uploadImage(imageUri)) {
                is Resource.Success -> {
                    val message = Message(
                        senderId = currentUser.uid,
                        message = "Image",
                        createdAt = System.currentTimeMillis(),
                        senderName = senderName,
                        imageUrl = result.data
                    )
                    val sendResult=messageRepository.sendMessage(channelID, message)
                    if (sendResult is Resource.Success) {
                        _state.value = _state.value.copy(isUploadingImage = false)

                        val notifResult = messageRepository.sendNotification(
                            channelID,
                            senderName,
                            body = "Sent an image 📷"
                        )
                        if (notifResult is Resource.Error) {
                            Log.e("ChatViewModel", "Notification Error: ${notifResult.message}")
                        }
                    } else if (sendResult is Resource.Error) {
                        _state.value = _state.value.copy(
                            isUploadingImage = false,
                            errorMessage = sendResult.message
                        )
                    }
                }

                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isUploadingImage = false,
                        errorMessage = result.message
                    )
                    Log.e("ChatViewModel", "Error uploading image: ${result.message}")
                }
            }
        }
    }
}