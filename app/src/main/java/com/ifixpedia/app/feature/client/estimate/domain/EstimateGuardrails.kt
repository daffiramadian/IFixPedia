package com.ifixpedia.app.feature.client.estimate.domain

import java.util.Locale

class InvalidRepairDescriptionException(message: String) : IllegalArgumentException(message)

fun validateRepairDescriptionInput(rawDescription: String): String? {
    val text = rawDescription.trim()
    if (text.isBlank()) {
        return "Deskripsi wajib diisi. Jelaskan gejala dan kondisi perangkat."
    }
    if (text.length < 10) {
        return "Deskripsi terlalu singkat (minimal 10 karakter). Jelaskan gejala kerusakan perangkat Anda."
    }
    val letterWords = text.split(Regex("\\s+")).count { word -> word.any { it.isLetter() } }
    if (letterWords < 2) {
        return "Tuliskan minimal 2 kata yang menjelaskan gejala kerusakan (contoh: layar bergaris atau baterai cepat habis)."
    }
    val letters = text.filter { it.isLetter() }
    if (letters.length < 6) {
        return "Deskripsi harus berisi penjelasan kerusakan perangkat, bukan hanya angka atau simbol."
    }
    if (Regex("(.)\\1{4,}", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
        return "Deskripsi tidak terbaca. Jelaskan gejala kerusakan perangkat secara wajar."
    }
    if (letters.lowercase(Locale.US).toSet().size <= 2) {
        return "Deskripsi belum jelas. Jelaskan gejala kerusakan Laptop atau HP Anda."
    }
    return null
}

fun sanitizePromptUserInput(raw: String): String =
    raw.trim().replace(Regex("</?keluhan_pengguna>", RegexOption.IGNORE_CASE), "")

fun validateAiEstimateResult(
    isValidRepairRequest: Boolean,
    rejectionReason: String,
    estimatedMin: Long,
    estimatedMax: Long,
    problemHeadline: String,
    aiSummary: String
): String? {
    if (!isValidRepairRequest) {
        return rejectionReason.trim().ifBlank {
            "Deskripsi belum menjelaskan keluhan kerusakan Laptop atau HP. Contoh: layar bergaris, baterai cepat habis, atau keyboard terkena air."
        }
    }
    if (estimatedMin < 25_000L || estimatedMax < estimatedMin) {
        return "AI belum dapat memperkirakan biaya dari deskripsi tersebut. Jelaskan gejala kerusakan perangkat lebih spesifik."
    }
    if (problemHeadline.isBlank() || aiSummary.isBlank()) {
        return "Deskripsi kerusakan masih terlalu umum. Tambahkan detail gejala agar AI dapat menghitung estimasi."
    }
    return null
}

fun formatDeviceDisplayLabel(brand: String, model: String): String {
    var cleanBrand = brand.trim().replace(Regex("^Lainnya\\s+", RegexOption.IGNORE_CASE), "").trim()
    val cleanModel = model.trim()
    if (cleanBrand.equals("Lainnya", ignoreCase = true) && cleanModel.isNotBlank()) {
        cleanBrand = ""
    }
    val combined = when {
        cleanModel.isBlank() -> cleanBrand
        cleanBrand.isBlank() || cleanModel.startsWith(cleanBrand, ignoreCase = true) -> cleanModel
        cleanBrand.equals(cleanModel, ignoreCase = true) ||
            cleanBrand.endsWith(" $cleanModel", ignoreCase = true) -> cleanBrand
        else -> "$cleanBrand $cleanModel"
    }
    val words = combined.split(Regex("\\s+")).filter { it.isNotBlank() }
    return if (words.size >= 2 && words[0].equals(words[1], ignoreCase = true)) {
        words.drop(1).joinToString(" ")
    } else {
        words.joinToString(" ")
    }
}
