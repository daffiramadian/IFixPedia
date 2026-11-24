package com.ifixpedia.app.feature.admin.presentation

import android.app.Activity
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.ifixpedia.app.core.notification.extractChatIdToOpen
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.map.presentation.MapLibreSurface
import com.ifixpedia.app.feature.map.presentation.MapPoint
import com.ifixpedia.app.feature.service_order.domain.model.AdminTechnicianApplication
import com.ifixpedia.app.feature.service_order.domain.model.ProfileChangeRequestItem
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.ServiceReportItem
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.domain.model.profileChangeStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.profileFieldDisplayName
import com.ifixpedia.app.feature.service_order.domain.model.reportStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.verificationStatusLabel
import com.ifixpedia.app.feature.service_order.presentation.CategoryBadge
import com.ifixpedia.app.feature.service_order.presentation.NotificationBellButton
import com.ifixpedia.app.feature.service_order.presentation.NotificationsSheetDialog
import com.ifixpedia.app.feature.service_order.presentation.OrderStatusBadge
import com.ifixpedia.app.feature.service_order.presentation.ServiceProgressTimelineCard
import com.ifixpedia.app.feature.service_order.presentation.StatusColors
import com.ifixpedia.app.feature.service_order.presentation.formatEstimatedRange
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.ErrorContainer
import com.ifixpedia.app.ui.theme.ErrorRed
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.OnErrorContainer
import com.ifixpedia.app.ui.theme.OnOrangeContainer
import com.ifixpedia.app.ui.theme.OnSuccessContainer
import com.ifixpedia.app.ui.theme.OrangeContainer
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SuccessContainer
import com.ifixpedia.app.ui.theme.SuccessGreen
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted
import java.util.Locale

private enum class DecisionDialogKind {
    APPROVE,
    NEEDS_REVISION,
    REJECT,
    SUSPEND,
    REACTIVATE
}

@Composable
private fun AdminSystemBars() {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BackgroundLight.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !AppThemeState.isDarkMode
        }
    }
}

@Composable
fun AdminMainScreen(
    onOpenChat: (String) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    AdminSystemBars()
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeDialog by remember { mutableStateOf<DecisionDialogKind?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val isInSubView = state.verificationResultMeta != null ||
        state.selectedApplication != null ||
        state.selectedOrder != null ||
        state.selectedReport != null ||
        state.selectedProfileChange != null

    BackHandler(enabled = isInSubView || selectedTab != 0) {
        when {
            state.verificationResultMeta != null -> viewModel.dismissVerificationResult()
            state.showDocumentsSubView -> viewModel.closeDocumentsAndLocation()
            state.selectedApplicationId != null -> viewModel.closeApplicationDetail()
            state.selectedOrderId != null -> viewModel.closeOrderDetail()
            state.selectedReportId != null -> viewModel.closeReportDetail()
            state.selectedProfileChangeId != null -> viewModel.closeProfileChangeDetail()
            selectedTab != 0 -> selectedTab = 0
        }
    }

    LaunchedEffect(state.infoMessage, state.errorMessage) {
        val message = state.infoMessage ?: state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessages()
    }

    Scaffold(
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AdminTopBar(
                title = when {
                    state.verificationResultMeta != null -> "Hasil Verifikasi"
                    state.showDocumentsSubView -> "Dokumen & Lokasi"
                    state.selectedApplication != null -> "Detail Verifikasi Mitra"
                    state.selectedOrder != null -> "Detail Monitoring Servis"
                    state.selectedReport != null -> "Detail Laporan"
                    state.selectedProfileChange != null -> "Detail Perubahan Profil"
                    selectedTab == 1 -> "Verifikasi Mitra"
                    selectedTab == 2 -> "Monitoring Servis"
                    selectedTab == 3 -> "Laporan & Moderasi"
                    else -> "Dashboard Admin"
                },
                showBack = isInSubView,
                state = state,
                onBack = {
                    when {
                        state.verificationResultMeta != null -> viewModel.dismissVerificationResult()
                        state.showDocumentsSubView -> viewModel.closeDocumentsAndLocation()
                        state.selectedApplicationId != null -> viewModel.closeApplicationDetail()
                        state.selectedOrderId != null -> viewModel.closeOrderDetail()
                        state.selectedReportId != null -> viewModel.closeReportDetail()
                        state.selectedProfileChangeId != null -> viewModel.closeProfileChangeDetail()
                    }
                },
                onRefresh = viewModel::refresh,
                onOpenNotifications = { showNotificationsDialog = true },
                onOpenProfileChanges = {
                    viewModel.setModerationSegment(1)
                    selectedTab = 3
                },
                onToggleDarkMode = viewModel::toggleDarkMode,
                onLogout = { viewModel.logout(onLoggedOut) }
            )
        },
        bottomBar = {
            if (!isInSubView) {
                AdminBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
            }
        }
    ) { padding ->
        if (state.isLoading && state.applications.isEmpty() && state.orders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
            return@Scaffold
        }

        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)

        when (selectedTab) {
            0 -> AdminHomeTab(
                state = state,
                modifier = contentModifier,
                onOpenPendingVerifications = {
                    viewModel.setVerificationFilter(VerificationStatus.PENDING)
                    selectedTab = 1
                },
                onOpenApplication = { appId ->
                    viewModel.openApplicationDetail(appId)
                    selectedTab = 1
                },
                onOpenMonitoringActive = {
                    viewModel.setMonitoringFilter("ACTIVE")
                    selectedTab = 2
                },
                onOpenProfileChangesTab = {
                    viewModel.setModerationSegment(1)
                    selectedTab = 3
                },
                onOpenReportsTab = {
                    viewModel.setModerationSegment(0)
                    selectedTab = 3
                }
            )
            1 -> AdminVerificationTab(
                state = state,
                modifier = contentModifier,
                profilePhotoUrl = viewModel::profilePhotoUrl,
                onFilterChange = viewModel::setVerificationFilter,
                onQueryChange = viewModel::setVerificationSearchQuery,
                onOpenApplication = viewModel::openApplicationDetail,
                onOpenDocuments = viewModel::openDocumentsAndLocation,
                onReloadDocuments = viewModel::loadPrivateDocuments,
                onSaveLocation = viewModel::savePartnerLocation,
                onOpenDecisionDialog = { kind -> activeDialog = kind },
                onDismissResult = viewModel::dismissVerificationResult
            )
            2 -> AdminMonitoringTab(
                state = state,
                modifier = contentModifier,
                onFilterChange = viewModel::setMonitoringFilter,
                onQueryChange = viewModel::setMonitoringSearchQuery,
                onOpenOrder = viewModel::openOrderDetail,
                onOpenChat = onOpenChat
            )
            else -> AdminModerationTab(
                state = state,
                modifier = contentModifier,
                onSelectSegment = viewModel::setModerationSegment,
                onReportFilterChange = viewModel::setReportStatusFilter,
                onProfileChangeFilterChange = viewModel::setProfileChangeStatusFilter,
                onOpenReport = viewModel::openReportDetail,
                onOpenProfileChange = viewModel::openProfileChangeDetail,
                onModerateReport = viewModel::moderateReport,
                onReviewProfileChange = viewModel::reviewProfileChange
            )
        }
    }

    if (showNotificationsDialog) {
        NotificationsSheetDialog(
            notifications = state.notifications,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onOpenNotification = { item ->
                extractChatIdToOpen(item)?.let { chatId ->
                    showNotificationsDialog = false
                    onOpenChat(chatId)
                }
            },
            onDismiss = { showNotificationsDialog = false }
        )
    }

    val selectedApp = state.selectedApplication
    if (activeDialog != null && selectedApp != null) {
        AdminDecisionDialog(
            kind = activeDialog!!,
            app = selectedApp,
            isBusy = state.isActionBusy,
            onDismiss = { activeDialog = null },
            onConfirm = { reason ->
                val status = when (activeDialog!!) {
                    DecisionDialogKind.APPROVE, DecisionDialogKind.REACTIVATE -> VerificationStatus.ACTIVE
                    DecisionDialogKind.NEEDS_REVISION -> VerificationStatus.NEEDS_REVISION
                    DecisionDialogKind.REJECT -> VerificationStatus.REJECTED
                    DecisionDialogKind.SUSPEND -> VerificationStatus.SUSPENDED
                }
                activeDialog = null
                viewModel.submitDecision(status, reason)
            }
        )
    }
}

