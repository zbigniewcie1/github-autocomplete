package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails

data class RepositoryDetailState(
    val owner: String = "",
    val name: String = "",
    val isLoading: Boolean = false,
    val data: RepositoryDetails? = null,
    val error: AutocompleteError? = null,
) {
    val showLoading: Boolean get() = isLoading && data == null
    val showError: Boolean get() = error != null && data == null
    val showContent: Boolean get() = data != null
}

sealed class RepositoryDetailIntent {
    data object RetryRequested : RepositoryDetailIntent()
    data class OpenUrlClicked(val url: String) : RepositoryDetailIntent()
}

sealed class RepositoryDetailEffect {
    data class OpenUrl(val url: String) : RepositoryDetailEffect()
}
