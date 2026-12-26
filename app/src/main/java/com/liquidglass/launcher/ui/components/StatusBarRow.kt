package com.liquidglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.SystemStatus
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.primaryTextColor

@Composable
fun StatusBarRow(
    timeText: String,
    systemStatus: SystemStatus,
    onOpenNotifications: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left zone: Time -> Notification Center / Lock Screen
        Box(
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOpenNotifications
                )
                .padding(vertical = 4.dp, horizontal = 4.dp)
        ) {
            Text(
                text = timeText,
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp
            )
        }

        // Right zone: Signal, Wi-Fi, Battery -> Control Center
        Row(
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOpenControlCenter
                )
                .padding(vertical = 4.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SignalCellularAlt,
                contentDescription = "Signal",
                tint = textColor.copy(alpha = if (systemStatus.cellularEnabled && !systemStatus.airplaneMode) 0.92f else 0.35f),
                modifier = Modifier.size(16.dp)
            )
            Icon(
                imageVector = if (systemStatus.wifiEnabled && !systemStatus.airplaneMode) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = "Wi-Fi",
                tint = textColor.copy(alpha = if (systemStatus.wifiEnabled && !systemStatus.airplaneMode) 0.92f else 0.45f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(1.dp))
            BatteryPill(
                percent = systemStatus.batteryPercent,
                isCharging = systemStatus.isCharging,
                tint = textColor
            )
        }
    }
}

@Composable
private fun BatteryPill(
    percent: Int,
    isCharging: Boolean,
    tint: Color
) {
    val fillFraction = (percent / 100f).coerceIn(0.08f, 1f)
    val fillColor = when {
        isCharging -> Color(0xFF34D399)
        percent <= 20 -> Color(0xFFF87171)
        else -> tint
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(13.dp)
                .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                .padding(1.8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction)
                    .height(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(fillColor)
            )
            if (isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging",
                    tint = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.Center)
                )
            }
        }
        Spacer(modifier = Modifier.width(1.5.dp))
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(tint.copy(alpha = 0.55f))
        )
    }
}
