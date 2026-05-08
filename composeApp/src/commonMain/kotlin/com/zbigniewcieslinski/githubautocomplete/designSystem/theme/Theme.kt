package com.zbigniewcieslinski.githubautocomplete.designSystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors =
    darkColorScheme(
        background = GhBackground,
        surface = GhBackground,
        surfaceVariant = GhSurfaceVariant,
        primary = GhPrimary,
        onPrimary = GhBackground,
        secondary = GhSecondary,
        onSecondary = GhOnSurface,
        onBackground = GhOnSurface,
        onSurface = GhOnSurface,
        onSurfaceVariant = GhMutedText,
        error = GhError,
        onError = GhOnSurface,
    )

@Composable
fun GitHubAutocompleteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content,
    )
}
