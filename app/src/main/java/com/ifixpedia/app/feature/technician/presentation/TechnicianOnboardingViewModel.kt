package com.ifixpedia.app.feature.technician.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.domain.repository.StorageRepository
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianRegistrationDraft
import com.ifixpedia.app.feature.service_order.domain.model.formatSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.parseSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.validateTechnicianOnboardingStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

data class TechnicianOnboardingUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val uploadingSlot: String? = null,
    val userId: String = "",
    val verificationStatus: String? = null,
    val rejectionReason: String? = null,
    val createdAt: String? = null,
    val isEditingWizard: Boolean = false,
    val showDetailSheet: Boolean = false,
    val currentStep: Int = 1,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoPath: String = "",
    val photoPublicUrl: String? = null,
    val selfiePath: String = "",
    val ktpNumber: String = "",
    val ktpPhotoPath: String = "",
    val profilePreviewUri: String? = null,
    val selfiePreviewUri: String? = null,
    val ktpPreviewUri: String? = null,
    val hasPendingProfileBytes: Boolean = false,
    val hasPendingSelfieBytes: Boolean = false,
    val hasPendingKtpBytes: Boolean = false,
    val shopName: String = "",
    val bio: String = "",
    val experienceLabel: String = "",
    val laptopSelected: Boolean = true,
    val hpSelected: Boolean = false,
    val serviceHours: String = "",
    val address: String = "",
    val latitude: Double = -7.9525,
    val longitude: Double = 112.6138,
    val agreedDeclaration: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val hasProfilePhoto: Boolean
        get() = photoPath.isNotBlank() || hasPendingProfileBytes

    val hasSelfiePhoto: Boolean
        get() = selfiePath.isNotBlank() || hasPendingSelfieBytes

    val hasKtpPhoto: Boolean
        get() = ktpPhotoPath.isNotBlank() || hasPendingKtpBytes

    val specializationSummary: String
        get() = formatSpecializationSelection(laptopSelected, hpSelected)
            .ifBlank { "Belum dipilih" }
}

