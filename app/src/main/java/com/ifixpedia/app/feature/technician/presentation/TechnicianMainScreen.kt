package com.ifixpedia.app.feature.technician.presentation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.ifixpedia.app.R
import com.ifixpedia.app.core.notification.extractChatIdToOpen
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.service_order.domain.model.ProfileChangeRequestItem
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianOwnProfile
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.domain.model.formatSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.parseSpecializationSelection
import com.ifixpedia.app.feature.service_order.domain.model.profileChangeStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.profileFieldDisplayName
import com.ifixpedia.app.feature.service_order.presentation.CategoryBadge
import com.ifixpedia.app.feature.service_order.presentation.NotificationBellButton
import com.ifixpedia.app.feature.service_order.presentation.NotificationsSheetDialog
import com.ifixpedia.app.feature.service_order.presentation.OrderStatusBadge
import com.ifixpedia.app.feature.service_order.presentation.formatEstimatedRange
import com.ifixpedia.app.feature.map.presentation.CameraRequest
import com.ifixpedia.app.feature.map.presentation.MapLibreSurface
import com.ifixpedia.app.feature.map.presentation.MapPoint
import com.ifixpedia.app.feature.map.presentation.requestDeviceLocation
import com.ifixpedia.app.feature.map.presentation.reverseGeocodePoint
import androidx.compose.material3.FilterChip
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.ErrorRed
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SuccessGreen
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun TechnicianSystemBars() {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BackgroundLight.toArgb()
            window.navigationBarColor = SurfaceWhite.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !AppThemeState.isDarkMode
                isAppearanceLightNavigationBars = !AppThemeState.isDarkMode
            }
        }
    }
}

