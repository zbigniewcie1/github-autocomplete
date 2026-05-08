package com.zbigniewcieslinski.githubautocomplete.navigation

import kotlinx.serialization.Serializable

sealed class Route {
    @Serializable data object Search : Route()

    @Serializable data class UserDetail(
        val username: String,
    ) : Route()

    @Serializable data class RepositoryDetail(
        val owner: String,
        val name: String,
    ) : Route()
}
