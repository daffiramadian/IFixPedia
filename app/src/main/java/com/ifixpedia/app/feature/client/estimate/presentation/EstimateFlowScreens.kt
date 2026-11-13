package com.ifixpedia.app.feature.client.estimate.presentation

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.ErrorRed
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted
import com.ifixpedia.app.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val EstimateErrorBg: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2)
private val EstimateErrorBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF7F1D1D) else Color(0xFFFECACA)
private val EstimateHighlightBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF7C2D12) else Color(0xFFFED7AA)

@Composable
private fun Section02TopBar(
    title: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.section00_arrow_back),
                contentDescription = "Kembali",
                tint = PrimaryOrange,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onBack)
            )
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
                    text = title,
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
            }
            Icon(
                painter = painterResource(R.drawable.section00_bell),
                contentDescription = "Notifikasi",
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
    }
}

@Composable
private fun StepPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(PrimaryOrangeLight)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = PrimaryOrangeDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) PrimaryOrangeLight else SurfaceWhite,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) PrimaryOrange else BorderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                color = if (selected) PrimaryOrangeDark else TextDark,
                fontFamily = InterFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.5.sp,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatBrandAndModel(brand: String, model: String): String {
    val b = brand.trim()
    val m = model.trim()
    val combined = when {
        m.isBlank() -> b
        b.isBlank() || m.startsWith(b, ignoreCase = true) -> m
        else -> "$b $m"
    }
    val words = combined.split(Regex("\\s+")).filter { it.isNotBlank() }
    return if (words.size >= 2 && words[0].equals(words[1], ignoreCase = true)) {
        words.drop(1).joinToString(" ")
    } else {
        words.joinToString(" ")
    }
}

