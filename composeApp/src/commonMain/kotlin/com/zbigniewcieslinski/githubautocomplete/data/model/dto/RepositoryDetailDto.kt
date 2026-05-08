package com.zbigniewcieslinski.githubautocomplete.data.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RepositoryDetailDto(
    @SerialName("id") val id: Long,
    @SerialName("name") val name: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("html_url") val htmlUrl: String,
    @SerialName("description") val description: String? = null,
    @SerialName("homepage") val homepage: String? = null,
    @SerialName("stargazers_count") val stargazersCount: Int = 0,
    @SerialName("forks_count") val forksCount: Int = 0,
    @SerialName("watchers_count") val watchersCount: Int = 0,
    @SerialName("open_issues_count") val openIssuesCount: Int = 0,
    @SerialName("subscribers_count") val subscribersCount: Int = 0,
    @SerialName("language") val language: String? = null,
    @SerialName("topics") val topics: List<String> = emptyList(),
    @SerialName("license") val license: LicenseDto? = null,
    @SerialName("default_branch") val defaultBranch: String? = null,
    @SerialName("archived") val archived: Boolean = false,
    @SerialName("disabled") val disabled: Boolean = false,
    @SerialName("fork") val fork: Boolean = false,
    @SerialName("parent") val parent: ParentRepositoryDto? = null,
    @SerialName("pushed_at") val pushedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("owner") val owner: RepositoryOwnerDto,
)

@Serializable
data class ParentRepositoryDto(
    @SerialName("full_name") val fullName: String,
)
