package com.zbigniewcieslinski.githubautocomplete.data.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDetailDto(
    @SerialName("login") val login: String,
    @SerialName("avatar_url") val avatarUrl: String,
    @SerialName("html_url") val htmlUrl: String,
    @SerialName("type") val type: String,
    @SerialName("name") val name: String? = null,
    @SerialName("bio") val bio: String? = null,
    @SerialName("company") val company: String? = null,
    @SerialName("location") val location: String? = null,
    @SerialName("blog") val blog: String? = null,
    @SerialName("twitter_username") val twitterUsername: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("public_repos") val publicRepos: Int = 0,
    @SerialName("followers") val followers: Int = 0,
    @SerialName("following") val following: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("hireable") val hireable: Boolean? = null,
)