@Composable
fun DeviceProblemScreen(
    viewModel: EstimateViewModel,
    onBack: () -> Unit,
    onNextStep: () -> Unit
) {
    ClientSystemBars()
    val state by viewModel.state.collectAsState()
    val brands = if (state.category == DeviceCategory.HP) viewModel.hpBrands else viewModel.laptopBrands
    var brandDropdownExpanded by remember { mutableStateOf(false) }
    var urgencyDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section02TopBar(
            title = "Masalah perangkat",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            StepPill("Langkah 1 dari 2 · Perangkat")
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Ceritakan Masalah Perangkat Anda",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(14.dp))

            // Category chips: Laptop / HP
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip(
                    label = "Laptop",
                    selected = state.category == DeviceCategory.LAPTOP,
                    onClick = { viewModel.selectCategory(DeviceCategory.LAPTOP) }
                )
                SelectChip(
                    label = "HP",
                    selected = state.category == DeviceCategory.HP,
                    onClick = { viewModel.selectCategory(DeviceCategory.HP) }
                )
            }

            Spacer(Modifier.height(18.dp))

            // Brand dropdown
            Text(
                text = "Merek perangkat *",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { brandDropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.brand,
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp
                        )
                        Icon(
                            painter = painterResource(R.drawable.section02_chevron_down),
                            contentDescription = "Pilih merek",
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = brandDropdownExpanded,
                    onDismissRequest = { brandDropdownExpanded = false },
                    modifier = Modifier.background(SurfaceWhite)
                ) {
                    brands.forEach { brandName ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = brandName,
                                    color = TextDark,
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                viewModel.updateBrand(brandName)
                                brandDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Model optional
            Text(
                text = "Model perangkat (opsional)",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.model,
                onValueChange = { viewModel.updateModel(it) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (state.category == DeviceCategory.HP) "Contoh: Galaxy A54 / iPhone 13" else "Contoh: VivoBook 14 A416",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp
                    )
                },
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

            // Description *
            Text(
                text = "Deskripsi kerusakan *",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.description,
                onValueChange = { viewModel.updateDescription(it) },
                isError = state.step1Error != null,
                placeholder = {
                    Text(
                        text = "Apa yang terjadi pada perangkat Anda?",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    errorContainerColor = SurfaceWhite,
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = BorderColor,
                    errorBorderColor = ErrorRed,
                    focusedTextColor = TextDark,
                    unfocusedTextColor = TextDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            Spacer(Modifier.height(6.dp))
            if (state.step1Error != null) {
                Text(
                    text = state.step1Error.orEmpty(),
                    color = ErrorRed,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    text = "Jelaskan gejala kerusakan, kapan masalah mulai terjadi, dan kondisi perangkat saat ini.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Urgency *
            Text(
                text = "Tingkat urgensi *",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { urgencyDropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.urgency,
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp
                        )
                        Icon(
                            painter = painterResource(R.drawable.section02_chevron_down),
                            contentDescription = "Pilih tingkat urgensi",
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = urgencyDropdownExpanded,
                    onDismissRequest = { urgencyDropdownExpanded = false },
                    modifier = Modifier.background(SurfaceWhite)
                ) {
                    viewModel.urgencyOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    color = if (state.urgency == option) PrimaryOrangeDark else TextDark,
                                    fontFamily = InterFontFamily,
                                    fontWeight = if (state.urgency == option) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                viewModel.selectUrgency(option)
                                urgencyDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            if (state.step1Error != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = EstimateErrorBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EstimateErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.section01_alert_icon),
                            contentDescription = "Peringatan",
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Lengkapi deskripsi agar estimasi awal lebih sesuai dengan masalah Anda.",
                            color = ErrorRed,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Data Anda akan terbawa ke langkah berikutnya.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { viewModel.validateStep1AndProceed(onNextStep) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Lanjut ke Foto & Kontak",
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun PhotoContactScreen(
    viewModel: EstimateViewModel,
    onBack: () -> Unit,
    onEstimateSuccess: () -> Unit
) {
    ClientSystemBars()
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var photoDecodeError by remember { mutableStateOf<String?>(null) }

    val pickPhotoLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        ImageUtils.uriToJpegBytes(context, uri, maxSize = 1024, quality = 80)
                    }
                }.onSuccess { bytes ->
                    photoDecodeError = null
                    viewModel.addPhoto(SelectedPhotoItem(uri.toString(), bytes))
                }.onFailure { err ->
                    photoDecodeError = err.message ?: "Gagal membaca foto."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section02TopBar(
            title = "Foto dan kontak",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            StepPill("Langkah 2 dari 2 · Kontak")
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Lengkapi permintaan Anda",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Foto membantu teknisi memahami kondisi awal perangkat.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Foto kerusakan (opsional)",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))

            if (state.photos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.photos.forEachIndexed { index, item ->
                        val bitmap = remember(item.bytes) {
                            BitmapFactory.decodeByteArray(item.bytes, 0, item.bytes.size)?.asImageBitmap()
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "Foto kerusakan ${index + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .clickable { viewModel.removePhoto(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "×",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (state.photos.size < 2) {
                OutlinedButton(
                    onClick = {
                        pickPhotoLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = "+ Tambah Foto",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "${state.photos.size} foto terlampir · JPG / PNG, maks. 2 foto",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )

            if (photoDecodeError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = photoDecodeError.orEmpty(),
                    color = ErrorRed,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Nama kontak *",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.contactName,
                onValueChange = { viewModel.updateContactName(it) },
                singleLine = true,
                placeholder = { Text("Nadia Putri", color = TextMuted) },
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
                text = "Nomor telepon *",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.contactPhone,
                onValueChange = { viewModel.updateContactPhone(it) },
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
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kontak dibagikan sesuai kebutuhan setelah booking diterima.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val brandModel = formatBrandAndModel(state.brand, state.model)
                    val deviceSummary = buildString {
                        append(if (state.category == DeviceCategory.HP) "HP" else "Laptop")
                        if (brandModel.isNotBlank()) append(" · $brandModel")
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Perangkat",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(0.35f)
                        )
                        Text(
                            text = deviceSummary,
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Urgensi",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(0.35f)
                        )
                        Text(
                            text = state.urgency,
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                }
            }

            val combinedError = state.step2Error ?: state.estimateError
            if (combinedError != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = EstimateErrorBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EstimateErrorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = combinedError,
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { viewModel.submitEstimate(onEstimateSuccess) },
                enabled = !state.isEstimating,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isEstimating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "Menganalisis dengan AI...",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "Lihat Estimasi Biaya",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                enabled = !state.isEstimating,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Kembali ke Deskripsi",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun EstimateResultScreen(
    viewModel: EstimateViewModel,
    onBackToHome: () -> Unit,
    onRefineDescription: () -> Unit
) {
    ClientSystemBars()
    val state by viewModel.state.collectAsState()
    val estimation = state.currentEstimation
    var showFindTechDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section02TopBar(
            title = "Estimasi biaya",
            onBack = onBackToHome
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Estimasi Biaya Servis",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Gambaran awal untuk membantu Anda memulai diskusi.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(16.dp))

            if (estimation == null) {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Data estimasi tidak ditemukan. Silakan buat estimasi baru.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                // Device summary card
                val brandModel = formatBrandAndModel(estimation.brand, estimation.model)
                val deviceTitle = buildString {
                    append(if (estimation.category == DeviceCategory.HP) "HP" else "Laptop")
                    if (brandModel.isNotBlank()) append(" · $brandModel")
                }
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StepPill(deviceTitle)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = estimation.problemHeadline.ifBlank { estimation.description },
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // AI Price Highlight Card
                Surface(
                    color = PrimaryOrangeLight,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EstimateHighlightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.section02_ai_sparkle),
                                contentDescription = null,
                                tint = PrimaryOrangeDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Estimasi awal",
                                color = PrimaryOrangeDark,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val priceRangeText = "${formatRupiah(estimation.estimatedMin)}–${formatRupiah(estimation.estimatedMax)}"
                        val priceFontSize = when {
                            priceRangeText.length <= 19 -> 24.sp
                            priceRangeText.length <= 23 -> 20.sp
                            else -> 18.sp
                        }
                        Text(
                            text = priceRangeText,
                            color = BrandNavy,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = priceFontSize,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Referensi pasar dan gejala kerusakan. Bukan harga final.",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // AI summary card
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.section00_info),
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                text = "Bantuan AI & referensi pasar",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = estimation.aiSummary.ifBlank {
                                    "Perkiraan biaya dihitung berdasarkan gejala yang Anda tulis dan referensi biaya servis. Tidak menggantikan pemeriksaan teknisi."
                                },
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                if (estimation.costFactors.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Faktor yang Memengaruhi Biaya",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            estimation.costFactors.forEach { factor ->
                                Text(
                                    text = "• $factor",
                                    color = TextMuted,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Disclaimer box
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
                        text = "Estimasi ini merupakan perkiraan awal, bukan harga final. Biaya sebenarnya dapat berbeda berdasarkan kondisi perangkat dan hasil pemeriksaan teknisi. Harga akhir ditentukan melalui kesepakatan antara klien dan teknisi.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { showFindTechDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Cari Teknisi",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRefineDescription,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Perbaiki Deskripsi",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showFindTechDialog) {
        AlertDialog(
            onDismissRequest = { showFindTechDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Estimasi Tersimpan",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Hasil estimasi biaya Anda sudah siap dan tersimpan. Fitur Peta & Penemuan Teknisi (Section 03) akan terhubung pada tahap berikutnya.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFindTechDialog = false
                        onBackToHome()
                    }
                ) {
                    Text("Kembali ke Beranda", color = PrimaryOrange, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}
