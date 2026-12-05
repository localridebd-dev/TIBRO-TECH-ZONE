package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.AppCategory
import com.example.data.MarketplaceApp
import com.example.data.MarketplaceRepository
import com.example.data.MarketplaceSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MarketplaceUiState(
    val searchQuery: String = "",
    val selectedCategory: AppCategory? = null,
    val featuredApps: List<MarketplaceApp> = emptyList(),
    val popularApps: List<MarketplaceApp> = emptyList(),
    val latestApps: List<MarketplaceApp> = emptyList(),
    val popularGames: List<MarketplaceApp> = emptyList(),
    val filteredResults: List<MarketplaceApp> = emptyList(),
    val allApps: List<MarketplaceApp> = emptyList(),
    val activeDownloadApp: MarketplaceApp? = null
) {
    val isSearchActive: Boolean
        get() = searchQuery.isNotBlank() || selectedCategory != null
}

class MarketplaceViewModel(
    private val repository: MarketplaceRepository = MarketplaceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()

    private fun createInitialState(): MarketplaceUiState {
        val all = repository.getAllApps()
        return MarketplaceUiState(
            featuredApps = repository.getAppsForSection(MarketplaceSection.FEATURED),
            popularApps = repository.getAppsForSection(MarketplaceSection.POPULAR),
            latestApps = repository.getAppsForSection(MarketplaceSection.LATEST),
            popularGames = repository.getAppsForSection(MarketplaceSection.POPULAR_GAMES),
            filteredResults = all,
            allApps = all
        )
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredResults = repository.searchApps(query, current.selectedCategory)
            )
        }
    }

    fun onCategorySelected(category: AppCategory?) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                filteredResults = repository.searchApps(current.searchQuery, category)
            )
        }
    }

    fun resetFilters() {
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategory = null,
                filteredResults = current.allApps
            )
        }
    }

    fun getAppById(id: String): MarketplaceApp? = repository.getAppById(id)

    fun getRelatedApps(app: MarketplaceApp): List<MarketplaceApp> =
        repository.getRelatedApps(app)

    fun getCategoryCount(category: AppCategory): Int =
        repository.getCategoryCount(category)

    fun getAppsByScope(gamesOnly: Boolean, categoryFilter: AppCategory?): List<MarketplaceApp> =
        repository.searchApps(
            query = _uiState.value.searchQuery,
            selectedCategory = categoryFilter ?: if (gamesOnly) AppCategory.GAMES else _uiState.value.selectedCategory,
            gamesOnly = gamesOnly
        )

    fun openDownloadModal(app: MarketplaceApp) {
        _uiState.update { it.copy(activeDownloadApp = app) }
    }

    fun dismissDownloadModal() {
        _uiState.update { it.copy(activeDownloadApp = null) }
    }
}
