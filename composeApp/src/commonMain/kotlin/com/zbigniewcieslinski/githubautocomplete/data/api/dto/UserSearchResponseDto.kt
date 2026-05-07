package com.zbigniewcieslinski.githubautocomplete.data.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserSearchResponseDto(
    val items: List<UserDto> = emptyList(),
)
