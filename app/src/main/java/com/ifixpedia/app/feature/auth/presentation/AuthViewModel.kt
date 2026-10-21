package com.ifixpedia.app.feature.auth.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ifixpedia.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// ViewModel hanya mengenal interface dari domain. Tidak ada import dari package data.
class AuthViewModel(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthViewState())
    val state: StateFlow<AuthViewState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repo.login(email, password)
                .onSuccess { user -> _state.update { it.copy(isLoading = false, user = user) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun registerClient(name: String, email: String, phone: String, password: String) {
        submitRegistration { repo.registerClient(name, email, phone, password) }
    }

    fun registerTechnician(
        name: String,
        email: String,
        phone: String,
        password: String,
        shopName: String,
        bio: String,
        specialization: String,
        ktpNumber: String,
        latitude: Double,
        longitude: Double,
        photoBase64: String
    ) {
        submitRegistration {
            repo.registerTechnician(
                name, email, phone, password, shopName, bio,
                specialization, ktpNumber, latitude, longitude, photoBase64
            )
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    private val registrationLock = Mutex()

    private fun submitRegistration(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            registrationLock.withLock {
                _state.update { it.copy(isLoading = true, error = null, registered = false) }
                action()
                    .onSuccess {
                        Log.d("AUTH", "Registrasi berhasil")
                        _state.update { it.copy(isLoading = false, registered = true) }
                    }
                    .onFailure { e ->
                        Log.e("AUTH", "Registrasi gagal: ${e.message}")
                        _state.update { it.copy(isLoading = false, error = e.message) }
                    }
            }
        }
    }

    companion object {
        fun factory(repo: AuthRepository) = viewModelFactory {
            initializer { AuthViewModel(repo) }
        }
    }
}
