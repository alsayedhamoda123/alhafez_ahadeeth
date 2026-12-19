package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldInk,
    secondary = BrassAccent,
    onSecondary = Color.White,
    secondaryContainer = BrassSoft,
    onSecondaryContainer = BrassInk,
    tertiary = JadeMemorized,
    onTertiary = Color.White,
    tertiaryContainer = JadeSoft,
    onTertiaryContainer = JadeInk,
    background = IvoryBackground,
    onBackground = CharcoalInk,
    surface = PureSurface,
    onSurface = CharcoalInk,
    surfaceVariant = SoftStoneVariant,
    onSurfaceVariant = MutedSlate,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = TerracottaDue,
    onError = Color.White,
    errorContainer = TerracottaSoft,
    onErrorContainer = TerracottaInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFDFB),
    surfaceContainer = Color(0xFFF4F6F3),
    surfaceContainerHigh = Color(0xFFEDF1ED),
    surfaceContainerHighest = Color(0xFFE4EAE4)
)

private val DarkColors = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkBackground,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldPrimary,
    secondary = DarkBrass,
    onSecondary = DarkBackground,
    secondaryContainer = DarkBrassSoft,
    onSecondaryContainer = DarkBrass,
    tertiary = DarkJade,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkJadeSoft,
    onTertiaryContainer = DarkJade,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = DarkTerracotta,
    onError = DarkBackground,
    errorContainer = DarkTerracottaSoft,
    onErrorContainer = DarkTerracotta,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF182521),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF24342F)
)

@Immutable
data class AlHafezExtraColors(
    val isDark: Boolean,
    val heroCardBg: Color,
    val heroCardEnd: Color,
    val heroCardContent: Color,
    val heroAccentText: Color,
    val dueContainer: Color,
    val dueContent: Color,
    val memorizedContainer: Color,
    val memorizedContent: Color,
    val learningContainer: Color,
    val learningContent: Color,
    val toolbarBg: Color,
    val toolbarContent: Color,
    val toolbarAccent: Color,
    val whatsappBg: Color
)

val LocalExtraColors = staticCompositionLocalOf {
    AlHafezExtraColors(
        isDark = false,
        heroCardBg = EmeraldPrimary,
        heroCardEnd = EmeraldDeep,
        heroCardContent = Color.White,
        heroAccentText = Color(0xFFF3CE82),
        dueContainer = TerracottaSoft,
        dueContent = TerracottaInk,
        memorizedContainer = JadeSoft,
        memorizedContent = JadeInk,
        learningContainer = BrassSoft,
        learningContent = BrassInk,
        toolbarBg = EmeraldDeep,
        toolbarContent = Color.White,
        toolbarAccent = Color(0xFFF3CE82),
        whatsappBg = WhatsAppGreen
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlHafezTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val extra = if (isDark) {
        AlHafezExtraColors(
            isDark = true,
            heroCardBg = Color(0xFF144238),
            heroCardEnd = Color(0xFF0C2B24),
            heroCardContent = DarkInk,
            heroAccentText = DarkBrass,
            dueContainer = DarkTerracottaSoft,
            dueContent = DarkTerracotta,
            memorizedContainer = DarkJadeSoft,
            memorizedContent = DarkJade,
            learningContainer = DarkBrassSoft,
            learningContent = DarkBrass,
            toolbarBg = Color(0xFF1C4F43),
            toolbarContent = DarkInk,
            toolbarAccent = DarkBrass,
            whatsappBg = Color(0xFF22A95B)
        )
    } else {
        AlHafezExtraColors(
            isDark = false,
            heroCardBg = EmeraldGlow,
            heroCardEnd = EmeraldDeep,
            heroCardContent = Color.White,
            heroAccentText = Color(0xFFF5D388),
            dueContainer = TerracottaSoft,
            dueContent = TerracottaInk,
            memorizedContainer = JadeSoft,
            memorizedContent = JadeInk,
            learningContainer = BrassSoft,
            learningContent = BrassInk,
            toolbarBg = EmeraldDeep,
            toolbarContent = Color.White,
            toolbarAccent = Color(0xFFF5D388),
            whatsappBg = WhatsAppGreen
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalExtraColors provides extra
    ) {
        MaterialTheme(
            colorScheme = if (isDark) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
