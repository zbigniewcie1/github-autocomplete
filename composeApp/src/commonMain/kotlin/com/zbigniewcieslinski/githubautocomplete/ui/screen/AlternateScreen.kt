package com.zbigniewcieslinski.githubautocomplete.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.navigation.NavController
import com.zbigniewcieslinski.githubautocomplete.ui.component.AppScaffold
import com.zbigniewcieslinski.githubautocomplete.ui.component.GitHubAutocomplete
import com.zbigniewcieslinski.githubautocomplete.ui.navigation.Route
import kotlinx.coroutines.launch

@Composable
fun AlternateScreen(navController: NavController) {
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    AppScaffold(
        navController = navController,
        currentRoute = Route.Alternate,
        snackbarHostState = snackbarHostState,
    ) { padding ->
        GitHubAutocomplete(
            modifier = Modifier.padding(padding),
            onResultClick = { htmlUrl ->
                clipboard.setText(AnnotatedString(htmlUrl))
                scope.launch { snackbarHostState.showSnackbar("Copied: $htmlUrl") }
            },
        )
    }
}
