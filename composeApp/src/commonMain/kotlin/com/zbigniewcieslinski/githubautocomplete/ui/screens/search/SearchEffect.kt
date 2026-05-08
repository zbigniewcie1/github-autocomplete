package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

sealed class SearchEffect {
    data class OpenResult(val result: SearchResult) : SearchEffect()
}
