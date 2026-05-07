package com.zbigniewcieslinski.githubautocomplete.domain.model

sealed class SearchResult {
    abstract val sortKey: String
    abstract val displayName: String
    abstract val htmlUrl: String

    data class User(
        val id: Long,
        val login: String,
        val avatarUrl: String,
        override val htmlUrl: String,
    ) : SearchResult() {
        override val sortKey: String get() = login.lowercase()
        override val displayName: String get() = login
    }

    data class Repository(
        val id: Long,
        val name: String,
        val fullName: String,
        val ownerLogin: String,
        val ownerAvatarUrl: String,
        val description: String?,
        override val htmlUrl: String,
        val stargazersCount: Int,
    ) : SearchResult() {
        override val sortKey: String get() = name.lowercase()
        override val displayName: String get() = name
    }
}