@Composable
fun TechnicianMainScreen(
    onOpenOrderDetail: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: TechnicianDashboardViewModel = hiltViewModel()
) {
    TechnicianSystemBars()
    val state by viewModel.state.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var rejectTargetOrderId by remember { mutableStateOf<String?>(null) }
    var rejectReasonInput by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showProfileChangeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val headerTitle = when (selectedTab) {
        0 -> state.profile?.shopName?.ifBlank { "Beranda Teknisi" } ?: "Beranda Teknisi"
        1 -> "Pesanan Masuk"
        2 -> "Servis Berlangsung"
        else -> "Profil Teknisi"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedTab == 0) {
                    Icon(
                        painter = painterResource(R.drawable.section02_wrench_header_icon),
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.section00_arrow_back),
                        contentDescription = "Kembali ke Beranda",
                        tint = PrimaryOrange,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { selectedTab = 0 }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Text(
                        text = "MITRA TEKNISI · IFIXPEDIA",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp
                    )
                    Text(
                        text = headerTitle,
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                NotificationBellButton(
                    unreadCount = state.unreadNotificationsCount,
                    onClick = { showNotificationsDialog = true }
                )

                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang",
                        tint = TextMuted
                    )
                }
            }
            HorizontalDivider(color = BorderColor, thickness = 1.dp)
        }

        // Main Content
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isLoading && state.profile == null && state.orders.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryOrange)
                    }
                }
                selectedTab == 0 -> TechnicianHomeTab(
                    state = state,
                    onOpenTab = { selectedTab = it },
                    onOpenOrderDetail = onOpenOrderDetail
                )
                selectedTab == 1 -> TechnicianIncomingTab(
                    orders = state.pendingOrders,
                    isBusy = state.isActionBusy,
                    error = state.error,
                    infoMessage = state.infoMessage,
                    onOpenDetail = onOpenOrderDetail,
                    onAccept = { orderId ->
                        viewModel.acceptOrder(orderId) { onOpenChat(it) }
                    },
                    onRequestReject = { orderId ->
                        rejectTargetOrderId = orderId
                        rejectReasonInput = ""
                    }
                )
                selectedTab == 2 -> TechnicianActiveServicesTab(
                    orders = state.allServiceOrders,
                    error = state.error,
                    onOpenDetail = onOpenOrderDetail
                )
                else -> TechnicianProfileTab(
                    profile = state.profile,
                    latestProfileChange = state.latestProfileChangeRequest,
                    hasPendingChange = state.hasPendingProfileChange,
                    error = state.error,
                    infoMessage = state.infoMessage,
                    isDarkMode = state.isDarkMode,
                    onRequestProfileChange = { showProfileChangeDialog = true },
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onLogout = { viewModel.logout(onLoggedOut) }
                )
            }
        }

        TechnicianBottomNavBar(
            selectedTab = selectedTab,
            pendingCount = state.pendingOrders.size,
            onSelectTab = { tab ->
                selectedTab = tab
                viewModel.clearMessages()
            }
        )
    }

    rejectTargetOrderId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { if (!state.isActionBusy) rejectTargetOrderId = null },
            containerColor = SurfaceWhite,
            title = { Text("Tolak pesanan ini?", color = BrandNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Klien akan menerima notifikasi penolakan dan tidak dapat membuka chat untuk pesanan ini.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = rejectReasonInput,
                        onValueChange = { rejectReasonInput = it },
                        label = { Text("Alasan penolakan (opsional)") },
                        placeholder = { Text("Misalnya: Bengkel penuh hari ini") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryOrange,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isActionBusy,
                    onClick = {
                        rejectTargetOrderId = null
                        viewModel.rejectOrder(targetId, rejectReasonInput)
                    }
                ) {
                    Text("Ya, Tolak Pesanan", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isActionBusy,
                    onClick = { rejectTargetOrderId = null }
                ) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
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

    val currentProfile = state.profile
    if (showProfileChangeDialog && currentProfile != null) {
        EditProfileRequestDialog(
            profile = currentProfile,
            isBusy = state.isActionBusy,
            error = state.error,
            onDismiss = {
                showProfileChangeDialog = false
                viewModel.clearMessages()
            },
            onSubmit = { shopName, bio, specialization, address, experienceLabel, serviceHours, latitude, longitude ->
                viewModel.submitProfileChangeRequest(
                    shopName = shopName,
                    bio = bio,
                    specialization = specialization,
                    address = address,
                    experienceLabel = experienceLabel,
                    serviceHours = serviceHours,
                    latitude = latitude,
                    longitude = longitude,
                    onSubmitted = { showProfileChangeDialog = false }
                )
            }
        )
    }
}

@Composable
private fun TechnicianHomeTab(
    state: TechnicianDashboardUiState,
    onOpenTab: (Int) -> Unit,
    onOpenOrderDetail: (String) -> Unit
) {
    val profile = state.profile
    val displayName = profile?.fullName?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Teknisi"
    val ratingText = if (profile != null && profile.reviewCount > 0) {
        String.format(Locale.forLanguageTag("id-ID"), "%.1f", profile.avgRating)
    } else {
        "-"
    }
    val topPending = state.pendingOrders.firstOrNull()
    val topActive = state.activeOrders.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Halo, $displayName!",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    text = profile?.shopName?.ifBlank { "Mitra Bengkel IFixPedia" }
                        ?: "Mitra Bengkel IFixPedia",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Mitra Terverifikasi",
                    color = SuccessGreen,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        state.error?.let { err ->
            Surface(
                color = if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(err, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
            }
        }

        // 2x2 KPI Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiStatCard(
                value = state.pendingOrders.size.toString(),
                label = "Pesanan Baru",
                modifier = Modifier.weight(1f).clickable { onOpenTab(1) }
            )
            KpiStatCard(
                value = state.activeOrders.size.toString(),
                label = "Servis Aktif",
                modifier = Modifier.weight(1f).clickable { onOpenTab(2) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiStatCard(
                value = state.completedOrders.size.toString(),
                label = "Servis Selesai",
                modifier = Modifier.weight(1f).clickable { onOpenTab(2) }
            )
            KpiStatCard(
                value = ratingText,
                label = "Rating Mitra",
                modifier = Modifier.weight(1f).clickable { onOpenTab(3) }
            )
        }

        // Top pending order card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Pesanan baru · perlu respons",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(8.dp))
                if (topPending != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${topPending.orderCode} · ${topPending.clientName}",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        CategoryBadge(topPending.categoryLabel)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = topPending.description,
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onOpenOrderDetail(topPending.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Tinjau Pesanan", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Text(
                        text = "Belum ada pesanan baru yang menunggu konfirmasi.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Top active order card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Servis saat ini",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(8.dp))
                if (topActive != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${topActive.clientName} · ${topActive.categoryLabel}",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        OrderStatusBadge(topActive.status)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = topActive.description,
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { onOpenTab(2) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Lihat Semua Servis", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Text(
                        text = "Belum ada servis yang sedang berlangsung.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TechnicianIncomingTab(
    orders: List<ServiceOrder>,
    isBusy: Boolean,
    error: String?,
    infoMessage: String?,
    onOpenDetail: (String) -> Unit,
    onAccept: (String) -> Unit,
    onRequestReject: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Permintaan servis yang menunggu respons Anda.",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 13.sp
        )

        error?.let { err ->
            Text(err, color = ErrorRed, fontSize = 12.sp)
        }
        infoMessage?.let { msg ->
            Text(msg, color = SuccessGreen, fontSize = 12.sp)
        }

        if (orders.isEmpty()) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tidak ada pesanan masuk",
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pesanan baru dari klien akan muncul di daftar ini.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            orders.forEach { order ->
                val created = formatOrderTimestamp(order.createdAt)
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.orderCode,
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            CategoryBadge(order.categoryLabel)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = order.clientName,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = order.description,
                            color = TextDark,
                            fontSize = 13.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimasi awal",
                                color = TextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatEstimatedRange(order),
                                color = BrandNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (created.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(created, color = TextMuted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { onOpenDetail(order.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Lihat Detail", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onRequestReject(order.id) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ErrorRed),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Tolak", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onAccept(order.id) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Terima", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicianActiveServicesTab(
    orders: List<ServiceOrder>,
    error: String?,
    onOpenDetail: (String) -> Unit
) {
    val filters = remember { listOf("Aktif", "Selesai", "Semua") }
    var selectedFilter by remember { mutableStateOf("Aktif") }
    val visibleOrders = remember(orders, selectedFilter) {
        when (selectedFilter) {
            "Aktif" -> orders.filter { it.status != ServiceStatus.COMPLETED }
            "Selesai" -> orders.filter { it.status == ServiceStatus.COMPLETED }
            else -> orders
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                val selected = selectedFilter == filter
                Surface(
                    color = if (selected) PrimaryOrangeLight else SurfaceWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (selected) PrimaryOrange else BorderColor),
                    modifier = Modifier.clickable { selectedFilter = filter }
                ) {
                    Text(
                        text = filter,
                        color = if (selected) PrimaryOrangeDark else TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        error?.let { Text(it, color = ErrorRed, fontSize = 12.sp) }

        if (visibleOrders.isEmpty()) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Belum ada servis \"$selectedFilter\"",
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pesanan yang sudah Anda terima akan muncul di sini.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            visibleOrders.forEach { order ->
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(order.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.orderCode} · ${order.clientName}",
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            OrderStatusBadge(order.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${order.categoryLabel} · ${order.description}",
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Harga disepakati", color = TextMuted, fontSize = 12.sp)
                            Text(
                                text = order.finalPrice?.let(::formatOrderRupiah) ?: "Negosiasi",
                                color = if (order.finalPrice != null) SuccessGreen else BrandNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onOpenDetail(order.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Lihat Detail Servis", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicianProfileTab(
    profile: TechnicianOwnProfile?,
    latestProfileChange: ProfileChangeRequestItem?,
    hasPendingChange: Boolean,
    error: String?,
    infoMessage: String?,
    isDarkMode: Boolean,
    onRequestProfileChange: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        error?.let { msg ->
            Surface(
                color = if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(msg, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
            }
        }
        infoMessage?.let { msg ->
            Surface(
                color = if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(msg, color = SuccessGreen, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
            }
        }

        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.shopName ?: "Bengkel Mitra",
                            color = BrandNavy,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = profile?.fullName.orEmpty(),
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Terverifikasi", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                val bioText = profile?.bio.orEmpty()
                if (bioText.isNotBlank()) {
                    Text(bioText, color = TextDark, fontSize = 13.sp, lineHeight = 19.sp)
                }

                HorizontalDivider(color = BorderColor, thickness = 1.dp)
                ProfileMetaRow("Spesialisasi", profile?.specialization?.ifBlank { "-" } ?: "-")
                ProfileMetaRow("Pengalaman", profile?.experienceLabel?.ifBlank { "-" } ?: "-")
                ProfileMetaRow("Alamat", profile?.address?.ifBlank { "-" } ?: "-")
                ProfileMetaRow("Jam layanan", profile?.serviceHours?.ifBlank { "-" } ?: "-")
                ProfileMetaRow("Email", profile?.email?.ifBlank { "-" } ?: "-")
                ProfileMetaRow("Telepon", profile?.phone?.ifBlank { "-" } ?: "-")
            }
        }

        if (latestProfileChange != null) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status Perubahan Profil", color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        val isApproved = latestProfileChange.status.equals("approved", ignoreCase = true)
                        val isRejected = latestProfileChange.status.equals("rejected", ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isApproved -> if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4)
                                        isRejected -> if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2)
                                        else -> PrimaryOrangeLight
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = profileChangeStatusLabel(latestProfileChange.status),
                                color = when {
                                    isApproved -> SuccessGreen
                                    isRejected -> ErrorRed
                                    else -> PrimaryOrangeDark
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Text(latestProfileChange.changeSummary, color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    latestProfileChange.newValues.forEach { (key, value) ->
                        ProfileMetaRow(profileFieldDisplayName(key), value)
                    }
                    if (!latestProfileChange.rejectionReason.isNullOrBlank()) {
                        Text(
                            text = "Catatan admin: ${latestProfileChange.rejectionReason}",
                            color = ErrorRed,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Button(
            onClick = onRequestProfileChange,
            enabled = profile != null && !hasPendingChange,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(
                text = if (hasPendingChange) "Pengajuan Perubahan Sedang Ditinjau" else "Ajukan Perubahan Profil",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mode Gelap (Dark Mode)", color = BrandNavy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        if (isDarkMode) "Aktif · Mode gelap" else "Nonaktif · Mode terang",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onToggleDarkMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryOrange
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PrimaryOrangeLight)
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.section00_info),
                contentDescription = null,
                tint = PrimaryOrangeDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Profil publik tetap memakai data yang disetujui hingga pengajuan perubahan profil diterima admin.",
                color = PrimaryOrangeDark,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ErrorRed),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Keluar dari Akun", color = ErrorRed, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EditProfileRequestDialog(
    profile: TechnicianOwnProfile,
    isBusy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        shopName: String,
        bio: String,
        specialization: String,
        address: String,
        experienceLabel: String,
        serviceHours: String,
        latitude: Double,
        longitude: Double
    ) -> Unit
) {
    val (initLaptop, initHp) = parseSpecializationSelection(profile.specialization)
    var shopName by remember(profile.id) { mutableStateOf(profile.shopName) }
    var bio by remember(profile.id) { mutableStateOf(profile.bio) }
    var experienceLabel by remember(profile.id) { mutableStateOf(profile.experienceLabel.orEmpty()) }
    var address by remember(profile.id) { mutableStateOf(profile.address.orEmpty()) }
    var serviceHours by remember(profile.id) { mutableStateOf(profile.serviceHours.orEmpty()) }
    var latitude by remember(profile.id) { mutableStateOf(profile.latitude) }
    var longitude by remember(profile.id) { mutableStateOf(profile.longitude) }
    var mapPickerOpen by remember(profile.id) { mutableStateOf(false) }
    var pendingMapPoint by remember(profile.id) { mutableStateOf(MapPoint(profile.latitude, profile.longitude)) }
    var pickerCameraTarget by remember(profile.id) { mutableStateOf(MapPoint(profile.latitude, profile.longitude)) }
    var pickerCameraRequestId by remember(profile.id) { mutableIntStateOf(1) }
    var pickerZoomLevel by remember(profile.id) { mutableStateOf(13.8) }
    var pickerAddress by remember(profile.id) { mutableStateOf<String?>(null) }
    var laptopSelected by remember(profile.id) { mutableStateOf(initLaptop) }
    var hpSelected by remember(profile.id) { mutableStateOf(initHp) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val centerPickerOnDeviceLocation: suspend () -> Unit = {
        val location = requestDeviceLocation(context)
        if (location == null) {
            Toast.makeText(context, "Lokasi perangkat belum tersedia. Pastikan layanan lokasi aktif.", Toast.LENGTH_SHORT).show()
        } else {
            val point = MapPoint(location.latitude, location.longitude)
            pendingMapPoint = point
            pickerCameraTarget = point
            pickerZoomLevel = maxOf(pickerZoomLevel, 15.5)
            pickerAddress = null
            pickerCameraRequestId++
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            coroutineScope.launch { centerPickerOnDeviceLocation() }
        } else {
            Toast.makeText(context, "Izin lokasi ditolak.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(mapPickerOpen, pendingMapPoint) {
        if (!mapPickerOpen) return@LaunchedEffect
        delay(600)
        pickerAddress = reverseGeocodePoint(context, pendingMapPoint)
    }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = SurfaceWhite,
        title = { Text("Ajukan Perubahan Profil", color = BrandNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("Nama bengkel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Deskripsi profesional") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = experienceLabel,
                    onValueChange = { experienceLabel = it },
                    label = { Text("Pengalaman") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = laptopSelected,
                        onClick = { laptopSelected = !laptopSelected },
                        label = { Text("Servis Laptop") }
                    )
                    FilterChip(
                        selected = hpSelected,
                        onClick = { hpSelected = !hpSelected },
                        label = { Text("Servis HP") }
                    )
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat bengkel") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        pendingMapPoint = MapPoint(latitude, longitude)
                        pickerCameraTarget = pendingMapPoint
                        pickerCameraRequestId = 1
                        pickerZoomLevel = 13.8
                        pickerAddress = null
                        mapPickerOpen = true
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PrimaryOrange),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Outlined.Place, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                    Text("  Pilih titik di peta", color = BrandNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                Text(
                    "Koordinat saat ini: ${String.format(Locale.US, "%.5f, %.5f", latitude, longitude)}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = serviceHours,
                    onValueChange = { serviceHours = it },
                    label = { Text("Jam layanan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = ErrorRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                onClick = {
                    onSubmit(
                        shopName,
                        bio,
                        formatSpecializationSelection(laptopSelected, hpSelected),
                        address,
                        experienceLabel,
                        serviceHours,
                        latitude,
                        longitude
                    )
                }
            ) {
                Text(if (isBusy) "Mengirim..." else "Ajukan Perubahan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Batal", color = TextMuted)
            }
        }
    )

    if (mapPickerOpen) {
        Dialog(
            onDismissRequest = { mapPickerOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
                MapLibreSurface(
                    modifier = Modifier.fillMaxSize(),
                    initialCenter = pendingMapPoint,
                    technicians = emptyList(),
                    selectedTechnicianId = null,
                    clientLocation = null,
                    route = emptyList(),
                    cameraRequest = CameraRequest(pickerCameraRequestId, pickerCameraTarget, pickerZoomLevel),
                    selectableCenter = true,
                    prioritizeTouchGestures = true,
                    onCenterSettled = {
                        if (pendingMapPoint != it) {
                            pendingMapPoint = it
                            pickerAddress = null
                        }
                    }
                )

                Row(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = CircleShape, color = SurfaceWhite, border = BorderStroke(1.dp, BorderColor)) {
                        IconButton(onClick = { mapPickerOpen = false }, modifier = Modifier.size(46.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = BrandNavy)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text("Titik bengkel", color = TextMuted, fontSize = 10.sp)
                            Text(
                                pickerAddress ?: String.format(Locale.US, "%.5f, %.5f", pendingMapPoint.latitude, pendingMapPoint.longitude),
                                color = TextDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                String.format(Locale.US, "%.5f, %.5f", pendingMapPoint.latitude, pendingMapPoint.longitude),
                                color = TextMuted,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 250.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = CircleShape, color = SurfaceWhite, border = BorderStroke(1.dp, BorderColor), shadowElevation = 4.dp) {
                        IconButton(
                            onClick = {
                                val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fineGranted || coarseGranted) {
                                    coroutineScope.launch { centerPickerOnDeviceLocation() }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                                    )
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = "Lokasi saya", tint = BrandNavy, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.width(40.dp).clip(RoundedCornerShape(10.dp)).background(SurfaceWhite)
                            .border(1.dp, BorderColor, RoundedCornerShape(10.dp)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            onClick = {
                                pickerCameraTarget = pendingMapPoint
                                pickerZoomLevel = (pickerZoomLevel + 1.0).coerceAtMost(19.0)
                                pickerCameraRequestId++
                            },
                            modifier = Modifier.size(38.dp)
                        ) { Text("+", color = TextDark, fontSize = 18.sp) }
                        HorizontalDivider(color = BorderColor)
                        IconButton(
                            onClick = {
                                pickerCameraTarget = pendingMapPoint
                                pickerZoomLevel = (pickerZoomLevel - 1.0).coerceAtLeast(4.0)
                                pickerCameraRequestId++
                            },
                            modifier = Modifier.size(38.dp)
                        ) { Text("−", color = TextDark, fontSize = 18.sp) }
                    }
                }

                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    color = SurfaceWhite,
                    shadowElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp).clip(CircleShape).background(BorderColor))
                        Text("Konfirmasi titik bengkel", color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Button(
                            onClick = {
                                latitude = pendingMapPoint.latitude
                                longitude = pendingMapPoint.longitude
                                pickerAddress?.let { address = it }
                                mapPickerOpen = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Gunakan titik ini", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.width(12.dp))
        Text(value, color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

private data class TechNavItem(val label: String, val icon: ImageVector)

@Composable
private fun TechnicianBottomNavBar(
    selectedTab: Int,
    pendingCount: Int,
    onSelectTab: (Int) -> Unit
) {
    val items = listOf(
        TechNavItem("Beranda", Icons.Default.Home),
        TechNavItem("Pesanan", Icons.Default.Inbox),
        TechNavItem("Servis Aktif", Icons.Default.Build),
        TechNavItem("Profil", Icons.Default.Person)
    )
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val selected = selectedTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTab(index) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) PrimaryOrange else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        if (index == 1 && pendingCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryOrange)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        color = if (selected) PrimaryOrange else TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
