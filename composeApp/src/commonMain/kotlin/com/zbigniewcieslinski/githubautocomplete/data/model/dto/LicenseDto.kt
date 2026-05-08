package com.zbigniewcieslinski.githubautocomplete.data.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LicenseDto(
    @SerialName("spdx_id") val spdxId: String? = null,
    @SerialName("name") val name: String? = null,
)
