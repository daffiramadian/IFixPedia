package com.ifixpedia.app.feature.chat.presentation.utils

import java.util.TimeZone
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun Number?.toRupiah(): String {
    val value = this ?: 0
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp${formatter.format(value)}"
}

fun formatChatDates(
    isoDate: String?
): Pair<String, String> {
    if (isoDate.isNullOrBlank()) return Pair("", "")
    return try {
        val localeId = Locale("id", "ID")
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = inputFormat.parse(isoDate) ?: return Pair("", "")

        val orderFormat = SimpleDateFormat("d MMMM yyyy - HH.mm", localeId)
        val headerFormat = SimpleDateFormat("EEEE, d MMMM yyyy", localeId)

        Pair(orderFormat.format(date), headerFormat.format(date))
    } catch (e: Exception) {
        Pair("", "")
    }
}