package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FirestoreAppDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val developer: String = "",
    val packageName: String = "",
    val category: String = "",
    val shortDescription: String = "",
    val fullDescription: String = "",
    val logoUrl: String? = null,
    val iconGlyph: String = IconGlyph.PULSE_CHAT.name,
    val accentColorHex: String = "#22FF66",
    val gradientStartHex: String = "#0A3D22",
    val gradientEndHex: String = "#05180E",
    val version: String = "v1.0.0",
    val fileSize: String = "15.0 MB",
    val rating: Double = 4.5,
    val downloadCountLabel: String = "New Release",
    val updatedDate: String = "Dec 05, 2026",
    val minAndroidVersion: String = "Android 8.0+",
    val apkDownloadUrl: String? = null,
    val demoEntry: Boolean = false,
    val sections: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val installSteps: List<String> = DEFAULT_APK_INSTALL_STEPS,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCategoryDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val accentColorHex: String = "#22FF66",
    val sortOrder: Long = 0L,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCatalogStateDoc(
    val seeded: Boolean = false,
    val updatedByUid: String = "",
    val updatedAt: Timestamp? = null
)

fun parseHexColorSafe(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        when (clean.length) {
            6 -> Color(("FF$clean").toLong(16))
            8 -> Color(clean.toLong(16))
            3 -> {
                val expanded = clean.map { "$it$it" }.joinToString("")
                Color(("FF$expanded").toLong(16))
            }
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun sanitizeFirestoreId(raw: String, prefix: String = "item"): String {
    val normalized = raw.trim().lowercase()
        .replace(Regex("[^a-z0-9_\\-]+"), "_")
        .trim('_', '-')
    val base = if (normalized.isEmpty()) "${prefix}_${System.currentTimeMillis()}" else normalized
    return base.take(120)
}

fun isValidHttpUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return true
    val trimmed = url.trim()
    return trimmed.length <= 600 &&
        (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true))
}

fun FirestoreAppDoc.toMarketplaceApp(): MarketplaceApp {
    val matchedCategory = AppCategory.fromDisplayName(category) ?: AppCategory.TOOLS
    val accent = parseHexColorSafe(accentColorHex, Color(0xFF22FF66))
    val gradStart = parseHexColorSafe(gradientStartHex, Color(0xFF0A3D22))
    val gradEnd = parseHexColorSafe(gradientEndHex, Color(0xFF05180E))
    val parsedSections = sections.mapNotNull { key ->
        MarketplaceSection.entries.firstOrNull {
            it.name.equals(key, ignoreCase = true) || it.title.equals(key, ignoreCase = true)
        }
    }.toSet()

    val cleanHighlights = highlights.filter { it.isNotBlank() }.ifEmpty {
        listOf("Verified Android APK metadata listing on TIBRO TECH ZONE")
    }
    val cleanInstallSteps = installSteps.filter { it.isNotBlank() }.ifEmpty {
        DEFAULT_APK_INSTALL_STEPS
    }

    return MarketplaceApp(
        id = id,
        name = name.ifBlank { "Untitled App" },
        developer = developer.ifBlank { "Tibro Partner" },
        packageName = packageName.ifBlank { "com.tibrotech.app" },
        category = matchedCategory,
        categoryName = category.ifBlank { matchedCategory.displayName },
        shortDescription = shortDescription,
        fullDescription = fullDescription.ifBlank { shortDescription },
        highlights = cleanHighlights,
        version = version.ifBlank { "v1.0.0" },
        fileSize = fileSize.ifBlank { "15.0 MB" },
        rating = rating.coerceIn(0.0, 5.0),
        downloadCountLabel = downloadCountLabel.ifBlank {
            if (demoEntry) "Demo Listing" else "Live Release"
        },
        updatedDate = updatedDate.ifBlank { "Dec 05, 2026" },
        minAndroidVersion = minAndroidVersion.ifBlank { "Android 8.0+" },
        logoUrl = logoUrl?.takeIf { it.isNotBlank() },
        apkDownloadUrl = apkDownloadUrl?.takeIf { it.isNotBlank() },
        isDemo = demoEntry,
        sections = parsedSections,
        iconStyle = AppIconStyle(
            gradientStart = gradStart,
            gradientEnd = gradEnd,
            accentTint = accent,
            glyph = IconGlyph.fromNameSafe(iconGlyph)
        ),
        screenshots = listOf(
            ScreenshotPreview(
                title = "${name.ifBlank { "App" }} Overview",
                caption = shortDescription.take(48),
                primaryColor = gradStart,
                secondaryColor = accent,
                highlightMetric = version.ifBlank { "v1.0" }
            ),
            ScreenshotPreview(
                title = "Optimized Performance",
                caption = "$minAndroidVersion • $fileSize",
                primaryColor = gradEnd,
                secondaryColor = accent,
                highlightMetric = "${rating}★"
            )
        ),
        installSteps = cleanInstallSteps,
        relatedAppIds = emptyList(),
        createdByUid = createdByUid
    )
}

