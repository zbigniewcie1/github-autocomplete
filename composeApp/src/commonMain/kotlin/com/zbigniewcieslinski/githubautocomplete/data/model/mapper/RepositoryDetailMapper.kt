package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryDetailDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails

fun RepositoryDetailDto.toDomain(): RepositoryDetails =
    RepositoryDetails(
        id = id,
        name = name,
        fullName = fullName,
        ownerLogin = owner.login,
        ownerAvatarUrl = owner.avatarUrl,
        description = description,
        htmlUrl = htmlUrl,
        homepage = homepage?.takeIf { it.isNotBlank() },
        stargazersCount = stargazersCount,
        forksCount = forksCount,
        watchersCount = watchersCount,
        openIssuesCount = openIssuesCount,
        subscribersCount = subscribersCount,
        language = language,
        topics = topics,
        licenseSpdxId = license?.spdxId,
        defaultBranch = defaultBranch,
        archived = archived,
        disabled = disabled,
        fork = fork,
        parentFullName = parent?.fullName,
        pushedAt = pushedAt,
        createdAt = createdAt,
    )
