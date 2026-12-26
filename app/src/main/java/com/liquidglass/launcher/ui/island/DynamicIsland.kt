package com.liquidglass.launcher.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.data.CoreUtils
import com.liquidglass.launcher.model.DynamicActivityType
import com.liquidglass.launcher.model.MediaSnapshot
import com.liquidglass.launcher.model.SystemStatus
import com.liquidglass.launcher.model.TimerState
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.accentColor

@Composable
fun DynamicIsland(
    activity: DynamicActivityType,
    expanded: Boolean,
    media: MediaSnapshot,
    timer: TimerState,
    systemStatus: SystemStatus,
    onToggleExpanded: () -> Unit,
    onSelectActivity: (DynamicActivityType) -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onTimerAddMinute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val accent = config.accentColor()
    val shape = RoundedCornerShape(if (expanded) 34.dp else 26.dp)
    var callMuted by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.55f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0A0C12), Color(0xFF030408))
                ),
                shape
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f * config.specularShine.coerceAtLeast(0.4f)),
                        Color.White.copy(alpha = 0.08f),
                        accent.copy(alpha = 0.28f)
                    )
                ),
                shape = shape
            )
            .animateContentSize(
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleExpanded
            )
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "island_content"
        ) { isExpanded ->
            if (!isExpanded) {
                CompactIslandContent(
                    activity = activity,
                    media = media,
                    timer = timer,
                    systemStatus = systemStatus,
                    accent = accent
                )
            } else {
                ExpandedIslandContent(
                    activity = activity,
                    media = media,
                    timer = timer,
                    systemStatus = systemStatus,
                    accent = accent,
                    callMuted = callMuted,
                    onToggleMute = { callMuted = !callMuted },
                    onSelectActivity = onSelectActivity,
                    onPlayPause = onPlayPause,
                    onNextTrack = onNextTrack,
                    onPrevTrack = onPrevTrack,
                    onTimerToggle = onTimerToggle,
                    onTimerReset = onTimerReset,
                    onTimerAddMinute = onTimerAddMinute
                )
            }
        }
    }
}

@Composable
private fun CompactIslandContent(
    activity: DynamicActivityType,
    media: MediaSnapshot,
    timer: TimerState,
    systemStatus: SystemStatus,
    accent: Color
) {
    val widthModifier = when (activity) {
        DynamicActivityType.IDLE -> Modifier.width(126.dp)
        else -> Modifier.width(206.dp)
    }

    Row(
        modifier = widthModifier
            .height(34.dp)
            .padding(horizontal = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (activity) {
            DynamicActivityType.IDLE -> {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1F2937))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0EA5E9).copy(alpha = 0.5f))
                )
            }
            DynamicActivityType.MUSIC -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.linearGradient(listOf(accent, Color(0xFF8B5CF6)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = media.title,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(96.dp)
                    )
                }
                AudioWaveBars(isAnimating = media.isPlaying, color = accent)
            }
            DynamicActivityType.TIMER -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Color(0xFFFB923C),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Timer",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.5.sp
                    )
                }
                Text(
                    text = CoreUtils.formatTimer(timer.remainingSeconds),
                    color = Color(0xFFFB923C),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            DynamicActivityType.CALL -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "01:42",
                        color = Color(0xFF34D399),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                AudioWaveBars(isAnimating = true, color = Color(0xFF34D399))
            }
            DynamicActivityType.CHARGING -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (systemStatus.isCharging) "Charging" else "Battery",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 11.5.sp
                    )
                }
                Text(
                    text = "${systemStatus.batteryPercent}%",
                    color = Color(0xFF34D399),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ExpandedIslandContent(
    activity: DynamicActivityType,
    media: MediaSnapshot,
    timer: TimerState,
    systemStatus: SystemStatus,
    accent: Color,
    callMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectActivity: (DynamicActivityType) -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onTimerAddMinute: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Activity switcher chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                DynamicActivityType.MUSIC to "Music",
                DynamicActivityType.TIMER to "Timer",
                DynamicActivityType.CALL to "Call",
                DynamicActivityType.CHARGING to "Power"
            ).forEach { (type, label) ->
                val selected = activity == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                        .border(
                            0.8.dp,
                            if (selected) accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectActivity(type) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (activity) {
            DynamicActivityType.MUSIC, DynamicActivityType.IDLE -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accent, Color(0xFF7C3AED), Color(0xFFF472B6))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = media.artist,
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )
                    }
                    AudioWaveBars(isAnimating = media.isPlaying, color = accent, heightDp = 22)
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { media.progress },
                    color = accent,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IslandIconBtn(Icons.Rounded.SkipPrevious, "Previous", onPrevTrack)
                    Spacer(modifier = Modifier.width(22.dp))
                    IslandIconBtn(
                        if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        "Play/Pause",
                        onPlayPause,
                        bg = Color.White.copy(alpha = 0.18f),
                        size = 44
                    )
                    Spacer(modifier = Modifier.width(22.dp))
                    IslandIconBtn(Icons.Rounded.SkipNext, "Next", onNextTrack)
                }
            }
            DynamicActivityType.TIMER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IslandIconBtn(
                            icon = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            desc = "Start/Pause Timer",
                            onClick = onTimerToggle,
                            bg = Color(0xFFFB923C).copy(alpha = 0.28f),
                            tint = Color(0xFFFB923C),
                            size = 42
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        IslandIconBtn(
                            icon = Icons.Rounded.Refresh,
                            desc = "Reset Timer",
                            onClick = onTimerReset,
                            bg = Color.White.copy(alpha = 0.14f),
                            size = 38
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onTimerAddMinute)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("+1m", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        text = CoreUtils.formatTimer(timer.remainingSeconds),
                        color = Color(0xFFFB923C),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
            DynamicActivityType.CALL -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF0EA5E9)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Audio Call", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Connected · 01:42", color = Color(0xFF34D399), fontSize = 12.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IslandIconBtn(
                            icon = if (callMuted) Icons.Rounded.MicOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            desc = "Mute",
                            onClick = onToggleMute,
                            bg = if (callMuted) Color.White else Color.White.copy(alpha = 0.16f),
                            tint = if (callMuted) Color.Black else Color.White,
                            size = 40
                        )
                        IslandIconBtn(
                            icon = Icons.Rounded.CallEnd,
                            desc = "End",
                            onClick = { onSelectActivity(DynamicActivityType.IDLE) },
                            bg = Color(0xFFEF4444),
                            size = 40
                        )
                    }
                }
            }
            DynamicActivityType.CHARGING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (systemStatus.isCharging) "Fast Charging" else "Battery Health Optimal",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (systemStatus.isCharging) "Connected to power" else "Est. 14h remaining",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = "${systemStatus.batteryPercent}%",
                        color = Color(0xFF34D399),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun IslandIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit,
    bg: Color = Color.Transparent,
    tint: Color = Color.White,
    size: Int = 36
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = desc, tint = tint, modifier = Modifier.size((size * 0.56f).dp))
    }
}

@Composable
private fun AudioWaveBars(
    isAnimating: Boolean,
    color: Color,
    heightDp: Int = 14
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(heightDp.dp)
    ) {
        listOf(0.45f, 0.95f, 0.6f, 0.85f).forEachIndexed { idx, base ->
            val anim by infinite.animateFloat(
                initialValue = 0.25f,
                targetValue = base,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360 + idx * 90, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$idx"
            )
            val fraction = if (isAnimating) anim else 0.22f
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((heightDp * fraction).dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
