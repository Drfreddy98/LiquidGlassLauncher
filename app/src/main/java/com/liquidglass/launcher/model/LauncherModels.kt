package com.liquidglass.launcher.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable

enum class IconStyle(val label: String) {
    DEFAULT("Default"),
    DARK("Dark"),
    CLEAR("Clear Glass"),
    TINTED("Tinted")
}

enum class WallpaperPreset(
    val label: String,
    val subtitle: String,
    val isLight: Boolean
) {
    AURORA_GLASS("Aurora Glass", "Sapphire & violet ribbons", false),
    MIDNIGHT_OLED("Midnight OLED", "Obsidian titanium arcs", false),
    FROST_DAYLIGHT("Frost Daylight", "Airy ice & pearl prism", true),
    SUNSET_PRISM("Sunset Prism", "Coral, plum & cyan glow", false),
    CUSTOM("Custom Photo", "Your uploaded wallpaper", false)
}

enum class FocusMode(val label: String, val shortLabel: String) {
    NONE("Focus", "Focus"),
    PERSONAL("Personal", "Personal"),
    WORK("Work", "Work"),
    SLEEP("Sleep", "Sleep"),
    DND("Do Not Disturb", "DND")
}

enum class AppCategory(val label: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity"),
    MEDIA("Entertainment"),
    GAMES("Games"),
    UTILITIES("Utilities"),
    OTHER("Other")
}

enum class DynamicActivityType {
    IDLE,
    MUSIC,
    TIMER,
    CALL,
    CHARGING
}

enum class SmartWidgetType(val label: String) {
    WEATHER("Weather"),
    CALENDAR("Agenda"),
    BATTERY("Batteries"),
    WORLD_CLOCK("World Clock"),
    NOTES("Quick Note")
}

enum class ClockStyle(val label: String) {
    SPATIAL_BOLD("Spatial Bold"),
    FROST_LIGHT("Frost Thin"),
    CLASSIC_SERIF("Editorial")
}

@Immutable
data class GlassThemeConfig(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA_GLASS,
    val customWallpaperPath: String? = null,
    val iconStyle: IconStyle = IconStyle.CLEAR,
    val tintHue: Float = 210f, // 0..360
    val blurIntensity: Float = 0.72f, // 0..1
    val glassOpacity: Float = 0.24f, // 0.08..0.60
    val specularShine: Float = 0.78f, // 0..1
    val tintWarmth: Float = 0.0f, // -1 (cool) .. +1 (warm)
    val iconSizeDp: Float = 58f, // 46..72
    val gridColumns: Int = 4, // 4 or 5
    val showLabels: Boolean = true,
    val showDock: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val dynamicIslandEnabled: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.SPATIAL_BOLD
) {
    val isLightBackdrop: Boolean
        get() = wallpaperPreset == WallpaperPreset.FROST_DAYLIGHT
}

@Immutable
data class AppInfoItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val iconBitmap: Bitmap? = null,
    val badgeCount: Int = 0
) {
    val id: String get() = "$packageName/$activityName"
}

@Immutable
data class FolderData(
    val id: String,
    val name: String,
    val appIds: List<String>
)

@Immutable
data class GlassNotification(
    val id: String,
    val appName: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timeLabel: String,
    val isReal: Boolean = false
)

@Immutable
data class SystemStatus(
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val cellularEnabled: Boolean = true,
    val hotspotEnabled: Boolean = false,
    val flashlightEnabled: Boolean = false,
    val autoRotateEnabled: Boolean = false,
    val brightness: Float = 0.72f,
    val volume: Float = 0.55f,
    val activeFocus: FocusMode = FocusMode.NONE
)

@Immutable
data class MediaSnapshot(
    val title: String = "Midnight Glass",
    val artist: String = "Spatial Symphony",
    val isPlaying: Boolean = true,
    val progress: Float = 0.42f,
    val durationSeconds: Int = 214
)

@Immutable
data class TimerState(
    val totalSeconds: Int = 300,
    val remainingSeconds: Int = 187,
    val isRunning: Boolean = false
)

@Immutable
data class WeatherSnapshot(
    val location: String = "Local",
    val tempC: Int = 22,
    val condition: String = "Clear Glass Sky",
    val highC: Int = 25,
    val lowC: Int = 16,
    val humidity: Int = 48
)

sealed interface HomeSlot {
    data class App(val appId: String) : HomeSlot
    data class Folder(val folderId: String) : HomeSlot
}
