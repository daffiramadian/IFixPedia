package com.ifixpedia.app.feature.chat.presentation.utils.components

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextMuted
import com.ifixpedia.app.ui.theme.White
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PriceOfferCard(
    price: Double,
    description: String,
    lowerEstimate: Double,
    upperEstimate: Double,
    modifier: Modifier = Modifier,
    status: String = "Menunggu Persetujuan Klien",
    onApprove: () -> Unit = {},
    onNegotiate: () -> Unit = {}
) {
    val cardShape = RoundedCornerShape(8.dp)

    CardContent(
        price = price,
        description = description,
        lower = lowerEstimate,
        upper = upperEstimate,
        status = status,
        onApprove = onApprove,
        onNegotiate = onNegotiate
    )
}

@Composable
fun CardContent(
    price: Double,
    description: String,
    lower: Double,
    upper: Double,
    status: String,
    onApprove: () -> Unit,
    onNegotiate: () -> Unit
) {
    val spacing = 10.dp
    val status by rememberSaveable { mutableStateOf(status) }
    val (statusBgColor, statusTextColor) = when (status) {
        "Menunggu Persetujuan Klien" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "Ditolak" -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
        "Diterima" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier.padding(12.dp)
    ) {
        Text(
            "Pengajuan Harga Servis",
            style = MaterialTheme.typography.titleSmall,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = InterFontFamily
        )
        Text(
            priceFormat(price),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = InterFontFamily
        )
        Spacer(Modifier.height(spacing))
        Text(
            description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,

        )
        Spacer(Modifier.height(spacing))
        Text(
            "Estimasi iFixpedia: ${priceFormat(lower)} - ${priceFormat(upper)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(spacing))
        LabelStatus(
            status = status,
            bgColor = statusBgColor,
            textColor = statusTextColor
        )
        if (status == "Menunggu Persetujuan Klien") {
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Minta Diskusi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

fun priceFormat (price: Double): String = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
    maximumFractionDigits = 0
}.format(price)


@Preview(showBackground = true)
@Composable
fun PreviewCard() {
    IFixPediaTheme {
        PriceOfferCard(
            price = 150000.0,
            description = "Penggantian LCD + Garansi 1 Bulan",
            lowerEstimate = 120000.0,
            upperEstimate = 180000.0,
            status = "Menunggu Persetujuan Klien",
            modifier = Modifier.fillMaxWidth()
        )
    }
}