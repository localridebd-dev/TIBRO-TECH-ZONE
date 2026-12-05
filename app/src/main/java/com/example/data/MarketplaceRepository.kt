package com.example.data

class MarketplaceRepository(
    private val initialCatalog: List<MarketplaceApp> = AppCatalogData.apps
) {
    fun getAppsForSection(
        catalog: List<MarketplaceApp> = initialCatalog,
        section: MarketplaceSection
    ): List<MarketplaceApp> = catalog.filter { section in it.sections }

    fun getAppById(
        catalog: List<MarketplaceApp> = initialCatalog,
        id: String
    ): MarketplaceApp? = catalog.find { it.id == id }

    fun getRelatedApps(
        catalog: List<MarketplaceApp> = initialCatalog,
        app: MarketplaceApp
    ): List<MarketplaceApp> {
        val explicit = app.relatedAppIds.mapNotNull { id -> getAppById(catalog, id) }
        if (explicit.size >= 3) return explicit.take(4)
        val sameCategory = catalog.filter {
            it.id != app.id && it.categoryName.equals(app.categoryName, ignoreCase = true)
        }
        val fallback = catalog.filter { it.id != app.id }
        return (explicit + sameCategory + fallback).distinctBy { it.id }.take(4)
    }

    fun getCategoryCount(
        catalog: List<MarketplaceApp> = initialCatalog,
        categoryName: String
    ): Int = catalog.count { it.categoryName.equals(categoryName, ignoreCase = true) }

    fun searchApps(
        catalog: List<MarketplaceApp> = initialCatalog,
        query: String,
        selectedCategoryName: String?,
        gamesOnly: Boolean = false
    ): List<MarketplaceApp> {
        val trimmed = query.trim().lowercase()
        return catalog.filter { app ->
            val isGame = app.categoryName.equals(AppCategory.GAMES.displayName, ignoreCase = true) ||
                app.category == AppCategory.GAMES ||
                MarketplaceSection.POPULAR_GAMES in app.sections
            val matchesScope = if (gamesOnly) isGame else true
            val matchesCategory = selectedCategoryName == null ||
                app.categoryName.equals(selectedCategoryName, ignoreCase = true)
            val matchesQuery = trimmed.isEmpty() ||
                app.name.lowercase().contains(trimmed) ||
                app.developer.lowercase().contains(trimmed) ||
                app.shortDescription.lowercase().contains(trimmed) ||
                app.categoryName.lowercase().contains(trimmed)
            matchesScope && matchesCategory && matchesQuery
        }
    }
}
