package com.ifixpedia.app.feature.chat.presentation.utils.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import com.ifixpedia.app.ui.theme.InterFontFamily
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PriceOfferCard(
    price: Double,
    description: String,
    lowerEstimate: Double,
    upperEstimate: Double,
    isFromMe: Boolean,
    modifier: Modifier = Modifier,
    status: String = OfferStatus.PENDING,
    showActionButtons: Boolean = true,
    footerText: String? = null,
    onApprove: () -> Unit = {},
    onNegotiate: () -> Unit = {}
) {
    val cardShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (isFromMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        CardContent(
            price = price,
            description = description,
            lower = lowerEstimate,
            upper = upperEstimate,
            rawStatus = status,
            showActionButtons = showActionButtons,
            footerText = footerText,
            onApprove = onApprove,
            onNegotiate = onNegotiate,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, cardShape)
        )
    }
}

@Composable
fun CardContent(
    price: Double,
    description: String,
    lower: Double,
    upper: Double,
    rawStatus: String,
    showActionButtons: Boolean,
    footerText: String?,
    onApprove: () -> Unit,
    onNegotiate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = 10.dp
    val isPending = rawStatus.equals(OfferStatus.PENDING, ignoreCase = true)

    val (displayStatus, statusBgColor, statusTextColor) = when {
        rawStatus.equals(OfferStatus.ACCEPTED, ignoreCase = true) -> Triple(
            "Harga Disetujui Klien",
            MaterialTheme.colorScheme.onTertiary,
            MaterialTheme.colorScheme.tertiary
        )
        rawStatus.equals(OfferStatus.REJECTED, ignoreCase = true) -> Triple(
            "Ditolak",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> Triple(
            "Menunggu Persetujuan Klien",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
    }

    Column(
        modifier = modifier.padding(12.dp)
    ) {
        Text(
            text = "Pengajuan Harga Servis",
            style = MaterialTheme.typography.titleSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = InterFontFamily
        )
        Text(
            text = priceFormat(price),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = InterFontFamily
        )
        Spacer(Modifier.height(spacing))
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(spacing))
        Text(
            text = "Estimasi iFixpedia: ${priceFormat(lower)} - ${priceFormat(upper)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(spacing))
        LabelStatus(
            status = displayStatus,
            bgColor = statusBgColor,
            textColor = statusTextColor
        )
        if (isPending && showActionButtons) {
            Spacer(Modifier.height(spacing))

            Button(
                onClick = onApprove,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Setujui Harga",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onNegotiate,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Minta Diskusi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else if (!footerText.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = footerText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

fun priceFormat(price: Double): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }.format(price)

@Preview(showBackground = true)
@Composable
fun PreviewCard() {
    IFixPediaTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PriceOfferCard(
                price = 750000.0,
                description = "Pembersihan korosi dan perbaikan rangkaian daya. Suku cadang dasar termasuk.",
                lowerEstimate = 500000.0,
                upperEstimate = 1200000.0,
                isFromMe = true,
                showActionButtons = false,
                footerText = "Diajukan Budi · 8 Okt, 09.35. Menunggu respons Nadia."
            )
            Spacer(Modifier.height(12.dp))
            PriceOfferCard(
                price = 750000.0,
                description = "Pembersihan korosi dan perbaikan rangkaian daya. Suku cadang dasar termasuk.",
                lowerEstimate = 500000.0,
                upperEstimate = 1200000.0,
                isFromMe = false,
                showActionButtons = true
            )
        }
    }
}