package com.zbigniewcieslinski.githubautocomplete.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.zbigniewcieslinski.githubautocomplete.ui.home.HomeScreen
import com.zbigniewcieslinski.githubautocomplete.ui.repositoryDetail.RepositoryDetailScreen
import com.zbigniewcieslinski.githubautocomplete.ui.userDetail.UserDetailScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Home,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable<Route.Home> {
            HomeScreen(navController)
        }

        composable<Route.UserDetail> { entry ->
            val route: Route.UserDetail = entry.toRoute()

            UserDetailScreen(
                login = route.login,
                onBack = { navController.popBackStack() }
            )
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
