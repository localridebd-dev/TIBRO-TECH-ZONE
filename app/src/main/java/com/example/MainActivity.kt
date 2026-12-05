package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.FirestoreCatalogRepository
import com.example.ui.components.DownloadInfoDialog
import com.example.ui.components.Routes
import com.example.ui.components.TibroBottomNavBar
import com.example.ui.components.TibroDrawerContent
import com.example.ui.components.TibroStickyHeader
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppDetailsScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.DisclaimerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.TibroTechZoneTheme
import com.example.ui.viewmodel.MarketplaceViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TibroTechZoneTheme {
                TibroMarketplaceApp()
            }
        }
    }
}

@Composable
fun TibroMarketplaceApp() {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        viewModelFactory {
            initializer {
                val databaseId = context.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MarketplaceViewModel(
                    firestoreRepository = FirestoreCatalogRepository(db = db)
                )
            }
        }
    }
    val viewModel: MarketplaceViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val adminState by viewModel.adminState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val homeListState = rememberLazyListState()

    val navigateTo: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = ForestDeep) {
                TibroDrawerContent(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo,
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ForestDeep,
            topBar = {
                TibroStickyHeader(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo,
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onSearchClick = {
                        navigateTo(Routes.HOME)
                        scope.launch { homeListState.animateScrollToItem(1) }
                    }
                )
            },
            bottomBar = {
                TibroBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        getCategoryCount = viewModel::getCategoryCount,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onCategorySelected = viewModel::onCategoryNameSelected,
                        onResetFilters = viewModel::resetFilters,
                        onAppClick = { app -> navController.navigate(Routes.appDetails(app.id)) },
                        onDownloadClick = viewModel::openDownloadModal,
                        onNavigate = navigateTo,
                        listState = homeListState
                    )
                }

                composable(Routes.APPS) {
                    CatalogScreen(
                        gamesOnly = false,
                        uiState = uiState,
                        appsToShow = viewModel.getAppsByScope(
                            gamesOnly = false,
                            categoryFilter = uiState.selectedCategory
                        ),
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onCategorySelected = viewModel::onCategoryNameSelected,
                        onResetFilters = viewModel::resetFilters,
                        onAppClick = { app -> navController.navigate(Routes.appDetails(app.id)) },
                        onDownloadClick = viewModel::openDownloadModal,
                        onNavigate = navigateTo
                    )
                }

                composable(Routes.GAMES) {
                    CatalogScreen(
                        gamesOnly = true,
                        uiState = uiState,
                        appsToShow = viewModel.getAppsByScope(
                            gamesOnly = true,
                            categoryFilter = null
                        ),
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onCategorySelected = viewModel::onCategoryNameSelected,
                        onResetFilters = viewModel::resetFilters,
                        onAppClick = { app -> navController.navigate(Routes.appDetails(app.id)) },
                        onDownloadClick = viewModel::openDownloadModal,
                        onNavigate = navigateTo
                    )
                }

                composable(Routes.CATEGORIES) {
                    CategoriesScreen(
                        categories = uiState.managedCategories,
                        getCategoryCount = viewModel::getCategoryCount,
                        onCategoryClick = { categoryName -> viewModel.onCategoryNameSelected(categoryName) },
                        onNavigate = navigateTo
                    )
                }

                composable(Routes.ABOUT) {
                    AboutUsScreen(onNavigate = navigateTo)
                }

                composable(Routes.CONTACT) {
                    ContactUsScreen(onNavigate = navigateTo)
                }

                composable(Routes.PRIVACY) {
                    PrivacyPolicyScreen(onNavigate = navigateTo)
                }

                composable(Routes.DISCLAIMER) {
                    DisclaimerScreen(onNavigate = navigateTo)
                }

                composable(Routes.ADMIN) {
                    AdminPanelScreen(
                        uiState = uiState,
                        adminState = adminState,
                        onRefreshAdminAuth = { viewModel.verifySignedInAdmin() },
                        onAuthError = viewModel::setAdminAuthError,
                        onClearMessages = viewModel::clearAdminMessages,
                        onSaveApp = viewModel::saveApp,
                        onDeleteApp = viewModel::deleteApp,
                        onDeleteAllDemoApps = viewModel::deleteAllDemoApps,
                        onRestoreDemoCatalog = viewModel::restoreDemoCatalog,
                        onSaveCategory = viewModel::saveCategory,
                        onDeleteCategory = viewModel::deleteCategory,
                        onNavigate = navigateTo
                    )
                }

                composable(
                    route = Routes.APP_DETAILS,
                    arguments = listOf(navArgument("appId") { type = NavType.StringType })
                ) { entry ->
                    val appId = entry.arguments?.getString("appId")
                    val app = appId?.let { viewModel.getAppById(it) }
                    if (app != null) {
                        AppDetailsScreen(
                            app = app,
                            relatedApps = viewModel.getRelatedApps(app),
                            onBackClick = { navController.popBackStack() },
                            onDownloadClick = viewModel::openDownloadModal,
                            onRelatedAppClick = { related ->
                                navController.navigate(Routes.appDetails(related.id))
                            },
                            onNavigate = navigateTo
                        )
                    } else {
                        HomeScreen(
                            uiState = uiState,
                            getCategoryCount = viewModel::getCategoryCount,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onCategorySelected = viewModel::onCategoryNameSelected,
                            onResetFilters = viewModel::resetFilters,
                            onAppClick = { item -> navController.navigate(Routes.appDetails(item.id)) },
                            onDownloadClick = viewModel::openDownloadModal,
                            onNavigate = navigateTo,
                            listState = homeListState
                        )
                    }
                }
            }
        }
    }

    val activeDownloadApp = uiState.activeDownloadApp
    if (activeDownloadApp != null) {
        DownloadInfoDialog(
            app = activeDownloadApp,
            onDismiss = viewModel::dismissDownloadModal,
            onViewDetails = { selectedApp ->
                navController.navigate(Routes.appDetails(selectedApp.id))
            }
        )
    }
}
