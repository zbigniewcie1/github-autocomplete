package com.zbigniewcieslinski.githubautocomplete.presentation.state

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

sealed class AutocompleteEffect {
    data class OpenResult(val result: SearchResult) : AutocompleteEffect()
}
