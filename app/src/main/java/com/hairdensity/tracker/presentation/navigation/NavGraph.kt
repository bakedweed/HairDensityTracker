package com.hairdensity.tracker.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hairdensity.tracker.presentation.screen.analysis.AnalysisResultScreen
import com.hairdensity.tracker.presentation.screen.camera.CameraScreen
import com.hairdensity.tracker.presentation.screen.dashboard.DashboardScreen
import com.hairdensity.tracker.presentation.screen.history.HistoryScreen
import com.hairdensity.tracker.presentation.screen.onboarding.OnboardingScreen
import com.hairdensity.tracker.presentation.screen.profile.ProfileSelectorScreen
import com.hairdensity.tracker.presentation.screen.settings.SettingsScreen
import com.hairdensity.tracker.presentation.screen.skin.SkinCameraScreen
import com.hairdensity.tracker.presentation.screen.skin.SkinDashboardScreen
import com.hairdensity.tracker.presentation.screen.skin.SkinHistoryScreen
import com.hairdensity.tracker.presentation.screen.tips.TrackingTipsScreen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem("Hair", Icons.Default.Face, Screen.Dashboard.route),
    BottomNavItem("Skin", Icons.Default.Spa, Screen.SkinDashboard.route),
    BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings.route)
)

private val bottomNavRoutes = bottomNavItems.map { it.route }.toSet()

@Composable
fun AppNavigation(
    startViewModel: StartDestinationViewModel = hiltViewModel()
) {
    val startDestination by startViewModel.startDestination.collectAsState()

    if (startDestination == null) return

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onTakePhoto = { navController.navigate(Screen.Camera.route) },
                    onViewHistory = { navController.navigate(Screen.History.route) },
                    onOpenSettings = { navController.navigate(Screen.Settings.route) },
                    onOpenProfileSelector = { navController.navigate(Screen.ProfileSelector.route) },
                    onOpenTips = { navController.navigate(Screen.TrackingTips.route) }
                )
            }

            composable(Screen.Camera.route) {
                CameraScreen(
                    onSessionComplete = { sessionId ->
                        navController.navigate(Screen.AnalysisResult.createRoute(sessionId)) {
                            popUpTo(Screen.Camera.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AnalysisResult.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
                AnalysisResultScreen(
                    sessionId = sessionId,
                    onDone = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Comparison.route,
                arguments = listOf(
                    navArgument("id1") { type = NavType.LongType },
                    navArgument("id2") { type = NavType.LongType }
                )
            ) {
                // Comparison handled within HistoryScreen dialog
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onManageProfiles = { navController.navigate(Screen.ProfileSelector.route) }
                )
            }

            composable(Screen.ProfileSelector.route) {
                ProfileSelectorScreen(
                    onBack = { navController.popBackStack() },
                    onAddProfile = {
                        navController.navigate(Screen.Onboarding.route)
                    },
                    onProfileSelected = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.SkinDashboard.route) {
                SkinDashboardScreen(
                    onTakePhoto = { navController.navigate(Screen.SkinCamera.route) },
                    onViewHistory = { navController.navigate(Screen.SkinHistory.route) }
                )
            }

            composable(Screen.SkinCamera.route) {
                SkinCameraScreen(
                    onComplete = {
                        navController.navigate(Screen.SkinDashboard.route) {
                            popUpTo(Screen.SkinDashboard.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SkinHistory.route) {
                SkinHistoryScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TrackingTips.route) {
                TrackingTipsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
