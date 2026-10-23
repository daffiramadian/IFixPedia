package com.ifixpedia.app.di

import com.ifixpedia.app.data.repository.AuthRepositoryImpl
import com.ifixpedia.app.domain.repository.AuthRepository

class AppContainer {
    val authRepository: AuthRepository by lazy { AuthRepositoryImpl() }
}
