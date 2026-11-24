package com.ifixpedia.app.feature.service_order.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.service_order.domain.model.AppNotificationItem
import com.ifixpedia.app.feature.service_order.domain.model.MeetingOffer
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.formatCompactRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatMeetingDateUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.formatMeetingTime24h
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.domain.model.isSelectableMeetingDateUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.meetingOfferBadgeLabel
import com.ifixpedia.app.feature.service_order.domain.model.serviceStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.todayStartUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.validateMeetingOfferInput
import com.ifixpedia.app.feature.service_order.domain.model.validateReportSubmission
import com.ifixpedia.app.ui.theme.TextDark
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.ErrorRed
import com.ifixpedia.app.ui.theme.InfoBlue
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SuccessGreen
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextMuted

internal data class StatusColors(val container: Color, val content: Color)

internal fun statusBadgeColors(status: String): StatusColors {
    val dark = AppThemeState.isDarkMode
    return when (status) {
        ServiceStatus.PENDING -> StatusColors(
            container = PrimaryOrangeLight,
            content = PrimaryOrangeDark
        )
        ServiceStatus.NEGOTIATING, ServiceStatus.IN_PROGRESS -> StatusColors(
            container = if (dark) Color(0xFF1E3A5F) else Color(0xFFEFF6FF),
            content = if (dark) Color(0xFF93C5FD) else InfoBlue
        )
        ServiceStatus.PRICE_AGREED,
        ServiceStatus.DEVICE_RECEIVED,
        ServiceStatus.AWAITING_RETURN,
        ServiceStatus.COMPLETED -> StatusColors(
            container = if (dark) Color(0xFF143322) else Color(0xFFF0FDF4),
            content = if (dark) Color(0xFF4ADE80) else SuccessGreen
        )
        ServiceStatus.REJECTED, ServiceStatus.CANCELLED -> StatusColors(
            container = if (dark) Color(0xFF3B1818) else Color(0xFFFEF2F2),
            content = if (dark) Color(0xFFF87171) else ErrorRed
        )
        else -> StatusColors(PrimaryOrangeLight, PrimaryOrangeDark)
    }
}

@Composable
internal fun OrderStatusBadge(status: String, modifier: Modifier = Modifier) {
    val colors = statusBadgeColors(status)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.container)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = serviceStatusLabel(status),
            color = colors.content,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
internal fun CategoryBadge(categoryLabel: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(PrimaryOrangeLight)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = categoryLabel,
            color = PrimaryOrangeDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
    }
}

internal fun formatEstimatedRange(order: ServiceOrder): String {
    val min = order.estimatedMin
    val max = order.estimatedMax
    return when {
        min != null && max != null && min > 0L && max > 0L ->
            "${formatCompactRupiah(min)}–${formatCompactRupiah(max)}"
        min != null && min > 0L -> formatCompactRupiah(min)
        else -> "Belum ada estimasi"
    }
}

private data class TimelineStep(
    val title: String,
    val timestampIso: String?,
    val isCurrent: Boolean,
    val isReached: Boolean,
    val isTerminalFailure: Boolean = false
)

