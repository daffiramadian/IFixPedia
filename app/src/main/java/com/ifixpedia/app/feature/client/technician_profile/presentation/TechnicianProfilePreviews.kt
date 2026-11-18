package com.ifixpedia.app.feature.client.technician_profile.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ifixpedia.app.R
import com.ifixpedia.app.feature.client.technician_profile.domain.model.*
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import java.time.Instant

private val sampleReviews = listOf(ReviewItem("request", "Sari Wulandari", 5,
    "Penjelasannya jelas dan laptop kembali berfungsi.", Instant.parse("2026-10-02T08:00:00Z")))
private fun sample(reviews: List<ReviewItem> = sampleReviews, shop: String = "Budi Servis") = TechnicianProfileUiState(
    TechnicianDetail(TechnicianProfile("preview", shop, "Perbaikan laptop dan HP.",
        "Laptop & HP", 0.0, 0.0, null, if (reviews.isEmpty()) 0.0 else 4.9, reviews.size),
        RatingDistribution.from(reviews), reviews)
)

@Composable
private fun Example(state: TechnicianProfileUiState, extras: TechnicianExtras = TechnicianExtras(), km: Double? = null) {
    IFixPediaTheme { TechnicianProfileContent(state, {}, {}, {}, extras, km) }
}

@Preview(widthDp = 440, heightDp = 1447)
@Composable private fun FullProfile() = Example(sample(), TechnicianExtras(
    personalName = "Budi Santoso", years = 6, verified = true,
    address = "Jl. Melati No. 18, Sukamaju, Bandung", hours = "Senin–Sabtu · 09.00–18.00 WIB",
    fixedLocation = true, gallery = listOf("preview-workshop", "preview-laptop"),
    prices = listOf(ServicePrice("Pemeriksaan", 50000), ServicePrice("Perbaikan daya", note = "Berdasarkan pemeriksaan")),
    deviceByRequest = mapOf("request" to "Laptop")), 1.2)

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f, showSystemUi = true)
@Composable private fun LongWorkshopProfile() = Example(
    sample(shop = "Bengkel Perbaikan Laptop dan Elektronik Budi Santoso Cabang Sukamaju Bandung"),
    TechnicianExtras(personalName = "Budi Santoso", years = 6))

@Preview(showSystemUi = true) @Composable private fun MinimalProfile() = Example(sample())
@Preview @Composable private fun LoadingProfile() = Example(TechnicianProfileUiState())
@Preview @Composable private fun FailedProfile() = Example(TechnicianProfileUiState(message = R.string.tech_failure))
@Preview @Composable private fun MissingProfile() = Example(TechnicianProfileUiState(message = R.string.tech_missing, isNotFound = true))
@Preview @Composable private fun EmptyReviews() = Example(sample(emptyList()))