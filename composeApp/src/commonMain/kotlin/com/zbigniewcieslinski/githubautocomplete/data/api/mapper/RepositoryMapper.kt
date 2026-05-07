package com.zbigniewcieslinski.githubautocomplete.data.api.mapper

import com.zbigniewcieslinski.githubautocomplete.data.api.dto.RepositoryDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

fun RepositoryDto.toDomain(): SearchResult.Repository =
    SearchResult.Repository(
        id = id,
        name = name,
        fullName = fullName,
        description = description,
        stargazersCount = stargazersCount,
        htmlUrl = htmlUrl,
        ownerLogin = owner.login,
        ownerAvatarUrl = owner.avatarUrl,
    )
