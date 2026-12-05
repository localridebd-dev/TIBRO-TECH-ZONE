package com.example.data

class MarketplaceRepository(
    private val catalog: List<MarketplaceApp> = AppCatalogData.apps
) {
    fun getAllApps(): List<MarketplaceApp> = catalog

    fun getAppsForSection(section: MarketplaceSection): List<MarketplaceApp> =
        catalog.filter { section in it.sections }

    fun getGames(): List<MarketplaceApp> =
        catalog.filter { it.category == AppCategory.GAMES || MarketplaceSection.POPULAR_GAMES in it.sections }

    fun getNonGameApps(): List<MarketplaceApp> =
        catalog.filter { it.category != AppCategory.GAMES }

    fun getAppById(id: String): MarketplaceApp? =
        catalog.find { it.id == id }

    fun getRelatedApps(app: MarketplaceApp): List<MarketplaceApp> {
        val explicit = app.relatedAppIds.mapNotNull { getAppById(it) }
        if (explicit.size >= 3) return explicit.take(4)
        val sameCategory = catalog.filter { it.id != app.id && it.category == app.category }
        val fallback = catalog.filter { it.id != app.id }
        return (explicit + sameCategory + fallback).distinctBy { it.id }.take(4)
    }

    fun getCategoryCount(category: AppCategory): Int =
        catalog.count { it.category == category }

    fun searchApps(
        query: String,
        selectedCategory: AppCategory?,
        gamesOnly: Boolean = false
    ): List<MarketplaceApp> {
        val trimmed = query.trim().lowercase()
        return catalog.filter { app ->
            val matchesScope = if (gamesOnly) app.category == AppCategory.GAMES else true
            val matchesCategory = selectedCategory == null || app.category == selectedCategory
            val matchesQuery = trimmed.isEmpty() ||
                app.name.lowercase().contains(trimmed) ||
                app.developer.lowercase().contains(trimmed) ||
                app.shortDescription.lowercase().contains(trimmed) ||
                app.category.displayName.lowercase().contains(trimmed)
            matchesScope && matchesCategory && matchesQuery
        }
    }
}
