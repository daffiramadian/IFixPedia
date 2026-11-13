package com.ifixpedia.app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object AppThemeState {
    var isDarkMode by mutableStateOf(false)
}

// Primary / Accent
val PrimaryOrange = Color(0xFFF97316)
val PrimaryOrangeDark: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFFB923C) else Color(0xFFC2410C)
val PrimaryOrangeLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF331D0E) else Color(0xFFFFF7ED)
val BrandNavy: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF8FAFC) else Color(0xFF172554)

// Neutral / Text
val TextDark: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
val TextMuted: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
val BorderColor: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
val BackgroundLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
val SurfaceWhite: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF1E293B) else Color(0xFFFFFFFF)
val OnPrimaryWhite = Color(0xFFFFFFFF)

// States & Status
val ErrorRed = Color(0xFFDC2626)
val SuccessGreen = Color(0xFF16A34A)
val InfoBlue = Color(0xFF2563EB)

// BubbleChat
val SuperlightOrange = Color(0xFFFFEDD5)
val White = Color.White

val Brown = Color(0xFF92400E)

val DarkSurfaceVariant = Color(0xFF334155) // Slate 700 (Background bubble mode gelap)
val TextLight = Color(0xFFF1F5F9)

val OrangeContainer = Color(0xFFFFEDD5)
val OnOrangeContainer = Color(0xFF92400E)

// Warna Error / Danger Container
val ErrorContainer = Color(0xFFFEE2E2)
val OnErrorContainer = Color(0xFF991B1B)

// Warna Success Container (Hijau Soft)
val SuccessContainer = Color(0xFFDCFCE7)
val OnSuccessContainer = Color(0xFF166534)
