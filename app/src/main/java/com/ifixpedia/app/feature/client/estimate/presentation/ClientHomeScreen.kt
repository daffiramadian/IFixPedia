package com.ifixpedia.app.feature.client.estimate.presentation

import android.app.Activity
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.feature.auth.presentation.TermsAndPrivacyDialog
import com.ifixpedia.app.core.notification.extractChatIdToOpen
import com.ifixpedia.app.feature.client.estimate.domain.formatDeviceDisplayLabel
import com.ifixpedia.app.feature.service_order.domain.model.AppNotificationItem
import com.ifixpedia.app.feature.service_order.domain.model.OrderFilterGroup
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.presentation.NotificationBellButton
import com.ifixpedia.app.feature.service_order.presentation.NotificationsSheetDialog
import com.ifixpedia.app.feature.service_order.presentation.OrderStatusBadge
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
import com.ifixpedia.app.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ClientSystemBars() {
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

internal fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp${formatter.format(amount)}"
}

@Composable
fun ClientHomeScreen(
    viewModel: EstimateViewModel,
    onStartEstimate: (String) -> Unit,
    onOpenEstimationResult: (Estimation) -> Unit,
    onLoggedOut: () -> Unit,
    pendingSelectedTab: Int? = null,
    onPendingSelectedTabConsumed: () -> Unit = {},
    serviceOrders: List<ServiceOrder> = emptyList(),
    notifications: List<AppNotificationItem> = emptyList(),
    isLoadingOrders: Boolean = false,
    onRefreshOrders: () -> Unit = {},
    onOpenServiceDetail: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    onMarkNotificationRead: (String) -> Unit = {},
    onMarkAllNotificationsRead: () -> Unit = {}
) {
    ClientSystemBars()
    val state by viewModel.state.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var historySection by rememberSaveable { mutableIntStateOf(0) }
    var historyOrderFilter by rememberSaveable { mutableStateOf("Semua") }
    var isEditingProfile by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
        onRefreshOrders()
    }

    LaunchedEffect(pendingSelectedTab) {
        if (pendingSelectedTab != null) {
            selectedTab = pendingSelectedTab.coerceIn(0, 2)
            onPendingSelectedTabConsumed()
        }
    }

    BackHandler(enabled = selectedTab != 0 || isEditingProfile) {
        if (selectedTab == 2 && isEditingProfile) {
            isEditingProfile = false
            viewModel.clearProfileMessage()
        } else {
            selectedTab = 0
        }
    }

    val fullName = state.currentUser?.fullName?.takeIf { it.isNotBlank() } ?: "Klien"
    val firstName = fullName.substringBefore(" ")
    val initials = fullName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "KL" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar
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
                        contentDescription = "Kembali",
                        tint = PrimaryOrange,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable {
                                if (selectedTab == 2 && isEditingProfile) {
                                    isEditingProfile = false
                                    viewModel.clearProfileMessage()
                                } else {
                                    selectedTab = 0
                                }
                            }
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Text(
                        text = "KLIEN",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp
                    )
                    Text(
                        text = when {
                            selectedTab == 1 -> "Riwayat"
                            selectedTab == 2 && isEditingProfile -> "Edit profil"
                            selectedTab == 2 -> "Profil"
                            else -> "Beranda"
                        },
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    )
                }
                NotificationBellButton(
                    unreadCount = notifications.count { !it.isRead },
                    onClick = { showNotificationsSheet = true }
                )
            }
            HorizontalDivider(color = BorderColor, thickness = 1.dp)
        }

        // Main content
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> HomeTabContent(
                    firstName = firstName,
                    initials = initials,
                    profilePhotoBytes = state.profilePhotoBytes,
                    latestOrder = serviceOrders.firstOrNull { it.filterGroup != OrderFilterGroup.FINISHED }
                        ?: serviceOrders.firstOrNull(),
                    latestEstimation = state.estimationsHistory.firstOrNull(),
                    onChooseLaptop = { onStartEstimate(DeviceCategory.LAPTOP) },
                    onChooseHp = { onStartEstimate(DeviceCategory.HP) },
                    onOpenServiceDetail = onOpenServiceDetail,
                    onOpenEstimationResult = onOpenEstimationResult,
                    onOpenHistoryTab = { selectedTab = 1 },
                    onOpenHelp = { showHelpDialog = true }
                )

                1 -> HistoryTabContent(
                    serviceOrders = serviceOrders,
                    history = state.estimationsHistory,
                    isLoading = state.isLoadingHome || isLoadingOrders,
                    deletingEstimationId = state.deletingEstimationId,
                    historyMessage = state.historyMessage,
                    historyError = state.historyError,
                    selectedSection = historySection,
                    onSelectSection = { historySection = it },
                    selectedFilter = historyOrderFilter,
                    onSelectFilter = { historyOrderFilter = it },
                    onRefresh = {
                        viewModel.loadHomeData()
                        onRefreshOrders()
                    },
                    onOpenServiceDetail = onOpenServiceDetail,
                    onOpenEstimationResult = onOpenEstimationResult,
                    onDeleteEstimation = viewModel::deleteEstimation,
                    onClearHistoryMessage = viewModel::clearHistoryMessage,
                    onCreateNew = { onStartEstimate(DeviceCategory.LAPTOP) }
                )

                else -> if (isEditingProfile) {
                    EditProfileContent(
                        initialName = state.currentUser?.fullName.orEmpty(),
                        email = state.currentUser?.email.orEmpty(),
                        initialPhone = state.currentUser?.phone.orEmpty(),
                        initials = initials,
                        photoBytes = state.profilePhotoBytes,
                        isSaving = state.isSavingProfile,
                        profileMessage = state.profileMessage,
                        onPhotoPicked = { viewModel.updateProfilePhoto(it) },
                        onSaveChanges = { newName, newPhone ->
                            viewModel.saveProfileChanges(newName, newPhone) {
                                isEditingProfile = false
                            }
                        }
                    )
                } else {
                    ProfileTabContent(
                        fullName = fullName,
                        email = state.currentUser?.email.orEmpty(),
                        phone = state.currentUser?.phone.orEmpty(),
                        role = state.currentUser?.role ?: "client",
                        initials = initials,
                        photoBytes = state.profilePhotoBytes,
                        profileMessage = state.profileMessage,
                        isDarkMode = state.isDarkMode,
                        onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                        onOpenNotifications = { showNotifDialog = true },
                        onOpenHelp = { showHelpDialog = true },
                        onOpenTerms = { showTermsDialog = true },
                        onEditProfile = {
                            viewModel.clearProfileMessage()
                            isEditingProfile = true
                        },
                        onLogout = { viewModel.logout(onLoggedOut) }
                    )
                }
            }
        }

        // Bottom Navigation
        ClientBottomNavigationBar(
            selectedTab = selectedTab,
            onSelectTab = { tab ->
                selectedTab = tab
                if (tab != 2) {
                    isEditingProfile = false
                }
                viewModel.clearProfileMessage()
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Bantuan IFixPedia",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Pilih kategori Laptop atau HP di Beranda, jelaskan keluhan kerusakan perangkat Anda, lalu AI akan memberikan perkiraan biaya awal sebelum Anda menghubungi teknisi.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Mengerti", color = PrimaryOrange, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showTermsDialog) {
        TermsAndPrivacyDialog(onDismiss = { showTermsDialog = false })
    }

    if (showNotificationsSheet) {
        NotificationsSheetDialog(
            notifications = notifications,
            onMarkRead = onMarkNotificationRead,
            onMarkAllRead = onMarkAllNotificationsRead,
            onOpenNotification = { item ->
                extractChatIdToOpen(item)?.let { chatId ->
                    showNotificationsSheet = false
                    onOpenChat(chatId)
                }
            },
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showNotifDialog) {
        AlertDialog(
            onDismissRequest = { showNotifDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Preferensi Notifikasi",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Progres Servis & Booking",
                                color = TextDark,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Pembaruan status permintaan dan konfirmasi teknisi.",
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = state.notifServiceUpdates,
                            onCheckedChange = { enabled ->
                                viewModel.updateNotificationPreferences(
                                    serviceUpdates = enabled,
                                    estimateTips = state.notifEstimateTips
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryOrange
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Ringkasan Estimasi AI",
                                color = TextDark,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Pengingat hasil estimasi biaya awal yang baru dibuat.",
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = state.notifEstimateTips,
                            onCheckedChange = { enabled ->
                                viewModel.updateNotificationPreferences(
                                    serviceUpdates = state.notifServiceUpdates,
                                    estimateTips = enabled
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryOrange
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifDialog = false }) {
                    Text("Simpan", color = PrimaryOrange, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun ProfileAvatar(
    initials: String,
    photoBytes: ByteArray?,
    sizeDp: Dp,
    fontSizeSp: TextUnit,
    borderWidth: Dp
) {
    val bitmap = remember(photoBytes) {
        photoBytes?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(PrimaryOrangeLight)
            .border(borderWidth, PrimaryOrange, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                color = PrimaryOrangeDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeSp
            )
        }
    }
}

@Composable
private fun HomeTabContent(
    firstName: String,
    initials: String,
    profilePhotoBytes: ByteArray?,
    latestOrder: ServiceOrder?,
    latestEstimation: Estimation?,
    onChooseLaptop: () -> Unit,
    onChooseHp: () -> Unit,
    onOpenServiceDetail: (String) -> Unit,
    onOpenEstimationResult: (Estimation) -> Unit,
    onOpenHistoryTab: () -> Unit,
    onOpenHelp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Greeting header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Halo, $firstName!",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sedang ingin servis apa hari ini?",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp
                )
            }
            ProfileAvatar(
                initials = initials,
                photoBytes = profilePhotoBytes,
                sizeDp = 48.dp,
                fontSizeSp = 16.sp,
                borderWidth = 1.5.dp
            )
        }

        Spacer(Modifier.height(20.dp))

        // Servis Laptop Card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.section02_laptop_badge),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text(
                            text = "Servis Laptop",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Atasi masalah laptop Anda.",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onChooseLaptop,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = "Pilih Laptop",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Servis HP Card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.section02_smartphone_badge),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text(
                            text = "Servis HP",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Temukan solusi untuk HP Anda.",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onChooseHp,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = "Pilih HP",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Info Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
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
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(
                    text = "Kenali perkiraan biaya lebih dulu",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Ceritakan masalah perangkat untuk melihat estimasi awal sebelum memilih teknisi.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (latestOrder != null) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenServiceDetail(latestOrder.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = latestOrder.orderCode,
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        OrderStatusBadge(latestOrder.status)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${latestOrder.categoryLabel} · ${latestOrder.shopName}",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = latestOrder.description,
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Lihat detail servis →",
                        color = PrimaryOrange,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Latest Estimate / Active Card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PrimaryOrangeLight)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (latestEstimation != null) "Estimasi Terbaru" else "Belum Ada Estimasi",
                        color = PrimaryOrangeDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (latestEstimation != null) {
                    val deviceHead = buildString {
                        append(if (latestEstimation.category == DeviceCategory.HP) "HP" else "Laptop")
                        if (latestEstimation.brand.isNotBlank()) append(" · ${latestEstimation.brand}")
                    }
                    Text(
                        text = "$deviceHead · ${formatRupiah(latestEstimation.estimatedMin)}–${formatRupiah(latestEstimation.estimatedMax)}",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = latestEstimation.description,
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Lihat detail estimasi →",
                        color = PrimaryOrange,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onOpenEstimationResult(latestEstimation) }
                    )
                } else {
                    Text(
                        text = "Belum ada riwayat estimasi",
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pilih Laptop atau HP di atas untuk mencoba estimasi biaya berbasis AI.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bottom Dual Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenHistoryTab,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Text(
                    text = "Riwayat Servis",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            OutlinedButton(
                onClick = onOpenHelp,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Text(
                    text = "Bantuan",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HistoryTabContent(
    serviceOrders: List<ServiceOrder>,
    history: List<Estimation>,
    isLoading: Boolean,
    deletingEstimationId: String?,
    historyMessage: String?,
    historyError: String?,
    selectedSection: Int,
    onSelectSection: (Int) -> Unit,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenServiceDetail: (String) -> Unit,
    onOpenEstimationResult: (Estimation) -> Unit,
    onDeleteEstimation: (String) -> Unit,
    onClearHistoryMessage: () -> Unit,
    onCreateNew: () -> Unit
) {
    var pendingDeleteEstimation by remember { mutableStateOf<Estimation?>(null) }
    val filters = remember { listOf("Semua", "Menunggu", "Berlangsung", "Selesai") }
    val visibleOrders = remember(serviceOrders, selectedFilter) {
        when (selectedFilter) {
            "Menunggu" -> serviceOrders.filter { it.filterGroup == OrderFilterGroup.WAITING }
            "Berlangsung" -> serviceOrders.filter { it.filterGroup == OrderFilterGroup.ACTIVE }
            "Selesai" -> serviceOrders.filter { it.filterGroup == OrderFilterGroup.FINISHED }
            else -> serviceOrders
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedSection == 0) "Riwayat Servis" else "Riwayat Estimasi AI",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (selectedSection == 0) {
                        "Semua permintaan dan progres perbaikan Anda."
                    } else {
                        "Semua perkiraan biaya awal perangkat Anda."
                    },
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                )
            }
            Text(
                text = if (isLoading) "Memuat..." else "Segarkan",
                color = PrimaryOrange,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clickable(onClick = onRefresh)
            )
        }

        // Segmented Switcher (Pesanan Servis | Estimasi AI)
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val ordersLabel = if (serviceOrders.isNotEmpty()) {
                    "Pesanan Servis (${serviceOrders.size})"
                } else {
                    "Pesanan Servis"
                }
                val estimatesLabel = if (history.isNotEmpty()) {
                    "Estimasi AI (${history.size})"
                } else {
                    "Estimasi AI"
                }
                listOf(ordersLabel, estimatesLabel).forEachIndexed { index, label ->
                    val active = selectedSection == index
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) PrimaryOrange else Color.Transparent)
                            .clickable { onSelectSection(index) }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (selectedSection == 0) {
            // Filter chips (Semua / Menunggu / Berlangsung / Selesai)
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
                        modifier = Modifier.clickable { onSelectFilter(filter) }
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

            if (visibleOrders.isEmpty()) {
                HistoryEmptyStateCard(
                    title = if (selectedFilter == "Semua") {
                        "Belum ada pesanan servis"
                    } else {
                        "Belum ada servis \"$selectedFilter\""
                    },
                    subtitle = if (selectedFilter == "Semua") {
                        "Setelah Anda memilih teknisi dan mengirim booking, status servis akan muncul di sini."
                    } else {
                        "Belum ada pesanan dengan status \"$selectedFilter\"."
                    },
                    ctaLabel = "Mulai Cari Servis",
                    onCtaClick = onCreateNew
                )
            } else {
                visibleOrders.forEach { order ->
                    val timestampText = formatOrderTimestamp(order.createdAt)
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenServiceDetail(order.id) }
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
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                OrderStatusBadge(order.status)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${order.categoryLabel} · ${order.description}",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = buildString {
                                    append(order.shopName)
                                    if (timestampText.isNotBlank()) append(" · $timestampText")
                                },
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Harga disepakati",
                                    color = TextMuted,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = order.finalPrice?.let(::formatOrderRupiah) ?: "Belum disepakati",
                                    color = if (order.finalPrice != null) SuccessGreen else BrandNavy,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Lihat detail servis →",
                                color = PrimaryOrange,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        } else {
            val feedbackText = historyError ?: historyMessage
            if (feedbackText != null) {
                val isErr = historyError != null
                Surface(
                    color = if (isErr) Color(0xFFFEF2F2) else PrimaryOrangeLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isErr) ErrorRed else PrimaryOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = feedbackText,
                            color = if (isErr) ErrorRed else PrimaryOrangeDark,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Tutup",
                            color = if (isErr) ErrorRed else PrimaryOrangeDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable(onClick = onClearHistoryMessage)
                        )
                    }
                }
            }
            if (history.isEmpty()) {
                HistoryEmptyStateCard(
                    title = "Belum ada riwayat estimasi AI",
                    subtitle = "Ceritakan masalah Laptop atau HP Anda untuk melihat perkiraan biaya servis berbasis AI.",
                    ctaLabel = "Buat Estimasi Baru",
                    onCtaClick = onCreateNew
                )
            } else {
                history.forEach { item ->
                    val categoryLabel = if (item.category == DeviceCategory.HP) "HP" else "Laptop"
                    val deviceLabel = formatDeviceDisplayLabel(item.brand, item.model)
                    val headerDevice = if (deviceLabel.isNotBlank()) {
                        "$categoryLabel · $deviceLabel"
                    } else {
                        categoryLabel
                    }
                    val isDeletingThis = deletingEstimationId == item.id
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isDeletingThis) { onOpenEstimationResult(item) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = headerDevice,
                                    color = TextMuted,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PrimaryOrangeLight)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Estimasi AI",
                                        color = PrimaryOrangeDark,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.description,
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Perkiraan awal",
                                    color = TextMuted,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${formatRupiah(item.estimatedMin)}–${formatRupiah(item.estimatedMax)}",
                                    color = BrandNavy,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lihat detail estimasi →",
                                    color = PrimaryOrange,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                IconButton(
                                    onClick = { pendingDeleteEstimation = item },
                                    enabled = deletingEstimationId == null,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    if (isDeletingThis) {
                                        CircularProgressIndicator(
                                            color = ErrorRed,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus riwayat estimasi",
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    pendingDeleteEstimation?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEstimation = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Hapus riwayat estimasi?",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Riwayat \"${target.description.take(80)}\" akan dihapus dari daftar estimasi AI Anda.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        pendingDeleteEstimation = null
                        onDeleteEstimation(target.id)
                    }
                ) {
                    Text("Hapus", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEstimation = null }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun HistoryEmptyStateCard(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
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
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PrimaryOrangeLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.section02_nav_history),
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onCtaClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = ctaLabel,
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileTabContent(
    fullName: String,
    email: String,
    phone: String,
    role: String,
    initials: String,
    photoBytes: ByteArray?,
    profileMessage: String?,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenTerms: () -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProfileAvatar(
            initials = initials,
            photoBytes = photoBytes,
            sizeDp = 84.dp,
            fontSizeSp = 26.sp,
            borderWidth = 2.dp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = fullName,
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (role == "teknisi") "Akun teknisi" else "Akun klien",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 13.sp
        )

        if (!profileMessage.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = PrimaryOrangeLight,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = profileMessage,
                    color = PrimaryOrangeDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Info card: Email & Telepon
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileInfoRow(
                    label = "Email",
                    value = email.ifBlank { "Belum ada email" }
                )
                Spacer(Modifier.height(12.dp))
                ProfileInfoRow(
                    label = "Telepon",
                    value = phone.ifBlank { "Belum diisi" }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Settings Menu Card
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleDarkMode(!isDarkMode) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.section02_ai_sparkle),
                        contentDescription = null,
                        tint = if (isDarkMode) PrimaryOrange else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp, end = 8.dp)
                    ) {
                        Text(
                            text = "Mode Gelap (Dark Mode)",
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isDarkMode) "Aktif · Disimpan lokal (Room)" else "Nonaktif · Mode terang",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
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
                HorizontalDivider(color = BorderColor, thickness = 1.dp)
                ProfileMenuRow(
                    iconRes = R.drawable.section00_bell,
                    title = "Preferensi Notifikasi",
                    onClick = onOpenNotifications
                )
                HorizontalDivider(color = BorderColor, thickness = 1.dp)
                ProfileMenuRow(
                    iconRes = R.drawable.section00_info,
                    title = "Bantuan dan Informasi",
                    onClick = onOpenHelp
                )
                HorizontalDivider(color = BorderColor, thickness = 1.dp)
                ProfileMenuRow(
                    iconRes = R.drawable.section01_shield_icon,
                    title = "Syarat dan Kebijakan Privasi",
                    onClick = onOpenTerms
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Info Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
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
                text = "IFixPedia menghubungkan Anda dengan teknisi independen, bukan penyedia servis langsung.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        OutlinedButton(
            onClick = onEditProfile,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderColor),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Edit Profil",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ErrorRed),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Keluar dari Akun",
                color = ErrorRed,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            modifier = Modifier.width(84.dp)
        )
        Text(
            text = value,
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ProfileMenuRow(
    iconRes: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        )
        Text(
            text = "›",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun EditProfileContent(
    initialName: String,
    email: String,
    initialPhone: String,
    initials: String,
    photoBytes: ByteArray?,
    isSaving: Boolean,
    profileMessage: String?,
    onPhotoPicked: (ByteArray) -> Unit,
    onSaveChanges: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var phoneInput by remember(initialPhone) { mutableStateOf(initialPhone) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val pickAvatarLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        ImageUtils.uriToJpegBytes(context, uri, maxSize = 720, quality = 85)
                    }
                }.onSuccess { bytes ->
                    photoError = null
                    onPhotoPicked(bytes)
                }.onFailure { err ->
                    photoError = err.message ?: "Gagal membaca foto profil."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Edit profil Anda",
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            ProfileAvatar(
                initials = initials,
                photoBytes = photoBytes,
                sizeDp = 88.dp,
                fontSizeSp = 28.sp,
                borderWidth = 2.dp
            )
        }
        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = {
                pickAvatarLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderColor),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Text(
                text = "Ubah Foto Profil",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        if (photoError != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = photoError.orEmpty(),
                color = ErrorRed,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Nama lengkap",
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            singleLine = true,
            placeholder = { Text("Masukkan nama lengkap", color = TextMuted) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Email",
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledContainerColor = SurfaceWhite,
                disabledBorderColor = BorderColor,
                disabledTextColor = TextMuted
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Nomor telepon",
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            placeholder = { Text("0812 0000 0148", color = TextMuted) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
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
                text = "Nomor digunakan untuk koordinasi servis setelah booking diterima.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        if (!profileMessage.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = profileMessage,
                color = ErrorRed,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onSaveChanges(nameInput, phoneInput) },
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "Simpan Perubahan",
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ClientBottomNavigationBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Beranda",
                iconRes = R.drawable.section02_nav_home,
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = "Riwayat",
                iconRes = R.drawable.section02_nav_history,
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = "Profil",
                iconRes = R.drawable.section02_nav_profile,
                selected = selectedTab == 2,
                onClick = { onSelectTab(2) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) PrimaryOrange else TextMuted
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = tint,
            fontFamily = InterFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.sp
        )
    }
}
