package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AdminAuthHelper
import com.example.data.ManagedCategory
import com.example.data.MarketplaceApp
import com.example.ui.components.AppIconBadge
import com.example.ui.components.FooterSection
import com.example.ui.components.categoryVectorIconByName
import com.example.ui.theme.AmberStar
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
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.MarketplaceUiState

private enum class AdminTab { APPS, CATEGORIES }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    uiState: MarketplaceUiState,
    adminState: AdminUiState,
    onRefreshAdminAuth: () -> Unit,
    onAuthError: (String) -> Unit,
    onClearMessages: () -> Unit,
    onSaveApp: (MarketplaceApp, Boolean, () -> Unit) -> Unit,
    onDeleteApp: (MarketplaceApp) -> Unit,
    onDeleteAllDemoApps: () -> Unit,
    onRestoreDemoCatalog: () -> Unit,
    onSaveCategory: (ManagedCategory, Boolean, () -> Unit) -> Unit,
    onDeleteCategory: (ManagedCategory) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(AdminTab.APPS) }
    var adminSearch by remember { mutableStateOf("") }
    var adminCatFilter by remember { mutableStateOf<String?>(null) }

    var showAppEditor by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<MarketplaceApp?>(null) }

    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<ManagedCategory?>(null) }

    var confirmDeleteApp by remember { mutableStateOf<MarketplaceApp?>(null) }
    var confirmDeleteAllDemo by remember { mutableStateOf(false) }
    var confirmDeleteCategory by remember { mutableStateOf<ManagedCategory?>(null) }

    LaunchedEffect(Unit) {
        if (adminState.currentUser == null) {
            AdminAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = onRefreshAdminAuth,
                onUnauthenticated = {}
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag("admin_panel_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val currentUser = adminState.currentUser

        if (currentUser == null) {
            item {
                AdminLoginCard(
                    isLoading = isSigningIn,
                    errorMessage = adminState.errorMessage,
                    onSignInClick = {
                        isSigningIn = true
                        onClearMessages()
                        AdminAuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isSigningIn = false
                                onRefreshAdminAuth()
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                onAuthError(msg)
                            },
                            onAuthCancelled = { isSigningIn = false }
                        )
                    }
                )
            }
        } else if (adminState.isCheckingAdmin) {
            item {
                Surface(
                    color = ForestSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ForestCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = NeonGreen)
                        Text(
                            text = "Verifying TIBRO TECH ZONE Admin permissions...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftWhite
                        )
                    }
                }
            }
        } else if (!adminState.isAdminVerified) {
            item {
                AdminUnauthorizedCard(
                    email = currentUser.email ?: "Unknown Account",
                    onSignOut = {
                        AdminAuthHelper.signOutAdmin(credentialManager, scope) {
                            onRefreshAdminAuth()
                        }
                    }
                )
            }
        } else {
            // Verified Admin Dashboard
            item {
                AdminHeaderBanner(
                    email = currentUser.email ?: "Authorized Admin",
                    isSynced = uiState.isFirestoreSynced,
                    onSignOut = {
                        AdminAuthHelper.signOutAdmin(credentialManager, scope) {
                            onRefreshAdminAuth()
                        }
                    }
                )
            }

            if (adminState.statusMessage != null || adminState.errorMessage != null) {
                item {
                    val isError = adminState.errorMessage != null
                    Surface(
                        color = if (isError) CoralAlert.copy(alpha = 0.14f) else NeonGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isError) CoralAlert.copy(alpha = 0.45f) else NeonGreen.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = adminState.errorMessage ?: adminState.statusMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onClearMessages, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = SoftWhite)
                            }
                        }
                    }
                }
            }

            // KPI Metrics Row
            item {
                val demoCount = uiState.allApps.count { it.isDemo }
                val liveLinkCount = uiState.allApps.count { !it.apkDownloadUrl.isNullOrBlank() }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 4 else 2
                    val stats = listOf(
                        Triple("Total Apps", "${uiState.allApps.size}", NeonGreen),
                        Triple("Live APKs", "$liveLinkCount", Color(0xFF00E5FF)),
                        Triple("Demo Apps", "$demoCount", AmberStar),
                        Triple("Categories", "${uiState.managedCategories.size}", Color(0xFFA78BFA))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats.chunked(columns).forEach { rowStats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowStats.forEach { (label, value, color) ->
                                    Surface(
                                        color = ForestSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, ForestCardBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                                color = color
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedSage
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary Actions Bar
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            editingApp = null
                            showAppEditor = true
                        },
                        enabled = !adminState.isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ForestVoid),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_add_app_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add New App")
                    }

                    OutlinedButton(
                        onClick = { confirmDeleteAllDemo = true },
                        enabled = !adminState.isBusy && uiState.allApps.any { it.isDemo },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAlert),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_delete_all_demo_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete All Demo Apps")
                    }

                    OutlinedButton(
                        onClick = onRestoreDemoCatalog,
                        enabled = !adminState.isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ForestCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore Demo Data")
                    }
                }
            }

            // Tab Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = activeTab == AdminTab.APPS,
                        onClick = { activeTab = AdminTab.APPS },
                        leadingIcon = { Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Apps Catalog (${uiState.allApps.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonGreen,
                            selectedLabelColor = ForestVoid,
                            containerColor = ForestSurface,
                            labelColor = SoftWhite
                        )
                    )
                    FilterChip(
                        selected = activeTab == AdminTab.CATEGORIES,
                        onClick = { activeTab = AdminTab.CATEGORIES },
                        leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Categories (${uiState.managedCategories.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonGreen,
                            selectedLabelColor = ForestVoid,
                            containerColor = ForestSurface,
                            labelColor = SoftWhite
                        )
                    )
                }
            }

            if (activeTab == AdminTab.APPS) {
                item {
                    OutlinedTextField(
                        value = adminSearch,
                        onValueChange = { adminSearch = it },
                        placeholder = { Text("Search apps by name, package, or developer...", color = MutedSage) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonGreen) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ForestSurface,
                            unfocusedContainerColor = ForestSurface,
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = ForestCardBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = adminCatFilter == null,
                            onClick = { adminCatFilter = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonGreen,
                                selectedLabelColor = ForestVoid,
                                containerColor = ForestSurface,
                                labelColor = SoftWhite
                            )
                        )
                        uiState.managedCategories.forEach { cat ->
                            val selected = adminCatFilter.equals(cat.name, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { adminCatFilter = if (selected) null else cat.name },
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
                }

                val filteredAdminApps = uiState.allApps.filter { app ->
                    val q = adminSearch.trim().lowercase()
                    val matchesCat = adminCatFilter == null || app.categoryName.equals(adminCatFilter, ignoreCase = true)
                    val matchesQuery = q.isEmpty() ||
                        app.name.lowercase().contains(q) ||
                        app.packageName.lowercase().contains(q) ||
                        app.developer.lowercase().contains(q)
                    matchesCat && matchesQuery
                }

                items(filteredAdminApps, key = { it.id }) { app ->
                    AdminAppRowCard(
                        app = app,
                        onEdit = {
                            editingApp = app
                            showAppEditor = true
                        },
                        onDelete = { confirmDeleteApp = app }
                    )
                }
            } else {
                item {
                    Button(
                        onClick = {
                            editingCategory = null
                            showCategoryEditor = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ForestVoid),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Category")
                    }
                }

                items(uiState.managedCategories, key = { it.id }) { category ->
                    AdminCategoryRowCard(
                        category = category,
                        appCount = uiState.allApps.count { it.categoryName.equals(category.name, ignoreCase = true) },
                        onEdit = {
                            editingCategory = category
                            showCategoryEditor = true
                        },
                        onDelete = { confirmDeleteCategory = category }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            FooterSection(onNavigate = onNavigate)
        }
    }

    if (showAppEditor) {
        AppEditorDialog(
            initialApp = editingApp,
            categories = uiState.managedCategories,
            isBusy = adminState.isBusy,
            onDismiss = { showAppEditor = false },
            onSave = { app, isNew ->
                onSaveApp(app, isNew) { showAppEditor = false }
            }
        )
    }

    if (showCategoryEditor) {
        CategoryEditorDialog(
            initialCategory = editingCategory,
            isBusy = adminState.isBusy,
            onDismiss = { showCategoryEditor = false },
            onSave = { cat, isNew ->
                onSaveCategory(cat, isNew) { showCategoryEditor = false }
            }
        )
    }

    confirmDeleteApp?.let { target ->
        AdminConfirmDialog(
            title = "Delete \"${target.name}\"?",
            message = "This permanently removes \"${target.name}\" from the TIBRO TECH ZONE catalog.",
            confirmLabel = "Delete App",
            onDismiss = { confirmDeleteApp = null },
            onConfirm = {
                onDeleteApp(target)
                confirmDeleteApp = null
            }
        )
    }

    if (confirmDeleteAllDemo) {
        AdminConfirmDialog(
            title = "Delete All Demo Apps?",
            message = "All demo listings will be permanently removed from the catalog while keeping your published live apps.",
            confirmLabel = "Delete All Demo Apps",
            onDismiss = { confirmDeleteAllDemo = false },
            onConfirm = {
                onDeleteAllDemoApps()
                confirmDeleteAllDemo = false
            }
        )
    }

    confirmDeleteCategory?.let { targetCat ->
        AdminConfirmDialog(
            title = "Delete \"${targetCat.name}\"?",
            message = "This removes the category from filters and directory pages.",
            confirmLabel = "Delete Category",
            onDismiss = { confirmDeleteCategory = null },
            onConfirm = {
                onDeleteCategory(targetCat)
                confirmDeleteCategory = null
            }
        )
    }
}

@Composable
private fun AdminLoginCard(
    isLoading: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = NeonGreen.copy(alpha = 0.14f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.45f)),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = "Admin Security",
                    tint = NeonGreen,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Text(
                text = "TIBRO TECH ZONE Admin Panel",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sign in with your authorized Google Admin account to add, edit, or delete Android apps, manage categories, and publish real APK download links.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSage,
                textAlign = TextAlign.Center
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoralAlert,
                    textAlign = TextAlign.Center
                )
            }
            Button(
                onClick = onSignInClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ForestVoid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_google_signin_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ForestVoid, strokeWidth = 2.dp)
                } else {
                    Text("Sign in with Google", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AdminUnauthorizedCard(
    email: String,
    onSignOut: () -> Unit
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(42.dp))
            Text(
                text = "Admin Access Restricted",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = PureWhite
            )
            Text(
                text = "Signed in as $email. This account is not listed in the TIBRO TECH ZONE Admin Registry.",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftWhite,
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ForestCardBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Sign Out & Switch Account", color = NeonGreen)
            }
        }
    }
}

