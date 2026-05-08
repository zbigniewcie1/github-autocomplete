package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.LicenseDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryOwnerDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RepositoryMapperTest {
    private fun ownerDto() =
        RepositoryOwnerDto(
            login = "torvalds",
            avatarUrl = "https://avatars.githubusercontent.com/u/1",
        )

    @Test
    fun maps_all_fields_and_extracts_owner() {
        val dto =
            RepositoryDto(
                id = 100L,
                name = "linux",
                fullName = "torvalds/linux",
                htmlUrl = "https://github.com/torvalds/linux",
                description = "Kernel",
                stargazersCount = 100,
                forksCount = 20,
                openIssuesCount = 5,
                language = "C",
                topics = listOf("kernel", "os"),
                license = LicenseDto(spdxId = "GPL-2.0", name = "GPL v2"),
                archived = false,
                fork = false,
                pushedAt = "2024-01-01T00:00:00Z",
                createdAt = "2010-01-01T00:00:00Z",
                owner = ownerDto(),
            )

        val result = dto.toDomain()

        assertEquals(100L, result.id)
        assertEquals("linux", result.name)
        assertEquals("torvalds/linux", result.fullName)
        assertEquals("Kernel", result.description)
        assertEquals(100, result.stargazersCount)
        assertEquals(20, result.forksCount)
        assertEquals(5, result.openIssuesCount)
        assertEquals("C", result.language)
        assertEquals(listOf("kernel", "os"), result.topics)
        assertEquals("GPL-2.0", result.licenseSpdxId)
        assertEquals(false, result.archived)
        assertEquals(false, result.fork)
        assertEquals("2024-01-01T00:00:00Z", result.pushedAt)
        assertEquals("2010-01-01T00:00:00Z", result.createdAt)
        assertEquals("https://github.com/torvalds/linux", result.htmlUrl)
        assertEquals("torvalds", result.ownerLogin)
        assertEquals("https://avatars.githubusercontent.com/u/1", result.ownerAvatarUrl)
    }

    @Test
    fun null_license_maps_to_null_spdx_id() {
        val dto =
            RepositoryDto(
                id = 1L,
                name = "x",
                fullName = "torvalds/x",
                htmlUrl = "https://github.com/torvalds/x",
                license = null,
                owner = ownerDto(),
            )

        assertNull(dto.toDomain().licenseSpdxId)
    }

    @Test
    fun license_with_null_spdx_id_maps_to_null() {
        val dto =
            RepositoryDto(
                id = 1L,
                name = "x",
                fullName = "torvalds/x",
                htmlUrl = "https://github.com/torvalds/x",
                license = LicenseDto(spdxId = null, name = "Custom"),
                owner = ownerDto(),
            )

        assertNull(dto.toDomain().licenseSpdxId)
    }
}
