// 📁 ui/navigation/NavGraph.kt
package com.lapordab.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.lapordab.app.ui.auth.LoginScreen
import com.lapordab.app.ui.auth.RegisterScreen
import com.lapordab.app.ui.home.HomeScreen
import com.lapordab.app.ui.map.MapScreen
import com.lapordab.app.ui.profile.EditProfileScreen    // ✅
import com.lapordab.app.ui.profile.ProfileScreen
import com.lapordab.app.ui.report.CreateReportScreen
import com.lapordab.app.ui.report.ReportDetailScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavRoutes = listOf(
        Screen.Home.route,
        Screen.Map.route,
        Screen.Profile.route
    )

    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController)
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {

            // ==================== AUTH SCREENS ====================

            composable(route = Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { userRole ->
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(route = Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // ==================== MAIN SCREENS ====================

            composable(route = Screen.Home.route) {
                HomeScreen(
                    onNavigateToCreateReport = {
                        navController.navigate(Screen.CreateReport.route)
                    },
                    onNavigateToDetail = { reportId ->
                        navController.navigate(Screen.ReportDetail.createRoute(reportId))
                    }
                )
            }

            composable(route = Screen.Map.route) {
                MapScreen(
                    onNavigateToDetail = { reportId ->
                        navController.navigate(Screen.ReportDetail.createRoute(reportId))
                    }
                )
            }

            composable(route = Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToDetail = { reportId ->
                        navController.navigate(Screen.ReportDetail.createRoute(reportId))
                    },
                    onNavigateToEditProfile = {  // ✅
                        navController.navigate(Screen.EditProfile.route)
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // ==================== EDIT PROFILE ==================== ✅

            composable(route = Screen.EditProfile.route) {
                EditProfileScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onProfileUpdated = {
                        navController.popBackStack()
                    }
                )
            }

            // ==================== REPORT SCREENS ====================

            composable(route = Screen.CreateReport.route) {
                CreateReportScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onReportCreated = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.ReportDetail.route,
                arguments = listOf(
                    navArgument("reportId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getString("reportId")

                if (reportId != null) {
                    ReportDetailScreen(
                        reportId = reportId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}