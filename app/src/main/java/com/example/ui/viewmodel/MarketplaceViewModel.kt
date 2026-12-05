package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCatalogData
import com.example.data.AppCategory
import com.example.data.FirestoreCatalogRepository
import com.example.data.ManagedCategory
import com.example.data.MarketplaceApp
import com.example.data.MarketplaceRepository
import com.example.data.MarketplaceSection
import com.example.data.defaultManagedCategories
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MarketplaceUiState(
    val searchQuery: String = "",
    val selectedCategoryName: String? = null,
    val selectedCategory: AppCategory? = null,
    val managedCategories: List<ManagedCategory> = defaultManagedCategories(),
    val featuredApps: List<MarketplaceApp> = emptyList(),
    val popularApps: List<MarketplaceApp> = emptyList(),
    val latestApps: List<MarketplaceApp> = emptyList(),
    val popularGames: List<MarketplaceApp> = emptyList(),
    val filteredResults: List<MarketplaceApp> = emptyList(),
    val allApps: List<MarketplaceApp> = emptyList(),
    val activeDownloadApp: MarketplaceApp? = null,
    val isCatalogSeeded: Boolean = false,
    val isFirestoreSynced: Boolean = false,
    val syncError: String? = null
) {
    val isSearchActive: Boolean
        get() = searchQuery.isNotBlank() || selectedCategoryName != null || selectedCategory != null
}

