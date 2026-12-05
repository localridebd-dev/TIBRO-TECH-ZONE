package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ManagedCategory
import com.example.data.MarketplaceApp
import com.example.ui.components.EmptySearchResultsCard
import com.example.ui.components.FooterSection
import com.example.ui.components.HeroBanner
import com.example.ui.components.MarketplaceAppCard
import com.example.ui.components.Routes
import com.example.ui.components.SearchAndFilterBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.categoryVectorIconByName
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestSurfaceElevated
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.MarketplaceUiState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: MarketplaceUiState,
    getCategoryCount: (String) -> Int,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onAppClick: (MarketplaceApp) -> Unit,
    onDownloadClick: (MarketplaceApp) -> Unit,
    onNavigate: (String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ForestVoid, ForestDeep, ForestVoid)
                )
            )
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 1080.dp)
                        .align(Alignment.Center)
                ) {
                    HeroBanner(
                        onExploreApps = { onNavigate(Routes.APPS) },
                        onExploreGames = { onNavigate(Routes.GAMES) }
                    )
                }
            }
        }

        // Prominent Search Bar & Category Filter Strip
        item {
            SearchAndFilterBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                selectedCategoryName = uiState.selectedCategoryName,
                onCategoryNameSelected = onCategorySelected,
                categories = uiState.managedCategories
            )
        }

        // Dynamic Filtered View when Search or Category Filter is Active
        if (uiState.isSearchActive) {
            item {
                val activeCatName = uiState.selectedCategoryName ?: uiState.selectedCategory?.displayName
                val activeTitle = buildString {
                    append("Results")
                    if (activeCatName != null) {
                        append(" in $activeCatName")
                    }
                    if (uiState.searchQuery.isNotBlank()) {
                        append(" for \"${uiState.searchQuery}\"")
                    }
                }
                SectionHeaderRow(
                    title = activeTitle,
                    subtitle = "${uiState.filteredResults.size} matching apps",
                    actionLabel = stringResource(R.string.reset_filters),
                    onActionClick = onResetFilters
                )
            }

            if (uiState.filteredResults.isEmpty()) {
                item {
                    EmptySearchResultsCard(onResetFilters = onResetFilters)
                }
            } else {
                item {
                    ResponsiveAppGrid(
                        apps = uiState.filteredResults,
                        onAppClick = onAppClick,
                        onDownloadClick = onDownloadClick
                    )
                }
            }
        } else {
            // Modern App Categories Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        title = stringResource(R.string.section_categories),
                        subtitle = "${uiState.managedCategories.size} curated Android app categories",
                        actionLabel = stringResource(R.string.view_all),
                        onActionClick = { onNavigate(Routes.CATEGORIES) }
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("home_categories_row")
                    ) {
                        items(uiState.managedCategories, key = { it.id }) { category ->
                            HomeCategoryPillCard(
                                category = category,
                                count = getCategoryCount(category.name),
                                onClick = {
                                    onCategorySelected(category.name)
                                    scope.launch { listState.animateScrollToItem(1) }
                                }
                            )
                        }
                    }
                }
            }

            // 1. Featured Apps
            item {
                MarketplaceCarouselSection(
                    title = stringResource(R.string.section_featured),
                    subtitle = "Handpicked flagship builds for Android",
                    apps = uiState.featuredApps,
                    onViewAll = { onNavigate(Routes.APPS) },
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick
                )
            }

            // 2. Popular Apps
            item {
                MarketplaceCarouselSection(
                    title = stringResource(R.string.section_popular),
                    subtitle = "Most explored utilities, media, and creative tools",
                    apps = uiState.popularApps,
                    onViewAll = { onNavigate(Routes.APPS) },
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick
                )
            }

            // 3. Latest Apps
            item {
                MarketplaceCarouselSection(
                    title = stringResource(R.string.section_latest),
                    subtitle = "Freshly updated Android APK catalog releases",
                    apps = uiState.latestApps,
                    onViewAll = { onNavigate(Routes.APPS) },
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick
                )
            }

            // 4. Popular Games
            item {
                MarketplaceCarouselSection(
                    title = stringResource(R.string.section_popular_games),
                    subtitle = "High-FPS action, racing, and strategy titles",
                    apps = uiState.popularGames,
                    onViewAll = { onNavigate(Routes.GAMES) },
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick
                )
            }
        }

        // Branded Footer with official TIBRO TECH ZONE logo
        item {
            Spacer(modifier = Modifier.height(4.dp))
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
private fun HomeCategoryPillCard(
    category: ManagedCategory,
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = ForestSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = Modifier
            .width(156.dp)
            .testTag("home_category_card_${category.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = category.accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = categoryVectorIconByName(category.name),
                    contentDescription = category.name,
                    tint = category.accentColor,
                    modifier = Modifier.padding(9.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count apps",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreen
                )
            }
        }
    }
}

@Composable
private fun MarketplaceCarouselSection(
    title: String,
    subtitle: String,
    apps: List<MarketplaceApp>,
    onViewAll: () -> Unit,
    onAppClick: (MarketplaceApp) -> Unit,
    onDownloadClick: (MarketplaceApp) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeaderRow(
            title = title,
            subtitle = subtitle,
            actionLabel = stringResource(R.string.view_all),
            onActionClick = onViewAll
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.testTag("carousel_${title.lowercase().replace(" ", "_")}")
        ) {
            items(apps, key = { it.id }) { app ->
                MarketplaceAppCard(
                    app = app,
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick,
                    modifier = Modifier.width(268.dp)
                )
            }
        }
    }
}

@Composable
fun ResponsiveAppGrid(
    apps: List<MarketplaceApp>,
    onAppClick: (MarketplaceApp) -> Unit,
    onDownloadClick: (MarketplaceApp) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 580.dp -> 2
            else -> 1
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            apps.chunked(columns).forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowApps.forEach { app ->
                        MarketplaceAppCard(
                            app = app,
                            onAppClick = onAppClick,
                            onDownloadClick = onDownloadClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
