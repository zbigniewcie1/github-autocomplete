package com.zbigniewcieslinski.githubautocomplete.domain.model

sealed class SearchError(
    message: String? = null,
) : Throwable(message) {
    class Network : SearchError("Network unavailable")

    class RateLimit : SearchError("Rate limit exceeded")

    data class Unknown(
        val reason: String?,
    ) : SearchError(reason)
}
