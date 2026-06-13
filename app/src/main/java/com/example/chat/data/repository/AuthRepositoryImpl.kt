package com.example.chat.data.repository

import com.example.chat.Resource
import com.example.chat.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseDatabase: FirebaseDatabase,
    private val firebaseMessaging: FirebaseMessaging
): AuthRepository {
    override suspend fun logIn(
        email: String,
        password: String
    ): Resource<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Resource.Success(Unit)
        }catch (e: Exception){
            Resource.Error(e.localizedMessage?: "An Error Occurred")
        }
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String
    ): Resource<Unit> {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An Error Occurred")
        }
    }

    override suspend fun saveFcmToken(userId: String): Resource<Unit> {
        return try {
            val token = firebaseMessaging.token.await()

            firebaseDatabase.reference
                .child("users")
                .child(userId)
                .child("fcmToken")
                .setValue(token)
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to save FCM token")
        }
    }

}
