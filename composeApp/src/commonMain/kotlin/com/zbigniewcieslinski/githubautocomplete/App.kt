package com.zbigniewcieslinski.githubautocomplete

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.zbigniewcieslinski.githubautocomplete.designSystem.theme.GitHubAutocompleteTheme
import com.zbigniewcieslinski.githubautocomplete.navigation.AppNavHost

@Composable
fun App() {
    GitHubAutocompleteTheme {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
        ) {
            AppNavHost(
                navController = rememberNavController(),
            )
        }
    }
}
