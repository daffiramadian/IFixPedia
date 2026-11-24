package com.ifixpedia.app.feature.technician.presentation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.map.presentation.CameraRequest
import com.ifixpedia.app.feature.map.presentation.MapLibreSurface
import com.ifixpedia.app.feature.map.presentation.MapPoint
import com.ifixpedia.app.feature.map.presentation.reverseGeocodePoint
import com.ifixpedia.app.feature.map.presentation.requestDeviceLocation
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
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
import com.ifixpedia.app.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val StepLabels = listOf("Data diri", "Identitas", "Profesi", "Lokasi", "Ringkasan")

@Composable
private fun OnboardingSystemBars() {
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
fun TechnicianOnboardingScreen(
    initialStatus: String,
    onNavigateToTechnicianHome: () -> Unit,
    onLogout: () -> Unit,
    viewModel: TechnicianOnboardingViewModel = hiltViewModel()
) {
    OnboardingSystemBars()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.state.collectAsState()

    val canNavigateStepBack = state.isEditingWizard && (state.currentStep > 1 || state.verificationStatus != null)
    BackHandler(enabled = canNavigateStepBack) {
        viewModel.previousStep()
    }

    LaunchedEffect(state.infoMessage) {
        val msg = state.infoMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessages()
    }

    val profilePicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    ImageUtils.uriToJpegBytes(context, uri, maxSize = 512, quality = 75)
                }
            }.onSuccess { bytes ->
                viewModel.pickProfilePhoto(uri.toString(), bytes)
            }.onFailure {
                snackbarHostState.showSnackbar("Gagal membaca foto profil.")
            }
        }
    }

    val selfiePicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    ImageUtils.uriToJpegBytes(context, uri, maxSize = 1080, quality = 78)
                }
            }.onSuccess { bytes ->
                viewModel.pickSelfiePhoto(uri.toString(), bytes)
            }.onFailure {
                snackbarHostState.showSnackbar("Gagal membaca foto selfie.")
            }
        }
    }

    val ktpPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    ImageUtils.uriToJpegBytes(context, uri, maxSize = 1280, quality = 80)
                }
            }.onSuccess { bytes ->
                viewModel.pickKtpPhoto(uri.toString(), bytes)
            }.onFailure {
                snackbarHostState.showSnackbar("Gagal membaca gambar KTP.")
            }
        }
    }

    val effectiveStatus = state.verificationStatus ?: initialStatus.takeIf { it != "unregistered" }

    Scaffold(
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            OnboardingTopBar(
                title = when {
                    state.isEditingWizard -> "Pendaftaran Mitra Teknisi"
                    effectiveStatus == VerificationStatus.ACTIVE -> "Pendaftaran Disetujui"
                    effectiveStatus == VerificationStatus.SUSPENDED -> "Status Akun Mitra"
                    else -> "Status Pendaftaran"
                },
                showBack = canNavigateStepBack,
                showRefresh = !state.isEditingWizard && effectiveStatus != VerificationStatus.ACTIVE,
                onBack = viewModel::previousStep,
                onRefresh = { viewModel.loadRegistrationState() }
            )
        }
    ) { padding ->
        if (state.isLoading && state.userId.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
            return@Scaffold
        }

        if (state.isEditingWizard) {
            WizardContent(
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                onUpdateFullName = viewModel::updateFullName,
                onUpdatePhone = viewModel::updatePhone,
                onPickProfile = { profilePicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                onPickSelfie = { selfiePicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                onUpdateKtpNumber = viewModel::updateKtpNumber,
                onPickKtp = { ktpPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                onUpdateShopName = viewModel::updateShopName,
                onUpdateBio = viewModel::updateBio,
                onUpdateExperience = viewModel::updateExperienceLabel,
                onToggleLaptop = viewModel::toggleLaptopSpecialization,
                onToggleHp = viewModel::toggleHpSpecialization,
                onUpdateServiceHours = viewModel::updateServiceHours,
                onUpdateAddress = viewModel::updateAddress,
                onUpdateCoordinates = viewModel::updateCoordinates,
                onToggleAgreement = viewModel::updateAgreedDeclaration,
                onJumpStep = viewModel::jumpToStep,
                onNext = viewModel::nextStep,
                onPrevious = viewModel::previousStep,
                onSubmit = viewModel::submitRegistration,
                onLogout = onLogout,
                onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
            )
        } else {
            VerificationGateStatusContent(
                state = state,
                status = effectiveStatus ?: VerificationStatus.PENDING,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                onRefreshStatus = { viewModel.loadRegistrationState() },
                onStartRevision = viewModel::startRevisionWizard,
                onToggleDetail = { viewModel.toggleDetailSheet(!state.showDetailSheet) },
                onNavigateToHome = onNavigateToTechnicianHome,
                onLogout = onLogout
            )
        }
    }
}

@Composable
private fun OnboardingTopBar(
    title: String,
    showBack: Boolean,
    showRefresh: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = PrimaryOrange
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MITRA TEKNISI · IFIXPEDIA",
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
            if (showRefresh) {
                IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang status",
                        tint = BrandNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardContent(
    state: TechnicianOnboardingUiState,
    modifier: Modifier = Modifier,
    onUpdateFullName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onPickProfile: () -> Unit,
    onPickSelfie: () -> Unit,
    onUpdateKtpNumber: (String) -> Unit,
    onPickKtp: () -> Unit,
    onUpdateShopName: (String) -> Unit,
    onUpdateBio: (String) -> Unit,
    onUpdateExperience: (String) -> Unit,
    onToggleLaptop: (Boolean) -> Unit,
    onToggleHp: (Boolean) -> Unit,
    onUpdateServiceHours: (String) -> Unit,
    onUpdateAddress: (String) -> Unit,
    onUpdateCoordinates: (Double, Double) -> Unit,
    onToggleAgreement: (Boolean) -> Unit,
    onJumpStep: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit,
    onLogout: () -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    Column(modifier = modifier) {
        StepProgressHeader(
            currentStep = state.currentStep,
            onSelectStep = { target ->
                if (target < state.currentStep) onJumpStep(target)
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.errorMessage?.let { error ->
                InlineAlertBanner(text = error, isError = true)
            }

            when (state.currentStep) {
                1 -> Step1PersonalData(
                    state = state,
                    onUpdateFullName = onUpdateFullName,
                    onUpdatePhone = onUpdatePhone,
                    onPickProfile = onPickProfile,
                    onPickSelfie = onPickSelfie
                )
                2 -> Step2Identity(
                    state = state,
                    onUpdateKtpNumber = onUpdateKtpNumber,
                    onPickKtp = onPickKtp
                )
                3 -> Step3ProfessionalProfile(
                    state = state,
                    onUpdateShopName = onUpdateShopName,
                    onUpdateBio = onUpdateBio,
                    onUpdateExperience = onUpdateExperience,
                    onToggleLaptop = onToggleLaptop,
                    onToggleHp = onToggleHp,
                    onUpdateServiceHours = onUpdateServiceHours
                )
                4 -> Step4WorkshopLocation(
                    state = state,
                    onUpdateAddress = onUpdateAddress,
                    onUpdateCoordinates = onUpdateCoordinates,
                    onShowSnackbar = onShowSnackbar
                )
                else -> Step5ReviewAndSubmit(
                    state = state,
                    onJumpStep = onJumpStep,
                    onToggleAgreement = onToggleAgreement
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        Surface(
            color = SurfaceWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.currentStep < 5) {
                    Button(
                        onClick = onNext,
                        enabled = !state.isSubmitting && state.uploadingSlot == null,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Lanjutkan", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Button(
                        onClick = onSubmit,
                        enabled = !state.isSubmitting && state.uploadingSlot == null,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Mengirim Pendaftaran...", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Kirim Pendaftaran Mitra", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.currentStep > 1 || state.verificationStatus != null) {
                        TextButton(onClick = onPrevious, enabled = !state.isSubmitting) {
                            Text(
                                text = if (state.currentStep > 1) "Langkah Sebelumnya" else "Kembali ke Status",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Spacer(Modifier.width(4.dp))
                    }
                    TextButton(onClick = onLogout, enabled = !state.isSubmitting) {
                        Text("Keluar", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepProgressHeader(currentStep: Int, onSelectStep: (Int) -> Unit) {
    Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderColor)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StepLabels.forEachIndexed { index, label ->
                    val stepNum = index + 1
                    val isDoneOrActive = stepNum <= currentStep
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = stepNum < currentStep) { onSelectStep(stepNum) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isDoneOrActive) PrimaryOrange else BorderColor)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            color = if (stepNum == currentStep) PrimaryOrangeDark else TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = if (stepNum == currentStep) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step1PersonalData(
    state: TechnicianOnboardingUiState,
    onUpdateFullName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onPickProfile: () -> Unit,
    onPickSelfie: () -> Unit
) {
    Text(
        text = "Kenalkan diri Anda",
        color = BrandNavy,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
    Text(
        text = "Langkah 1 dari 5 · Lengkapi identitas kontak Anda sebagai mitra teknisi.",
        color = TextMuted,
        fontFamily = InterFontFamily,
        fontSize = 12.sp
    )

    FormTextField(
        label = "Nama lengkap sesuai KTP *",
        value = state.fullName,
        onValueChange = onUpdateFullName,
        placeholder = "Contoh: Budi Santoso"
    )

    FormTextField(
        label = "Email *",
        value = state.email,
        onValueChange = {},
        placeholder = "email@contoh.com",
        readOnly = true
    )

    FormTextField(
        label = "Nomor telepon *",
        value = state.phone,
        onValueChange = onUpdatePhone,
        placeholder = "081234567890",
        keyboardType = KeyboardType.Phone,
        supportingText = "Digunakan untuk koordinasi servis (10–13 digit angka)."
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PhotoUploadTile(
            title = "Foto profil *",
            hint = "Tampak jelas untuk klien",
            previewModel = state.profilePreviewUri ?: state.photoPublicUrl,
            hasStoredFile = state.photoPath.isNotBlank() || state.hasPendingProfileBytes,
            isUploading = state.uploadingSlot == "profile",
            onPickClick = onPickProfile,
            modifier = Modifier.weight(1f)
        )
        PhotoUploadTile(
            title = "Selfie verifikasi *",
            hint = "Wajah jelas tanpa masker",
            previewModel = state.selfiePreviewUri,
            hasStoredFile = state.selfiePath.isNotBlank() || state.hasPendingSelfieBytes,
            isUploading = state.uploadingSlot == "selfie",
            onPickClick = onPickSelfie,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Step2Identity(
    state: TechnicianOnboardingUiState,
    onUpdateKtpNumber: (String) -> Unit,
    onPickKtp: () -> Unit
) {
    val nikLength = state.ktpNumber.filter { it.isDigit() }.length
    Text(
        text = "Verifikasi identitas",
        color = BrandNavy,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
    Text(
        text = "Langkah 2 dari 5 · Pastikan data sesuai dengan KTP asli.",
        color = TextMuted,
        fontFamily = InterFontFamily,
        fontSize = 12.sp
    )

    InlineAlertBanner(
        text = "Dokumen KTP disimpan di bucket privat dan hanya dapat ditinjau oleh admin untuk verifikasi mitra.",
        isError = false
    )

    FormTextField(
        label = "Nomor NIK / KTP *",
        value = state.ktpNumber,
        onValueChange = onUpdateKtpNumber,
        placeholder = "16 digit NIK",
        keyboardType = KeyboardType.Number,
        supportingText = "$nikLength/16 digit"
    )

    PhotoUploadTile(
        title = "Unggah KTP *",
        hint = "JPG/PNG, pastikan seluruh sudut kartu terlihat dan NIK terbaca.",
        previewModel = state.ktpPreviewUri,
        hasStoredFile = state.ktpPhotoPath.isNotBlank() || state.hasPendingKtpBytes,
        isUploading = state.uploadingSlot == "ktp",
        onPickClick = onPickKtp,
        modifier = Modifier.fillMaxWidth(),
        imageHeight = 140
    )
}

@Composable
private fun Step3ProfessionalProfile(
    state: TechnicianOnboardingUiState,
    onUpdateShopName: (String) -> Unit,
    onUpdateBio: (String) -> Unit,
    onUpdateExperience: (String) -> Unit,
    onToggleLaptop: (Boolean) -> Unit,
    onToggleHp: (Boolean) -> Unit,
    onUpdateServiceHours: (String) -> Unit
) {
    Text(
        text = "Profil profesional",
        color = BrandNavy,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
    Text(
        text = "Langkah 3 dari 5 · Informasi ini akan tampil di profil publik mitra setelah disetujui.",
        color = TextMuted,
        fontFamily = InterFontFamily,
        fontSize = 12.sp
    )

    FormTextField(
        label = "Nama bengkel / nama tampil *",
        value = state.shopName,
        onValueChange = onUpdateShopName,
        placeholder = "Contoh: Budi Tech Repair"
    )

    FormTextField(
        label = "Deskripsi profesional *",
        value = state.bio,
        onValueChange = onUpdateBio,
        placeholder = "Jelaskan keahlian perbaikan laptop atau HP Anda",
        singleLine = false,
        minLines = 3
    )

    FormTextField(
        label = "Pengalaman perbaikan *",
        value = state.experienceLabel,
        onValueChange = onUpdateExperience,
        placeholder = "Contoh: 6 tahun · sejak 2020"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Spesialisasi *",
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SpecializationSelectCard(
                label = "Servis Laptop",
                selected = state.laptopSelected,
                onClick = { onToggleLaptop(!state.laptopSelected) },
                modifier = Modifier.weight(1f)
            )
            SpecializationSelectCard(
                label = "Servis HP",
                selected = state.hpSelected,
                onClick = { onToggleHp(!state.hpSelected) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    FormTextField(
        label = "Jam layanan *",
        value = state.serviceHours,
        onValueChange = onUpdateServiceHours,
        placeholder = "Contoh: Senin–Sabtu · 09.00–18.00 WIB"
    )
}

@Composable
private fun Step4WorkshopLocation(
    state: TechnicianOnboardingUiState,
    onUpdateAddress: (String) -> Unit,
    onUpdateCoordinates: (Double, Double) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cameraRequestId by remember { mutableIntStateOf(0) }
    val selectedPoint = MapPoint(state.latitude, state.longitude)
    var cameraTarget by remember { mutableStateOf(selectedPoint) }
    var zoomLevel by remember { mutableStateOf(13.8) }
    var isMapPickerOpen by remember { mutableStateOf(false) }
    var pendingPickerPoint by remember { mutableStateOf(selectedPoint) }
    var pickerCameraRequestId by remember { mutableIntStateOf(0) }
    var pickerCameraTarget by remember { mutableStateOf(selectedPoint) }
    var pickerZoomLevel by remember { mutableStateOf(13.8) }
    var pickerResolvedAddress by remember { mutableStateOf<String?>(null) }
    var previewAddressPoint by remember { mutableStateOf<MapPoint?>(null) }

    fun lookupFormAddress(point: MapPoint) {
        scope.launch {
            reverseGeocodePoint(context, point)?.let(onUpdateAddress)
        }
    }

    LaunchedEffect(isMapPickerOpen, pendingPickerPoint) {
        if (!isMapPickerOpen) return@LaunchedEffect
        delay(600)
        pickerResolvedAddress = reverseGeocodePoint(context, pendingPickerPoint)
    }

    LaunchedEffect(previewAddressPoint, isMapPickerOpen) {
        if (isMapPickerOpen) return@LaunchedEffect
        val point = previewAddressPoint ?: return@LaunchedEffect
        delay(600)
        reverseGeocodePoint(context, point)?.let { address ->
            onUpdateAddress(address)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            scope.launch {
                val loc = requestDeviceLocation(context)
                if (loc != null) {
                    val point = MapPoint(loc.latitude, loc.longitude)
                    if (isMapPickerOpen) {
                        pendingPickerPoint = point
                        pickerCameraTarget = point
                        pickerCameraRequestId++
                    } else {
                        onUpdateCoordinates(point.latitude, point.longitude)
                        cameraTarget = point
                        cameraRequestId++
                        lookupFormAddress(point)
                    }
                } else {
                    onShowSnackbar("Lokasi perangkat belum tersedia. Geser pin peta secara manual.")
                }
            }
        } else {
            onShowSnackbar("Izin lokasi ditolak. Geser pin peta secara manual.")
        }
    }

    Text(
        text = "Tentukan lokasi bengkel",
        color = BrandNavy,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
    Text(
        text = "Langkah 4 dari 5 · Gunakan lokasi Anda atau pilih titik bengkel di peta.",
        color = TextMuted,
        fontFamily = InterFontFamily,
        fontSize = 12.sp
    )

    FormTextField(
        label = "Alamat bengkel *",
        value = state.address,
        onValueChange = onUpdateAddress,
        placeholder = "Contoh: Jl. Melati No. 18, Lowokwaru, Malang",
        singleLine = false,
        minLines = 2
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = {
                val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                if (fineGranted || coarseGranted) {
                    scope.launch {
                        requestDeviceLocation(context)?.let { loc ->
                            val point = MapPoint(loc.latitude, loc.longitude)
                            onUpdateCoordinates(point.latitude, point.longitude)
                            cameraTarget = point
                            cameraRequestId++
                            lookupFormAddress(point)
                        } ?: onShowSnackbar("Lokasi perangkat belum tersedia. Geser pin peta manual.")
                    }
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                    )
                }
            },
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, BorderColor),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier.weight(1f).height(46.dp)
        ) {
            Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(16.dp))
            Text("  Lokasi saya", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
        }
        OutlinedButton(
            onClick = {
                previewAddressPoint = null
                pickerResolvedAddress = null
                pendingPickerPoint = selectedPoint
                pickerCameraTarget = selectedPoint
                pickerZoomLevel = zoomLevel
                pickerCameraRequestId = 1
                isMapPickerOpen = true
            },
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, PrimaryOrange),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier.weight(1f).height(46.dp)
        ) {
            Icon(Icons.Outlined.Place, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
            Text("  Pilih di peta", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEAF0EB))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
    ) {
        if (!isMapPickerOpen) {
            MapLibreSurface(
                modifier = Modifier.fillMaxSize(),
                initialCenter = selectedPoint,
                technicians = emptyList(),
                selectedTechnicianId = null,
                clientLocation = null,
                route = emptyList(),
                cameraRequest = if (cameraRequestId > 0) CameraRequest(cameraRequestId, cameraTarget, zoomLevel) else null,
                selectableCenter = true,
                prioritizeTouchGestures = true,
                onCenterSettled = { settled ->
                    val moved = kotlin.math.abs(settled.latitude - selectedPoint.latitude) > 0.00003 ||
                        kotlin.math.abs(settled.longitude - selectedPoint.longitude) > 0.00003
                    onUpdateCoordinates(settled.latitude, settled.longitude)
                    if (moved) previewAddressPoint = settled
                }
            )

            TechnicianMapZoomControls(
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                onZoomIn = {
                    cameraTarget = selectedPoint
                    zoomLevel = (zoomLevel + 1.0).coerceAtMost(19.0)
                    cameraRequestId++
                },
                onZoomOut = {
                    cameraTarget = selectedPoint
                    zoomLevel = (zoomLevel - 1.0).coerceAtLeast(4.0)
                    cameraRequestId++
                }
            )
        }
    }

    SectionCard {
        Text("Titik bengkel terpilih", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(
            text = state.shopName.ifBlank { "Bengkel Anda" },
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
        )
        Text(
            text = "Koordinat ${String.format(Locale.US, "%.5f, %.5f", state.latitude, state.longitude)}",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 11.sp
        )
    }

    if (isMapPickerOpen) {
        Dialog(
            onDismissRequest = { isMapPickerOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
                MapLibreSurface(
                    modifier = Modifier.fillMaxSize(),
                    initialCenter = pendingPickerPoint,
                    technicians = emptyList(),
                    selectedTechnicianId = null,
                    clientLocation = null,
                    route = emptyList(),
                    cameraRequest = if (pickerCameraRequestId > 0) {
                        CameraRequest(pickerCameraRequestId, pickerCameraTarget, pickerZoomLevel)
                    } else null,
                    selectableCenter = true,
                    prioritizeTouchGestures = true,
                    onCenterSettled = {
                        pendingPickerPoint = it
                        pickerResolvedAddress = null
                    }
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = RoundedCornerShape(50), color = SurfaceWhite, shadowElevation = 5.dp) {
                        IconButton(onClick = { isMapPickerOpen = false }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = BrandNavy)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        shadowElevation = 5.dp,
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text("Lokasi bengkel", color = TextMuted, fontFamily = InterFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Text(
                                pickerResolvedAddress ?: String.format(Locale.US, "%.5f, %.5f", pendingPickerPoint.latitude, pendingPickerPoint.longitude),
                                color = TextDark,
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = SurfaceWhite, shadowElevation = 5.dp) {
                        IconButton(
                            onClick = {
                                val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fineGranted || coarseGranted) {
                                    scope.launch {
                                        requestDeviceLocation(context)?.let { location ->
                                            val point = MapPoint(location.latitude, location.longitude)
                                            pendingPickerPoint = point
                                            pickerCameraTarget = point
                                            pickerCameraRequestId++
                                            pickerResolvedAddress = null
                                        } ?: onShowSnackbar("Lokasi perangkat belum tersedia.")
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                                    )
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = "Pusatkan ke lokasi saya", tint = BrandNavy)
                        }
                    }
                }

                TechnicianMapZoomControls(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 190.dp),
                    onZoomIn = {
                        pickerCameraTarget = pendingPickerPoint
                        pickerZoomLevel = (pickerZoomLevel + 1.0).coerceAtMost(19.0)
                        pickerCameraRequestId++
                    },
                    onZoomOut = {
                        pickerCameraTarget = pendingPickerPoint
                        pickerZoomLevel = (pickerZoomLevel - 1.0).coerceAtLeast(4.0)
                        pickerCameraRequestId++
                    }
                )

                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    color = SurfaceWhite,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(38.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(BorderColor)
                        )
                        Text("Lokasi bengkel terpilih", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        pickerResolvedAddress?.let { address ->
                            Text(address, color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            "Koordinat ${String.format(Locale.US, "%.5f, %.5f", pendingPickerPoint.latitude, pendingPickerPoint.longitude)}",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = {
                                val confirmedPoint = pendingPickerPoint
                                val confirmedAddress = pickerResolvedAddress
                                cameraTarget = confirmedPoint
                                zoomLevel = pickerZoomLevel
                                cameraRequestId++
                                onUpdateCoordinates(confirmedPoint.latitude, confirmedPoint.longitude)
                                isMapPickerOpen = false
                                if (confirmedAddress != null) {
                                    onUpdateAddress(confirmedAddress)
                                } else {
                                    lookupFormAddress(confirmedPoint)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Gunakan titik bengkel", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicianMapZoomControls(
    modifier: Modifier = Modifier,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit
) {
    Column(
        modifier = modifier
            .width(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderColor, RoundedCornerShape(10.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onZoomIn, modifier = Modifier.size(44.dp)) {
            Text("+", color = TextDark, fontFamily = InterFontFamily, fontSize = 22.sp)
        }
        HorizontalDivider(color = BorderColor)
        IconButton(onClick = onZoomOut, modifier = Modifier.size(44.dp)) {
            Text("−", color = TextDark, fontFamily = InterFontFamily, fontSize = 22.sp)
        }
    }
}

@Composable
private fun Step5ReviewAndSubmit(
    state: TechnicianOnboardingUiState,
    onJumpStep: (Int) -> Unit,
    onToggleAgreement: (Boolean) -> Unit
) {
    Text(
        text = "Periksa pendaftaran",
        color = BrandNavy,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
    Text(
        text = "Langkah 5 dari 5 · Pastikan seluruh data sudah benar sebelum dikirim ke admin.",
        color = TextMuted,
        fontFamily = InterFontFamily,
        fontSize = 12.sp
    )

    SectionCard {
        Text("Data diri & identitas", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        SummaryRow("Nama lengkap", state.fullName)
        SummaryRow("Email", state.email)
        SummaryRow("Telepon", state.phone)
        SummaryRow("NIK KTP", maskNik(state.ktpNumber))
        SummaryRow("Dokumen", "Foto profil, selfie, dan KTP siap")
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = { onJumpStep(1) },
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ubah Data Diri", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }

    SectionCard {
        Text("Profil & lokasi", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        SummaryRow("Nama bengkel", state.shopName)
        SummaryRow("Spesialisasi", state.specializationSummary)
        SummaryRow("Pengalaman", state.experienceLabel)
        SummaryRow("Jam layanan", state.serviceHours)
        SummaryRow("Alamat", state.address)
        SummaryRow("Koordinat", String.format(Locale.US, "%.5f, %.5f", state.latitude, state.longitude))
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = { onJumpStep(3) },
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ubah Profil atau Lokasi", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleAgreement(!state.agreedDeclaration) }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.agreedDeclaration,
                onCheckedChange = onToggleAgreement,
                colors = CheckboxDefaults.colors(checkedColor = PrimaryOrange)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Saya menyatakan seluruh informasi benar dan menyetujui peninjauan manual oleh admin.",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }

    InlineAlertBanner(
        text = "Pendaftaran tidak langsung mengaktifkan akun mitra. Anda akan menerima hasil verifikasi setelah ditinjau admin.",
        isError = false
    )
}

@Composable
private fun VerificationGateStatusContent(
    state: TechnicianOnboardingUiState,
    status: String,
    modifier: Modifier = Modifier,
    onRefreshStatus: () -> Unit,
    onStartRevision: () -> Unit,
    onToggleDetail: () -> Unit,
    onNavigateToHome: () -> Unit,
    onLogout: () -> Unit
) {
    val scroll = rememberScrollState()
    val isActive = status.equals(VerificationStatus.ACTIVE, ignoreCase = true)
    val isSuspended = status.equals(VerificationStatus.SUSPENDED, ignoreCase = true)
    val needsAction = status.equals(VerificationStatus.NEEDS_REVISION, ignoreCase = true) ||
        status.equals(VerificationStatus.REJECTED, ignoreCase = true)

    Column(
        modifier = modifier
            .verticalScroll(scroll)
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isActive) {
            Surface(
                color = SuccessContainer,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OnSuccessContainer, modifier = Modifier.size(16.dp))
                    Text("Disetujui", color = OnSuccessContainer, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Text(
                text = "Selamat bergabung, ${state.fullName.ifBlank { state.shopName }}!",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
            Text(
                text = "Pendaftaran mitra Anda telah disetujui. Sekarang Anda dapat menerima pesanan servis melalui iFixPedia.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            SectionCard {
                Text(state.shopName.ifBlank { "Bengkel Mitra" }, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(color = SuccessContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        "Mitra Terverifikasi",
                        color = OnSuccessContainer,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = listOf(state.specializationSummary, state.address)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = onNavigateToHome,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Ke Beranda Teknisi", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
            return@Column
        }

        val (badgeText, badgeBg, badgeFg, headline, description) = when {
            status.equals(VerificationStatus.NEEDS_REVISION, ignoreCase = true) -> GateStatusMeta(
                badge = "Perlu Perbaikan",
                bg = OrangeContainer,
                fg = OnOrangeContainer,
                headline = "Pendaftaran perlu diperbaiki",
                desc = "Admin meminta beberapa perbaikan sebelum melanjutkan verifikasi akun mitra Anda."
            )
            status.equals(VerificationStatus.REJECTED, ignoreCase = true) -> GateStatusMeta(
                badge = "Ditolak",
                bg = ErrorContainer,
                fg = OnErrorContainer,
                headline = "Pendaftaran ditolak",
                desc = "Pendaftaran Anda belum memenuhi persyaratan. Periksa catatan admin lalu ajukan kembali."
            )
            isSuspended -> GateStatusMeta(
                badge = "Dinonaktifkan",
                bg = ErrorContainer,
                fg = OnErrorContainer,
                headline = "Akun mitra dinonaktifkan",
                desc = "Akun mitra Anda sementara dinonaktifkan oleh admin dan tidak tampil di peta pencarian klien."
            )
            else -> GateStatusMeta(
                badge = "Menunggu Verifikasi",
                bg = OrangeContainer,
                fg = OnOrangeContainer,
                headline = "Pendaftaran Sedang Ditinjau",
                desc = "Admin sedang memeriksa identitas, profil profesional, dan lokasi bengkel Anda."
            )
        }

        Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
            Text(
                text = badgeText,
                color = badgeFg,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Text(text = headline, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
        Text(text = description, color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp, lineHeight = 19.sp)

        if ((needsAction || isSuspended) && !state.rejectionReason.isNullOrBlank()) {
            InlineAlertBanner(
                text = "Catatan admin: ${state.rejectionReason}",
                isError = true
            )
        }

        SectionCard {
            Text("Ringkasan pendaftaran", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            SummaryRow("Referensi", "REG-${state.userId.take(6).uppercase(Locale.US)}")
            SummaryRow("Nama", state.fullName.ifBlank { "-" })
            SummaryRow("Bengkel", state.shopName.ifBlank { "-" })
            SummaryRow("Spesialisasi", state.specializationSummary)
            SummaryRow("Diajukan", formatOrderTimestamp(state.createdAt).ifBlank { "Baru dikirim" })

            if (state.showDetailSheet) {
                HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))
                SummaryRow("Email", state.email.ifBlank { "-" })
                SummaryRow("Telepon", state.phone.ifBlank { "-" })
                SummaryRow("NIK KTP", maskNik(state.ktpNumber))
                SummaryRow("Pengalaman", state.experienceLabel.ifBlank { "-" })
                SummaryRow("Jam layanan", state.serviceHours.ifBlank { "-" })
                SummaryRow("Alamat", state.address.ifBlank { "-" })
                SummaryRow("Koordinat", String.format(Locale.US, "%.5f, %.5f", state.latitude, state.longitude))
            }
        }

        InlineAlertBanner(
            text = "Akun belum dapat menerima pesanan atau tampil di peta. Setiap masuk kembali akan diarahkan ke status pendaftaran ini.",
            isError = false
        )

        if (needsAction) {
            Button(
                onClick = onStartRevision,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Perbaiki Pendaftaran", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onRefreshStatus,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("Muat Ulang Status", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Button(
                onClick = onRefreshStatus,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Muat Ulang Status", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onToggleDetail,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text(
                    text = if (state.showDetailSheet) "Sembunyikan Detail" else "Lihat Detail Pendaftaran",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ErrorRed),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Text("Keluar dari Akun", color = ErrorRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
        }
    }
}

private data class GateStatusMeta(
    val badge: String,
    val bg: Color,
    val fg: Color,
    val headline: String,
    val desc: String
)

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = value.ifBlank { "-" },
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun InlineAlertBanner(text: String, isError: Boolean) {
    Surface(
        color = if (isError) ErrorContainer else PrimaryOrangeLight,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isError) ErrorRed.copy(alpha = 0.35f) else PrimaryOrange.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = if (isError) OnErrorContainer else PrimaryOrangeDark,
                modifier = Modifier.size(16.dp).padding(top = 1.dp)
            )
            Text(
                text = text,
                color = if (isError) OnErrorContainer else TextDark,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    supportingText: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            enabled = !readOnly,
            singleLine = singleLine,
            minLines = minLines,
            placeholder = {
                Text(placeholder, color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp)
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = BorderColor,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                disabledContainerColor = SurfaceWhite,
                disabledTextColor = TextMuted
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun PhotoUploadTile(
    title: String,
    hint: String,
    previewModel: Any?,
    hasStoredFile: Boolean,
    isUploading: Boolean,
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Int = 104
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (hasStoredFile) SuccessGreen.copy(alpha = 0.5f) else BorderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BackgroundLight)
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isUploading -> {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = PrimaryOrange)
                    }
                    previewModel != null -> {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    hasStoredFile -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(24.dp))
                            Text("Sudah terunggah", color = SuccessGreen, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                    }
                    else -> {
                        Text("Belum dipilih", color = TextMuted, fontFamily = InterFontFamily, fontSize = 11.sp)
                    }
                }
            }
            Text(hint, color = TextMuted, fontFamily = InterFontFamily, fontSize = 10.sp, lineHeight = 14.sp)
            OutlinedButton(
                onClick = onPickClick,
                enabled = !isUploading,
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.fillMaxWidth().height(38.dp)
            ) {
                Text(
                    text = if (hasStoredFile) "Ganti Foto" else "Pilih Foto",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SpecializationSelectCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) PrimaryOrangeLight else SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (selected) PrimaryOrange else BorderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (selected) PrimaryOrange else SurfaceWhite)
                    .border(1.dp, if (selected) PrimaryOrange else BorderColor, RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
            Text(
                text = label,
                color = if (selected) PrimaryOrangeDark else TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}

private fun maskNik(nik: String): String {
    val digits = nik.filter { it.isDigit() }
    if (digits.length < 4) return "-"
    return "**** **** **** ${digits.takeLast(4)}"
}
