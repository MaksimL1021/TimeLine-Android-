package com.pixelplanner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pixelplanner.ui.settings.SettingsScreen
import com.pixelplanner.ui.settings.ThemeController
import com.pixelplanner.ui.workspace.WorkspaceScreen
import com.pixelplanner.ui.workspace.WorkspacesScreen

object Routes {
    const val WORKSPACES = "workspaces"
    const val SETTINGS = "settings"
    const val WORKSPACE = "workspace/{workspaceId}"

    fun workspace(id: Long) = "workspace/$id"
}

@Composable
fun PixelPlannerNavHost(themeController: ThemeController) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.WORKSPACES) {
        composable(Routes.WORKSPACES) {
            WorkspacesScreen(
                onOpenWorkspace = { id -> navController.navigate(Routes.workspace(id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = Routes.WORKSPACE,
            arguments = listOf(navArgument("workspaceId") { type = NavType.LongType }),
        ) { entry ->
            val workspaceId = entry.arguments?.getLong("workspaceId") ?: return@composable
            WorkspaceScreen(
                workspaceId = workspaceId,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                themeController = themeController,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
