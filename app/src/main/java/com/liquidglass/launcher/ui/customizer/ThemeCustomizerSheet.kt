package com.liquidglass.launcher.ui.customizer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.ClockStyle
import com.liquidglass.launcher.model.GlassThemeConfig
import com.liquidglass.launcher.model.IconStyle
import com.liquidglass.launcher.model.WallpaperPreset
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.hslToColor
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor

@Composable
fun ThemeCustomizerSheet(
    config: GlassThemeConfig,
    isDefaultLauncher: Boolean,
    hasNotificationAccess: Boolean,
    hiddenAppsCount: Int,
    onUpdateConfig: (GlassThemeConfig) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onResetDefaults: () -> Unit,
    onRestoreHiddenApps: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()
    val accent = config.accentColor()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            opacityBoost = 0.14f,
            borderWidth = 1.25.dp,
            elevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.35f))
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Liquid Glass Studio",
                            color = textColor,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Customize every layer in real time",
                            color = secondary,
                            fontSize = 12.5.sp
                        )
                    }
                    GlassCard(
                        shape = CircleShape,
                        opacityBoost = 0.10f,
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, "Close", tint = textColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // 1. Wallpaper Presets + Custom Upload
                SectionTitle("Wallpaper Presets", textColor)
                val presets = listOf(
                    WallpaperPreset.AURORA_GLASS,
                    WallpaperPreset.MIDNIGHT_OLED,
                    WallpaperPreset.FROST_DAYLIGHT,
                    WallpaperPreset.SUNSET_PRISM
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    presets.forEach { preset ->
                        val selected = config.wallpaperPreset == preset
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateConfig(config.copy(wallpaperPreset = preset)) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(presetPreviewBrush(preset))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) accent else Color.White.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = preset.label.substringBefore(" "),
                                color = textColor,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    tinted = config.wallpaperPreset == WallpaperPreset.CUSTOM,
                    onClick = onPickCustomWallpaper
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, tint = textColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (config.customWallpaperPath != null) "Change Custom Wallpaper Photo" else "Upload Custom Wallpaper Photo",
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 2. Icon Theme Style
                SectionTitle("Icon Glass Mode", textColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconStyle.entries.forEach { style ->
                        val selected = config.iconStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.34f)
                                    else textColor.copy(alpha = 0.10f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) accent else Color.White.copy(alpha = 0.22f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onUpdateConfig(config.copy(iconStyle = style)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.label.substringBefore(" "),
                                color = textColor,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Accent & Icon Tint Hue
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    opacityBoost = 0.04f
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Glass Tint Hue", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${config.tintHue.toInt()}°", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(210f, 265f, 330f, 24f, 152f, 188f).forEach { hue ->
                                val swatch = hslToColor(hue, 0.85f, 0.62f)
                                val isSelected = kotlin.math.abs(config.tintHue - hue) < 12f
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            if (isSelected) 2.5.dp else 1.dp,
                                            if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                            CircleShape
                                        )
                                        .clickable { onUpdateConfig(config.copy(tintHue = hue)) }
                                )
                            }
                        }
                        Slider(
                            value = config.tintHue,
                            onValueChange = { onUpdateConfig(config.copy(tintHue = it)) },
                            valueRange = 0f..360f,
                            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                        )
                    }
                }

                // 3. Glass Physics Sliders
                SectionTitle("Glass Blur & Specular Optics", textColor)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    opacityBoost = 0.04f
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassSliderRow(
                            label = "Blur Intensity",
                            valueText = "${(config.blurIntensity * 100).toInt()}%",
                            value = config.blurIntensity,
                            range = 0f..1f,
                            accent = accent,
                            textColor = textColor,
                            onValueChange = { onUpdateConfig(config.copy(blurIntensity = it)) }
                        )
                        GlassSliderRow(
                            label = "Glass Opacity",
                            valueText = "${(config.glassOpacity * 100).toInt()}%",
                            value = config.glassOpacity,
                            range = 0.08f..0.60f,
                            accent = accent,
                            textColor = textColor,
                            onValueChange = { onUpdateConfig(config.copy(glassOpacity = it)) }
                        )
                        GlassSliderRow(
                            label = "Specular Rim Shine",
                            valueText = "${(config.specularShine * 100).toInt()}%",
                            value = config.specularShine,
                            range = 0f..1f,
                            accent = accent,
                            textColor = textColor,
                            onValueChange = { onUpdateConfig(config.copy(specularShine = it)) }
                        )
                        GlassSliderRow(
                            label = "Tint Warmth",
                            valueText = when {
                                config.tintWarmth < -0.2f -> "Cool"
                                config.tintWarmth > 0.2f -> "Warm"
                                else -> "Neutral"
                            },
                            value = config.tintWarmth,
                            range = -1f..1f,
                            accent = accent,
                            textColor = textColor,
                            onValueChange = { onUpdateConfig(config.copy(tintWarmth = it)) }
                        )
                    }
                }

                // 4. Layout & Features
                SectionTitle("Home Screen Layout & Motion", textColor)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    opacityBoost = 0.04f
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassSliderRow(
                            label = "Icon Size",
                            valueText = "${config.iconSizeDp.toInt()} dp",
                            value = config.iconSizeDp,
                            range = 46f..72f,
                            accent = accent,
                            textColor = textColor,
                            onValueChange = { onUpdateConfig(config.copy(iconSizeDp = it)) }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grid Columns", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(4, 5).forEach { cols ->
                                    val selected = config.gridColumns == cols
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) accent.copy(alpha = 0.35f) else textColor.copy(alpha = 0.10f))
                                            .clickable { onUpdateConfig(config.copy(gridColumns = cols)) }
                                            .padding(horizontal = 16.dp, vertical = 7.dp)
                                    ) {
                                        Text("$cols×", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        GlassSwitchRow("Show App Labels", config.showLabels, accent, textColor) {
                            onUpdateConfig(config.copy(showLabels = it))
                        }
                        GlassSwitchRow("Show Floating Glass Dock", config.showDock, accent, textColor) {
                            onUpdateConfig(config.copy(showDock = it))
                        }
                        GlassSwitchRow("3D Parallax Tilt Motion", config.parallaxEnabled, accent, textColor) {
                            onUpdateConfig(config.copy(parallaxEnabled = it))
                        }
                        GlassSwitchRow("Dynamic Island Live Capsule", config.dynamicIslandEnabled, accent, textColor) {
                            onUpdateConfig(config.copy(dynamicIslandEnabled = it))
                        }
                    }
                }

                // 5. Lock Screen Clock Style
                SectionTitle("Lock Screen Spatial Clock", textColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockStyle.entries.forEach { style ->
                        val selected = config.clockStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) accent.copy(alpha = 0.32f) else textColor.copy(alpha = 0.10f))
                                .border(
                                    1.dp,
                                    if (selected) accent else Color.White.copy(alpha = 0.22f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onUpdateConfig(config.copy(clockStyle = style)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.label,
                                color = textColor,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // 6. System Launcher Actions
                SectionTitle("System Integration", textColor)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    tinted = !isDefaultLauncher,
                    onClick = onRequestDefaultLauncher
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Home, null, tint = textColor, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDefaultLauncher) "Liquid Glass is Default Launcher" else "Set as Default Home Launcher",
                                color = textColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isDefaultLauncher) "Press Home anytime to return here" else "Apply globally across your Android phone",
                                color = secondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    opacityBoost = 0.05f,
                    onClick = onRequestNotificationAccess
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, null, tint = textColor, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasNotificationAccess) "Live Notifications Connected" else "Enable Notification Center Sync",
                                color = textColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Shows real phone notifications on Lock Screen",
                                color = secondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                if (hiddenAppsCount > 0) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        opacityBoost = 0.05f,
                        onClick = onRestoreHiddenApps
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.VisibilityOff, null, tint = textColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Restore $hiddenAppsCount hidden app(s)", color = textColor, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    opacityBoost = 0.03f,
                    onClick = onResetDefaults
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Restore, null, tint = secondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Glass Defaults", color = secondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, textColor: Color) {
    Text(
        text = title,
        color = textColor.copy(alpha = 0.88f),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}

