package com.liquidglass.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.GlassThemeConfig

val LocalGlassConfig = compositionLocalOf { GlassThemeConfig() }

fun hslToColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val c = (1f - kotlin.math.abs(2f * lightness - 1f)) * saturation
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = lightness - c / 2f
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r1 + m, g1 + m, b1 + m, alpha)
}

fun GlassThemeConfig.accentColor(alpha: Float = 1f): Color {
    return hslToColor(tintHue, 0.85f, if (isLightBackdrop) 0.45f else 0.68f, alpha)
}

fun GlassThemeConfig.primaryTextColor(): Color {
    return if (isLightBackdrop) Color(0xFF0F172A) else Color.White
}

fun GlassThemeConfig.secondaryTextColor(): Color {
    return if (isLightBackdrop) Color(0xB80F172A) else Color(0xC2FFFFFF)
}

fun GlassThemeConfig.tertiaryTextColor(): Color {
    return if (isLightBackdrop) Color(0x880F172A) else Color(0x8CFFFFFF)
}

private val GlassTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 68.sp,
        letterSpacing = (-2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun LiquidGlassTheme(
    config: GlassThemeConfig,
    content: @Composable () -> Unit
) {
    val accent = config.accentColor()
    val colorScheme = if (config.isLightBackdrop) {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            background = Color(0xFFEAF2FF),
            surface = Color(0x66FFFFFF),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A)
        )
    } else {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF050814),
            background = Color(0xFF050814),
            surface = Color(0x33FFFFFF),
            onBackground = Color.White,
            onSurface = Color.White
        )
    }

    CompositionLocalProvider(LocalGlassConfig provides config) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlassTypography,
            content = content
        )
    }
}
