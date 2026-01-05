package com.lapordab.app.ui.navigation

sealed class Screen(val route: String) {
    // Auth
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Main (dengan Bottom Nav)
    data object Home : Screen("home")
    data object Map : Screen("map")
    data object Profile : Screen("profile")

    // Detail
    data object CreateReport : Screen("create_report")
    data object ReportDetail : Screen("report_detail/{reportId}") {
        fun createRoute(reportId: String) = "report_detail/$reportId"
    }
    data object EditProfile : Screen("edit_profile")
}