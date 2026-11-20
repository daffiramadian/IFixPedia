package com.ifixpedia.app.feature.service_order.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.formatCompactRupiah
import com.ifixpedia.app.feature.service_order.domain.model.formatOrderTimestamp
import com.ifixpedia.app.feature.service_order.domain.model.serviceStatusLabel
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
