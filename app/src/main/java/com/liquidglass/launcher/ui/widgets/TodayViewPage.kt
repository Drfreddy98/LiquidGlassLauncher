package com.liquidglass.launcher.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.data.CoreUtils
import com.liquidglass.launcher.model.SystemStatus
import com.liquidglass.launcher.model.WeatherSnapshot
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor
import java.util.Calendar

@Composable
fun TodayViewPage(
    weather: WeatherSnapshot,
    systemStatus: SystemStatus,
    dateText: String,
    quickNote: String,
    onQuickNoteChange: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCustomizer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()
    val greeting = CoreUtils.greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = greeting,
                color = textColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = dateText,
                color = secondary,
                fontSize = 14.sp
            )
        }

        // Quick Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TodayQuickTile(Icons.Rounded.Search, "Search", onOpenSearch, Modifier.weight(1f))
            TodayQuickTile(Icons.Rounded.Palette, "Studio", onOpenCustomizer, Modifier.weight(1f))
            TodayQuickTile(Icons.Rounded.Tune, "Controls", onOpenControlCenter, Modifier.weight(1f))
            TodayQuickTile(Icons.Rounded.Lock, "Lock", onOpenLockScreen, Modifier.weight(1f))
        }

        SmartStackWidget(
            weather = weather,
            systemStatus = systemStatus,
            quickNote = quickNote,
            dateText = dateText,
            onTapWeather = onOpenSearch,
            onTapCalendar = onOpenSearch,
            onTapNote = {}
        )

        // Expanded Battery Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            shape = RoundedCornerShape(30.dp),
            opacityBoost = 0.06f
        ) {
            BatteryRingWidgetContent(status = systemStatus)
        }

        // Editable Quick Note glass card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            shape = RoundedCornerShape(30.dp),
            opacityBoost = 0.08f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Text(
                    text = "Quick Note",
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = quickNote,
                    onValueChange = onQuickNoteChange,
                    textStyle = TextStyle(
                        color = textColor.copy(alpha = 0.90f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    cursorBrush = SolidColor(textColor),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(92.dp))
    }
}

@Composable
private fun TodayQuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()

    GlassCard(
        modifier = modifier.height(74.dp),
        shape = RoundedCornerShape(22.dp),
        opacityBoost = 0.07f,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = textColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(5.dp))
            Text(text = label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}
