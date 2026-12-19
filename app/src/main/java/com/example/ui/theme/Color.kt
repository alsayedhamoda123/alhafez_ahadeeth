package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Modern "Rawda Emerald" (روضة زمردية) Light Palette — crisp, serene, contemporary
val IvoryBackground = Color(0xFFF4F6F3)
val PureSurface = Color(0xFFFFFFFF)
val SoftStoneVariant = Color(0xFFEAEEEA)
val HairlineBorder = Color(0xFFDFE5DF)

val EmeraldPrimary = Color(0xFF0E5A4C)
val EmeraldDeep = Color(0xFF093E34)
val EmeraldGlow = Color(0xFF177664)
val EmeraldContainer = Color(0xFFE0F0EC)
val EmeraldInk = Color(0xFF0A4338)

val CharcoalInk = Color(0xFF14211D)
val MutedSlate = Color(0xFF5A6B65)

val BrassAccent = Color(0xFFC48A2B)
val BrassSoft = Color(0xFFF9EEDB)
val BrassInk = Color(0xFF704A09)

val JadeMemorized = Color(0xFF1B7A68)
val JadeSoft = Color(0xFFD9F0EA)
val JadeInk = Color(0xFF0F5548)

val TerracottaDue = Color(0xFFC04A3A)
val TerracottaSoft = Color(0xFFFCE4E0)
val TerracottaInk = Color(0xFF8A2B1F)

val WhatsAppGreen = Color(0xFF1F9D55)

// Calm Obsidian Emerald Dark Palette
val DarkBackground = Color(0xFF0C1412)
val DarkSurface = Color(0xFF141F1C)
val DarkSurfaceVariant = Color(0xFF1E2C28)
val DarkOutline = Color(0xFF283A34)

val DarkEmeraldPrimary = Color(0xFF5CC9B0)
val DarkEmeraldContainer = Color(0xFF17362F)
val DarkInk = Color(0xFFE9F0EC)
val DarkInkMuted = Color(0xFF9CB0A8)

val DarkBrass = Color(0xFFE5B55F)
val DarkBrassSoft = Color(0xFF392D17)
val DarkJade = Color(0xFF57C9AE)
val DarkJadeSoft = Color(0xFF15342D)
val DarkTerracotta = Color(0xFFEC8A7B)
val DarkTerracottaSoft = Color(0xFF3D201C)

// 4 calm highlight swatches (stored as hex in user_data.db)
data class HighlightSwatch(
    val hex: String,
    val labelAr: String,
    val lightColor: Color,
    val darkColor: Color
)

val HighlightSwatches = listOf(
    HighlightSwatch("#F4D98B", "ذهبي", Color(0xFFF8E7B0), Color(0x66E5B55F)),
    HighlightSwatch("#CFEAE3", "زمردي", Color(0xFFCFEAE3), Color(0x555CC9B0)),
    HighlightSwatch("#D8E6F7", "سماوي", Color(0xFFD8E6F7), Color(0x557AA8E0)),
    HighlightSwatch("#F5CFC8", "مرجاني", Color(0xFFF5CFC8), Color(0x55EC8A7B))
)

fun resolveHighlightColor(hex: String, isDark: Boolean): Color {
    val swatch = HighlightSwatches.find { it.hex.equals(hex, ignoreCase = true) }
    return if (swatch != null) {
        if (isDark) swatch.darkColor else swatch.lightColor
    } else {
        if (isDark) Color(0x66E5B55F) else Color(0xFFF8E7B0)
    }
}
