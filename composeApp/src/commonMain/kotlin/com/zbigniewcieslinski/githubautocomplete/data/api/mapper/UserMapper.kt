package com.zbigniewcieslinski.githubautocomplete.data.api.mapper

import com.zbigniewcieslinski.githubautocomplete.data.api.dto.UserDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

fun UserDto.toDomain(): SearchResult.User =
    SearchResult.User(
        id = id,
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl,
    )
