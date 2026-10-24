package com.ifixpedia.app.di

import com.ifixpedia.app.data.repository.StorageRepositoryImpl
import com.ifixpedia.app.domain.repository.StorageRepository
import com.ifixpedia.app.feature.auth.data.repository.AuthRepositoryImpl
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindStorageRepository(impl: StorageRepositoryImpl): StorageRepository
}