@Composable
private fun GlassSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    textColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = textColor, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = textColor.copy(alpha = 0.16f)
            )
        )
    }
}

@Composable
private fun GlassSwitchRow(
    label: String,
    checked: Boolean,
    accent: Color,
    textColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}

private fun presetPreviewBrush(preset: WallpaperPreset): Brush = when (preset) {
    WallpaperPreset.AURORA_GLASS -> Brush.linearGradient(
        listOf(Color(0xFF0B1538), Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFFF472B6))
    )
    WallpaperPreset.MIDNIGHT_OLED -> Brush.linearGradient(
        listOf(Color(0xFF000000), Color(0xFF0F172A), Color(0xFF3B82F6), Color(0xFF020617))
    )
    WallpaperPreset.FROST_DAYLIGHT -> Brush.linearGradient(
        listOf(Color(0xFFE0EEFF), Color(0xFF7DD3FC), Color(0xFFD8B4FE), Color(0xFFFDA4AF))
    )
    WallpaperPreset.SUNSET_PRISM -> Brush.linearGradient(
        listOf(Color(0xFF4C1D95), Color(0xFFBE185D), Color(0xFFF97316), Color(0xFF22D3EE))
    )
    WallpaperPreset.CUSTOM -> Brush.linearGradient(
        listOf(Color(0xFF334155), Color(0xFF64748B))
    )
}
