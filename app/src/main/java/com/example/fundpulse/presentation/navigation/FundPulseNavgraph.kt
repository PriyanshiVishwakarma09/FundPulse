package com.example.fundpulse.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.fundpulse.presentation.screens.ExploreScreen
import com.example.fundpulse.presentation.screens.SearchScreen
import com.example.fundpulse.presentation.screens.ViewAllScreen
import com.example.fundpulse.presentation.screens.WatchlistDetailScreen
import com.example.fundpulse.presentation.screens.FundDetailScreen
import com.example.fundpulse.presentation.screens.WatchlistScreen


sealed class Screen(val route: String) {
    object Explore : Screen("explore")
    object Watchlist : Screen("watchlist")
    object Search : Screen("search")
    object ViewAll : Screen("view_all/{category}") {
        fun createRoute(category: String) = "view_all/$category"
    }
    object FundDetail : Screen("fund_detail/{schemeCode}") {
        fun createRoute(schemeCode: Int) = "fund_detail/$schemeCode"
    }
    object WatchlistDetail : Screen("watchlist_detail/{watchlistId}") {
        fun createRoute(watchlistId: Long) = "watchlist_detail/$watchlistId"
    }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun FundPulseNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem("Explore", Screen.Explore.route, Icons.Filled.Explore, Icons.Outlined.Explore),
        BottomNavItem("Watchlist", Screen.Watchlist.route, Icons.Filled.BookmarkBorder, Icons.Outlined.BookmarkBorder)
    )

    val showBottomBar = currentRoute in listOf(Screen.Explore.route, Screen.Watchlist.route)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Explore.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                        fadeIn(tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                        fadeOut(tween(300))
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                        fadeIn(tween(300))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                        fadeOut(tween(300))
            }
        ) {
            composable(Screen.Explore.route) {
                ExploreScreen(
                    onFundClick = { schemeCode ->
                        navController.navigate(Screen.FundDetail.createRoute(schemeCode))
                    },
                    onViewAllClick = { category ->
                        navController.navigate(Screen.ViewAll.createRoute(category))
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    }
                )
            }
            composable(Screen.Watchlist.route) {
                WatchlistScreen(
                    onWatchlistClick = { watchlistId ->
                        navController.navigate(Screen.WatchlistDetail.createRoute(watchlistId))
                    },
                    onExploreClick = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Explore.route) { inclusive = false }
                        }
                    }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    onFundClick = { schemeCode ->
                        navController.navigate(Screen.FundDetail.createRoute(schemeCode))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.ViewAll.route,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStack ->
                val category = backStack.arguments?.getString("category") ?: ""
                ViewAllScreen(
                    categoryName = category,
                    onFundClick = { schemeCode ->
                        navController.navigate(Screen.FundDetail.createRoute(schemeCode))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.FundDetail.route,
                arguments = listOf(navArgument("schemeCode") { type = NavType.IntType })
            ) { backStack ->
                val schemeCode = backStack.arguments?.getInt("schemeCode") ?: 0
                FundDetailScreen(
                    schemeCode = schemeCode,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.WatchlistDetail.route,
                arguments = listOf(navArgument("watchlistId") { type = NavType.LongType })
            ) { backStack ->
                val watchlistId = backStack.arguments?.getLong("watchlistId") ?: 0L
                WatchlistDetailScreen(
                    watchlistId = watchlistId,
                    onFundClick = { schemeCode ->
                        navController.navigate(Screen.FundDetail.createRoute(schemeCode))
                    },
                    onBack = { navController.popBackStack() },
                    onExploreClick = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Explore.route) { inclusive = false }
                        }
                    }
                )
            }
        }
    }
}
