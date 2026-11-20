package com.ifixpedia.app.feature.auth.presentation

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.User
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.navigation.AppRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal fun computePostAuthRoute(role: String, verificationStatus: String?): String =
    when {
        role.equals(Role.ADMIN, ignoreCase = true) -> AppRoutes.ADMIN_GRAPH
        role.equals(Role.TEKNISI, ignoreCase = true) -> {
            if (verificationStatus.equals(VerificationStatus.ACTIVE, ignoreCase = true)) {
                AppRoutes.TECHNICIAN_GRAPH
            } else {
                AppRoutes.technicianGate(verificationStatus ?: "unregistered")
            }
        }
        else -> AppRoutes.CLIENT_GRAPH
    }

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val appLocalDao: AppLocalDao,
    private val serviceOrderRepository: ServiceOrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthViewState())
    val state: StateFlow<AuthViewState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionUsers.collect { sessionUser ->
                if (sessionUser != null && sessionUser.id.isNotBlank()) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            user = sessionUser,
                            registered = true,
                            error = null,
                            fieldError = null
                        )
                    }
                }
            }
        }
    }

    fun loginWithGoogle() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, fieldError = null, infoMessage = null) }
            authRepository.signInWithGoogle()
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Gagal membuka halaman login Google."
                        )
                    }
                }
        }
    }

    fun loginWithGoogleIdToken(
        idToken: String,
        rawNonce: String,
        role: String = Role.CLIENT
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, fieldError = null, infoMessage = null) }
            authRepository.signInWithGoogleIdToken(
                idToken = idToken,
                rawNonce = rawNonce,
                role = role
            ).onSuccess { user ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        user = user,
                        registered = true,
                        error = null,
                        fieldError = null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal masuk dengan akun Google."
                    )
                }
            }
        }
    }

    fun setAuthError(message: String) {
        _state.update { it.copy(isLoading = false, error = message) }
    }

    fun clearMessages() {
        _state.update {
            it.copy(
                error = null,
                fieldError = null,
                infoMessage = null,
                resetSent = false
            )
        }
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _state.update {
                it.copy(
                    error = "Periksa kembali format email Anda.",
                    fieldError = "Masukkan alamat email yang valid."
                )
            }
            return
        }
        if (password.isBlank()) {
            _state.update {
                it.copy(
                    error = "Periksa kembali email dan password Anda.",
                    fieldError = "Password wajib diisi."
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, fieldError = null, infoMessage = null) }
            authRepository.signIn(cleanEmail, password)
                .onSuccess { user ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            user = user,
                            error = null,
                            fieldError = null
                        )
                    }
                }
                .onFailure { throwable ->
                    val message = throwable.message ?: "Periksa kembali email dan password Anda."
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Periksa kembali email dan password Anda.",
                            fieldError = message
                        )
                    }
                }
        }
    }

    fun register(
        email: String,
        password: String,
        confirmPassword: String,
        agreedToTerms: Boolean,
        role: String = Role.CLIENT
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _state.update { it.copy(error = "Masukkan alamat email yang valid.") }
            return
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (password.length < 8 || !hasLetter || !hasDigit) {
            _state.update {
                it.copy(error = "Password minimal 8 karakter dan wajib menyertakan huruf serta angka.")
            }
            return
        }
        if (password != confirmPassword) {
            _state.update { it.copy(error = "Konfirmasi password tidak cocok dengan password.") }
            return
        }
        if (!agreedToTerms) {
            _state.update {
                it.copy(error = "Anda harus menyetujui Syarat dan Ketentuan serta Kebijakan Privasi.")
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, fieldError = null, infoMessage = null) }
            authRepository.signUp(
                email = cleanEmail,
                password = password,
                role = role
            ).onSuccess { user ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        user = user,
                        registered = true,
                        infoMessage = if (user.id.isBlank()) {
                            "Akun berhasil dibuat. Silakan cek email untuk verifikasi lalu masuk."
                        } else null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal mendaftarkan akun. Coba lagi."
                    )
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _state.update { it.copy(error = "Masukkan email terdaftar yang valid.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, infoMessage = null, resetSent = false) }
            authRepository.resetPassword(cleanEmail)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            resetSent = true,
                            infoMessage = "Tautan atur ulang password telah dikirim ke $cleanEmail."
                        )
                    }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Gagal mengirim tautan reset password."
                        )
                    }
                }
        }
    }

    fun checkStartupDestination(onResult: (User?, Boolean) -> Unit) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().getOrNull()
            val hasCompletedOnboarding = appLocalDao.getPreferences()?.hasCompletedOnboarding == true
            onResult(user, hasCompletedOnboarding)
        }
    }

    fun resolveStartupRoute(onResult: (route: String?, hasCompletedOnboarding: Boolean) -> Unit) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().getOrNull()
            val hasCompletedOnboarding = withContext(Dispatchers.IO) {
                appLocalDao.getPreferences()?.hasCompletedOnboarding == true
            }
            if (user == null) {
                onResult(null, hasCompletedOnboarding)
            } else {
                val verificationStatus = if (user.role.equals(Role.TEKNISI, ignoreCase = true)) {
                    withContext(Dispatchers.IO) {
                        runCatching { serviceOrderRepository.resolveTechnicianVerificationStatus(user.id).first }
                            .getOrNull()
                    }
                } else {
                    null
                }
                onResult(computePostAuthRoute(user.role, verificationStatus), hasCompletedOnboarding)
            }
        }
    }

    fun resolvePostAuthRoute(user: User, onRoute: (String) -> Unit) {
        viewModelScope.launch {
            val verificationStatus = if (user.role.equals(Role.TEKNISI, ignoreCase = true)) {
                withContext(Dispatchers.IO) {
                    runCatching { serviceOrderRepository.resolveTechnicianVerificationStatus(user.id).first }
                        .getOrNull()
                }
            } else {
                null
            }
            onRoute(computePostAuthRoute(user.role, verificationStatus))
        }
    }

    fun refreshCurrentUserRoute(onRoute: (String?) -> Unit) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().getOrNull()
            if (user == null) {
                onRoute(null)
            } else {
                val verificationStatus = if (user.role.equals(Role.TEKNISI, ignoreCase = true)) {
                    withContext(Dispatchers.IO) {
                        runCatching { serviceOrderRepository.resolveTechnicianVerificationStatus(user.id).first }
                            .getOrNull()
                    }
                } else {
                    null
                }
                onRoute(computePostAuthRoute(user.role, verificationStatus))
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            _state.update { AuthViewState() }
            onLoggedOut()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            appLocalDao.updateOnboardingCompleted(true)
        }
    }
}
