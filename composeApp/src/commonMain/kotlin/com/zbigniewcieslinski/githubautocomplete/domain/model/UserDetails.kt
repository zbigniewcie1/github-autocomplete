package com.zbigniewcieslinski.githubautocomplete.domain.model

data class UserDetails(
    val login: String,
    val avatarUrl: String,
    val htmlUrl: String,
    val type: String,
    val name: String?,
    val bio: String?,
    val company: String?,
    val location: String?,
    val blog: String?,
    val twitterUsername: String?,
    val email: String?,
    val publicRepos: Int,
    val followers: Int,
    val following: Int,
    val createdAt: String?,
    val hireable: Boolean,
)
