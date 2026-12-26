package com.liquidglass.launcher.ui.wallpaper

import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import com.liquidglass.launcher.model.GlassThemeConfig
import com.liquidglass.launcher.model.WallpaperPreset
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WallpaperCanvas(
    config: GlassThemeConfig,
    tiltX: Float,
    tiltY: Float,
    blurBackdropFraction: Float = 0f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wallpaper_flow")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val parallaxX = if (config.parallaxEnabled) tiltX * 38f else 0f
    val parallaxY = if (config.parallaxEnabled) tiltY * 28f else 0f

    val customBitmap = remember(config.customWallpaperPath) {
        config.customWallpaperPath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                else null
            }.getOrNull()
        }
    }

    val blurDp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurBackdropFraction > 0.01f) {
        (blurBackdropFraction * config.blurIntensity * 28f).dp
    } else 0.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
    ) {
        if (config.wallpaperPreset == WallpaperPreset.CUSTOM && customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Custom Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = parallaxX
                        translationY = parallaxY
                    }
            )
            // Subtle refractive vignette for icon readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.24f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.34f)
                            )
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (config.wallpaperPreset) {
                    WallpaperPreset.AURORA_GLASS, WallpaperPreset.CUSTOM ->
                        drawAuroraGlass(phase, parallaxX, parallaxY)
                    WallpaperPreset.MIDNIGHT_OLED ->
                        drawMidnightOled(phase, parallaxX, parallaxY)
                    WallpaperPreset.FROST_DAYLIGHT ->
                        drawFrostDaylight(phase, parallaxX, parallaxY)
                    WallpaperPreset.SUNSET_PRISM ->
                        drawSunsetPrism(phase, parallaxX, parallaxY)
                }
            }
        }

        // Dynamic scrim when Control Center / Lock Screen / Spotlight is open
        if (blurBackdropFraction > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (config.isLightBackdrop) {
                            Color.White.copy(alpha = blurBackdropFraction * 0.28f)
                        } else {
                            Color(0xFF040712).copy(alpha = blurBackdropFraction * 0.48f)
                        }
                    )
            )
        }
    }
}

private fun DrawScope.drawGlowOrb(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = color.alpha * 0.32f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawAuroraGlass(phase: Float, px: Float, py: Float) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF040716),
                Color(0xFF0B1538),
                Color(0xFF14113D),
                Color(0xFF050A1F)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    drawGlowOrb(
        center = Offset(size.width * (0.22f + 0.08f * sin(phase)) + px, size.height * (0.18f + 0.04f * cos(phase)) + py),
        radius = size.width * 0.72f,
        color = Color(0xFF38BDF8).copy(alpha = 0.56f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.82f + 0.07f * cos(phase * 1.1f)) - px * 0.8f, size.height * (0.40f + 0.06f * sin(phase)) + py),
        radius = size.width * 0.68f,
        color = Color(0xFF8B5CF6).copy(alpha = 0.58f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.34f + 0.09f * cos(phase * 0.9f)) + px * 0.6f, size.height * (0.76f + 0.05f * sin(phase * 1.2f)) - py),
        radius = size.width * 0.74f,
        color = Color(0xFF06B6D4).copy(alpha = 0.42f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.72f + 0.05f * sin(phase)) - px, size.height * (0.84f + 0.03f * cos(phase)) - py * 0.5f),
        radius = size.width * 0.52f,
        color = Color(0xFFF472B6).copy(alpha = 0.34f)
    )
    // Glass refraction ribbon highlight
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.07f), Color.Transparent),
            start = Offset(0f, size.height * 0.25f + py),
            end = Offset(size.width, size.height * 0.68f - py)
        )
    )
}

private fun DrawScope.drawMidnightOled(phase: Float, px: Float, py: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF000000), Color(0xFF060912), Color(0xFF02040A), Color(0xFF000000))
        )
    )
    drawGlowOrb(
        center = Offset(size.width * (0.50f + 0.08f * sin(phase)) + px, size.height * (0.28f + 0.03f * cos(phase)) + py),
        radius = size.width * 0.62f,
        color = Color(0xFF3B82F6).copy(alpha = 0.28f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.18f + 0.04f * cos(phase)) - px * 0.6f, size.height * 0.65f + py),
        radius = size.width * 0.55f,
        color = Color(0xFF6366F1).copy(alpha = 0.22f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.82f - 0.05f * sin(phase)) + px * 0.5f, size.height * 0.78f - py),
        radius = size.width * 0.48f,
        color = Color(0xFF94A3B8).copy(alpha = 0.20f)
    )
    // Subtle titanium glass arc strokes
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color(0xFF60A5FA).copy(alpha = 0.14f))
        ),
        radius = size.width * 0.56f,
        center = Offset(size.width * 0.52f + px * 0.5f, size.height * 0.48f + py * 0.5f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawFrostDaylight(phase: Float, px: Float, py: Float) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFE0EEFF),
                Color(0xFFF3E8FF),
                Color(0xFFE0F7FA),
                Color(0xFFF8FAFC)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    drawGlowOrb(
        center = Offset(size.width * (0.20f + 0.06f * sin(phase)) + px, size.height * 0.22f + py),
        radius = size.width * 0.76f,
        color = Color(0xFF7DD3FC).copy(alpha = 0.52f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.82f + 0.06f * cos(phase)) - px, size.height * 0.36f + py * 0.7f),
        radius = size.width * 0.70f,
        color = Color(0xFFD8B4FE).copy(alpha = 0.48f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.42f + 0.07f * cos(phase * 1.1f)) + px * 0.5f, size.height * 0.78f - py),
        radius = size.width * 0.78f,
        color = Color(0xFFFDA4AF).copy(alpha = 0.32f)
    )
    drawGlowOrb(
        center = Offset(size.width * 0.68f, size.height * 0.14f),
        radius = size.width * 0.5f,
        color = Color.White.copy(alpha = 0.65f)
    )
}

private fun DrawScope.drawSunsetPrism(phase: Float, px: Float, py: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A0B2E),
                Color(0xFF4C1D95),
                Color(0xFFBE185D),
                Color(0xFFF97316),
                Color(0xFF1E1B4B)
            )
        )
    )
    drawGlowOrb(
        center = Offset(size.width * (0.76f + 0.07f * sin(phase)) - px, size.height * (0.22f + 0.04f * cos(phase)) + py),
        radius = size.width * 0.72f,
        color = Color(0xFF22D3EE).copy(alpha = 0.42f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.26f + 0.08f * cos(phase)) + px, size.height * (0.58f + 0.05f * sin(phase)) + py),
        radius = size.width * 0.78f,
        color = Color(0xFFFB7185).copy(alpha = 0.56f)
    )
    drawGlowOrb(
        center = Offset(size.width * (0.64f + 0.05f * sin(phase * 1.2f)) + px * 0.6f, size.height * 0.72f - py),
        radius = size.width * 0.68f,
        color = Color(0xFFFBBF24).copy(alpha = 0.46f)
    )
}
