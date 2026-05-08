package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase

data class SearchState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<SearchResult> = emptyList(),
    val error: SearchError? = null,
    val isSearchOpen: Boolean = false,
) {
    val hasEnoughCharsToSearch: Boolean
        get() = query.length >= SearchGitHubUseCase.MIN_QUERY_LENGTH
    val shouldShowTypingHint: Boolean
        get() = !hasEnoughCharsToSearch && results.isEmpty()
    val shouldShowNoResultsMessage: Boolean
        get() = hasEnoughCharsToSearch && !isSearching && error == null && results.isEmpty()
    val shouldShowResults: Boolean
        get() = !isSearching && error == null && results.isNotEmpty()
    val shouldShowError: Boolean
        get() = error != null && !isSearching
}
