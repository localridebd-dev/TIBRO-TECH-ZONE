package com.example.data

import androidx.compose.ui.graphics.Color

enum class AppCategory(
    val displayName: String,
    val tagline: String,
    val accentColor: Color
) {
    SOCIAL_MEDIA(
        displayName = "Social Media",
        tagline = "Connect, share stories, and build communities",
        accentColor = Color(0xFF22FF66)
    ),
    ENTERTAINMENT(
        displayName = "Entertainment",
        tagline = "Streaming, music, podcasts, and media hubs",
        accentColor = Color(0xFF00E5FF)
    ),
    PHOTOGRAPHY(
        displayName = "Photography",
        tagline = "RAW capture, AI presets, and pro mobile lenses",
        accentColor = Color(0xFFFFB74D)
    ),
    VIDEO_EDITING(
        displayName = "Video Editing",
        tagline = "4K timelines, motion effects, and reel studios",
        accentColor = Color(0xFFFF6B8B)
    ),
    GAMES(
        displayName = "Games",
        tagline = "High-FPS action, racing, and strategy worlds",
        accentColor = Color(0xFFA78BFA)
    ),
    PRODUCTIVITY(
        displayName = "Productivity",
        tagline = "Notes, focus timers, PDF tools, and workflows",
        accentColor = Color(0xFF34D399)
    ),
    TOOLS(
        displayName = "Tools",
        tagline = "Device boosters, file managers, and network kits",
        accentColor = Color(0xFF60A5FA)
    ),
    EDUCATION(
        displayName = "Education",
        tagline = "Coding sandboxes, languages, and study companions",
        accentColor = Color(0xFFFACC15)
    );

    companion object {
        fun fromDisplayName(name: String): AppCategory? =
            entries.firstOrNull { it.displayName.equals(name.trim(), ignoreCase = true) }
    }
}

data class ManagedCategory(
    val id: String,
    val name: String,
    val tagline: String,
    val accentColor: Color,
    val accentColorHex: String,
    val sortOrder: Int = 0,
    val createdByUid: String = ""
) {
    val enumMatch: AppCategory?
        get() = AppCategory.fromDisplayName(name)
}

enum class MarketplaceSection(val title: String) {
    FEATURED("Featured Apps"),
    POPULAR("Popular Apps"),
    LATEST("Latest Apps"),
    POPULAR_GAMES("Popular Games")
}

enum class IconGlyph {
    PULSE_CHAT,
    FOREST_STREAM,
    SHUTTER_PRO,
    REEL_FORGE,
    CYBER_DRIFT,
    SHADOW_ARENA,
    ZEN_NOTES,
    TURBO_CLEAN,
    CODE_SPARK,
    SOUND_WAVE,
    LENS_LAB,
    MOTION_CUT,
    ORBIT_RAID,
    NET_GUARD,
    TASK_MATRIX,
    LINGUA_FLOW;

    companion object {
        fun fromNameSafe(raw: String): IconGlyph =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PULSE_CHAT
    }
}

data class AppIconStyle(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentTint: Color,
    val glyph: IconGlyph
)

data class ScreenshotPreview(
    val title: String,
    val caption: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val highlightMetric: String
)

data class MarketplaceApp(
    val id: String,
    val name: String,
    val developer: String,
    val packageName: String,
    val category: AppCategory,
    val categoryName: String = category.displayName,
    val shortDescription: String,
    val fullDescription: String,
    val highlights: List<String>,
    val version: String,
    val fileSize: String,
    val rating: Double,
    val downloadCountLabel: String,
    val updatedDate: String,
    val minAndroidVersion: String,
    val logoUrl: String? = null,
    val apkDownloadUrl: String? = null,
    val isDemo: Boolean = true,
    val sections: Set<MarketplaceSection>,
    val iconStyle: AppIconStyle,
    val screenshots: List<ScreenshotPreview>,
    val installSteps: List<String> = DEFAULT_APK_INSTALL_STEPS,
    val relatedAppIds: List<String> = emptyList(),
    val createdByUid: String = ""
)

val DEFAULT_APK_INSTALL_STEPS = listOf(
    "Tap the Download APK button to fetch the signed Android package (.apk) to your device storage.",
    "Open Android Settings > Security (or Apps > Special app access) and allow Install unknown apps for your browser or file manager.",
    "Locate the downloaded .apk file in your Downloads folder or notification shade and tap it.",
    "Review the requested permissions, tap Install, and launch the app once setup completes."
)

fun defaultManagedCategories(): List<ManagedCategory> =
    AppCategory.entries.mapIndexed { index, cat ->
        ManagedCategory(
            id = cat.name.lowercase(),
            name = cat.displayName,
            tagline = cat.tagline,
            accentColor = cat.accentColor,
            accentColorHex = colorToHexString(cat.accentColor),
            sortOrder = index
        )
    }

fun colorToHexString(color: Color): String {
    val r = (color.red * 255).toInt().coerceIn(0, 255)
    val g = (color.green * 255).toInt().coerceIn(0, 255)
    val b = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}
