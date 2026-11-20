package com.ifixpedia.app.feature.client.technician_profile.presentation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ifixpedia.app.R
import com.ifixpedia.app.feature.client.technician_profile.domain.model.*
import com.ifixpedia.app.ui.theme.*


@Composable
fun TechnicianProfileScreen(
    viewModel: TechnicianProfileViewModel,
    onBackClick: () -> Unit,
    onBookClick: () -> Unit,
    distanceKm: Double? = null,
    onNotificationsClick: (() -> Unit)? = null,
    extras: TechnicianExtras = TechnicianExtras()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TechnicianProfileContent(state, onBackClick, onBookClick, viewModel::load,
        extras = extras, distanceKm = distanceKm, onNotificationsClick = onNotificationsClick)
}

@Composable
fun TechnicianProfileContent(
    state: TechnicianProfileUiState,
    onBackClick: () -> Unit,
    onBookClick: () -> Unit,
    onRetry: () -> Unit,
    extras: TechnicianExtras = TechnicianExtras(),
    distanceKm: Double? = null,
    onNotificationsClick: (() -> Unit)? = null
) {
    val detail = state.detail
    Scaffold(
        containerColor = BackgroundLight,
        topBar = { DetailHeader(onBackClick, onNotificationsClick) },
        bottomBar = { if (detail != null) BookingPanel(onBookClick) },
    ) { bars ->
        if (detail == null) {
            Column(Modifier.fillMaxSize().padding(bars), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.message == null) CircularProgressIndicator()
                else {
                    Text(stringResource(state.message))
                    if (!state.isNotFound) OutlinedButton(onRetry) { Text(stringResource(R.string.tech_retry)) }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(top = bars.calculateTopPadding())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState()).padding(bottom = bars.calculateBottomPadding()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ProfileCard(detail.profile, extras)
                LocationCard(detail.profile.shopName, extras, distanceKm)
                if (extras.gallery.isNotEmpty()) Gallery(extras.gallery)
                if (extras.prices.isNotEmpty()) PriceCard(extras.prices)
                ReviewsCard(detail, extras.deviceByRequest)
            }
        }
    }
}

@Composable
private fun DetailHeader(back: () -> Unit, notifications: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().background(SurfaceWhite).statusBarsPadding()
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(back) { Icon(painterResource(R.drawable.section00_arrow_back), stringResource(R.string.tech_back), tint = PrimaryOrange) }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.tech_client), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(stringResource(R.string.tech_title), style = MaterialTheme.typography.bodyLarge, color = TextDark)
        }
        IconButton({ notifications?.invoke() }, enabled = notifications != null) {
            Icon(painterResource(R.drawable.section00_bell), stringResource(R.string.tech_bell), tint = TextMuted)
        }
    }
}

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderColor)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
internal fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.titleMedium, color = TextDark)
}

@Composable
internal fun Caption(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
}

@Composable
private fun ProfileCard(profile: TechnicianProfile, extras: TechnicianExtras) {
    Panel {
        Identity(profile, extras.personalName, limitWorkshopName = true) {
            val experience = extras.years?.let { stringResource(R.string.tech_experience, it) }
            val subtitle = listOfNotNull(profile.shopName.takeIf { extras.personalName != null }, experience)
            if (subtitle.isNotEmpty()) Text(subtitle.joinToString(" · "), style = MaterialTheme.typography.bodyMedium,
                color = TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (extras.verified == true) Surface(shape = CircleShape, color = SuccessContainer) {
            Text(stringResource(R.string.tech_verified), Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                color = OnSuccessContainer, style = MaterialTheme.typography.labelSmall)
        }
        if (profile.bio.isNotBlank()) Text(profile.bio, color = TextMuted,
            style = MaterialTheme.typography.bodyMedium, lineHeight = MaterialTheme.typography.bodyLarge.lineHeight)
        val chips = profile.specialization.split("&", ",").map { it.trim() }.filter { it.isNotEmpty() } +
            listOfNotNull(extras.years?.let { stringResource(R.string.tech_years, it) })
        if (chips.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEach { Surface(shape = CircleShape, color = SurfaceWhite, border = BorderStroke(1.dp, BorderColor)) {
                Text(it, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = TextMuted, style = MaterialTheme.typography.labelSmall)
            } }
        }
    }
}

@Composable
private fun LocationCard(shop: String, extras: TechnicianExtras, distance: Double?) {
    if (shop.isBlank() && extras.address == null && extras.hours == null && distance == null && extras.fixedLocation != true) return
    Panel {
        Heading(stringResource(R.string.tech_location))
        val workshop = listOfNotNull(shop.takeIf { it.isNotBlank() }, extras.address).joinToString("\n")
        if (workshop.isNotEmpty()) DetailRow(stringResource(R.string.tech_shop), workshop)
        distance?.let { DetailRow(stringResource(R.string.tech_distance), stringResource(R.string.tech_km, decimal(it))) }
        extras.hours?.let { DetailRow(stringResource(R.string.tech_hours), it) }
        if (extras.fixedLocation == true) Caption(stringResource(R.string.tech_fixed))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row {
        Text(label, Modifier.weight(1f), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, Modifier.weight(2f), color = TextDark, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Gallery(photos: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(stringResource(R.string.tech_gallery))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(photos) { AsyncImage(it, null, Modifier.size(194.dp, 110.dp).clip(RoundedCornerShape(10.dp)).background(BorderColor),
                contentScale = ContentScale.Crop) }
        }
    }
}

@Composable
private fun PriceCard(prices: List<ServicePrice>) {
    Panel {
        Heading(stringResource(R.string.tech_prices))
        prices.forEach { price ->
            val amount = price.startingRupiah?.let { stringResource(R.string.tech_from, rupiah(it)) } ?: price.note
            if (amount != null) DetailRow(price.service, amount)
        }
        Caption(stringResource(R.string.tech_agreement))
    }
}

@Composable
private fun ReviewsCard(detail: TechnicianDetail, devices: Map<String, String>) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading(stringResource(R.string.tech_reviews), Modifier.weight(1f))
            Text(ratingLabel(detail.profile), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        if (detail.reviews.isEmpty()) Caption(stringResource(R.string.tech_empty))
        detail.reviews.forEachIndexed { index, review ->
            if (index > 0) HorizontalDivider(color = BorderColor)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    Heading(review.clientName, Modifier.weight(1f))
                    Text(stringResource(R.string.tech_star, decimal(review.rating.toDouble())), color = PrimaryOrangeDark)
                }
                Caption(review.comment)
                val meta = listOfNotNull(review.createdAt?.let(::reviewDate), devices[review.serviceRequestId])
                if (meta.isNotEmpty()) Text(meta.joinToString(" · "), color = TextMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun BookingPanel(onBookClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(SurfaceWhite).navigationBarsPadding()
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).padding(horizontal = 20.dp, vertical = 12.dp)) {
        Button(onBookClick, Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
            Text(stringResource(R.string.tech_book))
        }
    }
}
