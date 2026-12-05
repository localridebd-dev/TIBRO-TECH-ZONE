package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DimSage
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestSurfaceElevated
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

object Routes {
    const val HOME = "home"
    const val APPS = "apps"
    const val GAMES = "games"
    const val CATEGORIES = "categories"
    const val ABOUT = "about"
    const val CONTACT = "contact"
    const val PRIVACY = "privacy"
    const val DISCLAIMER = "disclaimer"
    const val ADMIN = "admin"
    const val APP_DETAILS = "app_details/{appId}"

    fun appDetails(appId: String): String = "app_details/$appId"
}

data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun TibroStickyHeader(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onSearchClick: () -> Unit
) {
    val primaryNavItems = listOf(
        NavDestinationItem(Routes.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        NavDestinationItem(Routes.APPS, stringResource(R.string.nav_apps), Icons.Rounded.Apps),
        NavDestinationItem(Routes.GAMES, stringResource(R.string.nav_games), Icons.Rounded.SportsEsports),
        NavDestinationItem(Routes.CATEGORIES, stringResource(R.string.nav_categories), Icons.Rounded.Category),
        NavDestinationItem(Routes.ABOUT, stringResource(R.string.nav_about), Icons.Rounded.Info),
        NavDestinationItem(Routes.CONTACT, stringResource(R.string.nav_contact), Icons.Rounded.MailOutline)
    )

    Surface(
        color = ForestVoid.copy(alpha = 0.96f),
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sticky_header")
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val isWide = maxWidth >= 700.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { onNavigate(Routes.HOME) },
                        color = Color.Transparent,
                        modifier = Modifier.testTag("header_logo_button")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tibro_logo),
                            contentDescription = stringResource(R.string.cd_brand_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(38.dp)
                                .width(114.dp)
                        )
                    }

                    if (isWide) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            primaryNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                TextButton(
                                    onClick = { onNavigate(item.route) },
                                    modifier = Modifier.testTag("header_nav_${item.route}")
                                ) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) NeonGreen else SoftWhite
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onNavigate(Routes.ADMIN) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("header_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = stringResource(R.string.nav_admin),
                                    tint = if (currentRoute == Routes.ADMIN) NeonGreen else SoftWhite
                                )
                            }
                            IconButton(
                                onClick = onSearchClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("header_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.search_placeholder),
                                    tint = NeonGreen
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onSearchClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("header_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.search_placeholder),
                                    tint = SoftWhite
                                )
                            }
                            IconButton(
                                onClick = onOpenMenu,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("header_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = stringResource(R.string.cd_menu_button),
                                    tint = NeonGreen
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = ForestCardBorder)
        }
    }
}

@Composable
fun TibroBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val bottomItems = listOf(
        NavDestinationItem(Routes.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        NavDestinationItem(Routes.APPS, stringResource(R.string.nav_apps), Icons.Rounded.Apps),
        NavDestinationItem(Routes.GAMES, stringResource(R.string.nav_games), Icons.Rounded.SportsEsports),
        NavDestinationItem(Routes.CATEGORIES, stringResource(R.string.nav_categories), Icons.Rounded.Category)
    )

    NavigationBar(
        containerColor = ForestVoid,
        contentColor = PureWhite,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_navigation_bar")
    ) {
        bottomItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestVoid,
                    selectedTextColor = NeonGreen,
                    indicatorColor = NeonGreen,
                    unselectedIconColor = MutedSage,
                    unselectedTextColor = MutedSage
                ),
                modifier = Modifier.testTag("bottom_nav_${item.route}")
            )
        }
    }
}