data class AdminUiState(
    val currentUser: FirebaseUser? = FirebaseAuth.getInstance().currentUser,
    val isAdminVerified: Boolean = false,
    val isCheckingAdmin: Boolean = false,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class MarketplaceViewModel(
    private val firestoreRepository: FirestoreCatalogRepository,
    private val repository: MarketplaceRepository = MarketplaceRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()

    private val _adminState = MutableStateFlow(AdminUiState(currentUser = auth.currentUser))
    val adminState: StateFlow<AdminUiState> = _adminState.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        verifySignedInAdmin(firebaseAuth.currentUser)
    }

    init {
        auth.addAuthStateListener(authListener)
        verifySignedInAdmin(auth.currentUser)
        observeLiveCatalog()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    private fun createInitialState(): MarketplaceUiState {
        val all = AppCatalogData.apps
        return MarketplaceUiState(
            managedCategories = defaultManagedCategories(),
            featuredApps = repository.getAppsForSection(all, MarketplaceSection.FEATURED),
            popularApps = repository.getAppsForSection(all, MarketplaceSection.POPULAR),
            latestApps = repository.getAppsForSection(all, MarketplaceSection.LATEST),
            popularGames = repository.getAppsForSection(all, MarketplaceSection.POPULAR_GAMES),
            filteredResults = all,
            allApps = all
        )
    }

    private fun observeLiveCatalog() {
        viewModelScope.launch {
            combine(
                firestoreRepository.observeApps(),
                firestoreRepository.observeCategories(),
                firestoreRepository.observeCatalogSeeded()
            ) { remoteApps, remoteCategories, seeded ->
                Triple(remoteApps, remoteCategories, seeded)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                _uiState.update {
                    it.copy(syncError = root.localizedMessage ?: "Unable to sync live catalog.")
                }
            }.collect { (remoteApps, remoteCategories, seeded) ->
                val effectiveApps = when {
                    seeded -> remoteApps
                    remoteApps.isNotEmpty() -> remoteApps
                    else -> AppCatalogData.apps
                }
                val effectiveCategories = when {
                    seeded -> remoteCategories
                    remoteCategories.isNotEmpty() -> remoteCategories
                    else -> defaultManagedCategories()
                }
                _uiState.update { current ->
                    current.copy(
                        managedCategories = effectiveCategories,
                        allApps = effectiveApps,
                        featuredApps = repository.getAppsForSection(effectiveApps, MarketplaceSection.FEATURED),
                        popularApps = repository.getAppsForSection(effectiveApps, MarketplaceSection.POPULAR),
                        latestApps = repository.getAppsForSection(effectiveApps, MarketplaceSection.LATEST),
                        popularGames = repository.getAppsForSection(effectiveApps, MarketplaceSection.POPULAR_GAMES),
                        filteredResults = repository.searchApps(
                            catalog = effectiveApps,
                            query = current.searchQuery,
                            selectedCategoryName = current.selectedCategoryName ?: current.selectedCategory?.displayName
                        ),
                        isCatalogSeeded = seeded,
                        isFirestoreSynced = true,
                        syncError = null
                    )
                }
            }
        }
    }

    fun verifySignedInAdmin(user: FirebaseUser? = auth.currentUser) {
        if (user == null) {
            _adminState.update {
                it.copy(
                    currentUser = null,
                    isAdminVerified = false,
                    isCheckingAdmin = false
                )
            }
            return
        }
        viewModelScope.launch {
            _adminState.update { it.copy(currentUser = user, isCheckingAdmin = true) }
            val verified = firestoreRepository.checkAdminAccess(user)
            _adminState.update {
                it.copy(
                    currentUser = user,
                    isAdminVerified = verified,
                    isCheckingAdmin = false
                )
            }
            if (verified && !_uiState.value.isCatalogSeeded) {
                firestoreRepository.ensureDemoCatalogSeededIfNeeded()
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            val catFilter = current.selectedCategoryName ?: current.selectedCategory?.displayName
            current.copy(
                searchQuery = query,
                filteredResults = repository.searchApps(
                    catalog = current.allApps,
                    query = query,
                    selectedCategoryName = catFilter
                )
            )
        }
    }

    fun onCategorySelected(category: AppCategory?) {
        onCategoryNameSelected(category?.displayName)
    }

    fun onCategoryNameSelected(categoryName: String?) {
        _uiState.update { current ->
            current.copy(
                selectedCategoryName = categoryName,
                selectedCategory = categoryName?.let { AppCategory.fromDisplayName(it) },
                filteredResults = repository.searchApps(
                    catalog = current.allApps,
                    query = current.searchQuery,
                    selectedCategoryName = categoryName
                )
            )
        }
    }

    fun resetFilters() {
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategoryName = null,
                selectedCategory = null,
                filteredResults = current.allApps
            )
        }
    }

    fun getAppById(id: String): MarketplaceApp? =
        repository.getAppById(_uiState.value.allApps, id)

    fun getRelatedApps(app: MarketplaceApp): List<MarketplaceApp> =
        repository.getRelatedApps(_uiState.value.allApps, app)

    fun getCategoryCount(category: AppCategory): Int =
        repository.getCategoryCount(_uiState.value.allApps, category.displayName)

    fun getCategoryCount(categoryName: String): Int =
        repository.getCategoryCount(_uiState.value.allApps, categoryName)

    fun getAppsByScope(gamesOnly: Boolean, categoryFilter: AppCategory?): List<MarketplaceApp> {
        val state = _uiState.value
        val activeCategoryName = categoryFilter?.displayName
            ?: if (gamesOnly) AppCategory.GAMES.displayName else state.selectedCategoryName
        return repository.searchApps(
            catalog = state.allApps,
            query = state.searchQuery,
            selectedCategoryName = activeCategoryName,
            gamesOnly = gamesOnly
        )
    }

    fun openDownloadModal(app: MarketplaceApp) {
        _uiState.update { it.copy(activeDownloadApp = app) }
    }

    fun dismissDownloadModal() {
        _uiState.update { it.copy(activeDownloadApp = null) }
    }

    fun clearAdminMessages() {
        _adminState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun setAdminAuthError(message: String) {
        _adminState.update { it.copy(errorMessage = message, statusMessage = null) }
    }

    fun saveApp(app: MarketplaceApp, isNew: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.upsertApp(app, isNew)
            result.fold(
                onSuccess = {
                    _adminState.update {
                        it.copy(
                            isBusy = false,
                            statusMessage = if (isNew) {
                                "\"${app.name}\" added to live catalog."
                            } else {
                                "\"${app.name}\" updated in live catalog."
                            }
                        )
                    }
                    onDone()
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Failed to save app."
                        )
                    }
                }
            )
        }
    }

    fun deleteApp(app: MarketplaceApp) {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.deleteApp(app.id)
            result.fold(
                onSuccess = {
                    _adminState.update {
                        it.copy(isBusy = false, statusMessage = "\"${app.name}\" deleted from catalog.")
                    }
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Failed to delete app.")
                    }
                }
            )
        }
    }

    fun deleteAllDemoApps() {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.deleteAllDemoApps()
            result.fold(
                onSuccess = { deletedCount ->
                    _adminState.update {
                        it.copy(
                            isBusy = false,
                            statusMessage = if (deletedCount > 0) {
                                "Deleted $deletedCount demo apps from catalog."
                            } else {
                                "No demo apps remain in catalog."
                            }
                        )
                    }
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Failed to remove demo apps."
                        )
                    }
                }
            )
        }
    }

    fun restoreDemoCatalog() {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.restoreDemoCatalog()
            result.fold(
                onSuccess = {
                    _adminState.update {
                        it.copy(isBusy = false, statusMessage = "Demo catalog restored to Firestore.")
                    }
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Failed to restore demo catalog.")
                    }
                }
            )
        }
    }

    fun saveCategory(category: ManagedCategory, isNew: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.upsertCategory(category, isNew)
            result.fold(
                onSuccess = {
                    _adminState.update {
                        it.copy(
                            isBusy = false,
                            statusMessage = if (isNew) {
                                "Category \"${category.name}\" created."
                            } else {
                                "Category \"${category.name}\" updated."
                            }
                        )
                    }
                    onDone()
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Failed to save category.")
                    }
                }
            )
        }
    }

    fun deleteCategory(category: ManagedCategory) {
        viewModelScope.launch {
            _adminState.update { it.copy(isBusy = true, statusMessage = null, errorMessage = null) }
            val result = firestoreRepository.deleteCategory(category.id)
            result.fold(
                onSuccess = {
                    _adminState.update {
                        it.copy(isBusy = false, statusMessage = "Category \"${category.name}\" deleted.")
                    }
                },
                onFailure = { err ->
                    _adminState.update {
                        it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Failed to delete category.")
                    }
                }
            )
        }
    }
}
