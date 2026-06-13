package com.example.chat.domain.repository

import com.example.chat.Resource

interface AuthRepository {
    suspend fun logIn(email: String, password: String): Resource<Unit>
    suspend fun signUp(name: String,email: String,password: String): Resource<Unit>
    suspend fun saveFcmToken(userId: String): Resource<Unit>
}