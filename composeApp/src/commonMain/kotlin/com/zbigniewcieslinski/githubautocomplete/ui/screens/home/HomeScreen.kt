package com.zbigniewcieslinski.githubautocomplete.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.zbigniewcieslinski.githubautocomplete.navigation.Route
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.UserDetail
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.RepositoryDetail
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult.User
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult.Repository


@Composable
fun HomeScreen(
    navController: NavController
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        GitHubAutocomplete(
            modifier = Modifier.padding(padding),
            onResultClick = { result ->
                when (result) {
                    is User -> navigate(navController, UserDetail(login = result.login))
                    is Repository -> navigate(navController, RepositoryDetail(owner = result.ownerLogin, name = result.name),)
                }
            }
        )
    }
}

private fun navigate(
    navController: NavController,
    route: Route
) {
    navController.navigate(route)
}
