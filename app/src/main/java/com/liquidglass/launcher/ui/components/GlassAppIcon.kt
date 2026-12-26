package com.liquidglass.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.FolderData
import com.liquidglass.launcher.model.GlassThemeConfig
import com.liquidglass.launcher.model.IconStyle
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.glassBorderStroke
import com.liquidglass.launcher.ui.theme.primaryTextColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassAppIcon(
    app: AppInfoItem,
    index: Int,
    editMode: Boolean,
    showLabel: Boolean,
    iconSizeDp: Dp? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val size = iconSizeDp ?: config.iconSizeDp.dp
    val cornerRadius = size * 0.25f
    val shape = RoundedCornerShape(cornerRadius)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "icon_press"
    )

    val jiggleRotation = if (editMode) {
        val infinite = rememberInfiniteTransition(label = "jiggle_$index")
        val direction = if (index % 2 == 0) 1f else -1f
        val r by infinite.animateFloat(
            initialValue = -2.2f * direction,
            targetValue = 2.2f * direction,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 135 + (index % 4) * 14, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rot_$index"
        )
        r
    } else 0f

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = jiggleRotation
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            IconTileSurface(
                app = app,
                config = config,
                size = size,
                shape = shape
            )

            // Notification badge pill
            if (!editMode && app.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (app.badgeCount > 99) "99+" else app.badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Edit mode remove / hide badge
            if (editMode && onRemove != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.78f))
                        .border(0.8.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                        .combinedClickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Hide app",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = config.primaryTextColor().copy(alpha = 0.94f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(size + 16.dp)
            )
        }
    }
}

@Composable
fun IconTileSurface(
    app: AppInfoItem,
    config: GlassThemeConfig,
    size: Dp,
    shape: RoundedCornerShape
) {
    val accent = config.accentColor(alpha = 0.95f)
    val bitmap = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }

    val colorFilter = remember(config.iconStyle, config.tintHue, config.isLightBackdrop) {
        when (config.iconStyle) {
            IconStyle.DEFAULT -> null
            IconStyle.DARK -> {
                val matrix = ColorMatrix().apply { setToSaturation(0.82f) }
                ColorFilter.colorMatrix(matrix)
            }
            IconStyle.CLEAR -> {
                val matrix = ColorMatrix().apply { setToSaturation(0.0f) }
                ColorFilter.colorMatrix(matrix)
            }
            IconStyle.TINTED -> ColorFilter.tint(accent)
        }
    }

    val tileBackground = when (config.iconStyle) {
        IconStyle.DEFAULT -> Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.10f))
        )
        IconStyle.DARK -> Brush.linearGradient(
            colors = listOf(Color(0xFF1C2333).copy(alpha = 0.92f), Color(0xFF0B0F1A).copy(alpha = 0.96f))
        )
        IconStyle.CLEAR -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = (config.glassOpacity + 0.18f).coerceIn(0.20f, 0.56f)),
                Color.White.copy(alpha = (config.glassOpacity * 0.55f).coerceIn(0.08f, 0.30f)),
                Color(0xFFBAE6FD).copy(alpha = 0.20f)
            )
        )
        IconStyle.TINTED -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0F172A).copy(alpha = 0.78f),
                config.accentColor(alpha = 0.26f)
            )
        )
    }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = if (config.isLightBackdrop) 4.dp else 8.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.35f))
            .clip(shape)
            .background(tileBackground, shape)
            .border(
                glassBorderStroke(
                    config = config,
                    width = if (config.iconStyle == IconStyle.CLEAR) 1.25.dp else 0.9.dp,
                    emphasis = if (config.iconStyle == IconStyle.CLEAR) 1.25f else 0.85f,
                    tinted = config.iconStyle == IconStyle.TINTED
                ),
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            val padding = when (config.iconStyle) {
                IconStyle.DEFAULT -> 0.dp
                IconStyle.DARK -> size * 0.11f
                IconStyle.CLEAR -> size * 0.14f
                IconStyle.TINTED -> size * 0.14f
            }
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .clip(if (config.iconStyle == IconStyle.DEFAULT) shape else RoundedCornerShape(size * 0.16f))
                    .alpha(if (config.iconStyle == IconStyle.CLEAR) 0.86f else 1f)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = if (config.iconStyle == IconStyle.TINTED) accent else config.primaryTextColor(),
                modifier = Modifier.size(size * 0.5f)
            )
        }

        // Top glossy meniscus reflection on all icons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (0.28f * config.specularShine).coerceIn(0.05f, 0.36f)),
                            Color.Transparent
                        ),
                        endY = 85f
                    )
                )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassFolderIcon(
    folder: FolderData,
    allAppsById: Map<String, AppInfoItem>,
    index: Int,
    editMode: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val size = config.iconSizeDp.dp
    val shape = RoundedCornerShape(size * 0.25f)
    val previewApps = folder.appIds.mapNotNull { allAppsById[it] }.take(4)

    val jiggleRotation = if (editMode) {
        val infinite = rememberInfiniteTransition(label = "folder_jiggle_$index")
        val r by infinite.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "folder_rot_$index"
        )
        r
    } else 0f

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggleRotation }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (config.glassOpacity + 0.14f).coerceIn(0.18f, 0.54f)),
                            Color.White.copy(alpha = (config.glassOpacity * 0.6f).coerceIn(0.08f, 0.30f))
                        )
                    ),
                    shape
                )
                .border(glassBorderStroke(config, width = 1.1.dp), shape)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (col in 0..1) {
                            val app = previewApps.getOrNull(row * 2 + col)
                            if (app != null) {
                                IconTileSurface(
                                    app = app,
                                    config = config,
                                    size = (size - 18.dp) / 2,
                                    shape = RoundedCornerShape(5.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size((size - 18.dp) / 2)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                )
                            }
                        }
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.name,
                color = config.primaryTextColor().copy(alpha = 0.94f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(size + 16.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
