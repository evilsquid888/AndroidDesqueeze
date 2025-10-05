package com.desqueeze.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.desqueeze.ui.screens.home.HomeScreen
import com.desqueeze.ui.screens.processing.ProcessingScreen
import com.desqueeze.ui.screens.settings.SettingsScreen

@Composable
fun DesqueezeNavHost(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToProcessing = { mediaUri ->
                    navController.navigate("${Screen.Processing.route}/${mediaUri}")
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable("${Screen.Processing.route}/{mediaUri}") { backStackEntry ->
            ProcessingScreen(
                mediaUri = backStackEntry.arguments?.getString("mediaUri") ?: "",
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Processing : Screen("processing")
    object Settings : Screen("settings")
}