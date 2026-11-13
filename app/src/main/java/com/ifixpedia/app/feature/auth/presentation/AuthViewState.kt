package com.ifixpedia.app.feature.auth.presentation

import com.ifixpedia.app.domain.model.User

data class AuthViewState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val fieldError: String? = null,
    val infoMessage: String? = null,
    val user: User? = null,
    val registered: Boolean = false,
    val resetSent: Boolean = false
)
