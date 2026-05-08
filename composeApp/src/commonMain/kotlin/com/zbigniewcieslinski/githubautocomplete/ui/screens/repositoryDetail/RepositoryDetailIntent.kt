package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

sealed class RepositoryDetailIntent {
    data object RetryRequested : RepositoryDetailIntent()

    data class OpenUrlClicked(
        val url: String,
    ) : RepositoryDetailIntent()
}

sealed class RepositoryDetailEffect {
    data class OpenUrl(
        val url: String,
    ) : RepositoryDetailEffect()
}
