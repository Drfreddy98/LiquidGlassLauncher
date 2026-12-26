package com.liquidglass.launcher.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.SmartWidgetType
import com.liquidglass.launcher.model.SystemStatus
import com.liquidglass.launcher.model.WeatherSnapshot
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun SmartStackWidget(
    weather: WeatherSnapshot,
    systemStatus: SystemStatus,
    quickNote: String,
    dateText: String,
    onTapWeather: () -> Unit,
    onTapCalendar: () -> Unit,
    onTapNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = SmartWidgetType.entries
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val config = LocalGlassConfig.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            shape = RoundedCornerShape(30.dp),
            opacityBoost = 0.08f,
            borderWidth = 1.15.dp,
            elevation = 10.dp
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { idx ->
                when (pages[idx]) {
                    SmartWidgetType.WEATHER -> WeatherWidgetContent(weather, onTapWeather)
                    SmartWidgetType.CALENDAR -> CalendarWidgetContent(dateText, onTapCalendar)
                    SmartWidgetType.BATTERY -> BatteryRingWidgetContent(systemStatus)
                    SmartWidgetType.WORLD_CLOCK -> WorldClockWidgetContent()
                    SmartWidgetType.NOTES -> QuickNoteWidgetContent(quickNote, onTapNote)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pages.size) { idx ->
                val selected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (selected) 14.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) config.primaryTextColor().copy(alpha = 0.90f)
                            else config.primaryTextColor().copy(alpha = 0.32f)
                        )
                )
            }
        }
    }
}

@Composable
private fun WeatherWidgetContent(weather: WeatherSnapshot, onClick: () -> Unit) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = weather.location,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "${weather.tempC}°",
                color = textColor,
                fontSize = 46.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2).sp
            )
            Text(
                text = "${weather.condition} · H:${weather.highC}° L:${weather.lowC}°",
                color = secondary,
                fontSize = 12.sp
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Humidity ${weather.humidity}%", color = secondary, fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.35f), Color(0xFF8B5CF6).copy(alpha = 0.35f))))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("UV 4 · Low", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CalendarWidgetContent(dateText: String, onClick: () -> Unit) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(config.accentColor(0.24f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = config.accentColor(),
                modifier = Modifier.size(34.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = dateText.uppercase(Locale.getDefault()),
                color = config.accentColor(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Clear schedule ahead",
                color = textColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tap to open calendar & reminders",
                color = secondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BatteryRingWidgetContent(status: SystemStatus) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()
    val ringColor = when {
        status.isCharging -> Color(0xFF34D399)
        status.batteryPercent <= 20 -> Color(0xFFF87171)
        else -> config.accentColor()
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = textColor.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (status.batteryPercent / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = ringColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column {
                Text(
                    text = "${status.batteryPercent}%",
                    color = textColor,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (status.isCharging) "Charging now" else "This Android Device",
                    color = secondary,
                    fontSize = 12.5.sp
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("Smart Stack", color = secondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (status.flashlightEnabled) "Torch ON" else "Healthy",
                color = ringColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun WorldClockWidgetContent() {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()
    val now = Date()
    val cities = listOf(
        "NYC" to "America/New_York",
        "LDN" to "Europe/London",
        "BLR" to "Asia/Kolkata",
        "TYO" to "Asia/Tokyo"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Public, null, tint = config.accentColor(), modifier = Modifier.size(16.dp))
            Text("World Clock", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            cities.forEach { (code, tz) ->
                val fmt = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone(tz)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(code, color = secondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(fmt.format(now), color = textColor, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Text("Swipe stack for Weather, Agenda & Notes", color = secondary, fontSize = 11.sp)
    }
}

@Composable
private fun QuickNoteWidgetContent(quickNote: String, onClick: () -> Unit) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFBBF24).copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.EditNote, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(26.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("Quick Note", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = quickNote,
                color = secondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
