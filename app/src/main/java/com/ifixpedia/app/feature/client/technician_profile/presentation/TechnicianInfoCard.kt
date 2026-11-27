package com.ifixpedia.app.feature.client.technician_profile.presentation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.SubcomposeAsyncImage
import com.ifixpedia.app.R
import com.ifixpedia.app.feature.client.technician_profile.domain.model.*
import com.ifixpedia.app.ui.theme.*


private val IdentitySpacing = 4.dp

@Composable
internal fun ratingLabel(profile: TechnicianProfile) =
    stringResource(R.string.tech_rating, decimal(profile.avgRating), profile.reviewCount)

@Composable
internal fun Identity(
    profile: TechnicianProfile,
    name: String?,
    limitWorkshopName: Boolean = false,
    onClick: (() -> Unit)? = null,
    subtitle: @Composable () -> Unit
) {
    val label = name ?: profile.shopName
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(
            if (onClick != null) {
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClick)
            } else {
                Modifier
            }
        )
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(PrimaryOrangeLight), contentAlignment = Alignment.Center) {
            val initial: @Composable () -> Unit = { Text(label.take(1), color = PrimaryOrangeDark) }
            val path = profile.photoPath
            if (path.isNullOrBlank()) initial() else {
                val model = if (path.startsWith("https://") || path.startsWith("http://")) path else
                    com.ifixpedia.app.BuildConfig.SUPABASE_URL.trimEnd('/') + "/storage/v1/object/public/avatars/" + android.net.Uri.encode(path, "/")
                SubcomposeAsyncImage(model, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { initial() } },
                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { initial() } })
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(IdentitySpacing)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextDark,
                maxLines = if (limitWorkshopName && name == null) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (profile.reviewCount > 0) {
                    Icon(painterResource(R.drawable.section03_star), null, Modifier.size(16.dp), tint = PrimaryOrange)
                    Spacer(Modifier.width(4.dp))
                    Caption(ratingLabel(profile))
                } else {
                    Caption("Ulasan belum tersedia")
                }
            }
            subtitle()
        }
        if (onClick != null) {
            Icon(painterResource(R.drawable.section02_chevron_down), null, Modifier.size(20.dp).rotate(-90f), tint = SuccessGreen)
        }
    }
}

@Composable
fun TechnicianInfoCard(
    profile: TechnicianProfile,
    onViewProfileClick: () -> Unit,
    onSelectClick: () -> Unit,
    distanceKm: Double? = null,
    personalName: String? = null,
    address: String? = null
) {
    Panel {
        Spacer(Modifier.size(36.dp, 4.dp).background(BorderColor, CircleShape))
        Identity(profile, personalName, onClick = onViewProfileClick) {
            val labels = listOfNotNull(profile.specialization.takeIf { it.isNotBlank() },
                distanceKm?.let { stringResource(R.string.tech_km, decimal(it)) })
            if (labels.isNotEmpty()) Caption(labels.joinToString(" · "))
        }
        address?.let { Caption(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onViewProfileClick, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(R.string.tech_view), color = TextDark)
            }
            Button(onSelectClick, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(R.string.tech_select))
            }
        }
    }
}
