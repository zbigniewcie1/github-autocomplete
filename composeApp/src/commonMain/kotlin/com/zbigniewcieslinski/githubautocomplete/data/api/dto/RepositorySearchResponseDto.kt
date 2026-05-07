package com.zbigniewcieslinski.githubautocomplete.data.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class RepositorySearchResponseDto(
    val items: List<RepositoryDto> = emptyList(),
)
