package com.liquidglass.launcher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liquidglass.launcher.model.GlassThemeConfig

/**
 * Computes the signature iOS Liquid Glass translucent fill brush.
 * Combines blur-simulated frosted opacity, warmth shift, and directional specular bounce.
 */
fun glassFillBrush(
    config: GlassThemeConfig,
    opacityBoost: Float = 0f,
    tinted: Boolean = false,
    darkGlass: Boolean = false
): Brush {
    val baseOpacity = (config.glassOpacity + opacityBoost + config.blurIntensity * 0.08f)
        .coerceIn(0.08f, 0.78f)
    val warmR = (config.tintWarmth.coerceAtLeast(0f)) * 0.14f
    val coolB = (-config.tintWarmth.coerceAtMost(0f)) * 0.16f

    return when {
        darkGlass -> Brush.linearGradient(
            colors = listOf(
                Color(0.08f + warmR, 0.10f, 0.16f + coolB, (baseOpacity + 0.36f).coerceIn(0.42f, 0.86f)),
                Color(0.04f, 0.05f, 0.10f + coolB * 0.5f, (baseOpacity + 0.28f).coerceIn(0.35f, 0.80f))
            ),
            start = Offset(0f, 0f),
            end = Offset(600f, 600f)
        )
        tinted -> {
            val accent = config.accentColor(alpha = (baseOpacity + 0.16f).coerceIn(0.20f, 0.65f))
            val accentDim = config.accentColor(alpha = (baseOpacity * 0.65f).coerceIn(0.10f, 0.45f))
            Brush.linearGradient(
                colors = listOf(accent, accentDim),
                start = Offset(0f, 0f),
                end = Offset(500f, 500f)
            )
        }
        config.isLightBackdrop -> Brush.linearGradient(
            colors = listOf(
                Color(1f, 1f - coolB * 0.2f, 1f - warmR * 0.2f, (baseOpacity + 0.32f).coerceIn(0.44f, 0.84f)),
                Color(0.92f + warmR * 0.3f, 0.95f, 1f, (baseOpacity + 0.20f).coerceIn(0.32f, 0.72f))
            ),
            start = Offset(0f, 0f),
            end = Offset(500f, 500f)
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color(0.98f + warmR * 0.2f, 0.98f, 1f, (baseOpacity + 0.10f).coerceIn(0.14f, 0.68f)),
                Color(0.86f, 0.91f, 1f, (baseOpacity * 0.48f).coerceIn(0.06f, 0.42f)),
                Color(0.94f + warmR * 0.2f, 0.96f, 1f, (baseOpacity * 0.72f).coerceIn(0.10f, 0.52f))
            ),
            start = Offset(0f, 0f),
            end = Offset(600f, 600f)
        )
    }
}

/**
 * Caustic specular rim border giving panels the crisp refractive Liquid Glass edge.
 */
fun glassBorderStroke(
    config: GlassThemeConfig,
    width: Dp = 1.dp,
    emphasis: Float = 1f,
    tinted: Boolean = false
): BorderStroke {
    val shine = (config.specularShine * emphasis).coerceIn(0.08f, 1f)
    val topColor = if (tinted) {
        config.accentColor(alpha = (0.78f * shine).coerceIn(0.25f, 0.95f))
    } else if (config.isLightBackdrop) {
        Color.White.copy(alpha = (0.92f * shine).coerceIn(0.35f, 0.98f))
    } else {
        Color.White.copy(alpha = (0.68f * shine).coerceIn(0.2f, 0.9f))
    }
    val midColor = Color.White.copy(alpha = (0.10f * shine).coerceIn(0.04f, 0.22f))
    val bottomColor = if (tinted) {
        config.accentColor(alpha = (0.42f * shine).coerceIn(0.12f, 0.65f))
    } else {
        Color(0xFFBAE6FD).copy(alpha = (0.38f * shine).coerceIn(0.10f, 0.55f))
    }
    return BorderStroke(
        width = width,
        brush = Brush.linearGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    opacityBoost: Float = 0f,
    borderWidth: Dp = 1.dp,
    borderEmphasis: Float = 1f,
    tinted: Boolean = false,
    darkGlass: Boolean = false,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalGlassConfig.current
    val fill = glassFillBrush(config, opacityBoost = opacityBoost, tinted = tinted, darkGlass = darkGlass)
    val border = glassBorderStroke(config, width = borderWidth, emphasis = borderEmphasis, tinted = tinted)
    val interactionSource = remember { MutableInteractionSource() }
    val sheenAlpha = (config.specularShine * (if (config.isLightBackdrop) 0.30f else 0.16f))
        .coerceIn(0.03f, 0.38f)

    Box(
        modifier = modifier
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape, ambientColor = Color.Black.copy(alpha = 0.28f), spotColor = Color.Black.copy(alpha = 0.35f)) else Modifier)
            .clip(shape)
            .background(fill, shape)
            .border(border, shape)
            .drawWithContent {
                drawContent()
                // Subtle top specular meniscus highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        content = content
    )
}

@Composable
fun Modifier.liquidGlassModifier(
    config: GlassThemeConfig,
    shape: Shape = RoundedCornerShape(22.dp),
    opacityBoost: Float = 0f,
    tinted: Boolean = false,
    darkGlass: Boolean = false
): Modifier = this
    .clip(shape)
    .background(glassFillBrush(config, opacityBoost, tinted, darkGlass), shape)
    .border(glassBorderStroke(config, width = 1.dp, tinted = tinted), shape)
