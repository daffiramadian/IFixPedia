package com.ifixpedia.app.feature.chat.presentation.utils.icons


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

@Composable
fun PriceOfferIcon() {
    Icon(
        imageVector = Icons.Outlined.Sell,
        contentDescription = "Label Penawaran Harga",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp)
    )
}
