package com.ifixpedia.app.feature.client.technician_profile.presentation

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ServicePrice(val service: String, val startingRupiah: Long? = null, val note: String? = null)

data class TechnicianExtras(
    val personalName: String? = null,
    val years: Int? = null,
    val verified: Boolean? = null,
    val address: String? = null,
    val hours: String? = null,
    val fixedLocation: Boolean? = null,
    val gallery: List<String> = emptyList(),
    val prices: List<ServicePrice> = emptyList(),
    val deviceByRequest: Map<String, String> = emptyMap()
)

private val indonesian = Locale.forLanguageTag("id-ID")
private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", indonesian)
internal fun reviewDate(time: Instant) = dateFormat.format(time.atZone(ZoneId.systemDefault()))
internal fun decimal(value: Double) = String.format(indonesian, "%.1f", value)
internal fun rupiah(value: Long) = "Rp" + NumberFormat.getIntegerInstance(indonesian).format(value)