@HiltViewModel
class TechnicianOnboardingViewModel @Inject constructor(
    private val repository: ServiceOrderRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TechnicianOnboardingUiState())
    val state: StateFlow<TechnicianOnboardingUiState> = _state.asStateFlow()

    private val submitLock = AtomicBoolean(false)
    private var pendingProfileBytes: ByteArray? = null
    private var pendingSelfieBytes: ByteArray? = null
    private var pendingKtpBytes: ByteArray? = null

    init {
        loadRegistrationState()
    }

    fun loadRegistrationState(forceCloseWizardIfRegistered: Boolean = true) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    repository.getTechnicianRegistrationDraft()
                }
            }
            result.onSuccess { draft ->
                val (hasLaptop, hasHp) = parseSpecializationSelection(draft.specialization)
                val defaultLaptop = if (!hasLaptop && !hasHp && draft.verificationStatus == null) true else hasLaptop
                _state.update { prev ->
                    val shouldOpenWizard = if (draft.verificationStatus == null) {
                        true
                    } else if (forceCloseWizardIfRegistered) {
                        false
                    } else {
                        prev.isEditingWizard
                    }
                    prev.copy(
                        isLoading = false,
                        userId = draft.userId,
                        verificationStatus = draft.verificationStatus,
                        rejectionReason = draft.rejectionReason,
                        createdAt = draft.createdAt,
                        isEditingWizard = shouldOpenWizard,
                        fullName = draft.fullName.ifBlank { prev.fullName },
                        email = draft.email,
                        phone = draft.phone.ifBlank { prev.phone },
                        photoPath = draft.photoPath.ifBlank { prev.photoPath },
                        photoPublicUrl = draft.photoPath.takeIf { it.isNotBlank() }
                            ?.let { storageRepository.profilePhotoUrl(it) }
                            ?: prev.photoPublicUrl,
                        selfiePath = draft.selfiePath.ifBlank { prev.selfiePath },
                        ktpNumber = draft.ktpNumber.ifBlank { prev.ktpNumber },
                        ktpPhotoPath = draft.ktpPhotoPath.ifBlank { prev.ktpPhotoPath },
                        shopName = draft.shopName.ifBlank { prev.shopName },
                        bio = draft.bio.ifBlank { prev.bio },
                        experienceLabel = draft.experienceLabel.ifBlank { prev.experienceLabel },
                        laptopSelected = defaultLaptop,
                        hpSelected = hasHp,
                        serviceHours = draft.serviceHours.ifBlank { prev.serviceHours },
                        address = draft.address.ifBlank { prev.address },
                        latitude = draft.latitude,
                        longitude = draft.longitude,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = sanitizeError(throwable, "Gagal memuat data pendaftaran mitra.")
                    )
                }
            }
        }
    }

    fun updateFullName(value: String) = _state.update { it.copy(fullName = value, errorMessage = null) }
    fun updatePhone(value: String) = _state.update {
        it.copy(phone = value.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' || ch == '-' }.take(16), errorMessage = null)
    }

    fun updateKtpNumber(value: String) = _state.update {
        it.copy(ktpNumber = value.filter { ch -> ch.isDigit() }.take(16), errorMessage = null)
    }

    fun updateShopName(value: String) = _state.update { it.copy(shopName = value, errorMessage = null) }
    fun updateBio(value: String) = _state.update { it.copy(bio = value, errorMessage = null) }
    fun updateExperienceLabel(value: String) = _state.update { it.copy(experienceLabel = value, errorMessage = null) }
    fun toggleLaptopSpecialization(checked: Boolean) = _state.update { it.copy(laptopSelected = checked, errorMessage = null) }
    fun toggleHpSpecialization(checked: Boolean) = _state.update { it.copy(hpSelected = checked, errorMessage = null) }
    fun updateServiceHours(value: String) = _state.update { it.copy(serviceHours = value, errorMessage = null) }
    fun updateAddress(value: String) = _state.update { it.copy(address = value, errorMessage = null) }
    fun updateCoordinates(latitude: Double, longitude: Double) = _state.update {
        it.copy(latitude = latitude, longitude = longitude, errorMessage = null)
    }

    fun updateAgreedDeclaration(agreed: Boolean) = _state.update {
        it.copy(agreedDeclaration = agreed, errorMessage = null)
    }

    fun clearMessages() = _state.update { it.copy(errorMessage = null, infoMessage = null) }

    fun toggleDetailSheet(show: Boolean) = _state.update { it.copy(showDetailSheet = show) }

    fun startRevisionWizard() = _state.update {
        it.copy(
            isEditingWizard = true,
            currentStep = 1,
            agreedDeclaration = false,
            errorMessage = null,
            infoMessage = null
        )
    }

    fun jumpToStep(step: Int) = _state.update {
        it.copy(currentStep = step.coerceIn(1, 5), errorMessage = null)
    }

    fun previousStep() = _state.update { current ->
        if (current.currentStep > 1) {
            current.copy(currentStep = current.currentStep - 1, errorMessage = null)
        } else if (current.verificationStatus != null) {
            current.copy(isEditingWizard = false, errorMessage = null)
        } else {
            current
        }
    }

    fun nextStep() {
        val current = _state.value
        val error = validateStep(current, current.currentStep)
        if (error != null) {
            _state.update { it.copy(errorMessage = error) }
            return
        }
        _state.update {
            it.copy(
                currentStep = (current.currentStep + 1).coerceAtMost(5),
                errorMessage = null
            )
        }
    }

    fun pickProfilePhoto(previewUri: String, bytes: ByteArray) {
        pendingProfileBytes = bytes
        _state.update {
            it.copy(
                profilePreviewUri = previewUri,
                hasPendingProfileBytes = true,
                uploadingSlot = "profile",
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                storageRepository.uploadProfilePhoto(bytes)
            }
            result.onSuccess { uploadedPath ->
                pendingProfileBytes = null
                _state.update {
                    it.copy(
                        photoPath = uploadedPath,
                        photoPublicUrl = storageRepository.profilePhotoUrl(uploadedPath),
                        hasPendingProfileBytes = false,
                        uploadingSlot = null,
                        infoMessage = "Foto profil berhasil diunggah."
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        uploadingSlot = null,
                        errorMessage = sanitizeError(
                            throwable,
                            "Foto profil gagal diunggah sekarang, akan dicoba ulang saat mengirim pendaftaran."
                        )
                    )
                }
            }
        }
    }

    fun pickSelfiePhoto(previewUri: String, bytes: ByteArray) {
        pendingSelfieBytes = bytes
        _state.update {
            it.copy(
                selfiePreviewUri = previewUri,
                hasPendingSelfieBytes = true,
                uploadingSlot = "selfie",
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                storageRepository.uploadSelfie(bytes)
            }
            result.onSuccess { uploadedPath ->
                pendingSelfieBytes = null
                _state.update {
                    it.copy(
                        selfiePath = uploadedPath,
                        hasPendingSelfieBytes = false,
                        uploadingSlot = null,
                        infoMessage = "Foto selfie berhasil diunggah."
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        uploadingSlot = null,
                        errorMessage = sanitizeError(
                            throwable,
                            "Foto selfie gagal diunggah sekarang, akan dicoba ulang saat mengirim pendaftaran."
                        )
                    )
                }
            }
        }
    }

    fun pickKtpPhoto(previewUri: String, bytes: ByteArray) {
        pendingKtpBytes = bytes
        _state.update {
            it.copy(
                ktpPreviewUri = previewUri,
                hasPendingKtpBytes = true,
                uploadingSlot = "ktp",
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                storageRepository.uploadKtp(bytes)
            }
            result.onSuccess { uploadedPath ->
                pendingKtpBytes = null
                _state.update {
                    it.copy(
                        ktpPhotoPath = uploadedPath,
                        hasPendingKtpBytes = false,
                        uploadingSlot = null,
                        infoMessage = "Dokumen KTP berhasil diunggah."
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        uploadingSlot = null,
                        errorMessage = sanitizeError(
                            throwable,
                            "Foto KTP gagal diunggah sekarang, akan dicoba ulang saat mengirim pendaftaran."
                        )
                    )
                }
            }
        }
    }

    fun submitRegistration() {
        val current = _state.value
        val validationError = validateStep(current, 5)
        if (validationError != null) {
            _state.update { it.copy(errorMessage = validationError) }
            return
        }
        if (current.uploadingSlot != null) {
            _state.update { it.copy(errorMessage = "Tunggu unggahan foto selesai sebelum mengirim.") }
            return
        }
        if (!submitLock.compareAndSet(false, true)) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    var resolvedPhotoPath = current.photoPath
                    if (resolvedPhotoPath.isBlank() || pendingProfileBytes != null) {
                        pendingProfileBytes?.let { bytes ->
                            resolvedPhotoPath = storageRepository.uploadProfilePhoto(bytes).getOrThrow()
                            pendingProfileBytes = null
                        }
                    }

                    var resolvedSelfiePath = current.selfiePath
                    if (resolvedSelfiePath.isBlank() || pendingSelfieBytes != null) {
                        pendingSelfieBytes?.let { bytes ->
                            resolvedSelfiePath = storageRepository.uploadSelfie(bytes).getOrThrow()
                            pendingSelfieBytes = null
                        }
                    }

                    var resolvedKtpPath = current.ktpPhotoPath
                    if (resolvedKtpPath.isBlank() || pendingKtpBytes != null) {
                        pendingKtpBytes?.let { bytes ->
                            resolvedKtpPath = storageRepository.uploadKtp(bytes).getOrThrow()
                            pendingKtpBytes = null
                        }
                    }

                    require(resolvedPhotoPath.isNotBlank()) { "Foto profil wajib diunggah." }
                    require(resolvedSelfiePath.isNotBlank()) { "Foto selfie verifikasi wajib diunggah." }
                    require(resolvedKtpPath.isNotBlank()) { "Dokumen KTP wajib diunggah." }

                    val draft = TechnicianRegistrationDraft(
                        userId = current.userId,
                        fullName = current.fullName.trim(),
                        email = current.email.trim(),
                        phone = current.phone.filter { it.isDigit() },
                        shopName = current.shopName.trim(),
                        bio = current.bio.trim(),
                        specialization = formatSpecializationSelection(
                            laptopSelected = current.laptopSelected,
                            hpSelected = current.hpSelected
                        ),
                        address = current.address.trim(),
                        experienceLabel = current.experienceLabel.trim(),
                        serviceHours = current.serviceHours.trim(),
                        latitude = current.latitude,
                        longitude = current.longitude,
                        photoPath = resolvedPhotoPath,
                        ktpNumber = current.ktpNumber.filter { it.isDigit() },
                        ktpPhotoPath = resolvedKtpPath,
                        selfiePath = resolvedSelfiePath,
                        verificationStatus = current.verificationStatus
                    )

                    repository.submitTechnicianRegistration(
                        draft = draft,
                        existingVerificationStatus = current.verificationStatus
                    )

                    repository.getTechnicianRegistrationDraft()
                }
            }

            result.onSuccess { updatedDraft ->
                val (hasLaptop, hasHp) = parseSpecializationSelection(updatedDraft.specialization)
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        isEditingWizard = false,
                        currentStep = 1,
                        agreedDeclaration = false,
                        hasPendingProfileBytes = false,
                        hasPendingSelfieBytes = false,
                        hasPendingKtpBytes = false,
                        userId = updatedDraft.userId,
                        verificationStatus = updatedDraft.verificationStatus ?: VerificationStatus.PENDING,
                        rejectionReason = updatedDraft.rejectionReason,
                        createdAt = updatedDraft.createdAt,
                        fullName = updatedDraft.fullName,
                        email = updatedDraft.email,
                        phone = updatedDraft.phone,
                        photoPath = updatedDraft.photoPath,
                        photoPublicUrl = updatedDraft.photoPath.takeIf { p -> p.isNotBlank() }
                            ?.let { p -> storageRepository.profilePhotoUrl(p) },
                        selfiePath = updatedDraft.selfiePath,
                        ktpNumber = updatedDraft.ktpNumber,
                        ktpPhotoPath = updatedDraft.ktpPhotoPath,
                        shopName = updatedDraft.shopName,
                        bio = updatedDraft.bio,
                        experienceLabel = updatedDraft.experienceLabel,
                        laptopSelected = hasLaptop,
                        hpSelected = hasHp,
                        serviceHours = updatedDraft.serviceHours,
                        address = updatedDraft.address,
                        latitude = updatedDraft.latitude,
                        longitude = updatedDraft.longitude,
                        infoMessage = "Pendaftaran mitra berhasil dikirim dan sedang ditinjau admin."
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        hasPendingProfileBytes = pendingProfileBytes != null,
                        hasPendingSelfieBytes = pendingSelfieBytes != null,
                        hasPendingKtpBytes = pendingKtpBytes != null,
                        errorMessage = sanitizeError(
                            throwable,
                            "Pendaftaran gagal dikirim. Periksa koneksi dan data Anda."
                        )
                    )
                }
            }
            submitLock.set(false)
        }
    }

    private fun validateStep(state: TechnicianOnboardingUiState, step: Int): String? =
        validateTechnicianOnboardingStep(
            step = step,
            fullName = state.fullName,
            phone = state.phone,
            hasProfilePhoto = state.hasProfilePhoto,
            hasSelfiePhoto = state.hasSelfiePhoto,
            ktpNumber = state.ktpNumber,
            hasKtpPhoto = state.hasKtpPhoto,
            shopName = state.shopName,
            bio = state.bio,
            experienceLabel = state.experienceLabel,
            laptopSelected = state.laptopSelected,
            hpSelected = state.hpSelected,
            serviceHours = state.serviceHours,
            address = state.address,
            latitude = state.latitude,
            longitude = state.longitude,
            agreedDeclaration = state.agreedDeclaration
        )

    private fun sanitizeError(throwable: Throwable, fallback: String): String {
        val raw = throwable.message.orEmpty()
        val firstLine = raw.lineSequence().firstOrNull()?.trim().orEmpty()
        return firstLine.takeIf {
            it.isNotBlank() &&
                !raw.contains("Headers:", ignoreCase = true) &&
                !raw.contains("Authorization", ignoreCase = true) &&
                !raw.contains("http://", ignoreCase = true) &&
                !raw.contains("https://", ignoreCase = true) &&
                !it.equals("Unknown error", ignoreCase = true)
        } ?: fallback
    }
}
