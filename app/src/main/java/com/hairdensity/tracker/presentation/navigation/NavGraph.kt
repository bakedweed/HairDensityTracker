package com.hairdensity.tracker.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hairdensity.tracker.presentation.screen.analysis.AnalysisResultScreen
import com.hairdensity.tracker.presentation.screen.camera.CameraScreen
import com.hairdensity.tracker.presentation.screen.dashboard.DashboardScreen
import com.hairdensity.tracker.presentation.screen.history.HistoryScreen
import com.hairdensity.tracker.presentation.screen.onboarding.OnboardingScreen
import com.hairdensity.tracker.presentation.screen.settings.SettingsScreen

@Composable
fun AppNavigation(
    startViewModel: StartDestinationViewModel = hiltViewModel()
) {
    val startDestination by startViewModel.startDestination.collectAsState()

    if (startDestination == null) return // Loading

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination!!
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
                onTakePhoto = {
                    navController.navigate(Screen.Camera.route)
                },
                onViewHistory = {
                    navController.navigate(Screen.History.route)
                },
                onOpenSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                onPhotoCaptured = { photoPath ->
                    navController.navigate(Screen.AnalysisResult.createRoute(photoPath)) {
                        popUpTo(Screen.Camera.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AnalysisResult.route,
            arguments = listOf(
                navArgument("photoPath") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val photoPath = Uri.decode(backStackEntry.arguments?.getString("photoPath") ?: "")
            AnalysisResultScreen(
                photoPath = photoPath,
                onSaved = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onRetake = {
                    navController.navigate(Screen.Camera.route) {
                        popUpTo(Screen.Dashboard.route)
                    }
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onCompare = { id1, id2 ->
                    navController.navigate(Screen.Comparison.createRoute(id1, id2))
                }
            )
        }

        composable(
            route = Screen.Comparison.route,
            arguments = listOf(
                navArgument("id1") { type = NavType.LongType },
                navArgument("id2") { type = NavType.LongType }
            )
        ) {
            // Comparison screen - handled within History for now
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
