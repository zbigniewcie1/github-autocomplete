package com.zbigniewcieslinski.githubautocomplete.presentation.state

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

sealed class AutocompleteIntent {
    data class QueryChanged(val query: String) : AutocompleteIntent()
    data object QueryCleared : AutocompleteIntent()
    data object RetryRequested : AutocompleteIntent()
    data class ResultClicked(val result: SearchResult) : AutocompleteIntent()
    data object SearchOpened : AutocompleteIntent()
    data object SearchClosed : AutocompleteIntent()
}
