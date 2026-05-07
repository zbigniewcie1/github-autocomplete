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
        val forksCount: Int = 0,
        val openIssuesCount: Int = 0,
        val language: String? = null,
        val topics: List<String> = emptyList(),
        val licenseSpdxId: String? = null,
        val archived: Boolean = false,
        val fork: Boolean = false,
        val pushedAt: String? = null,
        val createdAt: String? = null,
    ) : SearchResult() {
        override val sortKey: String get() = name.lowercase()
        override val displayName: String get() = name
    }
}