@Composable
fun TibroDrawerContent(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    val mainItems = listOf(
        NavDestinationItem(Routes.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        NavDestinationItem(Routes.APPS, stringResource(R.string.nav_apps), Icons.Rounded.Apps),
        NavDestinationItem(Routes.GAMES, stringResource(R.string.nav_games), Icons.Rounded.SportsEsports),
        NavDestinationItem(Routes.CATEGORIES, stringResource(R.string.nav_categories), Icons.Rounded.Category)
    )
    val infoItems = listOf(
        NavDestinationItem(Routes.ABOUT, stringResource(R.string.nav_about), Icons.Rounded.Info),
        NavDestinationItem(Routes.CONTACT, stringResource(R.string.nav_contact), Icons.Rounded.MailOutline),
        NavDestinationItem(Routes.PRIVACY, stringResource(R.string.nav_privacy), Icons.Rounded.PrivacyTip),
        NavDestinationItem(Routes.DISCLAIMER, stringResource(R.string.nav_disclaimer), Icons.Rounded.Gavel),
        NavDestinationItem(Routes.ADMIN, stringResource(R.string.nav_admin), Icons.Rounded.Security)
    )

    Column(
        modifier = Modifier
            .width(300.dp)
            .background(ForestDeep)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_tibro_logo),
                contentDescription = stringResource(R.string.cd_brand_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(42.dp)
                    .width(128.dp)
            )
            IconButton(
                onClick = onCloseDrawer,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("drawer_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_button),
                    tint = SoftWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.bodySmall,
            color = NeonGreen
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = ForestCardBorder)
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "MARKETPLACE",
            style = MaterialTheme.typography.labelSmall,
            color = DimSage,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        mainItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationDrawerItem(
                label = { Text(item.label, style = MaterialTheme.typography.titleMedium) },
                selected = selected,
                onClick = {
                    onNavigate(item.route)
                    onCloseDrawer()
                },
                icon = { Icon(item.icon, contentDescription = null) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = ForestSurfaceElevated,
                    selectedIconColor = NeonGreen,
                    selectedTextColor = NeonGreen,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = MutedSage,
                    unselectedTextColor = SoftWhite
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("drawer_nav_${item.route}")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = ForestCardBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "INFORMATION & LEGAL",
            style = MaterialTheme.typography.labelSmall,
            color = DimSage,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        infoItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationDrawerItem(
                label = { Text(item.label, style = MaterialTheme.typography.titleMedium) },
                selected = selected,
                onClick = {
                    onNavigate(item.route)
                    onCloseDrawer()
                },
                icon = { Icon(item.icon, contentDescription = null) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = ForestSurfaceElevated,
                    selectedIconColor = NeonGreen,
                    selectedTextColor = NeonGreen,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = MutedSage,
                    unselectedTextColor = SoftWhite
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("drawer_nav_${item.route}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FooterSection(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val links = listOf(
        Routes.HOME to stringResource(R.string.nav_home),
        Routes.APPS to stringResource(R.string.nav_apps),
        Routes.GAMES to stringResource(R.string.nav_games),
        Routes.CATEGORIES to stringResource(R.string.nav_categories),
        Routes.ABOUT to stringResource(R.string.nav_about),
        Routes.CONTACT to stringResource(R.string.nav_contact),
        Routes.PRIVACY to stringResource(R.string.nav_privacy),
        Routes.DISCLAIMER to stringResource(R.string.nav_disclaimer),
        Routes.ADMIN to stringResource(R.string.nav_admin)
    )

    Surface(
        color = ForestVoid,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ForestCardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("footer_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_tibro_logo),
                contentDescription = stringResource(R.string.cd_brand_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(48.dp)
                    .width(146.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.footer_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSage
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                links.forEach { (route, label) ->
                    Surface(
                        onClick = { onNavigate(route) },
                        color = ForestSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ForestCardBorder),
                        modifier = Modifier.testTag("footer_link_$route")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = ForestCardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.demo_catalog_notice),
                style = MaterialTheme.typography.labelMedium,
                color = NeonGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.footer_copyright),
                style = MaterialTheme.typography.bodySmall,
                color = DimSage
            )
        }
    }
}
