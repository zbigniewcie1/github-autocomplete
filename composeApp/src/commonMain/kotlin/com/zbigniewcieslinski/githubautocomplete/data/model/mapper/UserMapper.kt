package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

fun UserDto.toDomain(): SearchResult.User =
    SearchResult.User(
        id = id,
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl,
    )