@Composable
private fun AdminTopBar(
    title: String,
    showBack: Boolean,
    state: AdminDashboardUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfileChanges: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(color = SurfaceWhite, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = PrimaryOrange)
                }
                Spacer(Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ADMIN · IFIXPEDIA",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = title,
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            NotificationBellButton(
                unreadCount = state.unreadNotificationsCount,
                onClick = onOpenNotifications
            )
            IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = BrandNavy)
            }
            if (!showBack) {
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu admin", tint = BrandNavy)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(SurfaceWhite)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(state.adminName, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(state.adminEmail, color = TextMuted, fontFamily = InterFontFamily, fontSize = 11.sp)
                        }
                        HorizontalDivider(color = BorderColor)
                        DropdownMenuItem(
                            text = { Text("Permintaan Perubahan Profil", color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp) },
                            onClick = {
                                menuExpanded = false
                                onOpenProfileChanges()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Notifikasi", color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp) },
                            onClick = {
                                menuExpanded = false
                                onOpenNotifications()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Mode Gelap", color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp)
                                    Switch(
                                        checked = state.isDarkMode,
                                        onCheckedChange = onToggleDarkMode,
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryOrange)
                                    )
                                }
                            },
                            onClick = { onToggleDarkMode(!state.isDarkMode) }
                        )
                        HorizontalDivider(color = BorderColor)
                        DropdownMenuItem(
                            text = { Text("Keluar", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
                            onClick = {
                                menuExpanded = false
                                onLogout()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBottomBar(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val items = listOf(
        Triple(0, "Beranda", Icons.Default.Home),
        Triple(1, "Verifikasi", Icons.Default.VerifiedUser),
        Triple(2, "Monitoring", Icons.Outlined.ListAlt),
        Triple(3, "Laporan", Icons.Default.Flag)
    )
    Surface(color = SurfaceWhite, shadowElevation = 8.dp) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(color = BorderColor)
            Row(modifier = Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
                items.forEach { (tabIndex, label, icon) ->
                    val active = selectedTab == tabIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectTab(tabIndex) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(icon, contentDescription = label, tint = if (active) PrimaryOrange else TextMuted, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = label,
                            color = if (active) PrimaryOrangeDark else TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminHomeTab(
    state: AdminDashboardUiState,
    modifier: Modifier = Modifier,
    onOpenPendingVerifications: () -> Unit,
    onOpenApplication: (String) -> Unit,
    onOpenMonitoringActive: () -> Unit,
    onOpenProfileChangesTab: () -> Unit,
    onOpenReportsTab: () -> Unit
) {
    val counts = state.counts
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Halo, Admin!", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text("Kelola aktivitas iFixPedia.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AdminKpiCard(
                count = counts.pendingTechniciansCount,
                label = "Mitra Menunggu Verifikasi",
                icon = Icons.Default.VerifiedUser,
                onClick = onOpenPendingVerifications,
                modifier = Modifier.weight(1f)
            )
            AdminKpiCard(
                count = counts.pendingProfileChangesCount,
                label = "Perubahan Profil",
                icon = Icons.Outlined.ListAlt,
                onClick = onOpenProfileChangesTab,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AdminKpiCard(
                count = counts.activeServicesCount,
                label = "Servis Aktif",
                icon = Icons.Default.Build,
                onClick = onOpenMonitoringActive,
                modifier = Modifier.weight(1f)
            )
            AdminKpiCard(
                count = counts.newReportsCount,
                label = "Laporan Baru",
                icon = Icons.Default.Flag,
                onClick = onOpenReportsTab,
                modifier = Modifier.weight(1f)
            )
        }

        val latest = state.latestPendingApplication
        AdminCard(
            onClick = if (latest != null) ({ onOpenApplication(latest.id) }) else onOpenPendingVerifications
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Pendaftaran terbaru", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (latest != null) {
                        Text("${latest.fullName} · ${latest.shopName}", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "${latest.specialization.ifBlank { "Teknisi" }} · ${formatOrderTimestamp(latest.createdAt).ifBlank { "Baru dikirim" }}",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp
                        )
                    } else {
                        Text("Tidak ada pendaftaran mitra yang menunggu tinjauan.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrimaryOrange)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onOpenPendingVerifications,
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("Verifikasi Mitra", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onOpenMonitoringActive,
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("Pantau Servis", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    count: Int,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(count.toString(), color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Icon(icon, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
            }
            Text(label, color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun AdminVerificationTab(
    state: AdminDashboardUiState,
    modifier: Modifier = Modifier,
    profilePhotoUrl: (String) -> String?,
    onFilterChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenApplication: (String) -> Unit,
    onOpenDocuments: () -> Unit,
    onReloadDocuments: () -> Unit,
    onSaveLocation: (String, Double, Double) -> Unit,
    onOpenDecisionDialog: (DecisionDialogKind) -> Unit,
    onDismissResult: () -> Unit
) {
    val resultMeta = state.verificationResultMeta
    if (resultMeta != null) {
        AdminVerificationResultView(meta = resultMeta, modifier = modifier, onBackToList = onDismissResult)
        return
    }

    val selectedApp = state.selectedApplication
    if (selectedApp != null && state.showDocumentsSubView) {
        AdminDocumentsAndLocationView(
            app = selectedApp,
            state = state,
            modifier = modifier,
            onReloadDocuments = onReloadDocuments,
            onSaveLocation = onSaveLocation,
            onOpenDecisionDialog = onOpenDecisionDialog
        )
        return
    }

    if (selectedApp != null) {
        AdminVerificationDetailView(
            app = selectedApp,
            photoUrl = profilePhotoUrl(selectedApp.photoPath),
            isBusy = state.isActionBusy,
            modifier = modifier,
            onOpenDocuments = onOpenDocuments,
            onOpenDecisionDialog = onOpenDecisionDialog
        )
        return
    }

    val filterOptions = listOf(
        "ALL" to "Semua",
        VerificationStatus.PENDING to "Menunggu",
        VerificationStatus.NEEDS_REVISION to "Perlu Perbaikan",
        VerificationStatus.ACTIVE to "Disetujui",
        VerificationStatus.REJECTED to "Ditolak",
        VerificationStatus.SUSPENDED to "Dinonaktifkan"
    )
    val filtered = state.filteredApplications

    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchField(
                value = state.verificationSearchQuery,
                onValueChange = onQueryChange,
                placeholder = "Cari nama atau bengkel"
            )
            FilterPillRow(options = filterOptions, selectedKey = state.verificationFilter, onSelect = onFilterChange)
            Text(
                text = "${filtered.size} pengajuan ditampilkan · ${state.counts.pendingTechniciansCount} menunggu tinjauan manual",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 11.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                AdminCard {
                    Text("Tidak ada pengajuan teknisi pada filter ini.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
                }
            } else {
                filtered.forEach { app ->
                    AdminCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBox(photoUrl = profilePhotoUrl(app.photoPath), fallbackName = app.fullName, sizeDp = 44)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.fullName.ifBlank { app.shopName }, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(app.shopName, color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
                            }
                            VerificationStatusBadge(app.verificationStatus)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (app.specialization.isNotBlank()) CategoryBadge(app.specialization)
                            Text(
                                text = "Diajukan ${formatOrderTimestamp(app.createdAt).ifBlank { app.referenceCode }}",
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenApplication(app.id) },
                            border = BorderStroke(1.dp, BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("Lihat Detail", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AdminVerificationDetailView(
    app: AdminTechnicianApplication,
    photoUrl: String?,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
    onOpenDocuments: () -> Unit,
    onOpenDecisionDialog: (DecisionDialogKind) -> Unit
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VerificationStatusBadge(app.verificationStatus)
                Text(
                    "${app.referenceCode} · ${formatOrderTimestamp(app.createdAt).ifBlank { "-" }}",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp
                )
            }

            AdminCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarBox(photoUrl = photoUrl, fallbackName = app.fullName, sizeDp = 50)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.fullName.ifBlank { app.shopName }, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(app.shopName, color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
                    }
                }
                if (app.bio.isNotBlank()) {
                    Text(app.bio, color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp, lineHeight = 19.sp)
                }
                if (app.experienceLabel.isNotBlank()) {
                    AdminInfoRow("Pengalaman", app.experienceLabel)
                }
                if (app.serviceHours.isNotBlank()) {
                    AdminInfoRow("Jam layanan", app.serviceHours)
                }
                if (app.specialization.isNotBlank()) {
                    CategoryBadge("Spesialisasi · ${app.specialization}")
                }
            }

            AdminCard {
                Text("Identitas & kontak", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                AdminInfoRow("Nama lengkap", app.fullName)
                AdminInfoRow("Email", app.email)
                AdminInfoRow("Telepon", app.phone)
                AdminInfoRow("NIK KTP", app.ktpNumber.ifBlank { "Belum tersedia" })
                AdminInfoRow("Alamat bengkel", app.address.ifBlank { "-" })
            }

            if (!app.rejectionReason.isNullOrBlank()) {
                AdminNoticeBanner("Catatan sebelumnya: ${app.rejectionReason}", isWarning = true)
            }

            AdminCard(onClick = onOpenDocuments) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Periksa dokumen & lokasi", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("KTP, swafoto verifikasi, dan titik lokasi bengkel", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrimaryOrange)
                }
            }

            if (app.verificationStatus.equals(VerificationStatus.PENDING, ignoreCase = true)) {
                AdminNoticeBanner("Tinjau dokumen dan lokasi sebelum mengambil keputusan verifikasi.")
            }
        }

        AdminVerificationActionFooter(
            app = app,
            isBusy = isBusy,
            onOpenDecisionDialog = onOpenDecisionDialog
        )
    }
}

@Composable
private fun AdminDocumentsAndLocationView(
    app: AdminTechnicianApplication,
    state: AdminDashboardUiState,
    modifier: Modifier = Modifier,
    onReloadDocuments: () -> Unit,
    onSaveLocation: (String, Double, Double) -> Unit,
    onOpenDecisionDialog: (DecisionDialogKind) -> Unit
) {
    val ktpImage = remember(state.ktpBitmapBytes) {
        state.ktpBitmapBytes?.let { bytes -> BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
    }
    val selfieImage = remember(state.selfieBitmapBytes) {
        state.selfieBitmapBytes?.let { bytes -> BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
    }
    var zoomedImage by remember { mutableStateOf<Pair<String, ImageBitmap>?>(null) }
    var editedPoint by remember(app.id, app.latitude, app.longitude) {
        mutableStateOf(MapPoint(app.latitude, app.longitude))
    }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "${app.fullName} · ${app.referenceCode} (${verificationStatusLabel(app.verificationStatus)})",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )

            state.documentError?.let { err ->
                AdminNoticeBanner(err, isWarning = true)
            }

            AdminCard {
                Text("Dokumen identitas (KTP)", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                AdminInfoRow("NIK KTP", app.ktpNumber.ifBlank { "-" })
                PrivateDocumentBox(
                    bitmap = ktpImage,
                    isLoading = state.isLoadingDocuments,
                    emptyText = if (app.ktpPhotoPath.isBlank()) "KTP belum diunggah." else "Gagal menampilkan gambar KTP.",
                    heightDp = 180,
                    onClick = { ktpImage?.let { zoomedImage = "Foto KTP · ${app.fullName}" to it } }
                )
            }

            AdminCard {
                Text("Swafoto identitas", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                PrivateDocumentBox(
                    bitmap = selfieImage,
                    isLoading = state.isLoadingDocuments,
                    emptyText = if (app.selfiePath.isBlank()) "Swafoto belum diunggah." else "Gagal menampilkan swafoto.",
                    heightDp = 180,
                    onClick = { selfieImage?.let { zoomedImage = "Swafoto Verifikasi · ${app.fullName}" to it } }
                )
                OutlinedButton(
                    onClick = onReloadDocuments,
                    enabled = !state.isLoadingDocuments,
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text("Muat Ulang Dokumen", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }

            AdminCard {
                Text("Lokasi layanan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${app.shopName} · ${app.address.ifBlank { "-" }}", color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp)
                Text(
                    "Koordinat ${String.format(Locale.US, "%.5f, %.5f", editedPoint.latitude, editedPoint.longitude)}",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEAF0EB))
                ) {
                    MapLibreSurface(
                        modifier = Modifier.fillMaxSize(),
                        initialCenter = MapPoint(app.latitude, app.longitude),
                        technicians = emptyList(),
                        selectedTechnicianId = null,
                        clientLocation = null,
                        route = emptyList(),
                        cameraRequest = null,
                        selectableCenter = true,
                        onCenterSettled = { editedPoint = it }
                    )
                }
                OutlinedButton(
                    onClick = { onSaveLocation(app.id, editedPoint.latitude, editedPoint.longitude) },
                    enabled = !state.isSavingLocation,
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Text(
                        if (state.isSavingLocation) "Menyimpan lokasi..." else "Simpan Koreksi Titik Lokasi",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            AdminNoticeBanner("Bukti identitas hanya untuk tinjauan admin. Jangan bagikan atau tampilkan di profil publik.")
        }

        AdminVerificationActionFooter(
            app = app,
            isBusy = state.isActionBusy,
            onOpenDecisionDialog = onOpenDecisionDialog
        )
    }

    zoomedImage?.let { (label, bmp) ->
        Dialog(onDismissRequest = { zoomedImage = null }) {
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { zoomedImage = null }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextDark)
                        }
                    }
                    Image(
                        bitmap = bmp,
                        contentDescription = label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(360.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminVerificationResultView(
    meta: AdminVerificationResultMeta,
    modifier: Modifier = Modifier,
    onBackToList: () -> Unit
) {
    val isApproved = meta.decisionStatus == VerificationStatus.ACTIVE
    val isNegative = meta.decisionStatus == VerificationStatus.REJECTED || meta.decisionStatus == VerificationStatus.SUSPENDED
    val headline = when (meta.decisionStatus) {
        VerificationStatus.ACTIVE -> "Mitra berhasil disetujui"
        VerificationStatus.NEEDS_REVISION -> "Permintaan perbaikan dikirim"
        VerificationStatus.SUSPENDED -> "Mitra berhasil dinonaktifkan"
        else -> "Pendaftaran mitra ditolak"
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = when {
                isApproved -> SuccessGreen
                isNegative -> ErrorRed
                else -> PrimaryOrange
            },
            modifier = Modifier.size(38.dp)
        )
        Text(headline, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(
            "Peninjauan manual selesai dan keputusan untuk pengajuan ini telah disimpan ke database.",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )

        AdminCard {
            Text(meta.application.fullName, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(meta.application.shopName, color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
            VerificationStatusBadge(meta.decisionStatus)
            AdminInfoRow("Referensi", "${meta.application.referenceCode} · ${meta.application.specialization}")
            AdminInfoRow("Waktu keputusan", meta.decidedAtLabel)
            meta.reason?.let { AdminInfoRow("Catatan admin", it) }
        }

        AdminNoticeBanner(
            text = when (meta.decisionStatus) {
                VerificationStatus.ACTIVE ->
                    "Teknisi yang disetujui kini memenuhi syarat tampil pada peta pencarian klien dan menerima booking."
                VerificationStatus.SUSPENDED ->
                    "Mitra tidak lagi tampil di peta pencarian klien dan tidak dapat menerima pesanan baru sampai diaktifkan kembali."
                else ->
                    "Teknisi dapat melihat catatan Anda saat masuk ke aplikasi."
            },
            isWarning = isNegative
        )

        OutlinedButton(
            onClick = onBackToList,
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Kembali ke Verifikasi", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AdminVerificationActionFooter(
    app: AdminTechnicianApplication,
    isBusy: Boolean,
    onOpenDecisionDialog: (DecisionDialogKind) -> Unit
) {
    val reviewedLabel = formatOrderTimestamp(app.reviewedAt).takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
    when (app.verificationStatus.lowercase(Locale.US)) {
        VerificationStatus.PENDING -> AdminDecisionBar(isBusy = isBusy, onOpenDecisionDialog = onOpenDecisionDialog)
        VerificationStatus.ACTIVE -> {
            Surface(color = SurfaceWhite, shadowElevation = 6.dp, border = BorderStroke(1.dp, BorderColor)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Mitra terverifikasi aktif$reviewedLabel",
                        color = SuccessGreen,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    OutlinedButton(
                        onClick = { onOpenDecisionDialog(DecisionDialogKind.SUSPEND) },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, ErrorRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Nonaktifkan Mitra", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        VerificationStatus.SUSPENDED -> {
            Surface(color = SurfaceWhite, shadowElevation = 6.dp, border = BorderStroke(1.dp, BorderColor)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Akun mitra sedang dinonaktifkan$reviewedLabel",
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = { onOpenDecisionDialog(DecisionDialogKind.REACTIVATE) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("Aktifkan Kembali Mitra", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        VerificationStatus.NEEDS_REVISION -> {
            Surface(color = SurfaceWhite, shadowElevation = 6.dp, border = BorderStroke(1.dp, BorderColor)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Menunggu teknisi mengirim perbaikan pendaftaran$reviewedLabel.",
                        color = PrimaryOrangeDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
        else -> {
            Surface(color = SurfaceWhite, shadowElevation = 6.dp, border = BorderStroke(1.dp, BorderColor)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Pendaftaran telah ditolak$reviewedLabel.",
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminDecisionBar(
    isBusy: Boolean,
    onOpenDecisionDialog: (DecisionDialogKind) -> Unit
) {
    Surface(color = SurfaceWhite, shadowElevation = 6.dp, border = BorderStroke(1.dp, BorderColor)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onOpenDecisionDialog(DecisionDialogKind.APPROVE) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("Setujui Mitra", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onOpenDecisionDialog(DecisionDialogKind.NEEDS_REVISION) },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier.weight(1f).height(42.dp)
                ) {
                    Text("Minta Perbaikan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onOpenDecisionDialog(DecisionDialogKind.REJECT) },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier.weight(1f).height(42.dp)
                ) {
                    Text("Tolak Pendaftaran", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun AdminDecisionDialog(
    kind: DecisionDialogKind,
    app: AdminTechnicianApplication,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val title = when (kind) {
        DecisionDialogKind.APPROVE -> "Setujui mitra ini?"
        DecisionDialogKind.NEEDS_REVISION -> "Minta perbaikan data"
        DecisionDialogKind.REJECT -> "Tolak pendaftaran?"
        DecisionDialogKind.SUSPEND -> "Nonaktifkan mitra ini?"
        DecisionDialogKind.REACTIVATE -> "Aktifkan kembali mitra ini?"
    }
    val requiresReason = kind != DecisionDialogKind.APPROVE && kind != DecisionDialogKind.REACTIVATE

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = SurfaceWhite,
        title = { Text(title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${app.fullName} · ${app.shopName}",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                )
                when (kind) {
                    DecisionDialogKind.APPROVE -> {
                        Text(
                            "Setelah disetujui, mitra memenuhi syarat untuk tampil di peta pencarian klien dan menerima pesanan servis.",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    DecisionDialogKind.REACTIVATE -> {
                        Text(
                            "Mitra akan kembali tampil di peta pencarian klien dan dapat menerima pesanan servis.",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    else -> {
                        if (kind == DecisionDialogKind.SUSPEND) {
                            Text(
                                "Mitra tidak akan tampil di peta pencarian klien dan tidak dapat menerima pesanan baru sampai diaktifkan kembali.",
                                color = TextDark,
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                        val label = when (kind) {
                            DecisionDialogKind.NEEDS_REVISION -> "Alasan perbaikan *"
                            DecisionDialogKind.SUSPEND -> "Alasan penonaktifan *"
                            else -> "Alasan penolakan *"
                        }
                        OutlinedTextField(
                            value = reason,
                            onValueChange = {
                                reason = it
                                localError = null
                            },
                            label = { Text(label) },
                            placeholder = { Text("Jelaskan alasan dengan jelas (minimal 5 karakter)") },
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        localError?.let { Text(it, color = ErrorRed, fontFamily = InterFontFamily, fontSize = 12.sp) }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (kind == DecisionDialogKind.REJECT || kind == DecisionDialogKind.SUSPEND) {
                        ErrorRed
                    } else {
                        PrimaryOrange
                    }
                ),
                onClick = {
                    if (!requiresReason) {
                        onConfirm(null)
                    } else if (reason.trim().length < 5) {
                        localError = "Alasan wajib diisi minimal 5 karakter."
                    } else {
                        onConfirm(reason.trim())
                    }
                }
            ) {
                Text(
                    text = when (kind) {
                        DecisionDialogKind.APPROVE -> "Ya, Setujui Mitra"
                        DecisionDialogKind.NEEDS_REVISION -> "Kirim Permintaan"
                        DecisionDialogKind.REJECT -> "Tolak Pendaftaran"
                        DecisionDialogKind.SUSPEND -> "Nonaktifkan Mitra"
                        DecisionDialogKind.REACTIVATE -> "Ya, Aktifkan Mitra"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Batal", color = TextMuted)
            }
        }
    )
}

@Composable
private fun AdminMonitoringTab(
    state: AdminDashboardUiState,
    modifier: Modifier = Modifier,
    onFilterChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenOrder: (String) -> Unit,
    onOpenChat: (String) -> Unit
) {
    val selectedOrder = state.selectedOrder
    if (selectedOrder != null) {
        AdminOrderDetailView(
            order = selectedOrder,
            modifier = modifier,
            onOpenChat = onOpenChat
        )
        return
    }

    val filterOptions = listOf(
        "ALL" to "Semua",
        "WAITING" to "Menunggu",
        "ACTIVE" to "Berlangsung",
        "COMPLETED" to "Selesai",
        "CANCELLED" to "Dibatalkan"
    )
    val filtered = state.filteredOrders

    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchField(
                value = state.monitoringSearchQuery,
                onValueChange = onQueryChange,
                placeholder = "Cari ID booking, klien, atau teknisi"
            )
            FilterPillRow(options = filterOptions, selectedKey = state.monitoringFilter, onSelect = onFilterChange)
            Text(
                text = "Pemantauan aktivitas · hanya baca (${filtered.size} servis)",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 11.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                AdminCard {
                    Text("Belum ada data servis pada filter ini.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
                }
            } else {
                filtered.forEach { order ->
                    AdminCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(order.orderCode, color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            OrderStatusBadge(order.status)
                        }
                        Text(
                            text = "${order.categoryLabel} · ${order.description}",
                            color = BrandNavy,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Klien: ${order.clientName} · Teknisi: ${order.technicianName}",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${order.shopName} · ${formatOrderTimestamp(order.createdAt).ifBlank { "-" }}",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        )
                        val priceLabel = order.finalPrice?.let(::formatOrderRupiah) ?: formatEstimatedRange(order)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (order.finalPrice != null) "Harga disepakati" else "Estimasi awal",
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = priceLabel,
                                color = if (order.finalPrice != null) SuccessGreen else BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenOrder(order.id) },
                            border = BorderStroke(1.dp, BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("Lihat Detail Servis", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AdminOrderDetailView(
    order: ServiceOrder,
    modifier: Modifier = Modifier,
    onOpenChat: (String) -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(order.orderCode, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                CategoryBadge(order.categoryLabel)
                Spacer(Modifier.weight(1f))
                OrderStatusBadge(order.status)
            }
            Text(order.description, color = TextDark, fontFamily = InterFontFamily, fontSize = 14.sp, lineHeight = 20.sp)
            AdminInfoRow("Klien", order.clientName)
            AdminInfoRow("Teknisi & bengkel", "${order.technicianName} · ${order.shopName}")
            AdminInfoRow("Waktu booking", formatOrderTimestamp(order.createdAt).ifBlank { "-" })
        }

        AdminCard {
            Text("Estimasi & kesepakatan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            AdminInfoRow("Estimasi awal AI", formatEstimatedRange(order))
            AdminInfoRow(
                "Harga disepakati",
                order.finalPrice?.let(::formatOrderRupiah) ?: "Belum disepakati"
            )
            order.completionNote?.takeIf { it.isNotBlank() }?.let { note ->
                AdminInfoRow("Catatan teknisi", note)
            }
            order.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
                AdminInfoRow("Alasan penolakan/batal", reason)
            }
        }

        ServiceProgressTimelineCard(order = order)

        AdminNoticeBanner(
            "Admin hanya memantau progres servis secara baca-saja dan tidak mengubah status atau transaksi secara langsung."
        )

        if (order.isChatActive) {
            OutlinedButton(
                onClick = { onOpenChat(order.id) },
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("Pantau Ruang Chat", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AdminModerationTab(
    state: AdminDashboardUiState,
    modifier: Modifier = Modifier,
    onSelectSegment: (Int) -> Unit,
    onReportFilterChange: (String) -> Unit,
    onProfileChangeFilterChange: (String) -> Unit,
    onOpenReport: (String) -> Unit,
    onOpenProfileChange: (String) -> Unit,
    onModerateReport: (reportId: String, newStatus: String, adminNote: String?) -> Unit,
    onReviewProfileChange: (requestId: String, decision: String, reason: String?) -> Unit
) {
    val selectedReport = state.selectedReport
    if (selectedReport != null) {
        AdminReportDetailView(
            report = selectedReport,
            isBusy = state.isActionBusy,
            modifier = modifier,
            onModerateReport = onModerateReport
        )
        return
    }

    val selectedChange = state.selectedProfileChange
    if (selectedChange != null) {
        AdminProfileChangeDetailView(
            request = selectedChange,
            isBusy = state.isActionBusy,
            modifier = modifier,
            onReviewProfileChange = onReviewProfileChange
        )
        return
    }

    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceWhite)
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    0 to "Laporan Pengguna (${state.counts.newReportsCount})",
                    1 to "Perubahan Profil (${state.counts.pendingProfileChangesCount})"
                ).forEach { (index, label) ->
                    val active = state.moderationTabSegment == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) PrimaryOrangeLight else Color.Transparent)
                            .clickable { onSelectSegment(index) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) PrimaryOrangeDark else TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (state.moderationTabSegment == 0) {
                FilterPillRow(
                    options = listOf(
                        "ALL" to "Semua",
                        "new" to "Baru",
                        "in_review" to "Dalam Peninjauan",
                        "resolved" to "Selesai",
                        "rejected" to "Ditolak"
                    ),
                    selectedKey = state.reportStatusFilter,
                    onSelect = onReportFilterChange
                )
            } else {
                FilterPillRow(
                    options = listOf(
                        "ALL" to "Semua",
                        "pending" to "Menunggu",
                        "approved" to "Disetujui",
                        "rejected" to "Ditolak"
                    ),
                    selectedKey = state.profileChangeStatusFilter,
                    onSelect = onProfileChangeFilterChange
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.moderationTabSegment == 0) {
                val filtered = state.filteredReports
                if (filtered.isEmpty()) {
                    AdminCard {
                        Text("Belum ada laporan pengguna pada filter ini.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
                    }
                } else {
                    filtered.forEach { report ->
                        AdminCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(report.reportCode, color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                ModerationStatusPill(
                                    label = reportStatusLabel(report.status),
                                    statusKey = report.status
                                )
                            }
                            Text(report.title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Pelapor: ${report.reporterName}", color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp)
                            Text(
                                text = "${report.orderCode}${if (report.partnerSummary.isNotBlank()) " · ${report.partnerSummary}" else ""} · ${formatOrderTimestamp(report.createdAt).ifBlank { "-" }}",
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp
                            )
                            OutlinedButton(
                                onClick = { onOpenReport(report.id) },
                                border = BorderStroke(1.dp, BorderColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(40.dp)
                            ) {
                                Text("Tinjau Laporan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                val filtered = state.filteredProfileChanges
                if (filtered.isEmpty()) {
                    AdminCard {
                        Text("Belum ada pengajuan perubahan profil pada filter ini.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
                    }
                } else {
                    filtered.forEach { req ->
                        AdminCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(req.referenceCode, color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                ModerationStatusPill(
                                    label = profileChangeStatusLabel(req.status),
                                    statusKey = req.status
                                )
                            }
                            Text("${req.technicianName.ifBlank { req.shopName }} · ${req.shopName}", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(req.changeSummary, color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp)
                            Text("Diajukan ${formatOrderTimestamp(req.createdAt).ifBlank { "-" }}", color = TextMuted, fontFamily = InterFontFamily, fontSize = 11.sp)
                            OutlinedButton(
                                onClick = { onOpenProfileChange(req.id) },
                                border = BorderStroke(1.dp, BorderColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(40.dp)
                            ) {
                                Text("Periksa Perubahan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AdminReportDetailView(
    report: ServiceReportItem,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
    onModerateReport: (reportId: String, newStatus: String, adminNote: String?) -> Unit
) {
    var noteInput by remember(report.id, report.adminNote) { mutableStateOf(report.adminNote.orEmpty()) }
    var rejectDialogOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(report.reportCode, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                ModerationStatusPill(reportStatusLabel(report.status), report.status)
            }
            Text(report.title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(report.description, color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp, lineHeight = 19.sp)
            HorizontalDivider(color = BorderColor)
            AdminInfoRow("Pelapor", report.reporterName)
            AdminInfoRow("Pesanan terkait", "${report.orderCode}${if (report.partnerSummary.isNotBlank()) " · ${report.partnerSummary}" else ""}")
            AdminInfoRow("Waktu masuk", formatOrderTimestamp(report.createdAt).ifBlank { "-" })
        }

        report.reportedMessageExcerpt?.takeIf { it.isNotBlank() }?.let { excerpt ->
            AdminCard {
                Text("Kutipan komunikasi dilaporkan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("\"$excerpt\"", color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }

        AdminCard {
            Text("Catatan administratif", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                placeholder = { Text("Tulis catatan pemeriksaan atau penyelesaian (minimal 5 karakter untuk selesai/tolak)") },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (report.status == "new") {
            Button(
                onClick = { onModerateReport(report.id, "in_review", noteInput.ifBlank { null }) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("Tandai Dalam Peninjauan", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }

        if (report.status in setOf("new", "in_review")) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onModerateReport(report.id, "resolved", noteInput) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text("Selesaikan Laporan", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { rejectDialogOpen = true },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text("Tolak Laporan", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }

    if (rejectDialogOpen) {
        var rejectReason by remember { mutableStateOf(noteInput) }
        AlertDialog(
            onDismissRequest = { rejectDialogOpen = false },
            containerColor = SurfaceWhite,
            title = { Text("Tolak laporan ini?", color = BrandNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Berikan alasan penolakan yang jelas untuk pelapor.", color = TextMuted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Alasan penolakan *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        rejectDialogOpen = false
                        onModerateReport(report.id, "rejected", rejectReason)
                    }
                ) {
                    Text("Tolak Laporan", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectDialogOpen = false }) { Text("Batal", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun AdminProfileChangeDetailView(
    request: ProfileChangeRequestItem,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
    onReviewProfileChange: (requestId: String, decision: String, reason: String?) -> Unit
) {
    var rejectDialogOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(request.referenceCode, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                ModerationStatusPill(profileChangeStatusLabel(request.status), request.status)
            }
            Text("${request.technicianName.ifBlank { request.shopName }} · ${request.shopName}", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(request.changeSummary, color = TextDark, fontFamily = InterFontFamily, fontSize = 13.sp)
            Text("Diajukan ${formatOrderTimestamp(request.createdAt).ifBlank { "-" }}", color = TextMuted, fontFamily = InterFontFamily, fontSize = 11.sp)
        }

        request.newValues.forEach { (key, newVal) ->
            val oldVal = request.oldValues[key].orEmpty().ifBlank { "-" }
            AdminCard {
                Text(profileFieldDisplayName(key), color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                AdminInfoRow("Data saat ini", oldVal)
                AdminInfoRow("Diajukan baru", newVal.ifBlank { "-" })
            }
        }

        request.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
            AdminNoticeBanner("Alasan penolakan: $reason", isWarning = true)
        }

        if (request.status.equals("pending", ignoreCase = true)) {
            AdminNoticeBanner("Menyetujui perubahan akan langsung memperbarui profil publik mitra pada database.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onReviewProfileChange(request.id, "approved", null) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("Setujui Perubahan", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { rejectDialogOpen = true },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("Tolak Perubahan", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }

    if (rejectDialogOpen) {
        var rejectReason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejectDialogOpen = false },
            containerColor = SurfaceWhite,
            title = { Text("Tolak perubahan profil?", color = BrandNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Profil publik teknisi tetap memakai data lama hingga pengajuan disetujui.", color = TextMuted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Alasan penolakan *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        rejectDialogOpen = false
                        onReviewProfileChange(request.id, "rejected", rejectReason)
                    }
                ) {
                    Text("Tolak Perubahan", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectDialogOpen = false }) { Text("Batal", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun ModerationStatusPill(label: String, statusKey: String) {
    val dark = AppThemeState.isDarkMode
    val colors = when (statusKey.lowercase(Locale.US)) {
        "approved", "resolved" -> StatusColors(
            container = if (dark) Color(0xFF143322) else SuccessContainer,
            content = if (dark) Color(0xFF4ADE80) else OnSuccessContainer
        )
        "rejected" -> StatusColors(
            container = if (dark) Color(0xFF3B1818) else ErrorContainer,
            content = if (dark) Color(0xFFF87171) else OnErrorContainer
        )
        else -> StatusColors(
            container = if (dark) PrimaryOrangeLight else OrangeContainer,
            content = if (dark) PrimaryOrangeDark else OnOrangeContainer
        )
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.container)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = colors.content,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun VerificationStatusBadge(status: String) {
    val dark = AppThemeState.isDarkMode
    val colors = when (status.lowercase(Locale.US)) {
        VerificationStatus.ACTIVE -> StatusColors(
            container = if (dark) Color(0xFF143322) else SuccessContainer,
            content = if (dark) Color(0xFF4ADE80) else OnSuccessContainer
        )
        VerificationStatus.REJECTED, VerificationStatus.SUSPENDED -> StatusColors(
            container = if (dark) Color(0xFF3B1818) else ErrorContainer,
            content = if (dark) Color(0xFFF87171) else OnErrorContainer
        )
        else -> StatusColors(
            container = if (dark) PrimaryOrangeLight else OrangeContainer,
            content = if (dark) PrimaryOrangeDark else OnOrangeContainer
        )
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.container)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = verificationStatusLabel(status),
            color = colors.content,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun AvatarBox(photoUrl: String?, fallbackName: String, sizeDp: Int) {
    val initials = fallbackName.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifBlank { "M" }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(PrimaryOrangeLight)
            .border(1.dp, BorderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = fallbackName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun PrivateDocumentBox(
    bitmap: ImageBitmap?,
    isLoading: Boolean,
    emptyText: String,
    heightDp: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(BackgroundLight)
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = bitmap != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> CircularProgressIndicator(color = PrimaryOrange, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
            bitmap != null -> Image(bitmap = bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else -> Text(emptyText, color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp)) },
        placeholder = { Text(placeholder, color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryOrange,
            unfocusedBorderColor = BorderColor,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FilterPillRow(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label) ->
            val selected = selectedKey.equals(key, ignoreCase = true)
            Surface(
                color = if (selected) PrimaryOrangeLight else SurfaceWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (selected) PrimaryOrange else BorderColor),
                modifier = Modifier.clickable { onSelect(key) }
            ) {
                Text(
                    text = label,
                    color = if (selected) PrimaryOrangeDark else TextDark,
                    fontFamily = InterFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val mod = if (onClick != null) Modifier.fillMaxWidth().clickable(onClick = onClick) else Modifier.fillMaxWidth()
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = mod
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun AdminInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp, modifier = Modifier.weight(0.9f))
        Text(value.ifBlank { "-" }, color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.weight(1.4f))
    }
}

@Composable
private fun AdminNoticeBanner(text: String, isWarning: Boolean = false) {
    Surface(
        color = if (isWarning) ErrorContainer else PrimaryOrangeLight,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isWarning) ErrorRed.copy(alpha = 0.35f) else PrimaryOrange.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = if (isWarning) OnErrorContainer else PrimaryOrangeDark,
                modifier = Modifier.size(16.dp).padding(top = 1.dp)
            )
            Text(
                text = text,
                color = if (isWarning) OnErrorContainer else TextDark,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
