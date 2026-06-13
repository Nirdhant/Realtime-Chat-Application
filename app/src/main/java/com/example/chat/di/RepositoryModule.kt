package com.example.chat.di

import com.example.chat.data.repository.AuthRepositoryImpl
import com.example.chat.data.repository.ChannelRepositoryImpl
import com.example.chat.data.repository.MessageRepositoryImpl
import com.example.chat.domain.repository.AuthRepository
import com.example.chat.domain.repository.ChannelRepository
import com.example.chat.domain.repository.MessageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        channelRepositoryImpl: ChannelRepositoryImpl
    ): ChannelRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        messageRepositoryImpl: MessageRepositoryImpl
    ): MessageRepository
}