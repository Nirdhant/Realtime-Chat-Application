package com.example.chat.data.repository

import com.example.chat.Resource
import com.example.chat.domain.model.Channel
import com.example.chat.domain.repository.ChannelRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChannelRepositoryImpl @Inject constructor(
    private val firebaseDatabase: FirebaseDatabase
) : ChannelRepository {
    override fun getChannels(): Flow<List<Channel>> = callbackFlow {
        val ref = firebaseDatabase.getReference("channel")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Channel>()
                snapshot.children.forEach { data ->
                    val channel = Channel(
                        id = data.key ?: "",
                        name = data.value.toString()
                    )
                    list.add(channel)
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

    override suspend fun addChannel(name: String): Resource<Unit> {
        return try {
            val ref = firebaseDatabase.getReference("channel")
            val key = ref.push().key ?: return Resource.Error("Key generation failed")

            ref.child(key).setValue(name).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to add channel")
        }
    }
}