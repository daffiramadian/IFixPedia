package com.ifixpedia.app.feature.chat.di

import com.ifixpedia.app.feature.chat.data.repository.ChatRepositoryImpl
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//@Module
//@InstallIn ( SingletonComponent::class )
//abstract class ChatModule {
//
//    @Binds
//    @Singleton
//    abstract fun bindChatRepository(
//        impl: ChatRepositoryImpl
//    ): ChatRepository
//}