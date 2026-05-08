package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

sealed class SearchIntent {
    data class QueryChanged(
        val query: String,
    ) : SearchIntent()

    data object QueryCleared : SearchIntent()

    data object RetryRequested : SearchIntent()

    data class ResultClicked(
        val result: SearchResult,
    ) : SearchIntent()

    data object SearchOpened : SearchIntent()

    data object SearchClosed : SearchIntent()
}

sealed class SearchEffect {
    data class OpenResult(
        val result: SearchResult,
    ) : SearchEffect()
}
