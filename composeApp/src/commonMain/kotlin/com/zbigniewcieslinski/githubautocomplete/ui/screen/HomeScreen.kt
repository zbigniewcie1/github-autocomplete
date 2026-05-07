package com.zbigniewcieslinski.githubautocomplete.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.ui.component.GitHubAutocomplete
import com.zbigniewcieslinski.githubautocomplete.ui.navigation.Route

@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        GitHubAutocomplete(
            modifier = Modifier.padding(padding),
            onResultClick = { result ->
                when (result) {
                    is SearchResult.User ->
                        navController.navigate(Route.UserDetail(login = result.login))
                    is SearchResult.Repository ->
                        navController.navigate(
                            Route.RepositoryDetail(owner = result.ownerLogin, name = result.name),
                        )
                }
            },
        )
    }
}
