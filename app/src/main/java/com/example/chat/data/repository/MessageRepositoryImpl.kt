package com.example.chat.data.repository

import android.content.Context
import android.net.Uri
import com.example.chat.Resource
import com.example.chat.data.repository.remote.NotificationApi
import com.example.chat.data.repository.remote.NotificationRequest
import com.example.chat.domain.model.Message
import com.example.chat.domain.repository.MessageRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val firebaseDatabase: FirebaseDatabase,
    private val supabaseClient: SupabaseClient,
    private val notificationApi: NotificationApi,
    @ApplicationContext private val context:Context
) : MessageRepository {

    override fun getMessages(channelID: String): Flow<List<Message>> = callbackFlow {
        val ref = firebaseDatabase.getReference("messages")
            .child(channelID)
            .orderByChild("createdAt")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Message>()
                snapshot.children.forEach { data ->
                    val message = data.getValue(Message::class.java)
                    message?.let { list.add(it) }
                }
                trySend(list).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    override suspend fun sendMessage(channelID: String, message: Message): Resource<Unit> {
        return try {
            val ref = firebaseDatabase.getReference("messages").child(channelID)

            val key = ref.push().key ?: return Resource.Error("Failed to generate message key")
            val messageWithId = message.copy(id = key)

            ref.child(key).setValue(messageWithId).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to send message")
        }
    }

    override suspend fun sendNotification(
        channelID: String,
        title: String,
        body: String
    ): Resource<Unit> {
        return try {
            val request = NotificationRequest(
                    topic = channelID,
                    title = title,
                    body = body
                )
                val response = notificationApi.sendNotification(request)

                if (response.isSuccessful) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error("API Error: ${response.message()}")
                }

        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error while sending notification")
        }
    }

    override suspend fun uploadImage(imageUri: Uri): Resource<String> {
        return try {
            val bytes = context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
                ?: throw Exception("Could not read image file")

            val fileName = "${UUID.randomUUID()}.jpg"
            val bucket = supabaseClient.storage.from("ChatImage")
            bucket.upload(fileName, bytes)

            val publicUrl = bucket.publicUrl(fileName)
            Resource.Success(publicUrl)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to upload image")
        }
    }
}