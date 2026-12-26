package com.liquidglass.launcher.data

import com.liquidglass.launcher.model.AppCategory
import com.liquidglass.launcher.model.AppInfoItem
import com.liquidglass.launcher.model.FolderData
import kotlin.math.abs

object CoreUtils {

    fun formatTimer(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    fun greetingForHour(hour24: Int): String = when (hour24) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Good Night"
    }

    fun classifyApp(packageName: String, label: String): AppCategory {
        val combined = "$packageName $label".lowercase()
        return when {
            listOf(
                "whatsapp", "instagram", "telegram", "twitter", "x.com", "facebook",
                "messenger", "snapchat", "discord", "slack", "signal", "reddit",
                "linkedin", "threads", "wechat", "line", "phone", "dialer", "mms", "messaging", "contacts"
            ).any { combined.contains(it) } -> AppCategory.SOCIAL

            listOf(
                "youtube", "spotify", "netflix", "music", "video", "gallery", "photos",
                "camera", "twitch", "tiktok", "prime", "disney", "hotstar", "jio",
                "sound", "podcast", "vlc", "player", "radio"
            ).any { combined.contains(it) } -> AppCategory.MEDIA

            listOf(
                "game", "pubg", "bgmi", "chess", "candy", "minecraft", "roblox",
                "genshin", "clash", "brawl", "epic", "steam", "playgames", "cod", "asphalt"
            ).any { combined.contains(it) } -> AppCategory.GAMES

            listOf(
                "mail", "gmail", "outlook", "docs", "sheets", "slides", "drive",
                "notion", "notes", "keep", "todo", "tasks", "calendar", "office",
                "word", "excel", "pdf", "evernote", "obsidian", "zoom", "meet", "teams", "browser", "chrome", "firefox"
            ).any { combined.contains(it) } -> AppCategory.PRODUCTIVITY

            listOf(
                "settings", "calc", "clock", "alarm", "files", "manager", "wallet",
                "pay", "bank", "maps", "weather", "compass", "recorder", "scanner",
                "translate", "vpn", "security", "store", "vending", "download", "backup", "health", "fit"
            ).any { combined.contains(it) } -> AppCategory.UTILITIES

            else -> AppCategory.OTHER
        }
    }

    /**
     * Returns scored fuzzy matches sorted best-first.
     */
    fun searchApps(apps: List<AppInfoItem>, rawQuery: String): List<AppInfoItem> {
        val query = rawQuery.trim().lowercase()
        if (query.isEmpty()) return apps.sortedBy { it.label.lowercase() }

        return apps.mapNotNull { app ->
            val label = app.label.lowercase()
            val pkg = app.packageName.lowercase()
            val score = when {
                label == query -> 100
                label.startsWith(query) -> 85 - (label.length - query.length).coerceAtMost(20)
                label.split(" ", "-", "_").any { it.startsWith(query) } -> 70
                label.contains(query) -> 55
                isSubsequence(query, label) -> 35
                pkg.contains(query) -> 20
                else -> 0
            }
            if (score > 0) app to score else null
        }
            .sortedWith(compareByDescending<Pair<AppInfoItem, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        var i = 0
        var j = 0
        while (i < needle.length && j < haystack.length) {
            if (needle[i] == haystack[j]) i++
            j++
        }
        return i == needle.length
    }

    /**
     * Safe inline recursive-descent math expression evaluator for Spotlight Search.
     * Supports +, -, *, /, %, ^, parentheses, and decimals.
     */
    fun evaluateExpression(raw: String): String? {
        val cleaned = raw.trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")
        if (cleaned.isEmpty()) return null
        if (!cleaned.any { it in "+-*/^%" }) return null
        if (cleaned.any { it !in "0123456789.+-*/^%()" }) return null

        val parser = MathParser(cleaned)
        val value = runCatching { parser.parse() }.getOrNull() ?: return null
        if (!value.isFinite()) return null

        return if (abs(value - value.toLong().toDouble()) < 1e-9 && abs(value) < 1e12) {
            value.toLong().toString()
        } else {
            "%.4f".format(value).trimEnd('0').trimEnd('.')
        }
    }

    private class MathParser(private val input: String) {
        private var pos = 0

        fun parse(): Double {
            val result = parseAddSub()
            require(pos == input.length) { "Unexpected token at $pos" }
            return result
        }

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (pos < input.length && (input[pos] == '+' || input[pos] == '-')) {
                val op = input[pos++]
                val right = parseMulDiv()
                left = if (op == '+') left + right else left - right
            }
            return left
        }

        private fun parseMulDiv(): Double {
            var left = parsePower()
            while (pos < input.length && (input[pos] == '*' || input[pos] == '/' || input[pos] == '%')) {
                val op = input[pos++]
                val right = parsePower()
                left = when (op) {
                    '*' -> left * right
                    '/' -> {
                        require(right != 0.0) { "Division by zero" }
                        left / right
                    }
                    else -> left % right
                }
            }
            return left
        }

        private fun parsePower(): Double {
            var base = parseUnary()
            if (pos < input.length && input[pos] == '^') {
                pos++
                val exp = parsePower()
                base = Math.pow(base, exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < input.length && input[pos] == '+') {
                pos++
                return parseUnary()
            }
            if (pos < input.length && input[pos] == '-') {
                pos++
                return -parseUnary()
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos < input.length && input[pos] == '(') {
                pos++
                val value = parseAddSub()
                require(pos < input.length && input[pos] == ')') { "Missing ')'" }
                pos++
                return value
            }
            val start = pos
            var hasDot = false
            while (pos < input.length && (input[pos].isDigit() || (input[pos] == '.' && !hasDot))) {
                if (input[pos] == '.') hasDot = true
                pos++
            }
            require(pos > start) { "Expected number at $pos" }
            val num = input.substring(start, pos).toDouble()
            // Support trailing percentage like 50% -> 0.5
            return if (pos < input.length && input[pos] == '%' && (pos + 1 == input.length || input[pos + 1] in "+-*/^)")) {
                pos++
                num / 100.0
            } else {
                num
            }
        }
    }

    /**
     * Pure Kotlin encoding for folders list (avoids needing kotlinx-serialization plugin or Android org.json in JVM tests).
     * Format: id\tname\tapp1,app2|id2\tname2\tapp3
     */
    fun encodeFolders(folders: List<FolderData>): String {
        return folders.joinToString("\n") { folder ->
            val safeId = folder.id.replace("\t", "").replace("\n", "")
            val safeName = folder.name.replace("\t", " ").replace("\n", " ").trim().ifEmpty { "Folder" }
            val apps = folder.appIds.joinToString(",") { it.replace(",", "").replace("\n", "") }
            "$safeId\t$safeName\t$apps"
        }
    }

    fun decodeFolders(encoded: String): List<FolderData> {
        if (encoded.isBlank()) return emptyList()
        return encoded.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("\t")
                if (parts.size < 3) return@mapNotNull null
                val appIds = if (parts[2].isBlank()) emptyList() else parts[2].split(",").filter { it.isNotBlank() }
                FolderData(
                    id = parts[0],
                    name = parts[1].ifBlank { "Folder" },
                    appIds = appIds
                )
            }
            .toList()
    }
}
