package com.ifixpedia.app.feature.client.estimate.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.domain.model.User
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import com.ifixpedia.app.feature.client.estimate.domain.InvalidRepairDescriptionException
import com.ifixpedia.app.feature.client.estimate.domain.repository.EstimateRepository
import com.ifixpedia.app.feature.client.estimate.domain.validateRepairDescriptionInput
import com.ifixpedia.app.ui.theme.AppThemeState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class SelectedPhotoItem(
    val uriString: String,
    val bytes: ByteArray
)

data class EstimateUiState(
    val currentUser: User? = null,
    val estimationsHistory: List<Estimation> = emptyList(),
    val isLoadingHome: Boolean = false,
    val category: String = DeviceCategory.LAPTOP,
    val brand: String = "ASUS",
    val model: String = "",
    val description: String = "",
    val urgency: String = "Cukup mendesak",
    val photos: List<SelectedPhotoItem> = emptyList(),
    val contactName: String = "",
    val contactPhone: String = "",
    val step1Error: String? = null,
    val step2Error: String? = null,
    val isEstimating: Boolean = false,
    val estimateError: String? = null,
    val currentEstimation: Estimation? = null,
    val deletingEstimationId: String? = null,
    val historyMessage: String? = null,
    val historyError: String? = null,
    val profilePhotoBytes: ByteArray? = null,
    val isSavingProfile: Boolean = false,
    val profileMessage: String? = null,
    val isDarkMode: Boolean = AppThemeState.isDarkMode,
    val notifServiceUpdates: Boolean = true,
    val notifEstimateTips: Boolean = true
)

