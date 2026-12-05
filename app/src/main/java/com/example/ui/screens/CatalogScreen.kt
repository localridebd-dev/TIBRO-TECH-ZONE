package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ManagedCategory
import com.example.data.MarketplaceApp
import com.example.ui.components.EmptySearchResultsCard
import com.example.ui.components.FooterSection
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
import com.example.ui.theme.SoftWhite
import com.example.ui.viewmodel.MarketplaceUiState

@Composable
fun CatalogScreen(
    gamesOnly: Boolean,
    uiState: MarketplaceUiState,
    appsToShow: List<MarketplaceApp>,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onAppClick: (MarketplaceApp) -> Unit,
    onDownloadClick: (MarketplaceApp) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageTitle = if (gamesOnly) {
        stringResource(R.string.section_popular_games)
    } else {
        "All Android Apps"
    }
    val pageSubtitle = if (gamesOnly) {
        "High-refresh action, racing, and strategy APK catalog"
    } else {
        "Browse every app across all ${uiState.managedCategories.size} TIBRO TECH ZONE categories"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag(if (gamesOnly) "games_screen" else "apps_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeaderRow(
                title = pageTitle,
                subtitle = "$pageSubtitle • ${appsToShow.size} items"
            )
        }

        item {
            SearchAndFilterBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                selectedCategoryName = uiState.selectedCategoryName,
                onCategoryNameSelected = onCategorySelected,
                categories = uiState.managedCategories,
                showCategoryChips = !gamesOnly
            )
        }

        if (appsToShow.isEmpty()) {
            item {
                EmptySearchResultsCard(onResetFilters = onResetFilters)
            }
        } else {
            item {
                ResponsiveAppGrid(
                    apps = appsToShow,
                    onAppClick = onAppClick,
                    onDownloadClick = onDownloadClick
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
fun CategoriesScreen(
    categories: List<ManagedCategory>,
    getCategoryCount: (String) -> Int,
    onCategoryClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag("categories_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeaderRow(
                title = stringResource(R.string.nav_categories),
                subtitle = "Explore all ${categories.size} Android marketplace categories"
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 620.dp) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categories.chunked(columns).forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCats.forEach { category ->
                                CategoryDirectoryCard(
                                    category = category,
                                    appCount = getCategoryCount(category.name),
                                    onClick = {
                                        onCategoryClick(category.name)
                                        onNavigate(Routes.APPS)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowCats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
private fun CategoryDirectoryCard(
    category: ManagedCategory,
    appCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = ForestSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        tonalElevation = 4.dp,
        modifier = modifier.testTag("category_directory_card_${category.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = category.accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.42f)),
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = categoryVectorIconByName(category.name),
                    contentDescription = category.name,
                    tint = category.accentColor,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Surface(
                        color = ForestSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ForestCardBorder)
                    ) {
                        Text(
                            text = "$appCount APKs",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite.copy(alpha = 0.8f)
                )
            }
        }
    }
}
