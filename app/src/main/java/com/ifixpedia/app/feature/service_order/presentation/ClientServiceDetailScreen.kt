package com.ifixpedia.app.feature.service_order.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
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

@Composable
fun ClientServiceDetailScreen(
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenTechnicianProfile: (String) -> Unit = {},
    viewModel: ClientServiceDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadOrder()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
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
                        text = "Status Servis",
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    )
                }
                IconButton(onClick = { viewModel.loadOrder() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang",
                        tint = TextMuted
                    )
                }
            }
            HorizontalDivider(color = BorderColor, thickness = 1.dp)
        }

        if (state.isLoading && state.order == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
            return
        }

        val order = state.order
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.error ?: "Pesanan tidak ditemukan.",
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { viewModel.loadOrder() }) {
                        Text("Coba Lagi", color = BrandNavy)
                    }
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            state.error?.let { err ->
                Surface(
                    color = if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            state.actionSuccessMessage?.let { msg ->
                Surface(
                    color = if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        color = SuccessGreen,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Header Status + Order Summary Card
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
                            color = BrandNavy,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CategoryBadge(order.categoryLabel)
                            OrderStatusBadge(order.status)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = order.shopName,
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { onOpenTechnicianProfile(order.technicianId) }
                    )
                    Text(
                        text = "Teknisi: ${order.technicianName}",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp
                    )
                    if (!order.shopAddress.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = order.shopAddress,
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = BorderColor, thickness = 1.dp)
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = order.description,
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (order.finalPrice != null) "Harga disepakati" else "Estimasi awal",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (order.finalPrice != null) {
                                formatOrderRupiah(order.finalPrice)
                            } else {
                                formatEstimatedRange(order)
                            },
                            color = if (order.finalPrice != null) SuccessGreen else BrandNavy,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    val createdLabel = formatOrderTimestamp(order.createdAt)
                    if (createdLabel.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Dibuat: $createdLabel",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        )
                    }

                    if (!order.rejectionReason.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = PrimaryOrangeLight,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Catatan: ${order.rejectionReason}",
                                color = PrimaryOrangeDark,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (!order.completionNote.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hasil perbaikan: ${order.completionNote}",
                                color = SuccessGreen,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            if (order.status == ServiceStatus.PENDING) {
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
                        text = "Menunggu konfirmasi teknisi. Ruang chat akan terbuka otomatis setelah teknisi menerima permintaan ini.",
                        color = PrimaryOrangeDark,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }

            // Timeline Progress
            ServiceProgressTimelineCard(order = order)

            // Structured Meeting Offer (when proposed)
            MeetingOfferSectionCard(
                offer = state.meetingOffer,
                orderStatus = order.status,
                isClient = true,
                isTechnician = false,
                isBusy = state.isSubmittingAction,
                onAcceptOffer = { viewModel.respondMeetingOffer("accepted") },
                onRejectOffer = { viewModel.respondMeetingOffer("rejected") }
            )

            // Context Action Buttons
            if (order.isChatActive) {
                Button(
                    onClick = { onOpenChat(order.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Buka Chat Teknisi",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = { showReportDialog = true },
                    enabled = !state.isSubmittingAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "Laporkan Kendala Servis",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            if (order.status == ServiceStatus.PENDING) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    enabled = !state.isSubmittingAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (state.isSubmittingAction) "Membatalkan..." else "Batalkan Permintaan",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            // Review section when COMPLETED
            if (order.status == ServiceStatus.COMPLETED) {
                val review = state.existingReview
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (review == null) {
                            Text(
                                text = "Bagaimana pengalaman Anda?",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                (1..5).forEach { star ->
                                    IconButton(onClick = { viewModel.onRatingChange(star) }) {
                                        Icon(
                                            imageVector = if (star <= state.ratingInput) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "$star bintang",
                                            tint = if (star <= state.ratingInput) PrimaryOrange else TextMuted,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = state.commentInput,
                                onValueChange = viewModel::onCommentChange,
                                placeholder = { Text("Tulis ulasan layanan teknisi...", color = TextMuted) },
                                minLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryOrange,
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = TextDark,
                                    unfocusedTextColor = TextDark
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = viewModel::submitReview,
                                enabled = !state.isSubmittingAction,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (state.isSubmittingAction) "Mengirim..." else "Kirim Ulasan",
                                    color = Color.White,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Ulasan Terkirim · ${review.rating}/5",
                                        color = SuccessGreen,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row {
                                repeat(review.rating) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (review.comment.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = review.comment,
                                    color = TextDark,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isSubmittingAction) showCancelDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Batalkan permintaan servis?", color = BrandNavy, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Permintaan belum diterima teknisi. Jika dibatalkan, teknisi tidak dapat menerima pesanan ini lagi.",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSubmittingAction,
                    onClick = {
                        showCancelDialog = false
                        viewModel.cancelOrder()
                    }
                ) {
                    Text("Ya, Batalkan", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmittingAction,
                    onClick = { showCancelDialog = false }
                ) {
                    Text("Kembali", color = TextMuted)
                }
            }
        )
    }

    val activeOrder = state.order
    if (showReportDialog && activeOrder != null) {
        ReportIssueDialog(
            orderCode = activeOrder.orderCode,
            isBusy = state.isSubmittingAction,
            onDismiss = { showReportDialog = false },
            onSubmit = { title, desc, excerpt ->
                showReportDialog = false
                viewModel.submitReport(title, desc, excerpt)
            }
        )
    }
}
