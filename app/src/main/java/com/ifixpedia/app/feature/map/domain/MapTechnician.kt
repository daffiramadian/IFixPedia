package com.ifixpedia.app.feature.map.domain

import com.ifixpedia.app.domain.model.DeviceCategory

data class MapTechnician(
    val id: String,
    val name: String,
    val shopName: String,
    val specialization: String,
    val bio: String,
    val latitude: Double,
    val longitude: Double,
    val categories: Set<String>,
    val photoPath: String?,
    val avgRating: Double? = null,
    val reviewCount: Int = 0
) {
    fun supports(category: String): Boolean =
        categories.isEmpty() || category in categories

    companion object {
        fun categoriesFor(specialization: String): Set<String> {
            val normalized = specialization.lowercase()
            val categories = buildSet {
                if (listOf("laptop", "komputer", "computer", "pc", "notebook")
                        .any { normalized.contains(it) }
                ) add(DeviceCategory.LAPTOP)
                if (listOf("handphone", "smartphone", "ponsel", "phone", "iphone", "android")
                        .any { normalized.contains(it) } || Regex("\\bhp\\b").containsMatchIn(normalized)
                ) add(DeviceCategory.HP)
            }
            return categories
        }
    }
}

data class MapUserIdentity(
    val id: String,
    val role: String?
)
