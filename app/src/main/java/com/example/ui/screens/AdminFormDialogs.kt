package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppCategory
import com.example.data.AppIconStyle
import com.example.data.DEFAULT_APK_INSTALL_STEPS
import com.example.data.IconGlyph
import com.example.data.ManagedCategory
import com.example.data.MarketplaceApp
import com.example.data.MarketplaceSection
import com.example.data.ScreenshotPreview
import com.example.data.colorToHexString
import com.example.data.isValidHttpUrl
import com.example.data.parseHexColorSafe
import com.example.data.sanitizeFirestoreId
import com.example.ui.components.AppIconBadge
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestSurfaceElevated
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

private val ADMIN_COLOR_PRESETS = listOf(
    "#22FF66",
    "#00E5FF",
    "#34D399",
    "#60A5FA",
    "#A78BFA",
    "#FFB74D",
    "#FF6B8B",
    "#FACC15"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppEditorDialog(
    initialApp: MarketplaceApp?,
    categories: List<ManagedCategory>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (app: MarketplaceApp, isNew: Boolean) -> Unit
) {
    val isNew = initialApp == null
    var name by remember { mutableStateOf(initialApp?.name ?: "") }
    var developer by remember { mutableStateOf(initialApp?.developer ?: "TIBRO TECH ZONE") }
    var packageName by remember { mutableStateOf(initialApp?.packageName ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            initialApp?.categoryName
                ?: categories.firstOrNull()?.name
                ?: AppCategory.TOOLS.displayName
        )
    }
    var logoUrl by remember { mutableStateOf(initialApp?.logoUrl ?: "") }
    var shortDescription by remember { mutableStateOf(initialApp?.shortDescription ?: "") }
    var fullDescription by remember { mutableStateOf(initialApp?.fullDescription ?: "") }
    var version by remember { mutableStateOf(initialApp?.version ?: "v1.0.0") }
    var fileSize by remember { mutableStateOf(initialApp?.fileSize ?: "18.5 MB") }
    var updatedDate by remember { mutableStateOf(initialApp?.updatedDate ?: "Dec 05, 2026") }
    var minAndroid by remember { mutableStateOf(initialApp?.minAndroidVersion ?: "Android 8.0+") }
    var ratingText by remember { mutableStateOf((initialApp?.rating ?: 4.8).toString()) }
    var downloadLabel by remember { mutableStateOf(initialApp?.downloadCountLabel ?: "New Release") }
    var apkDownloadUrl by remember { mutableStateOf(initialApp?.apkDownloadUrl ?: "") }
    var isDemo by remember { mutableStateOf(initialApp?.isDemo ?: false) }
    var selectedSections by remember {
        mutableStateOf(initialApp?.sections ?: setOf(MarketplaceSection.LATEST))
    }
    var highlightsText by remember {
        mutableStateOf(
            initialApp?.highlights?.joinToString("\n")
                ?: "Optimized Android build\nClean dark interface"
        )
    }
    var selectedGlyph by remember { mutableStateOf(initialApp?.iconStyle?.glyph ?: IconGlyph.TURBO_CLEAN) }
    var accentHex by remember {
        mutableStateOf(initialApp?.iconStyle?.accentTint?.let { colorToHexString(it) } ?: "#22FF66")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val previewAccent = parseHexColorSafe(accentHex, NeonGreen)
    val previewStyle = AppIconStyle(
        gradientStart = initialApp?.iconStyle?.gradientStart ?: Color(0xFF0A3D22),
        gradientEnd = initialApp?.iconStyle?.gradientEnd ?: Color(0xFF05180E),
        accentTint = previewAccent,
        glyph = selectedGlyph
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ForestDeep,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ForestCardBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .testTag("admin_app_editor_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppIconBadge(
                            iconStyle = previewStyle,
                            contentDescription = "App Logo Preview",
                            size = 48.dp,
                            logoUrl = logoUrl.trim().takeIf { it.isNotEmpty() }
                        )
                        Column {
                            Text(
                                text = if (isNew) "Add Android App" else "Edit Android App",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                            Text(
                                text = "Changes sync live to TIBRO TECH ZONE",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonGreen
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SoftWhite)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = ForestCardBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminTextField(label = "App Name *", value = name, onValueChange = {
                        name = it
                        if (isNew && packageName.isBlank()) {
                            val slug = it.trim().lowercase().replace(Regex("[^a-z0-9]+"), "")
                            if (slug.isNotEmpty()) packageName = "com.tibrotech.$slug"
                        }
                    })
                    AdminTextField(label = "Logo Image URL (https://..., optional)", value = logoUrl, onValueChange = { logoUrl = it })
                    AdminTextField(label = "APK Download Link (https://..., optional)", value = apkDownloadUrl, onValueChange = {
                        apkDownloadUrl = it
                        if (it.trim().isNotEmpty() && isNew) isDemo = false
                    })

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminTextField(label = "Version *", value = version, onValueChange = { version = it }, modifier = Modifier.weight(1f))
                        AdminTextField(label = "Update Date *", value = updatedDate, onValueChange = { updatedDate = it }, modifier = Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminTextField(label = "File Size *", value = fileSize, onValueChange = { fileSize = it }, modifier = Modifier.weight(1f))
                        AdminTextField(label = "Rating (0.0-5.0)", value = ratingText, onValueChange = { ratingText = it }, modifier = Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminTextField(label = "Developer *", value = developer, onValueChange = { developer = it }, modifier = Modifier.weight(1f))
                        AdminTextField(label = "Android Req.", value = minAndroid, onValueChange = { minAndroid = it }, modifier = Modifier.weight(1f))
                    }

                    AdminTextField(label = "Package ID *", value = packageName, onValueChange = { packageName = it })

                    Text(
                        text = "Category *",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val selected = selectedCategory.equals(cat.name, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat.name },
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonGreen,
                                    selectedLabelColor = ForestVoid,
                                    containerColor = ForestSurface,
                                    labelColor = SoftWhite
                                )
                            )
                        }
                    }

                    AdminTextField(
                        label = "Short Description * (1-240 chars)",
                        value = shortDescription,
                        onValueChange = { shortDescription = it },
                        singleLine = false,
                        minLines = 2
                    )
                    AdminTextField(
                        label = "Full Description *",
                        value = fullDescription,
                        onValueChange = { fullDescription = it },
                        singleLine = false,
                        minLines = 3
                    )
                    AdminTextField(
                        label = "Highlights (one per line)",
                        value = highlightsText,
                        onValueChange = { highlightsText = it },
                        singleLine = false,
                        minLines = 2
                    )

                    Text(
                        text = "Homepage Sections",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceSection.entries.forEach { sec ->
                            val selected = sec in selectedSections
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedSections = if (selected) selectedSections - sec else selectedSections + sec
                                },
                                label = { Text(sec.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonGreen,
                                    selectedLabelColor = ForestVoid,
                                    containerColor = ForestSurface,
                                    labelColor = SoftWhite
                                )
                            )
                        }
                    }

                    Text(
                        text = "Accent Color & Fallback Icon",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ADMIN_COLOR_PRESETS.forEach { hex ->
                            val swatch = parseHexColorSafe(hex, NeonGreen)
                            val isSelected = accentHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .clickable { accentHex = hex }
                                    .padding(2.dp)
                            ) {
                                if (isSelected) {
                                    Surface(
                                        color = Color.Transparent,
                                        shape = CircleShape,
                                        border = BorderStroke(2.dp, PureWhite),
                                        modifier = Modifier.matchParentSize()
                                    ) {}
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconGlyph.entries.take(8).forEach { glyph ->
                            val selected = selectedGlyph == glyph
                            FilterChip(
                                selected = selected,
                                onClick = { selectedGlyph = glyph },
                                label = { Text(glyph.name.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonGreen,
                                    selectedLabelColor = ForestVoid,
                                    containerColor = ForestSurface,
                                    labelColor = SoftWhite
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mark as Demo Entry",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite
                            )
                            Text(
                                text = "Demo entries can be bulk-removed anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSage
                            )
                        }
                        Switch(
                            checked = isDemo,
                            onCheckedChange = { isDemo = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ForestVoid,
                                checkedTrackColor = NeonGreen
                            )
                        )
                    }
                }

                if (validationError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralAlert
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ForestCardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = SoftWhite)
                    }

                    Button(
                        enabled = !isBusy,
                        onClick = {
                            val cleanName = name.trim()
                            val cleanShort = shortDescription.trim()
                            val cleanFull = fullDescription.trim().ifEmpty { cleanShort }
                            val parsedRating = ratingText.toDoubleOrNull()
                            val cleanLogo = logoUrl.trim().takeIf { it.isNotEmpty() }
                            val cleanApk = apkDownloadUrl.trim().takeIf { it.isNotEmpty() }

                            when {
                                cleanName.isEmpty() || cleanName.length > 80 ->
                                    validationError = "App Name is required (max 80 chars)."
                                developer.trim().isEmpty() ->
                                    validationError = "Developer is required."
                                packageName.trim().isEmpty() ->
                                    validationError = "Package ID is required."
                                selectedCategory.isBlank() ->
                                    validationError = "Please select a category."
                                cleanShort.isEmpty() || cleanShort.length > 240 ->
                                    validationError = "Short Description is required (max 240 chars)."
                                version.trim().isEmpty() ->
                                    validationError = "Version is required."
                                updatedDate.trim().isEmpty() ->
                                    validationError = "Update Date is required."
                                parsedRating == null || parsedRating !in 0.0..5.0 ->
                                    validationError = "Rating must be between 0.0 and 5.0."
                                !isValidHttpUrl(cleanLogo) ->
                                    validationError = "Logo URL must start with https:// or http://."
                                !isValidHttpUrl(cleanApk) ->
                                    validationError = "APK Download Link must start with https:// or http://."
                                else -> {
                                    validationError = null
                                    val appId = initialApp?.id ?: sanitizeFirestoreId(
                                        "${cleanName}_${System.currentTimeMillis() % 10000}",
                                        "app"
                                    )
                                    val mappedCat = AppCategory.fromDisplayName(selectedCategory) ?: AppCategory.TOOLS
                                    val builtApp = MarketplaceApp(
                                        id = appId,
                                        name = cleanName,
                                        developer = developer.trim(),
                                        packageName = packageName.trim(),
                                        category = mappedCat,
                                        categoryName = selectedCategory.trim(),
                                        shortDescription = cleanShort,
                                        fullDescription = cleanFull,
                                        highlights = highlightsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty {
                                            listOf("Optimized Android APK build")
                                        },
                                        version = version.trim(),
                                        fileSize = fileSize.trim().ifEmpty { "15.0 MB" },
                                        rating = parsedRating,
                                        downloadCountLabel = downloadLabel.trim().ifEmpty { if (isDemo) "Demo Listing" else "Live Release" },
                                        updatedDate = updatedDate.trim(),
                                        minAndroidVersion = minAndroid.trim().ifEmpty { "Android 8.0+" },
                                        logoUrl = cleanLogo,
                                        apkDownloadUrl = cleanApk,
                                        isDemo = isDemo,
                                        sections = selectedSections.ifEmpty { setOf(MarketplaceSection.LATEST) },
                                        iconStyle = previewStyle,
                                        screenshots = initialApp?.screenshots ?: listOf(
                                            ScreenshotPreview(cleanName, cleanShort.take(40), previewStyle.gradientStart, previewAccent, version.trim())
                                        ),
                                        installSteps = initialApp?.installSteps ?: DEFAULT_APK_INSTALL_STEPS,
                                        relatedAppIds = initialApp?.relatedAppIds ?: emptyList()
                                    )
                                    onSave(builtApp, isNew)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ForestVoid),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_save_app_button")
                    ) {
                        Text(if (isBusy) "Saving..." else if (isNew) "Publish App" else "Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryEditorDialog(
    initialCategory: ManagedCategory?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (category: ManagedCategory, isNew: Boolean) -> Unit
) {
    val isNew = initialCategory == null
    var name by remember { mutableStateOf(initialCategory?.name ?: "") }
    var tagline by remember { mutableStateOf(initialCategory?.tagline ?: "") }
    var sortOrderText by remember { mutableStateOf((initialCategory?.sortOrder ?: 10).toString()) }
    var accentHex by remember { mutableStateOf(initialCategory?.accentColorHex ?: "#22FF66") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ForestDeep,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, ForestCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_category_editor_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isNew) "Add Category" else "Edit Category",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )

                AdminTextField(label = "Category Name *", value = name, onValueChange = { name = it })
                AdminTextField(label = "Tagline *", value = tagline, onValueChange = { tagline = it })
                AdminTextField(label = "Sort Order (0-1000)", value = sortOrderText, onValueChange = { sortOrderText = it })

                Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ADMIN_COLOR_PRESETS.forEach { hex ->
                        val swatch = parseHexColorSafe(hex, NeonGreen)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .clickable { accentHex = hex }
                        ) {
                            if (accentHex.equals(hex, ignoreCase = true)) {
                                Surface(
                                    color = Color.Transparent,
                                    shape = CircleShape,
                                    border = BorderStroke(2.dp, PureWhite),
                                    modifier = Modifier.matchParentSize()
                                ) {}
                            }
                        }
                    }
                }

                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = CoralAlert)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ForestCardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = SoftWhite)
                    }
                    Button(
                        enabled = !isBusy,
                        onClick = {
                            val cleanName = name.trim()
                            val cleanTagline = tagline.trim()
                            val order = sortOrderText.toIntOrNull()?.coerceIn(0, 1000) ?: 0
                            when {
                                cleanName.isEmpty() || cleanName.length > 60 ->
                                    error = "Category name must be 1 to 60 characters."
                                cleanTagline.isEmpty() || cleanTagline.length > 160 ->
                                    error = "Tagline must be 1 to 160 characters."
                                else -> {
                                    error = null
                                    val catId = initialCategory?.id ?: sanitizeFirestoreId(cleanName, "cat")
                                    onSave(
                                        ManagedCategory(
                                            id = catId,
                                            name = cleanName,
                                            tagline = cleanTagline,
                                            accentColor = parseHexColorSafe(accentHex, NeonGreen),
                                            accentColorHex = accentHex,
                                            sortOrder = order
                                        ),
                                        isNew
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ForestVoid),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (isBusy) "Saving..." else "Save Category")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForestSurface,
        titleContentColor = PureWhite,
        textContentColor = SoftWhite,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) CoralAlert else NeonGreen,
                    contentColor = if (isDestructive) PureWhite else ForestVoid
                )
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedSage)
            }
        }
    )
}

@Composable
private fun AdminTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    minLines: Int = 1,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = MutedSage) },
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ForestSurface,
            unfocusedContainerColor = ForestSurfaceElevated,
            focusedBorderColor = NeonGreen,
            unfocusedBorderColor = ForestCardBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            cursorColor = NeonGreen
        ),
        modifier = modifier.fillMaxWidth()
    )
}
