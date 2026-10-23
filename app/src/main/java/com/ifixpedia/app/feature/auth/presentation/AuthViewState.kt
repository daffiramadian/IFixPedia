package com.ifixpedia.app.feature.auth.presentation

import com.ifixpedia.app.domain.model.User

data class AuthViewState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: User? = null,          // terisi setelah login berhasil
    val registered: Boolean = false  // true setelah registrasi berhasil
)
