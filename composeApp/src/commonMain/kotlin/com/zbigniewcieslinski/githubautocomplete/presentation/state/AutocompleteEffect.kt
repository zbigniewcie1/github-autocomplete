package com.zbigniewcieslinski.githubautocomplete.presentation.state

sealed class AutocompleteEffect {
    data class OpenResult(val htmlUrl: String) : AutocompleteEffect()
}
