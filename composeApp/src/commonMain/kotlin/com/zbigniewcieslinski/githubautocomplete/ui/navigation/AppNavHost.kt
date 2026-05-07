package com.zbigniewcieslinski.githubautocomplete.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.zbigniewcieslinski.githubautocomplete.ui.screen.HomeScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screen.RepositoryDetailScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screen.UserDetailScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Route.Home) {
        composable<Route.Home> { HomeScreen(navController) }
        composable<Route.UserDetail> { entry ->
            val route: Route.UserDetail = entry.toRoute()
            UserDetailScreen(login = route.login, onBack = { navController.popBackStack() })
        }
        composable<Route.RepositoryDetail> { entry ->
            val route: Route.RepositoryDetail = entry.toRoute()
            RepositoryDetailScreen(
                owner = route.owner,
                name = route.name,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
