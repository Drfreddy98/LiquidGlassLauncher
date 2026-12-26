package com.liquidglass.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig

@Composable
fun GlassDock(
    apps: List<AppInfoItem>,
    editMode: Boolean,
    onAppClick: (AppInfoItem) -> Unit,
    onAppLongClick: (AppInfoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassConfig.current
    if (apps.isEmpty()) return

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(34.dp),
        opacityBoost = 0.06f,
        borderWidth = 1.2.dp,
        borderEmphasis = 1.15f,
        elevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.take(4).forEachIndexed { idx, app ->
                GlassAppIcon(
                    app = app,
                    index = 100 + idx,
                    editMode = editMode,
                    showLabel = false,
                    iconSizeDp = (config.iconSizeDp.coerceIn(50f, 62f)).dp,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) }
                )
            }
        }
    }
}
