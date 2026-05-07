package com.zbigniewcieslinski.githubautocomplete.ui.navigation

import kotlinx.serialization.Serializable

sealed class Route {
    @Serializable data object Home : Route()
    @Serializable data class UserDetail(val login: String) : Route()
    @Serializable data class RepositoryDetail(val owner: String, val name: String) : Route()
}
