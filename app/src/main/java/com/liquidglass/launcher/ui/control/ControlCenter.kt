package com.liquidglass.launcher.ui.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.FocusMode
import com.liquidglass.launcher.model.MediaSnapshot
import com.liquidglass.launcher.model.SystemStatus
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor

@Composable
fun ControlCenterOverlay(
    status: SystemStatus,
    media: MediaSnapshot,
    onToggleAirplane: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleHotspot: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleRotate: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSelectFocus: (FocusMode) -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomizer: () -> Unit,
    onDismiss: () -> Unit
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondaryColor = config.secondaryTextColor()
    val accent = config.accentColor()
    var showFocusPicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row with battery readout & close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    opacityBoost = 0.08f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (status.isCharging) Color(0xFF34D399) else textColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${status.batteryPercent}%",
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "Control Center",
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                GlassCard(
                    shape = CircleShape,
                    opacityBoost = 0.08f,
                    onClick = onDismiss,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Control Center",
                            tint = textColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Row 1: Connectivity Cluster + Media Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(166.dp),
                    shape = RoundedCornerShape(30.dp),
                    opacityBoost = 0.06f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ConnectivityBubble(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = status.airplaneMode,
                                activeColor = Color(0xFFF59E0B),
                                onClick = onToggleAirplane
                            )
                            ConnectivityBubble(
                                icon = Icons.Rounded.CellTower,
                                active = status.cellularEnabled && !status.airplaneMode,
                                activeColor = Color(0xFF22C55E),
                                onClick = onToggleCellular
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ConnectivityBubble(
                                icon = Icons.Rounded.Wifi,
                                active = status.wifiEnabled && !status.airplaneMode,
                                activeColor = Color(0xFF3B82F6),
                                onClick = onToggleWifi
                            )
                            ConnectivityBubble(
                                icon = Icons.Rounded.Bluetooth,
                                active = status.bluetoothEnabled && !status.airplaneMode,
                                activeColor = Color(0xFF6366F1),
                                onClick = onToggleBluetooth
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniLabelChip(
                                icon = Icons.Rounded.WifiTethering,
                                label = "Hotspot",
                                active = status.hotspotEnabled,
                                onClick = onToggleHotspot
                            )
                            MiniLabelChip(
                                icon = Icons.Rounded.Cast,
                                label = "Cast",
                                active = false,
                                onClick = onOpenCast
                            )
                        }
                    }
                }

                // Media Player Card
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(166.dp),
                    shape = RoundedCornerShape(30.dp),
                    opacityBoost = 0.06f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = media.title,
                                color = textColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = media.artist,
                                color = secondaryColor,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(media.progress)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = textColor,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable(onClick = onPrevTrack)
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(textColor.copy(alpha = 0.18f))
                                    .clickable(onClick = onPlayPause),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = textColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = textColor,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable(onClick = onNextTrack)
                            )
                        }
                    }
                }
            }

            // Row 2: Rotation/Cast/Focus left + Vertical Sliders right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ControlRoundTile(
                            icon = Icons.Rounded.ScreenRotation,
                            active = status.autoRotateEnabled,
                            activeBg = Color.White,
                            activeTint = Color(0xFF0F172A),
                            onClick = onToggleRotate,
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                        )
                        ControlRoundTile(
                            icon = Icons.Rounded.Cast,
                            active = false,
                            activeBg = accent,
                            activeTint = Color.White,
                            onClick = onOpenCast,
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                        )
                    }

                    // Focus Mode pill
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp),
                        shape = RoundedCornerShape(28.dp),
                        opacityBoost = if (status.activeFocus != FocusMode.NONE) 0.16f else 0.06f,
                        tinted = status.activeFocus != FocusMode.NONE,
                        onClick = { showFocusPicker = !showFocusPicker }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (status.activeFocus != FocusMode.NONE) Color.White
                                        else textColor.copy(alpha = 0.14f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = focusIcon(status.activeFocus),
                                    contentDescription = "Focus",
                                    tint = if (status.activeFocus != FocusMode.NONE) Color(0xFF4F46E5) else textColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = status.activeFocus.shortLabel,
                                    color = textColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (status.activeFocus == FocusMode.NONE) "Tap to choose" else "Active",
                                    color = secondaryColor,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }

                // Vertical Glass Sliders (Brightness & Volume)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(160.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassVerticalSlider(
                        value = status.brightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        label = "Brightness",
                        onValueChange = onBrightnessChange,
                        modifier = Modifier.weight(1f)
                    )
                    GlassVerticalSlider(
                        value = status.volume,
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Volume",
                        onValueChange = onVolumeChange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Expandable Focus Picker
            AnimatedVisibility(visible = showFocusPicker) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    opacityBoost = 0.10f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FocusMode.entries.forEach { mode ->
                            val selected = mode == status.activeFocus
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (selected) accent.copy(alpha = 0.34f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        onSelectFocus(mode)
                                        showFocusPicker = false
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = focusIcon(mode),
                                    contentDescription = mode.label,
                                    tint = if (selected) Color.White else textColor.copy(alpha = 0.78f),
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (mode == FocusMode.NONE) "Off" else mode.shortLabel,
                                    color = textColor,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Row 3: Quick action toggles (Flashlight, Timer, Calculator, Camera)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ControlRoundTile(
                    icon = Icons.Rounded.FlashlightOn,
                    active = status.flashlightEnabled,
                    activeBg = Color(0xFFFDE047),
                    activeTint = Color(0xFF0F172A),
                    onClick = onToggleTorch,
                    label = "Torch",
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                )
                ControlRoundTile(
                    icon = Icons.Rounded.Timer,
                    active = false,
                    activeBg = accent,
                    activeTint = Color.White,
                    onClick = onOpenTimer,
                    label = "Timer",
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                )
                ControlRoundTile(
                    icon = Icons.Rounded.Calculate,
                    active = false,
                    activeBg = accent,
                    activeTint = Color.White,
                    onClick = onOpenCalculator,
                    label = "Calc",
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                )
                ControlRoundTile(
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    activeBg = accent,
                    activeTint = Color.White,
                    onClick = onOpenCamera,
                    label = "Camera",
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                )
            }

            // Row 4: Theme Studio + System Settings shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp),
                    shape = RoundedCornerShape(24.dp),
                    tinted = true,
                    onClick = {
                        onDismiss()
                        onOpenCustomizer()
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Palette, null, tint = textColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Glass Studio", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp),
                    shape = RoundedCornerShape(24.dp),
                    opacityBoost = 0.06f,
                    onClick = onOpenSettings
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Settings, null, tint = textColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Settings", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(120.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.42f))
                    .clickable(onClick = onDismiss)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ConnectivityBubble(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val config = LocalGlassConfig.current
    val bg = if (active) activeColor else config.primaryTextColor().copy(alpha = 0.14f)
    val tint = if (active) Color.White else config.primaryTextColor().copy(alpha = 0.85f)
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(bg)
            .border(0.8.dp, Color.White.copy(alpha = if (active) 0.45f else 0.18f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun MiniLabelChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val config = LocalGlassConfig.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) Color(0xFF10B981) else config.primaryTextColor().copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else config.primaryTextColor().copy(alpha = 0.82f),
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            color = if (active) Color.White else config.primaryTextColor().copy(alpha = 0.86f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ControlRoundTile(
    icon: ImageVector,
    active: Boolean,
    activeBg: Color,
    activeTint: Color,
    onClick: () -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        opacityBoost = if (active) 0.25f else 0.06f,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (active) Modifier.background(activeBg.copy(alpha = 0.90f)) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) activeTint else textColor,
                    modifier = Modifier.size(26.dp)
                )
                if (label != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        color = if (active) activeTint else textColor.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassVerticalSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val clamped = value.coerceIn(0.04f, 1f)
    val shape = RoundedCornerShape(30.dp)

    GlassCard(
        modifier = modifier
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / size.height.coerceAtLeast(1)
                    onValueChange((clamped + delta).coerceIn(0.05f, 1f))
                }
            },
        shape = shape,
        opacityBoost = 0.04f
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic liquid fill rising from bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(clamped)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.95f),
                                Color.White.copy(alpha = 0.82f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (clamped > 0.28f) Color(0xFF0F172A) else config.primaryTextColor(),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${(clamped * 100).toInt()}%",
                    color = if (clamped > 0.20f) Color(0xFF0F172A).copy(alpha = 0.72f) else config.primaryTextColor().copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun focusIcon(mode: FocusMode): ImageVector = when (mode) {
    FocusMode.NONE -> Icons.Rounded.NightlightRound
    FocusMode.PERSONAL -> Icons.Rounded.Person
    FocusMode.WORK -> Icons.Rounded.Work
    FocusMode.SLEEP -> Icons.Rounded.Bedtime
    FocusMode.DND -> Icons.Rounded.NightlightRound
}
