package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppMood(
    val id: String,
    val labelEn: String,
    val labelMr: String,
    val emoji: String,
    val isDark: Boolean
) {
    MIDNIGHT("midnight", "Midnight", "मिडनाइट", "🖤", true),
    CLEAN("clean", "Clean", "क्लीन", "☁️", false),
    SAFFRON("saffron", "Saffron", "भगवा", "🚩", true),
    MONSOON("monsoon", "Monsoon", "पावसाळा", "🌧️", true),
    SUNSET("sunset", "Sunset", "सूर्यास्त", "🌆", true);

    companion object {
        fun fromId(id: String?): AppMood = entries.firstOrNull { it.id == id } ?: MIDNIGHT
    }
}

data class MoodPalette(
    val background: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val tickerRed: Color,
    val pillBackground: Color,
    val divider: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val gradientStart: Color,
    val gradientEnd: Color
)

object MoodPalettes {
    val Midnight = MoodPalette(
        background = Color(0xFF000000),
        surfaceCard = Color(0xFF111111),
        surfaceElevated = Color(0xFF1A1A1D),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF9E9E9E),
        accent = Color(0xFFFFFFFF),
        accentSecondary = Color(0xFFFF7A00),
        onAccent = Color(0xFF000000),
        tickerRed = Color(0xFFFF3B30),
        pillBackground = Color(0xFF18181B),
        divider = Color(0xFF1F1F23),
        shimmerBase = Color(0xFF141416),
        shimmerHighlight = Color(0xFF26262A),
        gradientStart = Color(0xFFFF7A00),
        gradientEnd = Color(0xFFFF4500)
    )

    val Clean = MoodPalette(
        background = Color(0xFFFFFFFF),
        surfaceCard = Color(0xFFF3F4F6),
        surfaceElevated = Color(0xFFE9EBEF),
        textPrimary = Color(0xFF09090B),
        textSecondary = Color(0xFF6B7280),
        accent = Color(0xFF09090B),
        accentSecondary = Color(0xFFFF6B00),
        onAccent = Color(0xFFFFFFFF),
        tickerRed = Color(0xFFE11D48),
        pillBackground = Color(0xFFEDEDEF),
        divider = Color(0xFFE5E7EB),
        shimmerBase = Color(0xFFEAECEF),
        shimmerHighlight = Color(0xFFF7F8FA),
        gradientStart = Color(0xFFFF7A00),
        gradientEnd = Color(0xFFFFA040)
    )

    val Saffron = MoodPalette(
        background = Color(0xFF000000),
        surfaceCard = Color(0xFF140D07),
        surfaceElevated = Color(0xFF21150B),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFB5A394),
        accent = Color(0xFFFF7A00),
        accentSecondary = Color(0xFFFFB347),
        onAccent = Color(0xFF000000),
        tickerRed = Color(0xFFFF3B30),
        pillBackground = Color(0xFF1D1208),
        divider = Color(0xFF2B1A0D),
        shimmerBase = Color(0xFF1A1008),
        shimmerHighlight = Color(0xFF2E1C0E),
        gradientStart = Color(0xFFFF7A00),
        gradientEnd = Color(0xFFFFB347)
    )

    val Monsoon = MoodPalette(
        background = Color(0xFF0A131A),
        surfaceCard = Color(0xFF12202B),
        surfaceElevated = Color(0xFF192C3B),
        textPrimary = Color(0xFFECFEFF),
        textSecondary = Color(0xFF8CA6B8),
        accent = Color(0xFF2DD4BF),
        accentSecondary = Color(0xFF38BDF8),
        onAccent = Color(0xFF062026),
        tickerRed = Color(0xFFFF5252),
        pillBackground = Color(0xFF162736),
        divider = Color(0xFF1E3345),
        shimmerBase = Color(0xFF142430),
        shimmerHighlight = Color(0xFF213A4D),
        gradientStart = Color(0xFF2DD4BF),
        gradientEnd = Color(0xFF38BDF8)
    )

    val Sunset = MoodPalette(
        background = Color(0xFF12081E),
        surfaceCard = Color(0xFF1E1030),
        surfaceElevated = Color(0xFF2B1745),
        textPrimary = Color(0xFFFFF5FA),
        textSecondary = Color(0xFFC2A8D8),
        accent = Color(0xFFFF4D8D),
        accentSecondary = Color(0xFFFF9A44),
        onAccent = Color(0xFFFFFFFF),
        tickerRed = Color(0xFFFF3366),
        pillBackground = Color(0xFF26143D),
        divider = Color(0xFF331D52),
        shimmerBase = Color(0xFF221236),
        shimmerHighlight = Color(0xFF361E54),
        gradientStart = Color(0xFFFF4D8D),
        gradientEnd = Color(0xFFFF9A44)
    )

    fun forMood(mood: AppMood): MoodPalette = when (mood) {
        AppMood.MIDNIGHT -> Midnight
        AppMood.CLEAN -> Clean
        AppMood.SAFFRON -> Saffron
        AppMood.MONSOON -> Monsoon
        AppMood.SUNSET -> Sunset
    }
}
