package com.zbigniewcieslinski.githubautocomplete

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.zbigniewcieslinski.githubautocomplete.ui.navigation.AppNavHost
import com.zbigniewcieslinski.githubautocomplete.ui.theme.GitHubAutocompleteTheme

@Composable
fun App() {
    GitHubAutocompleteTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            AppNavHost(
                navController = rememberNavController()
            )
        }
    }
}
