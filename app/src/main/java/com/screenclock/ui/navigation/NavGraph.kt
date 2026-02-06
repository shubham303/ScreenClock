package com.screenclock.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.screenclock.data.repository.ScreenTimeRepository
import com.screenclock.ui.screens.DashboardScreen
import com.screenclock.ui.screens.DayDetailScreen
import com.screenclock.ui.screens.OnboardingScreen
import com.screenclock.ui.screens.SettingsScreen
import com.screenclock.ui.screens.StatisticsScreen
import com.screenclock.viewmodel.DashboardViewModel
import com.screenclock.viewmodel.DayDetailViewModel
import com.screenclock.viewmodel.SettingsViewModel
import com.screenclock.viewmodel.StatisticsViewModel

/**
 * Sealed class representing app navigation routes.
 */
sealed class Screen(val route: String) {
    /**
     * Onboarding screen shown on first launch.
     */
    data object Onboarding : Screen("onboarding")

    /**
     * Main dashboard screen showing today's summary and weekly/monthly views.
     */
    data object Dashboard : Screen("dashboard")

    /**
     * Detailed view for a specific day.
     */
    data object DayDetail : Screen("day_detail/{date}") {
        fun createRoute(date: String): String = "day_detail/$date"
    }

    /**
     * App settings screen.
     */
    data object Settings : Screen("settings")

    /**
     * Statistics and trends screen.
     */
    data object Statistics : Screen("statistics")
}

/**
 * Navigation graph for the ScreenClock app.
 */
@Composable
fun ScreenClockNavGraph(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    screenTimeRepository: ScreenTimeRepository,
    startDestination: String = Screen.Dashboard.route,
    hasOverlayPermission: Boolean = false,
    onRequestOverlayPermission: () -> Unit = {},
    onOnboardingComplete: () -> Unit = {},
    onExportData: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                hasOverlayPermission = hasOverlayPermission,
                onRequestOverlayPermission = onRequestOverlayPermission,
                onOnboardingComplete = {
                    onOnboardingComplete()
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Dashboard
        composable(route = Screen.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.Factory(screenTimeRepository)
            )
            DashboardScreen(
                onDayClick = { date ->
                    navController.navigate(Screen.DayDetail.createRoute(date))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                onStatisticsClick = {
                    navController.navigate(Screen.Statistics.route)
                },
                viewModel = dashboardViewModel
            )
        }

        // Day Detail
        composable(
            route = Screen.DayDetail.route,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: return@composable
            val dayDetailViewModel: DayDetailViewModel = viewModel(
                factory = DayDetailViewModel.Factory(screenTimeRepository)
            )
            DayDetailScreen(
                date = date,
                onNavigateBack = { navController.popBackStack() },
                viewModel = dayDetailViewModel
            )
        }

        // Settings
        composable(route = Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onExportData = onExportData
            )
        }

        // Statistics
        composable(route = Screen.Statistics.route) {
            val statisticsViewModel: StatisticsViewModel = viewModel(
                factory = StatisticsViewModel.Factory(screenTimeRepository)
            )
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = statisticsViewModel
            )
        }
    }
}
