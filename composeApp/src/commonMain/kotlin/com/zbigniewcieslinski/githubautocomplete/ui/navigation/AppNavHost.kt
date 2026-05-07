package com.zbigniewcieslinski.githubautocomplete.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.zbigniewcieslinski.githubautocomplete.ui.screen.AlternateScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screen.HomeScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screen.ResultDetailScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Route.Home) {
        composable<Route.Home> { HomeScreen(navController) }
        composable<Route.Alternate> { AlternateScreen(navController) }
        composable<Route.Detail> { entry ->
            val detail: Route.Detail = entry.toRoute()
            ResultDetailScreen(htmlUrl = detail.htmlUrl, onBack = { navController.popBackStack() })
        }
    }
}