@Composable
internal fun ServiceProgressTimelineCard(
    order: ServiceOrder,
    modifier: Modifier = Modifier
) {
    val statusOrder = listOf(
        ServiceStatus.PENDING,
        ServiceStatus.NEGOTIATING,
        ServiceStatus.PRICE_AGREED,
        ServiceStatus.DEVICE_RECEIVED,
        ServiceStatus.IN_PROGRESS,
        ServiceStatus.AWAITING_RETURN,
        ServiceStatus.COMPLETED
    )
    val currentRank = statusOrder.indexOf(order.status)

    val steps = buildList {
        add(
            TimelineStep(
                title = "Permintaan dikirim",
                timestampIso = order.createdAt,
                isCurrent = order.status == ServiceStatus.PENDING,
                isReached = true
            )
        )
        when (order.status) {
            ServiceStatus.CANCELLED -> add(
                TimelineStep(
                    title = "Dibatalkan oleh klien",
                    timestampIso = order.cancelledAt,
                    isCurrent = true,
                    isReached = true,
                    isTerminalFailure = true
                )
            )
            ServiceStatus.REJECTED -> add(
                TimelineStep(
                    title = "Ditolak oleh teknisi",
                    timestampIso = order.rejectedAt,
                    isCurrent = true,
                    isReached = true,
                    isTerminalFailure = true
                )
            )
            else -> {
                add(
                    TimelineStep(
                        title = "Booking diterima teknisi",
                        timestampIso = order.acceptedAt,
                        isCurrent = order.status == ServiceStatus.NEGOTIATING,
                        isReached = currentRank >= 1
                    )
                )
                add(
                    TimelineStep(
                        title = "Harga disepakati",
                        timestampIso = order.priceAgreedAt,
                        isCurrent = order.status == ServiceStatus.PRICE_AGREED,
                        isReached = currentRank >= 2
                    )
                )
                add(
                    TimelineStep(
                        title = "Perangkat diterima teknisi",
                        timestampIso = order.deviceReceivedAt,
                        isCurrent = order.status == ServiceStatus.DEVICE_RECEIVED,
                        isReached = currentRank >= 3
                    )
                )
                add(
                    TimelineStep(
                        title = "Sedang dikerjakan",
                        timestampIso = order.inProgressAt,
                        isCurrent = order.status == ServiceStatus.IN_PROGRESS,
                        isReached = currentRank >= 4
                    )
                )
                add(
                    TimelineStep(
                        title = "Servis selesai",
                        timestampIso = order.awaitingReturnAt,
                        isCurrent = order.status == ServiceStatus.AWAITING_RETURN,
                        isReached = currentRank >= 5
                    )
                )
                add(
                    TimelineStep(
                        title = "Perangkat dikembalikan ke klien",
                        timestampIso = order.completedAt,
                        isCurrent = order.status == ServiceStatus.COMPLETED,
                        isReached = currentRank >= 6
                    )
                )
            }
        }
    }

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Progres servis",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(14.dp))

            steps.forEachIndexed { index, step ->
                val isLast = index == steps.lastIndex
                val dotColor = when {
                    step.isTerminalFailure -> ErrorRed
                    step.isCurrent && order.status != ServiceStatus.COMPLETED -> PrimaryOrange
                    step.isReached -> SuccessGreen
                    else -> BorderColor
                }
                val formattedTime = formatOrderTimestamp(step.timestampIso)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (step.isReached) dotColor else SurfaceWhite
                                )
                                .border(
                                    width = if (step.isReached) 0.dp else 1.5.dp,
                                    color = dotColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (step.isTerminalFailure) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else if (step.isReached) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        if (!isLast) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .fillMaxHeight()
                                    .background(
                                        if (steps[index + 1].isReached) SuccessGreen.copy(alpha = 0.45f)
                                        else BorderColor
                                    )
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 0.dp else 14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = step.title,
                            color = if (step.isReached) BrandNavy else TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = if (step.isCurrent || step.isReached) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                        Text(
                            text = when {
                                formattedTime.isNotBlank() -> formattedTime
                                step.isReached -> "Tercatat"
                                else -> "Belum dilakukan"
                            },
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingOfferStatusBadge(status: String) {
    val dark = AppThemeState.isDarkMode
    val (bg, fg) = when (status.lowercase(Locale.US)) {
        "accepted" -> (if (dark) Color(0xFF143322) else Color(0xFFF0FDF4)) to (if (dark) Color(0xFF4ADE80) else SuccessGreen)
        "rejected" -> (if (dark) Color(0xFF3B1818) else Color(0xFFFEF2F2)) to (if (dark) Color(0xFFF87171) else ErrorRed)
        else -> PrimaryOrangeLight to PrimaryOrangeDark
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = meetingOfferBadgeLabel(status),
            color = fg,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun MeetingOfferSectionCard(
    offer: MeetingOffer?,
    modifier: Modifier = Modifier
) {
    if (offer == null) return

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Pertemuan",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                MeetingOfferStatusBadge(offer.status)
            }

            Text("${offer.meetingDate} · ${offer.meetingTime}", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("Lokasi: ${offer.locationText}", color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 17.sp)
            offer.note?.takeIf { it.isNotBlank() }?.let { note ->
                Text("Catatan: $note", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
            }
            if (!offer.status.equals("accepted", ignoreCase = true)) {
                Text(
                    text = "Pengajuan dan konfirmasi jadwal dilakukan langsung di dalam ruang chat.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
internal fun ChatMeetingOfferCard(
    offer: MeetingOffer,
    isFromMe: Boolean,
    showClientActions: Boolean,
    isBusy: Boolean,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val alignment = if (isFromMe) Alignment.End else Alignment.Start
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (offer.status.equals("accepted", ignoreCase = true)) {
                    SuccessGreen.copy(alpha = 0.45f)
                } else {
                    BorderColor
                }
            ),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Jadwal Pertemuan",
                        color = BrandNavy,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    MeetingOfferStatusBadge(offer.status)
                }

                Text(
                    text = "${offer.meetingDate} · ${offer.meetingTime}",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Lokasi: ${offer.locationText}",
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                offer.note?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                        text = "Catatan: $note",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }

                if (showClientActions && offer.status.equals("pending", ignoreCase = true)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                    ) {
                        Button(
                            onClick = onAccept,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                        ) {
                            Text(
                                text = "Konfirmasi",
                                color = Color.White,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = onReject,
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                        ) {
                            Text(
                                text = "Diskusi Ulang",
                                color = BrandNavy,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                val timestamp = formatOrderTimestamp(offer.respondedAt ?: offer.createdAt)
                if (timestamp.isNotBlank()) {
                    Text(
                        text = when (offer.status.lowercase(Locale.US)) {
                            "accepted" -> "Jadwal dikonfirmasi · $timestamp"
                            "rejected" -> "Diminta diskusi ulang · $timestamp"
                            else -> "Diajukan · $timestamp"
                        },
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProposeMeetingOfferDialog(
    initialLocation: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (meetingDate: String, meetingTime: String, locationText: String, note: String?) -> Unit
) {
    val todayLocal = remember { LocalDate.now(ZoneId.systemDefault()) }
    val minUtcMillis = remember(todayLocal) { todayStartUtcMillis(todayLocal) }
    val defaultTime = remember {
        val nowPlusOne = LocalTime.now(ZoneId.systemDefault()).plusHours(1)
        nowPlusOne.hour to 0
    }

    var selectedDateMillis by remember { mutableStateOf(minUtcMillis) }
    var selectedHour by remember { mutableIntStateOf(defaultTime.first) }
    var selectedMinute by remember { mutableIntStateOf(defaultTime.second) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var useKeyboardTimeInput by remember { mutableStateOf(false) }

    var locationInput by remember { mutableStateOf(initialLocation) }
    var noteInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val formattedDate = formatMeetingDateUtcMillis(selectedDateMillis)
    val formattedTime = formatMeetingTime24h(selectedHour, selectedMinute)

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = SurfaceWhite,
        title = { Text("Usulkan Jadwal Pertemuan", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PickerSelectorField(
                    label = "Tanggal *",
                    value = formattedDate,
                    icon = Icons.Outlined.CalendarToday,
                    onClick = { showDatePicker = true }
                )
                PickerSelectorField(
                    label = "Waktu (24 jam) *",
                    value = formattedTime,
                    icon = Icons.Outlined.Schedule,
                    onClick = { showTimePicker = true }
                )
                OutlinedTextField(
                    value = locationInput,
                    onValueChange = { locationInput = it; errorText = null },
                    label = { Text("Alamat / lokasi pertemuan *") },
                    placeholder = { Text("Alamat bengkel atau titik serah terima") },
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Catatan (opsional)") },
                    placeholder = { Text("Contoh: Bawa charger laptop") },
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { Text(it, color = ErrorRed, fontFamily = InterFontFamily, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                onClick = {
                    val err = validateMeetingOfferInput(formattedDate, formattedTime, locationInput)
                    if (err != null) {
                        errorText = err
                    } else {
                        onSubmit(formattedDate, formattedTime, locationInput.trim(), noteInput.trim().ifBlank { null })
                    }
                }
            ) {
                Text(if (isBusy) "Mengirim..." else "Kirim Jadwal", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Batal", color = TextMuted) }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis,
            yearRange = todayLocal.year..(todayLocal.year + 2),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    isSelectableMeetingDateUtcMillis(utcTimeMillis, minUtcMillis)

                override fun isSelectableYear(year: Int): Boolean = year >= todayLocal.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { picked ->
                            if (isSelectableMeetingDateUtcMillis(picked, minUtcMillis)) {
                                selectedDateMillis = picked
                                errorText = null
                            }
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = PrimaryOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = SurfaceWhite,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pilih Waktu (00.00–23.59)", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = { useKeyboardTimeInput = !useKeyboardTimeInput }) {
                        Text(
                            text = if (useKeyboardTimeInput) "Jam" else "Ketik",
                            color = PrimaryOrange,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (useKeyboardTimeInput) {
                        TimeInput(state = timePickerState)
                    } else {
                        TimePicker(state = timePickerState)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        errorText = null
                        showTimePicker = false
                    }
                ) {
                    Text("Pilih", color = PrimaryOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun PickerSelectorField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp)
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                Text(
                    text = value,
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("Ubah", color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun ReportIssueDialog(
    orderCode: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, description: String, excerpt: String?) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var excerptInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = SurfaceWhite,
        title = { Text("Laporkan Kendala · $orderCode", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it; errorText = null },
                    label = { Text("Judul kendala *") },
                    placeholder = { Text("Contoh: Klarifikasi waktu selesai") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descriptionInput,
                    onValueChange = { descriptionInput = it; errorText = null },
                    label = { Text("Deskripsi kejadian *") },
                    placeholder = { Text("Jelaskan kendala secara objektif agar admin dapat meninjau.") },
                    minLines = 3,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = excerptInput,
                    onValueChange = { excerptInput = it },
                    label = { Text("Kutipan komunikasi (opsional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { Text(it, color = ErrorRed, fontFamily = InterFontFamily, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                onClick = {
                    val err = validateReportSubmission(titleInput, descriptionInput)
                    if (err != null) {
                        errorText = err
                    } else {
                        onSubmit(titleInput.trim(), descriptionInput.trim(), excerptInput.trim().ifBlank { null })
                    }
                }
            ) {
                Text(if (isBusy) "Mengirim..." else "Kirim Laporan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Batal", color = TextMuted) }
        }
    )
}

@Composable
internal fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier.size(36.dp)) {
        Box {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifikasi",
                tint = BrandNavy,
                modifier = Modifier.size(22.dp)
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(PrimaryOrange)
                )
            }
        }
    }
}

@Composable
internal fun NotificationsSheetDialog(
    notifications: List<AppNotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (AppNotificationItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    val unreadCount = notifications.count { !it.isRead }
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notifikasi", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = if (unreadCount > 0) "$unreadCount belum dibaca" else "Semua sudah dibaca",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        )
                    }
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Tandai Semua", color = PrimaryOrange, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextMuted)
                    }
                }

                HorizontalDivider(color = BorderColor)

                if (notifications.isEmpty()) {
                    Text(
                        "Belum ada notifikasi aktivitas.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        notifications.forEach { item ->
                            Surface(
                                color = if (item.isRead) SurfaceWhite else PrimaryOrangeLight,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (item.isRead) BorderColor else PrimaryOrange.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!item.isRead) onMarkRead(item.id)
                                        onOpenNotification(item)
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            item.category.uppercase(Locale.US),
                                            color = PrimaryOrangeDark,
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            formatOrderTimestamp(item.createdAt).ifBlank { "" },
                                            color = TextMuted,
                                            fontFamily = InterFontFamily,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(item.title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(item.body, color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
