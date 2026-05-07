package com.zbigniewcieslinski.githubautocomplete

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.zbigniewcieslinski.githubautocomplete.ui.navigation.AppNavHost
import com.zbigniewcieslinski.githubautocomplete.ui.theme.GitHubAutocompleteTheme

@Composable
fun App() {
    GitHubAutocompleteTheme {
        AppNavHost(navController = rememberNavController())
    }
}