@HiltViewModel
class EstimateViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val estimateRepository: EstimateRepository,
    private val appLocalDao: AppLocalDao,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(EstimateUiState())
    val state: StateFlow<EstimateUiState> = _state.asStateFlow()

    val laptopBrands = listOf("ASUS", "Lenovo", "Acer", "HP", "Dell", "Apple MacBook", "MSI", "Lainnya")
    val hpBrands = listOf("Samsung", "Xiaomi", "OPPO", "Vivo", "Realme", "Apple iPhone", "ASUS ROG", "Lainnya")
    val urgencyOptions = listOf("Tidak mendesak", "Cukup mendesak", "Sangat mendesak")

    init {
        observeLocalPreferences()
        loadHomeData()
    }

    private fun observeLocalPreferences() {
        viewModelScope.launch {
            appLocalDao.observePreferences().collect { prefs ->
                if (prefs != null) {
                    AppThemeState.isDarkMode = prefs.isDarkMode
                    val loadedAvatar = if (_state.value.profilePhotoBytes == null && !prefs.localAvatarPath.isNullOrBlank()) {
                        withContext(Dispatchers.IO) {
                            val file = File(prefs.localAvatarPath)
                            if (file.exists()) runCatching { file.readBytes() }.getOrNull() else null
                        }
                    } else null
                    _state.update { current ->
                        current.copy(
                            isDarkMode = prefs.isDarkMode,
                            notifServiceUpdates = prefs.notifServiceUpdates,
                            notifEstimateTips = prefs.notifEstimateTips,
                            profilePhotoBytes = loadedAvatar ?: current.profilePhotoBytes
                        )
                    }
                }
            }
        }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingHome = true) }
            val user = authRepository.getCurrentUser().getOrNull()
            val history = estimateRepository.getMyEstimations().getOrDefault(emptyList())
            _state.update { current ->
                current.copy(
                    currentUser = user,
                    estimationsHistory = history,
                    isLoadingHome = false,
                    contactName = current.contactName.ifBlank { user?.fullName.orEmpty() },
                    contactPhone = current.contactPhone.ifBlank { user?.phone.orEmpty() }
                )
            }
        }
    }

    fun startNewEstimate(category: String) {
        val normalized = if (category == DeviceCategory.HP) DeviceCategory.HP else DeviceCategory.LAPTOP
        val defaultBrand = if (normalized == DeviceCategory.HP) hpBrands.first() else laptopBrands.first()
        _state.update {
            it.copy(
                category = normalized,
                brand = defaultBrand,
                model = "",
                description = "",
                urgency = "Cukup mendesak",
                photos = emptyList(),
                step1Error = null,
                step2Error = null,
                estimateError = null,
                currentEstimation = null
            )
        }
    }

    fun selectCategory(category: String) {
        val normalized = if (category == DeviceCategory.HP) DeviceCategory.HP else DeviceCategory.LAPTOP
        val brands = if (normalized == DeviceCategory.HP) hpBrands else laptopBrands
        _state.update { current ->
            val updatedBrand = if (current.brand in brands) current.brand else brands.first()
            current.copy(category = normalized, brand = updatedBrand)
        }
    }

    fun updateBrand(brand: String) {
        _state.update { it.copy(brand = brand) }
    }

    fun updateModel(model: String) {
        _state.update { it.copy(model = model) }
    }

    fun updateDescription(description: String) {
        _state.update { it.copy(description = description, step1Error = null) }
    }

    fun selectUrgency(urgency: String) {
        _state.update { it.copy(urgency = urgency) }
    }

    fun validateStep1AndProceed(onValid: () -> Unit) {
        val validationError = validateRepairDescriptionInput(_state.value.description)
        if (validationError != null) {
            _state.update { it.copy(step1Error = validationError) }
            return
        }
        _state.update { it.copy(step1Error = null) }
        onValid()
    }

    fun addPhoto(item: SelectedPhotoItem) {
        _state.update { current ->
            if (current.photos.size >= 2) current
            else current.copy(photos = current.photos + item)
        }
    }

    fun removePhoto(index: Int) {
        _state.update { current ->
            current.copy(photos = current.photos.filterIndexed { i, _ -> i != index })
        }
    }

    fun updateContactName(name: String) {
        _state.update { it.copy(contactName = name, step2Error = null, estimateError = null) }
    }

    fun updateContactPhone(phone: String) {
        _state.update { it.copy(contactPhone = phone, step2Error = null, estimateError = null) }
    }

    fun submitEstimate(onSuccess: () -> Unit) {
        val current = _state.value
        if (current.contactName.isBlank()) {
            _state.update { it.copy(step2Error = "Nama kontak wajib diisi.") }
            return
        }
        if (current.contactPhone.isBlank()) {
            _state.update { it.copy(step2Error = "Nomor telepon wajib diisi.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isEstimating = true, step2Error = null, estimateError = null) }
            estimateRepository.generateAndSaveEstimate(
                category = current.category,
                brand = current.brand,
                model = current.model,
                description = current.description,
                urgency = current.urgency,
                contactName = current.contactName,
                contactPhone = current.contactPhone,
                photoBytesList = current.photos.map { it.bytes }
            ).onSuccess { estimation ->
                val refreshedHistory = estimateRepository.getMyEstimations().getOrDefault(emptyList())
                _state.update {
                    it.copy(
                        isEstimating = false,
                        currentEstimation = estimation,
                        estimationsHistory = refreshedHistory.ifEmpty { listOf(estimation) + it.estimationsHistory }
                    )
                }
                onSuccess()
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isEstimating = false,
                        estimateError = throwable.message ?: "Gagal menghitung estimasi biaya AI.",
                        step1Error = if (throwable is InvalidRepairDescriptionException) {
                            throwable.message
                        } else {
                            it.step1Error
                        }
                    )
                }
            }
        }
    }

    fun openHistoryEstimation(estimation: Estimation) {
        _state.update { it.copy(currentEstimation = estimation) }
    }

    fun deleteEstimation(estimationId: String) {
        if (estimationId.isBlank() || _state.value.deletingEstimationId != null) return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    deletingEstimationId = estimationId,
                    historyMessage = null,
                    historyError = null
                )
            }
            estimateRepository.deleteEstimation(estimationId)
                .onSuccess {
                    _state.update { current ->
                        current.copy(
                            deletingEstimationId = null,
                            estimationsHistory = current.estimationsHistory.filterNot { it.id == estimationId },
                            currentEstimation = if (current.currentEstimation?.id == estimationId) {
                                null
                            } else {
                                current.currentEstimation
                            },
                            historyMessage = "Riwayat estimasi berhasil dihapus."
                        )
                    }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            deletingEstimationId = null,
                            historyError = throwable.message ?: "Gagal menghapus riwayat estimasi."
                        )
                    }
                }
        }
    }

    fun clearHistoryMessage() {
        _state.update { it.copy(historyMessage = null, historyError = null) }
    }

    fun updateProfilePhoto(bytes: ByteArray) {
        _state.update { it.copy(profilePhotoBytes = bytes) }
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(appContext.filesDir, "profile_avatar.jpg")
                    file.writeBytes(bytes)
                    file.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                appLocalDao.updateLocalAvatarPath(savedPath)
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        AppThemeState.isDarkMode = enabled
        _state.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            appLocalDao.updateDarkMode(enabled)
        }
    }

    fun updateNotificationPreferences(serviceUpdates: Boolean, estimateTips: Boolean) {
        _state.update {
            it.copy(
                notifServiceUpdates = serviceUpdates,
                notifEstimateTips = estimateTips
            )
        }
        viewModelScope.launch {
            appLocalDao.updateNotificationPrefs(serviceUpdates, estimateTips)
        }
    }

    fun saveProfileChanges(
        fullName: String,
        phone: String,
        onSuccess: () -> Unit
    ) {
        val cleanName = fullName.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isBlank()) {
            _state.update { it.copy(profileMessage = "Nama lengkap wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSavingProfile = true, profileMessage = null) }
            authRepository.updateProfileContact(cleanName, cleanPhone)
                .onSuccess { updatedUser ->
                    _state.update { current ->
                        current.copy(
                            isSavingProfile = false,
                            currentUser = updatedUser,
                            contactName = updatedUser.fullName,
                            contactPhone = updatedUser.phone.orEmpty(),
                            profileMessage = "Profil berhasil diperbarui."
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isSavingProfile = false,
                            profileMessage = err.message ?: "Gagal menyimpan perubahan profil."
                        )
                    }
                }
        }
    }

    fun clearProfileMessage() {
        _state.update { it.copy(profileMessage = null) }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            val keepDark = _state.value.isDarkMode
            _state.update { EstimateUiState(isDarkMode = keepDark) }
            onLoggedOut()
        }
    }
}
