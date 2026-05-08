package com.zbigniewcieslinski.githubautocomplete.data.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserSearchResponseDto(
    val items: List<UserDto> = emptyList(),
)
