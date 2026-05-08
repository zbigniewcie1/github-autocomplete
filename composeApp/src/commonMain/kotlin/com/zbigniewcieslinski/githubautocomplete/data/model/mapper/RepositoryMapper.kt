package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

fun RepositoryDto.toDomain(): SearchResult.Repository =
    SearchResult.Repository(
        id = id,
        name = name,
        fullName = fullName,
        description = description,
        stargazersCount = stargazersCount,
        forksCount = forksCount,
        openIssuesCount = openIssuesCount,
        language = language,
        topics = topics,
        licenseSpdxId = license?.spdxId,
        archived = archived,
        fork = fork,
        pushedAt = pushedAt,
        createdAt = createdAt,
        htmlUrl = htmlUrl,
        ownerLogin = owner.login,
        ownerAvatarUrl = owner.avatarUrl,
    )
