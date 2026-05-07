package com.zbigniewcieslinski.githubautocomplete.ui.navigation

import kotlinx.serialization.Serializable

sealed class Route {
    @Serializable data object Home : Route()
    @Serializable data object Alternate : Route()
    @Serializable data class Detail(val htmlUrl: String) : Route()
}
