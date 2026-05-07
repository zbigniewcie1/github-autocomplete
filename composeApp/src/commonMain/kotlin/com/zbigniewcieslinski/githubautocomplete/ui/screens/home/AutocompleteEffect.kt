package com.zbigniewcieslinski.githubautocomplete.ui.screens.home

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

sealed class AutocompleteEffect {
    data class OpenResult(val result: SearchResult) : AutocompleteEffect()
}
