package com.zbigniewcieslinski.githubautocomplete.data.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class RepositorySearchResponseDto(
    val items: List<RepositoryDto> = emptyList(),
)
