package com.hairdensity.tracker.presentation.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object Camera : Screen("camera")
    data object AnalysisResult : Screen("analysis_result/{sessionId}") {
        fun createRoute(sessionId: Long): String = "analysis_result/$sessionId"
    }
    data object History : Screen("history")
    data object Comparison : Screen("comparison/{id1}/{id2}") {
        fun createRoute(id1: Long, id2: Long): String = "comparison/$id1/$id2"
    }
    data object Settings : Screen("settings")
    data object ProfileSelector : Screen("profile_selector")
    data object SkinDashboard : Screen("skin_dashboard")
    data object SkinCamera : Screen("skin_camera")
    data object SkinHistory : Screen("skin_history")
    data object TrackingTips : Screen("tracking_tips")
}