@Composable
private fun AdminHeaderBanner(
    email: String,
    isSynced: Boolean,
    onSignOut: () -> Unit
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(28.dp))
                Column {
                    Text(
                        text = "Admin Control Center",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        text = "$email • ${if (isSynced) "Firestore Live Sync" else "Connecting..."}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onSignOut, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = SoftWhite)
            }
        }
    }
}

@Composable
private fun AdminAppRowCard(
    app: MarketplaceApp,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconBadge(
                    iconStyle = app.iconStyle,
                    contentDescription = app.name,
                    size = 48.dp,
                    logoUrl = app.logoUrl
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = if (app.isDemo) AmberStar.copy(alpha = 0.16f) else NeonGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (app.isDemo) "DEMO" else "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (app.isDemo) AmberStar else NeonGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${app.categoryName} • ${app.version} • ${app.updatedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = if (!app.apkDownloadUrl.isNullOrBlank()) Icons.Rounded.CheckCircle else Icons.Rounded.Link,
                            contentDescription = null,
                            tint = if (!app.apkDownloadUrl.isNullOrBlank()) NeonGreen else MutedSage,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = app.apkDownloadUrl ?: "No live APK URL attached yet",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!app.apkDownloadUrl.isNullOrBlank()) NeonGreen else MutedSage,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(color = ForestCardBorder)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ForestCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", color = PureWhite)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete", color = CoralAlert)
                }
            }
        }
    }
}

@Composable
private fun AdminCategoryRowCard(
    category: ManagedCategory,
    appCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = category.accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = categoryVectorIconByName(category.name),
                    contentDescription = category.name,
                    tint = category.accentColor,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${category.name} ($appCount apps)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Text(
                    text = category.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit Category", tint = NeonGreen)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete Category", tint = CoralAlert)
            }
        }
    }
}
