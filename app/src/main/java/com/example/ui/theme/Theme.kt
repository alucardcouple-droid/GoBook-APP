package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ColorMode
import com.example.model.FontSizeId
import com.example.model.FontWeightId
import com.example.model.ThemeId

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Light),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

data class ThemePreset(
    val id: ThemeId,
    val name: String,
    val tagline: String,
    val lightTagline: String,
    val accentDark: Color,
    val accentLightHex: Color,
    val accentSoftHex: Color,
    val accentDarkTextHex: Color,
    val accentLightBtnHex: Color,
    val secondaryGlow: Color,
    val heroDarkTint: Color,
    val heroLightTint: Color,
    val onAccentDark: Color,
    val onAccentLight: Color
)

val THEME_PRESETS = listOf(
    ThemePreset(
        id = ThemeId.EMERALD,
        name = "Emerald Mint",
        tagline = "Crisp wealth green",
        lightTagline = "Fresh sage glass",
        accentDark = Color(0xFF10B981),
        accentLightHex = Color(0xFF34D399),
        accentSoftHex = Color(0xFF6EE7B7),
        accentDarkTextHex = Color(0xFF047857),
        accentLightBtnHex = Color(0xFF059669),
        secondaryGlow = Color(0xFF2DD4BF),
        heroDarkTint = Color(0xFF10251D),
        heroLightTint = Color(0xFFD6F7E8),
        onAccentDark = Color(0xFF04140D),
        onAccentLight = Color.White
    ),
    ThemePreset(
        id = ThemeId.OCEAN,
        name = "Ocean Cyan",
        tagline = "Deep coastal sky",
        lightTagline = "Airy glacier blue",
        accentDark = Color(0xFF0EA5E9),
        accentLightHex = Color(0xFF38BDF8),
        accentSoftHex = Color(0xFF7DD3FC),
        accentDarkTextHex = Color(0xFF0369A1),
        accentLightBtnHex = Color(0xFF0284C7),
        secondaryGlow = Color(0xFF22D3EE),
        heroDarkTint = Color(0xFF0E1E2E),
        heroLightTint = Color(0xFFDBF2FE),
        onAccentDark = Color(0xFF04131D),
        onAccentLight = Color.White
    ),
    ThemePreset(
        id = ThemeId.INDIGO,
        name = "Sapphire Blue",
        tagline = "Cobalt clarity",
        lightTagline = "Porcelain cobalt",
        accentDark = Color(0xFF6366F1),
        accentLightHex = Color(0xFF818CF8),
        accentSoftHex = Color(0xFFA5B4FC),
        accentDarkTextHex = Color(0xFF4338CA),
        accentLightBtnHex = Color(0xFF4F46E5),
        secondaryGlow = Color(0xFF38BDF8),
        heroDarkTint = Color(0xFF141834),
        heroLightTint = Color(0xFFE2E8FF),
        onAccentDark = Color(0xFF090B1C),
        onAccentLight = Color.White
    ),
    ThemePreset(
        id = ThemeId.VIOLET,
        name = "Electric Violet",
        tagline = "Modern neon plum",
        lightTagline = "Soft lavender silk",
        accentDark = Color(0xFF8B5CF6),
        accentLightHex = Color(0xFFA78BFA),
        accentSoftHex = Color(0xFFC4B5FD),
        accentDarkTextHex = Color(0xFF6D28D9),
        accentLightBtnHex = Color(0xFF7C3AED),
        secondaryGlow = Color(0xFFD946EF),
        heroDarkTint = Color(0xFF1C1430),
        heroLightTint = Color(0xFFECE3FF),
        onAccentDark = Color(0xFF0F071E),
        onAccentLight = Color.White
    ),
    ThemePreset(
        id = ThemeId.AMBER,
        name = "Amber Gold",
        tagline = "Warm bullion glow",
        lightTagline = "Sunlit cream gold",
        accentDark = Color(0xFFF59E0B),
        accentLightHex = Color(0xFFFBBF24),
        accentSoftHex = Color(0xFFFDE68A),
        accentDarkTextHex = Color(0xFFB45309),
        accentLightBtnHex = Color(0xFFD97706),
        secondaryGlow = Color(0xFFFB923C),
        heroDarkTint = Color(0xFF2A1D0C),
        heroLightTint = Color(0xFFFEF0D2),
        onAccentDark = Color(0xFF1C1102),
        onAccentLight = Color.White
    ),
    ThemePreset(
        id = ThemeId.ROSE,
        name = "Coral Rose",
        tagline = "Vibrant ruby glass",
        lightTagline = "Blush petal frost",
        accentDark = Color(0xFFF43F5E),
        accentLightHex = Color(0xFFFB7185),
        accentSoftHex = Color(0xFFFDA4AF),
        accentDarkTextHex = Color(0xFFBE123C),
        accentLightBtnHex = Color(0xFFE11D48),
        secondaryGlow = Color(0xFFEC4899),
        heroDarkTint = Color(0xFF2C1019),
        heroLightTint = Color(0xFFFFE2EA),
        onAccentDark = Color(0xFF1C040A),
        onAccentLight = Color.White
    )
)

