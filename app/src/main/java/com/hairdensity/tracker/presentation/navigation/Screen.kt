package com.hairdensity.tracker.presentation.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object Camera : Screen("camera")
    data object AnalysisResult : Screen("analysis_result/{photoPath}") {
        fun createRoute(photoPath: String): String =
            "analysis_result/${Uri.encode(photoPath)}"
    }
    data object History : Screen("history")
    data object Comparison : Screen("comparison/{id1}/{id2}") {
        fun createRoute(id1: Long, id2: Long): String = "comparison/$id1/$id2"
    }
    data object Settings : Screen("settings")
}
