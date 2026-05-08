package com.zbigniewcieslinski.githubautocomplete.domain.model

sealed class SearchError(message: String? = null) : Throwable(message) {
    data object Network : SearchError("Network unavailable")
    data object RateLimit : SearchError("Rate limit exceeded")
    data class Unknown(val reason: String?) : SearchError(reason)
}
