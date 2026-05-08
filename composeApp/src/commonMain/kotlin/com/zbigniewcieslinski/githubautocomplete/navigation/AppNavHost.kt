package com.zbigniewcieslinski.githubautocomplete.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.zbigniewcieslinski.githubautocomplete.ui.screens.home.HomeScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailScreen
import com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail.UserDetailScreen
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.UserDetail
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.Home
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.RepositoryDetail

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Home,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable<Home> {
            HomeScreen(navController)
        }

        composable<UserDetail> { entry ->
            val route: UserDetail = entry.toRoute()

            UserDetailScreen(
                login = route.login,
                onBack = navController::popBackStack
            )
        }

        composable<RepositoryDetail> { entry ->
            val route: RepositoryDetail = entry.toRoute()

            RepositoryDetailScreen(
                owner = route.owner,
                name = route.name,
                onBack = navController::popBackStack
            )
        }
    }
}
