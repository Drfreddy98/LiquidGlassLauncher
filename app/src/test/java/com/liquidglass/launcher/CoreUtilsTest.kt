package com.liquidglass.launcher

import com.liquidglass.launcher.data.CoreUtils
import com.liquidglass.launcher.model.AppCategory
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.FolderData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreUtilsTest {

    @Test
    fun formatTimer_formatsMinutesAndHours() {
        assertEquals("03:07", CoreUtils.formatTimer(187))
        assertEquals("00:00", CoreUtils.formatTimer(-5))
        assertEquals("1:01:05", CoreUtils.formatTimer(3665))
    }

    @Test
    fun greetingForHour_coversAllDayPeriods() {
        assertEquals("Good Morning", CoreUtils.greetingForHour(8))
        assertEquals("Good Afternoon", CoreUtils.greetingForHour(14))
        assertEquals("Good Evening", CoreUtils.greetingForHour(19))
        assertEquals("Good Night", CoreUtils.greetingForHour(2))
    }

    @Test
    fun evaluateExpression_handlesMathAndPrecedence() {
        assertEquals("100", CoreUtils.evaluateExpression("25*4"))
        assertEquals("14", CoreUtils.evaluateExpression("2 + 3 * 4"))
        assertEquals("50", CoreUtils.evaluateExpression("(120 + 80) ÷ 4"))
        assertEquals("2.5", CoreUtils.evaluateExpression("5 / 2"))
        assertEquals("8", CoreUtils.evaluateExpression("2^3"))
        assertEquals("0.5", CoreUtils.evaluateExpression("50%"))
        assertNull(CoreUtils.evaluateExpression("hello"))
        assertNull(CoreUtils.evaluateExpression("42"))
        assertNull(CoreUtils.evaluateExpression("10 / 0"))
    }

    @Test
    fun classifyApp_mapsCommonAppsToCategories() {
        assertEquals(AppCategory.SOCIAL, CoreUtils.classifyApp("com.whatsapp", "WhatsApp"))
        assertEquals(AppCategory.MEDIA, CoreUtils.classifyApp("com.spotify.music", "Spotify"))
        assertEquals(AppCategory.PRODUCTIVITY, CoreUtils.classifyApp("com.google.android.gm", "Gmail"))
        assertEquals(AppCategory.GAMES, CoreUtils.classifyApp("com.mojang.minecraftpe", "Minecraft"))
        assertEquals(AppCategory.UTILITIES, CoreUtils.classifyApp("com.android.settings", "Settings"))
        assertEquals(AppCategory.OTHER, CoreUtils.classifyApp("com.example.mystery", "Mystery"))
    }

    @Test
    fun searchApps_ranksPrefixBeforeSubstringAndSubsequence() {
        val apps = listOf(
            AppInfoItem("com.a", "A", "Camera", AppCategory.MEDIA),
            AppInfoItem("com.b", "B", "Calculator", AppCategory.UTILITIES),
            AppInfoItem("com.c", "C", "Calendar", AppCategory.PRODUCTIVITY),
            AppInfoItem("com.d", "D", "MyCam", AppCategory.MEDIA)
        )
        val results = CoreUtils.searchApps(apps, "cam")
        assertTrue(results.isNotEmpty())
        assertEquals("Camera", results.first().label)
        assertTrue(results.any { it.label == "MyCam" })
    }

    @Test
    fun foldersSerialization_roundTripsCleanly() {
        val original = listOf(
            FolderData("f1", "Social Hub", listOf("com.a/ActA", "com.b/ActB")),
            FolderData("f2", "Tools", listOf("com.c/ActC"))
        )
        val encoded = CoreUtils.encodeFolders(original)
        val decoded = CoreUtils.decodeFolders(encoded)
        assertEquals(original, decoded)
    }
}