fun FirestoreCategoryDoc.toManagedCategory(): ManagedCategory {
    val accent = parseHexColorSafe(accentColorHex, Color(0xFF22FF66))
    return ManagedCategory(
        id = id,
        name = name.ifBlank { "Category" },
        tagline = tagline.ifBlank { "Android apps and utilities" },
        accentColor = accent,
        accentColorHex = accentColorHex.ifBlank { "#22FF66" },
        sortOrder = sortOrder.toInt(),
        createdByUid = createdByUid
    )
}

fun MarketplaceApp.toFirestoreCreateMap(uid: String): Map<String, Any> {
    val base = mutableMapOf<String, Any>(
        "name" to name.trim().take(80),
        "developer" to developer.trim().take(80),
        "packageName" to packageName.trim().take(150),
        "category" to categoryName.trim().take(60),
        "shortDescription" to shortDescription.trim().take(240),
        "fullDescription" to fullDescription.trim().take(3000),
        "iconGlyph" to iconStyle.glyph.name.take(40),
        "accentColorHex" to colorToHexString(iconStyle.accentTint),
        "gradientStartHex" to colorToHexString(iconStyle.gradientStart),
        "gradientEndHex" to colorToHexString(iconStyle.gradientEnd),
        "version" to version.trim().take(40),
        "fileSize" to fileSize.trim().take(30),
        "rating" to rating.coerceIn(0.0, 5.0),
        "downloadCountLabel" to downloadCountLabel.trim().take(60),
        "updatedDate" to updatedDate.trim().take(40),
        "minAndroidVersion" to minAndroidVersion.trim().take(40),
        "demoEntry" to isDemo,
        "sections" to sections.map { it.name }.take(6),
        "highlights" to highlights.map { it.trim().take(400) }.filter { it.isNotEmpty() }.take(12),
        "installSteps" to installSteps.map { it.trim().take(400) }.filter { it.isNotEmpty() }.take(10),
        "createdByUid" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
    logoUrl?.trim()?.takeIf { it.isNotEmpty() }?.let { base["logoUrl"] = it.take(600) }
    apkDownloadUrl?.trim()?.takeIf { it.isNotEmpty() }?.let { base["apkDownloadUrl"] = it.take(600) }
    return base
}

fun MarketplaceApp.toFirestoreUpdateMap(): Map<String, Any?> {
    return mapOf(
        "name" to name.trim().take(80),
        "developer" to developer.trim().take(80),
        "packageName" to packageName.trim().take(150),
        "category" to categoryName.trim().take(60),
        "shortDescription" to shortDescription.trim().take(240),
        "fullDescription" to fullDescription.trim().take(3000),
        "logoUrl" to (logoUrl?.trim()?.take(600) ?: ""),
        "iconGlyph" to iconStyle.glyph.name.take(40),
        "accentColorHex" to colorToHexString(iconStyle.accentTint),
        "gradientStartHex" to colorToHexString(iconStyle.gradientStart),
        "gradientEndHex" to colorToHexString(iconStyle.gradientEnd),
        "version" to version.trim().take(40),
        "fileSize" to fileSize.trim().take(30),
        "rating" to rating.coerceIn(0.0, 5.0),
        "downloadCountLabel" to downloadCountLabel.trim().take(60),
        "updatedDate" to updatedDate.trim().take(40),
        "minAndroidVersion" to minAndroidVersion.trim().take(40),
        "apkDownloadUrl" to (apkDownloadUrl?.trim()?.take(600) ?: ""),
        "demoEntry" to isDemo,
        "sections" to sections.map { it.name }.take(6),
        "highlights" to highlights.map { it.trim().take(400) }.filter { it.isNotEmpty() }.take(12),
        "installSteps" to installSteps.map { it.trim().take(400) }.filter { it.isNotEmpty() }.take(10),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

fun ManagedCategory.toFirestoreCreateMap(uid: String): Map<String, Any> = mapOf(
    "name" to name.trim().take(60),
    "tagline" to tagline.trim().take(160),
    "accentColorHex" to (if (accentColorHex.matches(Regex("^#[0-9a-fA-F]{3,8}$"))) accentColorHex else colorToHexString(accentColor)),
    "sortOrder" to sortOrder.coerceIn(0, 1000),
    "createdByUid" to uid,
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp()
)

fun ManagedCategory.toFirestoreUpdateMap(): Map<String, Any> = mapOf(
    "name" to name.trim().take(60),
    "tagline" to tagline.trim().take(160),
    "accentColorHex" to (if (accentColorHex.matches(Regex("^#[0-9a-fA-F]{3,8}$"))) accentColorHex else colorToHexString(accentColor)),
    "sortOrder" to sortOrder.coerceIn(0, 1000),
    "updatedAt" to FieldValue.serverTimestamp()
)
