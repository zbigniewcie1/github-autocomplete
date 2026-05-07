package com.zbigniewcieslinski.githubautocomplete.presentation.state

import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase

data class AutocompleteState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<SearchResult> = emptyList(),
    val error: AutocompleteError? = null,
    val isSearchActive: Boolean = false,
) {
    val hasMinChars: Boolean get() = query.length >= SearchGitHubUseCase.MIN_QUERY_LENGTH
    val showInitialHint: Boolean get() = !hasMinChars && results.isEmpty()
    val showEmpty: Boolean get() = hasMinChars && !isLoading && error == null && results.isEmpty()
    val showResults: Boolean get() = !isLoading && error == null && results.isNotEmpty()
    val showError: Boolean get() = error != null && !isLoading
}