fun getThemePreset(themeId: ThemeId): ThemePreset =
    THEME_PRESETS.firstOrNull { it.id == themeId } ?: THEME_PRESETS.first()

data class FontSizeSpec(val id: FontSizeId, val label: String, val scaleLabel: String, val factor: Float)
val FONT_SIZE_OPTIONS = listOf(
    FontSizeSpec(FontSizeId.SMALL, "Small", "88%", 0.88f),
    FontSizeSpec(FontSizeId.MEDIUM, "Default", "100%", 1.00f),
    FontSizeSpec(FontSizeId.LARGE, "Large", "110%", 1.10f),
    FontSizeSpec(FontSizeId.XLARGE, "Extra Large", "119%", 1.19f)
)

data class FontWeightSpec(
    val id: FontWeightId,
    val label: String,
    val description: String,
    val bodyWeight: FontWeight,
    val titleWeight: FontWeight
)

val FONT_WEIGHT_OPTIONS = listOf(
    FontWeightSpec(FontWeightId.LIGHT, "Light", "Crisp & airy", FontWeight.Light, FontWeight.Medium),
    FontWeightSpec(FontWeightId.REGULAR, "Regular", "Balanced default", FontWeight.Normal, FontWeight.SemiBold),
    FontWeightSpec(FontWeightId.MEDIUM, "Medium", "Slightly thicker", FontWeight.Medium, FontWeight.Bold),
    FontWeightSpec(FontWeightId.BOLD, "Bold", "Strong contrast", FontWeight.SemiBold, FontWeight.ExtraBold)
)

@Immutable
data class MoneyTrackExtendedColors(
    val isDark: Boolean,
    val preset: ThemePreset,
    val background: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassInset: Color,
    val glassBorder: Color,
    val glassHighlightBorder: Color,
    val ambientPrimary: Color,
    val ambientSecondary: Color,
    val heroTint: Color,
    val heroBorder: Color,
    val accent: Color,
    val accentText: Color,
    val onAccent: Color,
    val accentTintBg: Color,
    val accentTintBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val income: Color,
    val incomeBg: Color,
    val expense: Color,
    val expenseBg: Color,
    val warning: Color,
    val warningBg: Color,
    val divider: Color
)

val LocalMoneyTrackColors = staticCompositionLocalOf {
    buildExtendedColors(THEME_PRESETS.first(), ColorMode.DARK)
}

private fun buildExtendedColors(preset: ThemePreset, mode: ColorMode): MoneyTrackExtendedColors {
    val isDark = mode == ColorMode.DARK
    val accent = if (isDark) preset.accentDark else preset.accentLightBtnHex
    val accentText = if (isDark) preset.accentLightHex else preset.accentDarkTextHex
    val onAccent = if (isDark) preset.onAccentDark else preset.onAccentLight

    return if (isDark) {
        MoneyTrackExtendedColors(
            isDark = true,
            preset = preset,
            background = Color(0xFF06090D),
            glassSurface = Color(0xFF10161E).copy(alpha = 0.74f),
            glassSurfaceElevated = Color(0xFF101720).copy(alpha = 0.94f),
            glassInset = Color(0xFF18212C).copy(alpha = 0.68f),
            glassBorder = Color.White.copy(alpha = 0.11f),
            glassHighlightBorder = Color.White.copy(alpha = 0.24f),
            ambientPrimary = preset.accentDark.copy(alpha = 0.22f),
            ambientSecondary = preset.secondaryGlow.copy(alpha = 0.15f),
            heroTint = preset.heroDarkTint.copy(alpha = 0.85f),
            heroBorder = accent.copy(alpha = 0.36f),
            accent = accent,
            accentText = accentText,
            onAccent = onAccent,
            accentTintBg = accent.copy(alpha = 0.16f),
            accentTintBorder = accent.copy(alpha = 0.34f),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFCBD5E1),
            textMuted = Color(0xFF94A3B8),
            income = Color(0xFF34D399),
            incomeBg = Color(0xFF10B981).copy(alpha = 0.15f),
            expense = Color(0xFFFB7185),
            expenseBg = Color(0xFFF43F5E).copy(alpha = 0.15f),
            warning = Color(0xFFFBBF24),
            warningBg = Color(0xFFF59E0B).copy(alpha = 0.17f),
            divider = Color.White.copy(alpha = 0.09f)
        )
    } else {
        MoneyTrackExtendedColors(
            isDark = false,
            preset = preset,
            background = Color(0xFFEAF1F8),
            glassSurface = Color(0xFFFFFFFF).copy(alpha = 0.72f),
            glassSurfaceElevated = Color(0xFFF9FBFE).copy(alpha = 0.95f),
            glassInset = Color(0xFFE1EAF3).copy(alpha = 0.72f),
            glassBorder = Color(0xFF0F172A).copy(alpha = 0.09f),
            glassHighlightBorder = Color.White.copy(alpha = 0.92f),
            ambientPrimary = preset.accentLightHex.copy(alpha = 0.22f),
            ambientSecondary = preset.secondaryGlow.copy(alpha = 0.16f),
            heroTint = preset.heroLightTint.copy(alpha = 0.86f),
            heroBorder = accent.copy(alpha = 0.30f),
            accent = accent,
            accentText = accentText,
            onAccent = onAccent,
            accentTintBg = accent.copy(alpha = 0.13f),
            accentTintBorder = accent.copy(alpha = 0.28f),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF334155),
            textMuted = Color(0xFF64748B),
            income = Color(0xFF059669),
            incomeBg = Color(0xFF10B981).copy(alpha = 0.15f),
            expense = Color(0xFFE11D48),
            expenseBg = Color(0xFFF43F5E).copy(alpha = 0.13f),
            warning = Color(0xFFD97706),
            warningBg = Color(0xFFF59E0B).copy(alpha = 0.15f),
            divider = Color(0xFF0F172A).copy(alpha = 0.08f)
        )
    }
}

