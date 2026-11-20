package com.ifixpedia.app.feature.client.technician_profile.di

import com.ifixpedia.app.feature.client.technician_profile.data.repository.TechnicianRepositoryImpl
import com.ifixpedia.app.feature.client.technician_profile.domain.repository.TechnicianRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TechnicianModule {
    @Binds
    @Singleton
    abstract fun bindTechnicianRepository(
        impl: TechnicianRepositoryImpl
    ): TechnicianRepository
}
