package com.liquidglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.FolderData
import com.liquidglass.launcher.ui.theme.GlassCard
import com.liquidglass.launcher.ui.theme.LocalGlassConfig
import com.liquidglass.launcher.ui.theme.primaryTextColor
import com.liquidglass.launcher.ui.theme.secondaryTextColor

@Composable
fun FolderSheet(
    folder: FolderData,
    allAppsById: Map<String, AppInfoItem>,
    onRename: (String) -> Unit,
    onLaunchApp: (AppInfoItem) -> Unit,
    onRemoveAppFromFolder: (AppInfoItem) -> Unit,
    onDeleteFolder: () -> Unit,
    onDismiss: () -> Unit
) {
    val config = LocalGlassConfig.current
    val apps = folder.appIds.mapNotNull { allAppsById[it] }
    var nameText by remember(folder.id, folder.name) { mutableStateOf(folder.name) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (nameText.isNotBlank() && nameText != folder.name) onRename(nameText.trim())
                    onDismiss()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it.take(20)
                        if (it.isNotBlank()) onRename(it.trim())
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDeleteFolder) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete folder",
                        tint = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(36.dp),
                opacityBoost = 0.12f,
                borderWidth = 1.25.dp,
                elevation = 20.dp
            ) {
                if (apps.isEmpty()) {
                    Text(
                        text = "Folder is empty",
                        color = config.secondaryTextColor(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(apps, key = { _, app -> app.id }) { idx, app ->
                            GlassAppIcon(
                                app = app,
                                index = idx,
                                editMode = false,
                                showLabel = true,
                                iconSizeDp = 56.dp,
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app)
                                },
                                onLongClick = { onRemoveAppFromFolder(app) },
                                onRemove = { onRemoveAppFromFolder(app) }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tap an app to open · Long-press to remove from folder",
                color = config.primaryTextColor().copy(alpha = 0.65f),
                fontSize = 12.sp
            )
        }
    }
}
