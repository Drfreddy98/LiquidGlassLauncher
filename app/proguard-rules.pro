# Keep notification listener service & launcher entry points
-keep class com.liquidglass.launcher.data.GlassNotificationListener { *; }
-keep class com.liquidglass.launcher.MainActivity { *; }
-keep class com.liquidglass.launcher.LiquidGlassApp { *; }
-keep class com.liquidglass.launcher.model.** { *; }

# Keep DataStore & Kotlin coroutines metadata
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn androidx.datastore.**
