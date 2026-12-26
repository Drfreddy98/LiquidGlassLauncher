# Liquid Glass Launcher (Android)

A native Android home-screen launcher built with **Kotlin** and **Jetpack Compose**, inspired by the latest iPhone **Liquid Glass** theme.

## Download APK

- **Direct Download (1.4 MB, Android 8.0+ / API 26+)**: **[LiquidGlassLauncher-v1.0.0.apk](https://github.com/Drfreddy98/LiquidGlassLauncher/raw/main/releases/LiquidGlassLauncher-v1.0.0.apk)**
- Or browse the file inside [`releases/LiquidGlassLauncher-v1.0.0.apk`](releases/LiquidGlassLauncher-v1.0.0.apk) (R8-minified & debug-signed for immediate install).

## Features

- **Liquid Glass Home Screen**:
  - 4 icon glass modes: **Default**, **Dark**, **Clear Glass**, and **Tinted** (with custom hue slider & swatches).
  - Floating **Liquid Glass Dock** with specular caustic edge highlights.
  - **Jiggle Edit Mode** (long-press the home screen) to hide/remove icons, create folders, or open the Glass Studio.
  - **Interactive Glass Folders** with inline renaming, app launch, and long-press removal.
  - Long-press context menu on every app (Open, Add to Folder, Edit Home Screen, Studio, App Info, Hide, Uninstall).
- **Dynamic Island**:
  - Live floating capsule with spring expand/collapse animations.
  - Interactive **Music Player**, **Countdown Timer**, **Active Call**, and **Battery/Charging** modes with activity switcher chips.
- **Control Center**:
  - Connectivity cluster (`Airplane`, `Cellular`, `Wi-Fi`, `Bluetooth`, `Hotspot`, `Cast`) wired to Android Settings panels.
  - Synchronized Media card & **Focus Mode** selector (`Personal`, `Work`, `Sleep`, `DND`).
  - Tactile vertical glass **Brightness** and **Volume** sliders (real `AudioManager` + window/system brightness).
  - Real hardware **Flashlight** (`CameraManager`), Auto-Rotate, Timer, Calculator, Camera, Glass Studio, and System Settings shortcuts.
- **Lock Screen & Notification Center**:
  - Spatial glass depth clock (`Spatial Bold`, `Frost Thin`, `Editorial`).
  - Weather & live battery pills, real notification sync via `GlassNotificationListener` (with interactive sample cards until granted), quick Torch/Camera corner buttons, and swipe-up-to-unlock gesture.
- **Widgets, App Library & Spotlight Search**:
  - Swipeable **Smart Stack** widget (Weather, Agenda, Battery Rings, World Clock, Editable Quick Note).
  - **Today View** page (swipe left from Home).
  - **App Library** (swipe right to last page) with auto-categorized 2×2 glass folders, expandable sheets, search, and A–Z list view.
  - **Spotlight Search** with fuzzy app search, inline math evaluator (`25*4 = 100`), quick toggles, and web search shortcut.
- **Liquid Glass Studio (Theme Customizer)**:
  - 4 animated procedural wallpaper presets: **Aurora Glass**, **Midnight OLED**, **Frost Daylight**, and **Sunset Prism**.
  - **Custom Wallpaper Upload** via Android Photo Picker (persisted in app internal storage).
  - Real-time sliders for **Blur Intensity**, **Glass Opacity**, **Specular Rim Shine**, **Tint Warmth**, **Tint Hue**, and **Icon Size**.
  - Grid columns (`4×` / `5×`), Labels toggle, Dock toggle, 3D Accelerometer Parallax toggle, Dynamic Island toggle, and Lock Screen clock style.
  - One-tap **Set as Default Launcher** (`RoleManager.ROLE_HOME`) and **Notification Access** shortcuts.

## Build & Install

Requirements: Android SDK (API 35, Build Tools 35.0.0), JDK 17+, Gradle 8.8+.

```bash
gradle testDebugUnitTest assembleDebug
```

Install the generated APK onto a connected device or emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After launching, open **Liquid Glass Studio → Set as Default Home Launcher** to make it your system home screen, and optionally enable **Notification Access** for live Lock Screen notifications.
