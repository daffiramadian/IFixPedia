package com.ifixpedia.app.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.domain.repository.StorageRepository
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import com.ifixpedia.app.feature.map.data.MapTechnicianRepository
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.AdminDashboardCounts
import com.ifixpedia.app.feature.service_order.domain.model.AdminTechnicianApplication
import com.ifixpedia.app.feature.service_order.domain.model.OrderFilterGroup
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.filterAdminOrders
import com.ifixpedia.app.feature.service_order.domain.model.filterAdminTechnicians
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminVerificationDecision
import com.ifixpedia.app.ui.theme.AppThemeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.OffsetDateTime
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

data class AdminVerificationResultMeta(
    val application: AdminTechnicianApplication,
    val decisionStatus: String,
    val reason: String?,
    val decidedAtLabel: String
)

data class AdminDashboardUiState(
    val isLoading: Boolean = true,
    val isActionBusy: Boolean = false,
    val adminName: String = "Admin iFixPedia",
    val adminEmail: String = "admin@ifixpedia.id",
    val applications: List<AdminTechnicianApplication> = emptyList(),
    val orders: List<ServiceOrder> = emptyList(),
    val pendingProfileChangesCount: Int = 0,
    val newReportsCount: Int = 0,
    val verificationFilter: String = "ALL",
    val verificationSearchQuery: String = "",
    val monitoringFilter: String = "ALL",
    val monitoringSearchQuery: String = "",
    val selectedApplicationId: String? = null,
    val showDocumentsSubView: Boolean = false,
    val verificationResultMeta: AdminVerificationResultMeta? = null,
    val selectedOrderId: String? = null,
    val ktpBitmapBytes: ByteArray? = null,
    val selfieBitmapBytes: ByteArray? = null,
    val isLoadingDocuments: Boolean = false,
    val documentError: String? = null,
    val isSavingLocation: Boolean = false,
    val isDarkMode: Boolean = AppThemeState.isDarkMode,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val counts: AdminDashboardCounts
        get() = AdminDashboardCounts(
            pendingTechniciansCount = applications.count {
                it.verificationStatus.equals(VerificationStatus.PENDING, ignoreCase = true)
            },
            pendingProfileChangesCount = pendingProfileChangesCount,
            activeServicesCount = orders.count { it.filterGroup == OrderFilterGroup.ACTIVE },
            newReportsCount = newReportsCount
        )

    val filteredApplications: List<AdminTechnicianApplication>
        get() = filterAdminTechnicians(applications, verificationFilter, verificationSearchQuery)

    val filteredOrders: List<ServiceOrder>
        get() = filterAdminOrders(orders, monitoringFilter, monitoringSearchQuery)

    val selectedApplication: AdminTechnicianApplication?
        get() = selectedApplicationId?.let { id -> applications.firstOrNull { it.id == id } }

    val selectedOrder: ServiceOrder?
        get() = selectedOrderId?.let { id -> orders.firstOrNull { it.id == id } }

    val latestPendingApplication: AdminTechnicianApplication?
        get() = applications.firstOrNull {
            it.verificationStatus.equals(VerificationStatus.PENDING, ignoreCase = true)
        }
}

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val serviceOrderRepository: ServiceOrderRepository,
    private val storageRepository: StorageRepository,
    private val mapTechnicianRepository: MapTechnicianRepository,
    private val authRepository: AuthRepository,
    private val appLocalDao: AppLocalDao
) : ViewModel() {

    private val _state = MutableStateFlow(AdminDashboardUiState())
    val state: StateFlow<AdminDashboardUiState> = _state.asStateFlow()

    private val actionLock = AtomicBoolean(false)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val user = authRepository.getCurrentUser().getOrNull()
                    val prefsDark = appLocalDao.getPreferences()?.isDarkMode ?: AppThemeState.isDarkMode
                    val apps = serviceOrderRepository.getAdminTechnicianApplications()
                    val orders = serviceOrderRepository.getAllOrdersForAdmin()
                    val extraCounts = serviceOrderRepository.getAdminExtraCounts()
                    LoadedAdminBundle(
                        adminName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Admin iFixPedia",
                        adminEmail = user?.email?.takeIf { it.isNotBlank() } ?: "admin@ifixpedia.id",
                        isDarkMode = prefsDark,
                        applications = apps,
                        orders = orders,
                        pendingProfileChangesCount = extraCounts.first,
                        newReportsCount = extraCounts.second
                    )
                }
            }
            result.onSuccess { bundle ->
                AppThemeState.isDarkMode = bundle.isDarkMode
                _state.update {
                    it.copy(
                        isLoading = false,
                        adminName = bundle.adminName,
                        adminEmail = bundle.adminEmail,
                        isDarkMode = bundle.isDarkMode,
                        applications = bundle.applications,
                        orders = bundle.orders,
                        pendingProfileChangesCount = bundle.pendingProfileChangesCount,
                        newReportsCount = bundle.newReportsCount,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = sanitizeError(throwable, "Gagal memuat data dashboard admin.")
                    )
                }
            }
        }
    }

    fun setVerificationFilter(filter: String) = _state.update { it.copy(verificationFilter = filter) }

    fun setVerificationSearchQuery(query: String) = _state.update { it.copy(verificationSearchQuery = query) }

    fun setMonitoringFilter(filter: String) = _state.update { it.copy(monitoringFilter = filter) }

    fun setMonitoringSearchQuery(query: String) = _state.update { it.copy(monitoringSearchQuery = query) }

    fun openApplicationDetail(id: String) = _state.update {
        it.copy(
            selectedApplicationId = id,
            showDocumentsSubView = false,
            verificationResultMeta = null,
            ktpBitmapBytes = null,
            selfieBitmapBytes = null,
            documentError = null
        )
    }

    fun closeApplicationDetail() = _state.update {
        it.copy(
            selectedApplicationId = null,
            showDocumentsSubView = false,
            verificationResultMeta = null,
            ktpBitmapBytes = null,
            selfieBitmapBytes = null,
            documentError = null
        )
    }

    fun openDocumentsAndLocation() {
        _state.update { it.copy(showDocumentsSubView = true) }
        loadPrivateDocuments()
    }

    fun closeDocumentsAndLocation() = _state.update { it.copy(showDocumentsSubView = false) }

    fun loadPrivateDocuments() {
        val app = _state.value.selectedApplication ?: return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoadingDocuments = true,
                    documentError = null,
                    ktpBitmapBytes = null,
                    selfieBitmapBytes = null
                )
            }
            val result = withContext(Dispatchers.IO) {
                val errors = mutableListOf<String>()
                val ktpBytes = if (app.ktpPhotoPath.isNotBlank()) {
                    storageRepository.downloadKtp(app.ktpPhotoPath).getOrElse { err ->
                        errors += sanitizeError(err, "Gagal mengunduh foto KTP.")
                        null
                    }
                } else {
                    null
                }
                val selfieBytes = if (app.selfiePath.isNotBlank()) {
                    storageRepository.downloadKtp(app.selfiePath).getOrElse { err ->
                        errors += sanitizeError(err, "Gagal mengunduh swafoto.")
                        null
                    }
                } else {
                    null
                }
                Triple(ktpBytes, selfieBytes, errors.firstOrNull())
            }
            _state.update {
                it.copy(
                    isLoadingDocuments = false,
                    ktpBitmapBytes = result.first,
                    selfieBitmapBytes = result.second,
                    documentError = result.third
                )
            }
        }
    }

    fun submitDecision(newStatus: String, reason: String?) {
        val app = _state.value.selectedApplication ?: return
        val validationError = validateAdminVerificationDecision(newStatus, reason)
        if (validationError != null) {
            _state.update { it.copy(errorMessage = validationError) }
            return
        }
        if (!actionLock.compareAndSet(false, true)) return

        viewModelScope.launch {
            _state.update { it.copy(isActionBusy = true, errorMessage = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.setTechnicianVerificationStatus(
                        technicianId = app.id,
                        newStatus = newStatus,
                        reason = reason
                    )
                    serviceOrderRepository.getAdminTechnicianApplications()
                }
            }
            result.onSuccess { updatedApps ->
                val updatedApp = updatedApps.firstOrNull { it.id == app.id }
                    ?: app.copy(verificationStatus = newStatus, rejectionReason = reason?.trim())
                val decidedLabel = formatOrderTimestamp(
                    updatedApp.reviewedAt ?: OffsetDateTime.now().toString()
                ).ifBlank { "Baru saja" }
                _state.update {
                    it.copy(
                        isActionBusy = false,
                        applications = updatedApps,
                        showDocumentsSubView = false,
                        verificationResultMeta = AdminVerificationResultMeta(
                            application = updatedApp,
                            decisionStatus = newStatus,
                            reason = reason?.trim()?.takeIf { r -> r.isNotBlank() },
                            decidedAtLabel = decidedLabel
                        )
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isActionBusy = false,
                        errorMessage = sanitizeError(throwable, "Gagal menyimpan keputusan verifikasi.")
                    )
                }
            }
            actionLock.set(false)
        }
    }

    fun dismissVerificationResult() = _state.update {
        it.copy(
            verificationResultMeta = null,
            selectedApplicationId = null,
            showDocumentsSubView = false,
            ktpBitmapBytes = null,
            selfieBitmapBytes = null
        )
    }

    fun savePartnerLocation(technicianId: String, latitude: Double, longitude: Double) {
        if (technicianId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isSavingLocation = true, errorMessage = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    mapTechnicianRepository.updateShopLocation(
                        technicianId = technicianId,
                        latitude = latitude,
                        longitude = longitude,
                        adminMode = true
                    )
                    serviceOrderRepository.getAdminTechnicianApplications()
                }
            }
            result.onSuccess { updatedApps ->
                _state.update {
                    it.copy(
                        isSavingLocation = false,
                        applications = updatedApps,
                        infoMessage = "Titik lokasi bengkel mitra berhasil diperbarui."
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isSavingLocation = false,
                        errorMessage = sanitizeError(throwable, "Gagal menyimpan koreksi lokasi bengkel.")
                    )
                }
            }
            actionLock.set(false)
        }
    }

    fun openOrderDetail(orderId: String) = _state.update { it.copy(selectedOrderId = orderId) }

    fun closeOrderDetail() = _state.update { it.copy(selectedOrderId = null) }

    fun profilePhotoUrl(path: String): String? =
        path.takeIf { it.isNotBlank() }?.let { storageRepository.profilePhotoUrl(it) }

    fun toggleDarkMode(enabled: Boolean) {
        AppThemeState.isDarkMode = enabled
        _state.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                appLocalDao.updateDarkMode(enabled)
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            val keepDark = _state.value.isDarkMode
            _state.update { AdminDashboardUiState(isLoading = false, isDarkMode = keepDark) }
            onLoggedOut()
        }
    }

    fun clearMessages() = _state.update { it.copy(errorMessage = null, infoMessage = null) }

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

    private data class LoadedAdminBundle(
        val adminName: String,
        val adminEmail: String,
        val isDarkMode: Boolean,
        val applications: List<AdminTechnicianApplication>,
        val orders: List<ServiceOrder>,
        val pendingProfileChangesCount: Int,
        val newReportsCount: Int
    )
}
