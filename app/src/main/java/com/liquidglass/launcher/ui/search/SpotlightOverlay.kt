package com.liquidglass.launcher.ui.search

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.data.CoreUtils
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.IconStyle
import com.liquidglass.launcher.ui.components.IconTileSurface
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.accentColor
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor

@Composable
fun SpotlightOverlay(
    apps: List<AppInfoItem>,
    torchEnabled: Boolean,
    onLaunchApp: (AppInfoItem) -> Unit,
    onWebSearch: (String) -> Unit,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onApplyIconStyle: (IconStyle) -> Unit,
    onOpenCustomizer: () -> Unit,
    onDismiss: () -> Unit
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    val secondary = config.secondaryTextColor()
    val focusRequester = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val mathResult = remember(query) { CoreUtils.evaluateExpression(query) }
    val matchingApps = remember(apps, query) {
        CoreUtils.searchApps(apps, query).take(if (query.isBlank()) 8 else 16)
    }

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
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Glass Search Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    opacityBoost = 0.14f,
                    borderWidth = 1.2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Search, null, tint = textColor.copy(alpha = 0.8f), modifier = Modifier.size(21.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text("Search apps, math (25*4), actions…", color = secondary, fontSize = 15.sp)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = textColor, fontSize = 15.5.sp),
                                cursorBrush = SolidColor(config.accentColor()),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = secondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { query = "" }
                            )
                        }
                    }
                }
                Text(
                    text = "Cancel",
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }

            // Inline Calculator Result Card
            if (mathResult != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    tinted = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Calculate, null, tint = textColor, modifier = Modifier.size(26.dp))
                            Column {
                                Text(query, color = secondary, fontSize = 12.sp)
                                Text("= $mathResult", color = textColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Calc", color = secondary, fontSize = 12.sp)
                    }
                }
            }

            // Quick Toggle Actions
            if (query.isBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpotlightChip(
                        icon = Icons.Rounded.FlashlightOn,
                        label = if (torchEnabled) "Torch Off" else "Torch",
                        onClick = onToggleTorch,
                        modifier = Modifier.weight(1f)
                    )
                    SpotlightChip(
                        icon = Icons.Rounded.Wifi,
                        label = "Wi-Fi",
                        onClick = onOpenWifi,
                        modifier = Modifier.weight(1f)
                    )
                    SpotlightChip(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Clear",
                        onClick = { onApplyIconStyle(IconStyle.CLEAR); onDismiss() },
                        modifier = Modifier.weight(1f)
                    )
                    SpotlightChip(
                        icon = Icons.Rounded.Palette,
                        label = "Studio",
                        onClick = { onDismiss(); onOpenCustomizer() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(
                text = if (query.isBlank()) "Siri & App Suggestions" else "Top Hits",
                color = secondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matchingApps, key = { it.id }) { app ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        opacityBoost = 0.06f,
                        onClick = {
                            onDismiss()
                            onLaunchApp(app)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconTileSurface(
                                app = app,
                                config = config,
                                size = 44.dp,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(app.category.label, color = secondary, fontSize = 11.5.sp)
                            }
                            Text("Open", color = config.accentColor(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (query.isNotBlank()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            opacityBoost = 0.08f,
                            onClick = {
                                onWebSearch(query)
                                onDismiss()
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.TravelExplore, null, tint = config.accentColor(), modifier = Modifier.size(22.dp))
                                Text(
                                    text = "Search the web for \"$query\"",
                                    color = textColor,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    val textColor = config.primaryTextColor()
    GlassCard(
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(20.dp),
        opacityBoost = 0.08f,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = textColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}
