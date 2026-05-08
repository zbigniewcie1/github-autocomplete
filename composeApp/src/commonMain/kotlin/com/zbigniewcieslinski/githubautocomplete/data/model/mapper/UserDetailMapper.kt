package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserDetailDto
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails

fun UserDetailDto.toDomain(): UserDetails =
    UserDetails(
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl,
        type = type,
        name = name,
        bio = bio,
        company = company,
        location = location,
        blog = blog?.takeIf { it.isNotBlank() },
        twitterUsername = twitterUsername,
        email = email,
        publicRepos = publicRepos,
        followers = followers,
        following = following,
        createdAt = createdAt,
        hireable = hireable == true,
    )
