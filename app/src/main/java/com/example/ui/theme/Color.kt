package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official Google 4-Color Signature Neon Palette (Default)
val GoogleBlue = Color(0xFF4285F4)
val GoogleRed = Color(0xFFEA4335)
val GoogleYellow = Color(0xFFFBBC05)
val GoogleGreen = Color(0xFF34A853)

// Deep OLED Obsidian Liquid-Glass Surfaces
val OledBlack = Color(0xFF080A0F)
val GlassDeep = Color(0xFF0E121A)
val GlassSurface = Color(0xCC131824)
val GlassCard = Color(0xD9111622)
val GlassElevated = Color(0xE6182030)
val GlassHighlight = Color(0x28FFFFFF)
val GlassStrokeSubtle = Color(0x24FFFFFF)

// Status Indicators (No Orange!)
val StatusDisconnectedRed = Color(0xFFFF3B30)
val StatusConnectedGreen = Color(0xFF34C759)

// Text Hierarchy
val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFFB4BDCB)
val TextTertiary = Color(0xFF7A8599)

// Streaming Brand Accents
val BrandNetflix = Color(0xFFE50914)
val BrandYouTube = Color(0xFFFF0000)
val BrandJioCinema = Color(0xFFD9008D)
val BrandPrime = Color(0xFF00A8E1)
val BrandHotstar = Color(0xFF0A66FF)
val BrandSonyLiv = Color(0xFFF5A623)
val BrandZee5 = Color(0xFF8B5CF6)
val BrandSpotify = Color(0xFF1DB954)

fun parseHexColorSafe(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val clean = hex.trim().removePrefix("#")
        val colorLong = when (clean.length) {
            3 -> {
                val r = clean[0]
                val g = clean[1]
                val b = clean[2]
                "FF$r$r$g$g$b$b".toLong(16)
            }
            6 -> "FF$clean".toLong(16)
            8 -> clean.toLong(16)
            else -> return fallback
        }
        Color(colorLong)
    } catch (_: Exception) {
        fallback
    }
}
