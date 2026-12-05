package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MarketplaceApp
import com.example.data.ScreenshotPreview
import com.example.ui.components.AppIconBadge
import com.example.ui.components.FooterSection
import com.example.ui.components.MarketplaceAppCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.AmberStar
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestSurfaceElevated
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

@Composable
fun AppDetailsScreen(
    app: MarketplaceApp,
    relatedApps: List<MarketplaceApp>,
    onBackClick: () -> Unit,
    onDownloadClick: (MarketplaceApp) -> Unit,
    onRelatedAppClick: (MarketplaceApp) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag("app_details_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Back Button + Breadcrumb Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ForestSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ForestCardBorder)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("app_details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = PureWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = app.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreen
                    )
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                }
            }
        }

        // Hero Identity Card
        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ForestCardBorder),
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AppIconBadge(
                            iconStyle = app.iconStyle,
                            contentDescription = "${app.name} icon",
                            size = 80.dp,
                            logoUrl = app.logoUrl
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (app.isDemo) {
                                    Surface(
                                        color = NeonGreen.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.45f)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.demo_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonGreen,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = app.developer,
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonGreen
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = ForestCardBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Version, File Size, Rating & Updated Date Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DetailMetricCell(
                            icon = Icons.Rounded.Star,
                            iconTint = AmberStar,
                            value = "${app.rating}",
                            label = stringResource(R.string.label_rating),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricCell(
                            icon = Icons.Rounded.Verified,
                            iconTint = NeonGreen,
                            value = app.version,
                            label = stringResource(R.string.label_version),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricCell(
                            icon = Icons.Rounded.SdStorage,
                            iconTint = SoftWhite,
                            value = app.fileSize,
                            label = stringResource(R.string.label_size),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricCell(
                            icon = Icons.Rounded.CalendarToday,
                            iconTint = MutedSage,
                            value = app.updatedDate.substringBeforeLast(","),
                            label = stringResource(R.string.label_updated),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { onDownloadClick(app) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ForestVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("details_download_apk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.download_apk)} (${app.fileSize})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = null,
                            tint = MutedSage,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${app.minAndroidVersion} • ${app.downloadCountLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                }
            }
        }

        // Screenshots Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.label_screenshots),
                    subtitle = "Interactive interface previews"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("details_screenshots_row")
                ) {
                    items(app.screenshots) { shot ->
                        ScreenshotMockupCard(
                            app = app,
                            preview = shot
                        )
                    }
                }
            }
        }

        // Description & Highlights
        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeaderRow(title = stringResource(R.string.label_description))
                    Text(
                        text = app.fullDescription,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftWhite
                    )
                    HorizontalDivider(color = ForestCardBorder)
                    app.highlights.forEach { highlight ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = highlight,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Step-by-Step Installation Instructions
        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ForestCardBorder),
                modifier = Modifier.testTag("details_install_instructions")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeaderRow(
                        title = stringResource(R.string.label_install_guide),
                        subtitle = "Follow these safe steps to install APK files on Android"
                    )
                    app.installSteps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = NeonGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.45f)),
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NeonGreen
                                    )
                                }
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftWhite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Related Apps
        if (relatedApps.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        title = stringResource(R.string.label_related_apps),
                        subtitle = "More curated Android picks you may enjoy"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("details_related_apps_row")
                    ) {
                        items(relatedApps, key = { it.id }) { related ->
                            MarketplaceAppCard(
                                app = related,
                                onAppClick = onRelatedAppClick,
                                onDownloadClick = onDownloadClick,
                                modifier = Modifier.width(264.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
private fun DetailMetricCell(
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSage
        )
    }
}

@Composable
private fun ScreenshotMockupCard(
    app: MarketplaceApp,
    preview: ScreenshotPreview
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, preview.secondaryColor.copy(alpha = 0.4f)),
        color = ForestSurfaceElevated,
        modifier = Modifier
            .width(210.dp)
            .height(290.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(preview.primaryColor, ForestVoid)
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconBadge(
                        iconStyle = app.iconStyle,
                        contentDescription = "${app.name} preview",
                        size = 34.dp,
                        logoUrl = app.logoUrl
                    )
                    Surface(
                        color = preview.secondaryColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, preview.secondaryColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = preview.highlightMetric,
                            style = MaterialTheme.typography.labelSmall,
                            color = preview.secondaryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Stylized UI Skeleton Bars Inside Phone Preview
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(preview.secondaryColor.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(PureWhite.copy(alpha = 0.22f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(preview.secondaryColor.copy(alpha = 0.45f))
                    )
                }

                Column {
                    Text(
                        text = preview.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        text = preview.caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftWhite.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
