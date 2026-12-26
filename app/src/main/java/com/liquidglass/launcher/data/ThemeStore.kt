package com.liquidglass.launcher.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.liquidglass.launcher.model.ClockStyle
import com.liquidglass.launcher.model.FolderData
import com.liquidglass.launcher.model.GlassThemeConfig
import com.liquidglass.launcher.model.IconStyle
import com.liquidglass.launcher.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.glassDataStore by preferencesDataStore(name = "liquid_glass_prefs")

class ThemeStore(private val context: Context) {

    private object Keys {
        val WALLPAPER = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val TINT_HUE = floatPreferencesKey("tint_hue")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val SPECULAR_SHINE = floatPreferencesKey("specular_shine")
        val TINT_WARMTH = floatPreferencesKey("tint_warmth")
        val ICON_SIZE = floatPreferencesKey("icon_size_dp")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SHOW_DOCK = booleanPreferencesKey("show_dock")
        val PARALLAX = booleanPreferencesKey("parallax_enabled")
        val DYNAMIC_ISLAND = booleanPreferencesKey("dynamic_island_enabled")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val FOLDERS = stringPreferencesKey("folders_data")
        val HIDDEN_APPS = stringPreferencesKey("hidden_apps")
        val QUICK_NOTE = stringPreferencesKey("quick_note")
        val DOCK_APPS = stringPreferencesKey("dock_apps")
        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
    }

    val themeFlow: Flow<GlassThemeConfig> = context.glassDataStore.data.map { prefs ->
        GlassThemeConfig(
            wallpaperPreset = prefs[Keys.WALLPAPER]
                ?.let { name -> WallpaperPreset.entries.find { it.name == name } }
                ?: WallpaperPreset.AURORA_GLASS,
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH],
            iconStyle = prefs[Keys.ICON_STYLE]
                ?.let { name -> IconStyle.entries.find { it.name == name } }
                ?: IconStyle.CLEAR,
            tintHue = prefs[Keys.TINT_HUE] ?: 210f,
            blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 0.72f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.24f,
            specularShine = prefs[Keys.SPECULAR_SHINE] ?: 0.78f,
            tintWarmth = prefs[Keys.TINT_WARMTH] ?: 0.0f,
            iconSizeDp = prefs[Keys.ICON_SIZE] ?: 58f,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            showDock = prefs[Keys.SHOW_DOCK] ?: true,
            parallaxEnabled = prefs[Keys.PARALLAX] ?: true,
            dynamicIslandEnabled = prefs[Keys.DYNAMIC_ISLAND] ?: true,
            clockStyle = prefs[Keys.CLOCK_STYLE]
                ?.let { name -> ClockStyle.entries.find { it.name == name } }
                ?: ClockStyle.SPATIAL_BOLD
        )
    }

    val foldersFlow: Flow<List<FolderData>> = context.glassDataStore.data.map { prefs ->
        CoreUtils.decodeFolders(prefs[Keys.FOLDERS].orEmpty())
    }

    val hiddenAppsFlow: Flow<Set<String>> = context.glassDataStore.data.map { prefs ->
        prefs[Keys.HIDDEN_APPS]
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
    }

    val dockAppsFlow: Flow<List<String>> = context.glassDataStore.data.map { prefs ->
        prefs[Keys.DOCK_APPS]
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    val quickNoteFlow: Flow<String> = context.glassDataStore.data.map { prefs ->
        prefs[Keys.QUICK_NOTE] ?: "Tap to capture a quick idea, reminder, or list…"
    }

    suspend fun saveTheme(config: GlassThemeConfig) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER] = config.wallpaperPreset.name
            if (config.customWallpaperPath != null) {
                prefs[Keys.CUSTOM_WALLPAPER_PATH] = config.customWallpaperPath
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_PATH)
            }
            prefs[Keys.ICON_STYLE] = config.iconStyle.name
            prefs[Keys.TINT_HUE] = config.tintHue
            prefs[Keys.BLUR_INTENSITY] = config.blurIntensity
            prefs[Keys.GLASS_OPACITY] = config.glassOpacity
            prefs[Keys.SPECULAR_SHINE] = config.specularShine
            prefs[Keys.TINT_WARMTH] = config.tintWarmth
            prefs[Keys.ICON_SIZE] = config.iconSizeDp
            prefs[Keys.GRID_COLUMNS] = config.gridColumns
            prefs[Keys.SHOW_LABELS] = config.showLabels
            prefs[Keys.SHOW_DOCK] = config.showDock
            prefs[Keys.PARALLAX] = config.parallaxEnabled
            prefs[Keys.DYNAMIC_ISLAND] = config.dynamicIslandEnabled
            prefs[Keys.CLOCK_STYLE] = config.clockStyle.name
        }
    }

    suspend fun saveFolders(folders: List<FolderData>) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.FOLDERS] = CoreUtils.encodeFolders(folders)
        }
    }

    suspend fun saveHiddenApps(hiddenIds: Set<String>) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_APPS] = hiddenIds.joinToString("\n")
        }
    }

    suspend fun saveDockApps(dockIds: List<String>) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.DOCK_APPS] = dockIds.joinToString("\n")
        }
    }

    suspend fun saveQuickNote(note: String) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.QUICK_NOTE] = note
        }
    }

    /**
     * Copies a user-picked image URI into internal storage so the custom wallpaper
     * survives reboots and temporary picker URI permission revocation.
     */
    suspend fun importCustomWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "wallpapers").apply { mkdirs() }
            val targetFile = File(targetDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            // Clean previous custom wallpapers
            targetDir.listFiles()?.forEach { if (it != targetFile) it.delete() }
            context.contentResolver.openInputStream(uri)?.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            targetFile.absolutePath
        }.getOrNull()
    }
}
