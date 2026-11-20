package com.ifixpedia.app.feature.technician.presentation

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.service_order.domain.model.canTechnicianMarkDeviceReceived
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.presentation.CategoryBadge
import com.ifixpedia.app.feature.service_order.presentation.MeetingOfferSectionCard
import com.ifixpedia.app.feature.service_order.presentation.OrderStatusBadge
import com.ifixpedia.app.feature.service_order.presentation.ReportIssueDialog
import com.ifixpedia.app.feature.service_order.presentation.ServiceProgressTimelineCard
import com.ifixpedia.app.feature.service_order.presentation.formatEstimatedRange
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
fun TechnicianServiceDetailScreen(
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    viewModel: TechnicianServiceDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    var noteDialogMode by remember { mutableStateOf<String?>(null) }
    var completionNoteInput by remember { mutableStateOf("") }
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
                        text = "MITRA TEKNISI",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp
                    )
                    Text(
                        text = "Detail Servis",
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
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
            return
        }

        val order = state.order
        if (order == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error ?: "Pesanan tidak ditemukan.", color = ErrorRed)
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
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(err, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                }
            }

            state.actionSuccessMessage?.let { msg ->
                Surface(
                    color = if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(msg, color = SuccessGreen, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                }
            }

            // Order summary card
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
                        Text(order.orderCode, color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CategoryBadge(order.categoryLabel)
                            OrderStatusBadge(order.status)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Klien: ${order.clientName}", color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(order.description, color = TextDark, fontSize = 13.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = BorderColor, thickness = 1.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (order.finalPrice != null) "Harga disepakati" else "Estimasi awal",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = order.finalPrice?.let(::formatOrderRupiah) ?: formatEstimatedRange(order),
                            color = if (order.finalPrice != null) SuccessGreen else BrandNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    val createdText = formatOrderTimestamp(order.createdAt)
                    if (createdText.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Masuk: $createdText", color = TextMuted, fontSize = 11.sp)
                    }

                    if (!order.rejectionReason.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = PrimaryOrangeLight,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Alasan: ${order.rejectionReason}",
                                color = PrimaryOrangeDark,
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
                                text = "Catatan perbaikan: ${order.completionNote}",
                                color = SuccessGreen,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            ServiceProgressTimelineCard(order = order)

            MeetingOfferSectionCard(offer = state.meetingOffer)

            // Context-sensitive technician actions
            when (order.status) {
                ServiceStatus.PENDING -> {
                    Button(
                        onClick = { viewModel.acceptOrder { onOpenChat(it) } },
                        enabled = !state.isSubmittingAction,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (state.isSubmittingAction) "Memproses..." else "Terima Pesanan",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            rejectReason = ""
                            showRejectDialog = true
                        },
                        enabled = !state.isSubmittingAction,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ErrorRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Tolak Pesanan", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                    }
                }

                ServiceStatus.NEGOTIATING -> {
                    Button(
                        onClick = { onOpenChat(order.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Buka Chat & Ajukan Harga", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                ServiceStatus.PRICE_AGREED -> {
                    val canMarkReceived = canTechnicianMarkDeviceReceived(
                        orderStatus = order.status,
                        latestMeetingOfferStatus = state.meetingOffer?.status
                    )
                    if (canMarkReceived) {
                        Button(
                            onClick = viewModel::markDeviceReceived,
                            enabled = !state.isSubmittingAction,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                text = if (state.isSubmittingAction) "Memperbarui..." else "Tandai Perangkat Diterima",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenChat(order.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Buka Chat Klien", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Surface(
                            color = PrimaryOrangeLight,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tandai perangkat diterima akan muncul setelah jadwal pertemuan disepakati klien di ruang chat.",
                                color = PrimaryOrangeDark,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Button(
                            onClick = { onOpenChat(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Buka Chat Klien", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                ServiceStatus.DEVICE_RECEIVED -> {
                    Button(
                        onClick = viewModel::startWork,
                        enabled = !state.isSubmittingAction,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (state.isSubmittingAction) "Memperbarui..." else "Mulai Pengerjaan",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenChat(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Buka Chat Klien", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                }

                ServiceStatus.IN_PROGRESS -> {
                    Button(
                        onClick = {
                            completionNoteInput = order.completionNote.orEmpty()
                            noteDialogMode = ServiceStatus.AWAITING_RETURN
                        },
                        enabled = !state.isSubmittingAction,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (state.isSubmittingAction) "Memperbarui..." else "Tandai Servis Selesai",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenChat(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Buka Chat Klien", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                }

                ServiceStatus.AWAITING_RETURN -> {
                    Button(
                        onClick = {
                            completionNoteInput = order.completionNote.orEmpty()
                            noteDialogMode = ServiceStatus.COMPLETED
                        },
                        enabled = !state.isSubmittingAction,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (state.isSubmittingAction) "Memperbarui..." else "Tandai Perangkat Dikembalikan",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenChat(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Buka Chat Klien", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                }

                ServiceStatus.COMPLETED -> {
                    OutlinedButton(
                        onClick = { onOpenChat(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Buka Chat Klien", color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (order.isChatActive) {
                OutlinedButton(
                    onClick = { showReportDialog = true },
                    enabled = !state.isSubmittingAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Laporkan Kendala Servis", color = BrandNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isSubmittingAction) showRejectDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Tolak pesanan ini?", color = BrandNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Klien dapat mencari teknisi lain setelah pesanan ditolak.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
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
                    enabled = !state.isSubmittingAction,
                    onClick = {
                        showRejectDialog = false
                        viewModel.rejectOrder(rejectReason)
                    }
                ) {
                    Text("Ya, Tolak", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmittingAction,
                    onClick = { showRejectDialog = false }
                ) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }

    noteDialogMode?.let { targetStatus ->
        val isFinishWork = targetStatus == ServiceStatus.AWAITING_RETURN
        AlertDialog(
            onDismissRequest = { if (!state.isSubmittingAction) noteDialogMode = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = if (isFinishWork) "Tandai servis selesai?" else "Perangkat sudah dikembalikan?",
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isFinishWork) {
                            "Pastikan perbaikan dan pengujian sudah selesai. Klien akan diberi tahu untuk mengambil perangkat."
                        } else {
                            "Pastikan perangkat telah diterima kembali oleh klien secara langsung."
                        },
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = completionNoteInput,
                        onValueChange = { completionNoteInput = it },
                        label = { Text("Catatan perbaikan / serah terima (opsional)") },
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
                    enabled = !state.isSubmittingAction,
                    onClick = {
                        noteDialogMode = null
                        if (isFinishWork) {
                            viewModel.markAwaitingReturn(completionNoteInput)
                        } else {
                            viewModel.markCompleted(completionNoteInput)
                        }
                    }
                ) {
                    Text(
                        text = if (isFinishWork) "Ya, Servis Selesai" else "Ya, Sudah Dikembalikan",
                        color = PrimaryOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmittingAction,
                    onClick = { noteDialogMode = null }
                ) {
                    Text("Batal", color = TextMuted)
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
