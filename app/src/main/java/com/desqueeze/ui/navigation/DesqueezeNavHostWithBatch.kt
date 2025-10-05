package com.desqueeze.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.desqueeze.ui.screens.home.HomeScreenWithBatch
import com.desqueeze.ui.screens.processing.ProcessingScreen
import com.desqueeze.ui.screens.batch.BatchProcessingScreen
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
            HomeScreenWithBatch(
                onNavigateToProcessing = { mediaUri ->
                    navController.navigate("${Screen.Processing.route}/${mediaUri}")
                },
                onNavigateToBatch = { uris ->
                    // Store URIs in navigation state
                    navController.currentBackStackEntry?.savedStateHandle?.set("batch_uris", uris)
                    navController.navigate(Screen.BatchProcessing.route)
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

        composable(Screen.BatchProcessing.route) { backStackEntry ->
            val uris = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<List<Uri>>("batch_uris") ?: emptyList()

            BatchProcessingScreen(
                mediaUris = uris,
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
    object BatchProcessing : Screen("batch_processing")
    object Settings : Screen("settings")
}