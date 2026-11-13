package com.ifixpedia.app.feature.chat.domain.models

enum class UserRole (val value: String, val label: String) {
    CLIENT("client", "Klien"),
    TECHNICIAN("technician", "Teknisi"),
    ADMIN("admin", "Administrator");

    val displayLabel: String
        get() = when (this) {
            CLIENT -> "KLIEN"
            TECHNICIAN -> "TEKNISI"
            ADMIN -> "ADMINISTRATOR"
        }

    companion object {
        fun fromValue(value: String?): UserRole {
            return entries.find { it.value.equals(value, ignoreCase = true) } ?: CLIENT
        }
    }
}