package com.zbigniewcieslinski.githubautocomplete.domain.model

sealed class AutocompleteError(message: String? = null) : Throwable(message) {
    data object Network : AutocompleteError("Network unavailable")
    data object RateLimit : AutocompleteError("Rate limit exceeded")
    data class Unknown(val reason: String?) : AutocompleteError(reason)
}