private val MoneyTrackShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MoneyTrackTheme(
    themeId: ThemeId = ThemeId.EMERALD,
    colorMode: ColorMode = ColorMode.DARK,
    fontSizeId: FontSizeId = FontSizeId.MEDIUM,
    fontWeightId: FontWeightId = FontWeightId.REGULAR,
    content: @Composable () -> Unit
) {
    val preset = getThemePreset(themeId)
    val extColors = buildExtendedColors(preset, colorMode)
    val sizeScale = FONT_SIZE_OPTIONS.firstOrNull { it.id == fontSizeId }?.factor ?: 1.0f
    val weightSpec = FONT_WEIGHT_OPTIONS.firstOrNull { it.id == fontWeightId } ?: FONT_WEIGHT_OPTIONS[1]

    val m3Colors = if (extColors.isDark) {
        darkColorScheme(
            primary = extColors.accent,
            onPrimary = extColors.onAccent,
            primaryContainer = extColors.accentTintBg,
            onPrimaryContainer = extColors.accentText,
            secondary = preset.secondaryGlow,
            background = extColors.background,
            onBackground = extColors.textPrimary,
            surface = extColors.glassSurface,
            onSurface = extColors.textPrimary,
            surfaceVariant = extColors.glassInset,
            onSurfaceVariant = extColors.textSecondary,
            outline = extColors.glassBorder,
            error = extColors.expense
        )
    } else {
        lightColorScheme(
            primary = extColors.accent,
            onPrimary = extColors.onAccent,
            primaryContainer = extColors.accentTintBg,
            onPrimaryContainer = extColors.accentText,
            secondary = preset.secondaryGlow,
            background = extColors.background,
            onBackground = extColors.textPrimary,
            surface = extColors.glassSurface,
            onSurface = extColors.textPrimary,
            surfaceVariant = extColors.glassInset,
            onSurfaceVariant = extColors.textSecondary,
            outline = extColors.glassBorder,
            error = extColors.expense
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (34f * sizeScale).sp,
            lineHeight = (40f * sizeScale).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.titleWeight,
            fontSize = (22f * sizeScale).sp,
            lineHeight = (28f * sizeScale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.titleWeight,
            fontSize = (18f * sizeScale).sp,
            lineHeight = (24f * sizeScale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.titleWeight,
            fontSize = (15f * sizeScale).sp,
            lineHeight = (20f * sizeScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.bodyWeight,
            fontSize = (15f * sizeScale).sp,
            lineHeight = (21f * sizeScale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.bodyWeight,
            fontSize = (13.5f * sizeScale).sp,
            lineHeight = (19f * sizeScale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = weightSpec.bodyWeight,
            fontSize = (12f * sizeScale).sp,
            lineHeight = (16f * sizeScale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13f * sizeScale).sp,
            lineHeight = (18f * sizeScale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5f * sizeScale).sp,
            lineHeight = (15f * sizeScale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5f * sizeScale).sp,
            lineHeight = (14f * sizeScale).sp
        )
    )

    CompositionLocalProvider(LocalMoneyTrackColors provides extColors) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = typography,
            shapes = MoneyTrackShapes,
            content = content
        )
    }
}

object MoneyTrackThemeTokens {
    val colors: MoneyTrackExtendedColors
        @Composable get() = LocalMoneyTrackColors.current
}
