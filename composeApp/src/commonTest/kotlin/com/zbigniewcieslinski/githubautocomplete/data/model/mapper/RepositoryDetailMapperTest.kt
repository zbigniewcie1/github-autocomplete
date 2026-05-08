package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.LicenseDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.ParentRepositoryDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryDetailDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryOwnerDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RepositoryDetailMapperTest {
    private fun ownerDto() =
        RepositoryOwnerDto(
            login = "torvalds",
            avatarUrl = "https://avatars.githubusercontent.com/u/1",
        )

    private fun dto(
        homepage: String? = null,
        license: LicenseDto? = null,
        parent: ParentRepositoryDto? = null,
    ) = RepositoryDetailDto(
        id = 100L,
        name = "linux",
        fullName = "torvalds/linux",
        htmlUrl = "https://github.com/torvalds/linux",
        description = "Kernel",
        homepage = homepage,
        stargazersCount = 100,
        forksCount = 20,
        watchersCount = 30,
        openIssuesCount = 5,
        subscribersCount = 10,
        language = "C",
        topics = listOf("kernel"),
        license = license,
        defaultBranch = "master",
        archived = false,
        disabled = false,
        fork = false,
        parent = parent,
        pushedAt = "2024-01-01T00:00:00Z",
        createdAt = "2010-01-01T00:00:00Z",
        owner = ownerDto(),
    )

    @Test
    fun maps_all_fields_with_full_payload() {
        val result =
            dto(
                homepage = "https://kernel.org",
                license = LicenseDto(spdxId = "GPL-2.0", name = "GPL v2"),
                parent = ParentRepositoryDto(fullName = "linux/upstream"),
            ).toDomain()

        assertEquals(100L, result.id)
        assertEquals("linux", result.name)
        assertEquals("torvalds/linux", result.fullName)
        assertEquals("torvalds", result.ownerLogin)
        assertEquals("https://avatars.githubusercontent.com/u/1", result.ownerAvatarUrl)
        assertEquals("Kernel", result.description)
        assertEquals("https://github.com/torvalds/linux", result.htmlUrl)
        assertEquals("https://kernel.org", result.homepage)
        assertEquals(100, result.stargazersCount)
        assertEquals(20, result.forksCount)
        assertEquals(30, result.watchersCount)
        assertEquals(5, result.openIssuesCount)
        assertEquals(10, result.subscribersCount)
        assertEquals("C", result.language)
        assertEquals(listOf("kernel"), result.topics)
        assertEquals("GPL-2.0", result.licenseSpdxId)
        assertEquals("master", result.defaultBranch)
        assertEquals(false, result.archived)
        assertEquals(false, result.disabled)
        assertEquals(false, result.fork)
        assertEquals("linux/upstream", result.parentFullName)
        assertEquals("2024-01-01T00:00:00Z", result.pushedAt)
        assertEquals("2010-01-01T00:00:00Z", result.createdAt)
    }

    @Test
    fun blank_homepage_maps_to_null() {
        assertNull(dto(homepage = "").toDomain().homepage)
        assertNull(dto(homepage = "   ").toDomain().homepage)
    }

    @Test
    fun null_homepage_maps_to_null() {
        assertNull(dto(homepage = null).toDomain().homepage)
    }

    @Test
    fun null_parent_maps_to_null_full_name() {
        assertNull(dto(parent = null).toDomain().parentFullName)
    }

    @Test
    fun null_license_maps_to_null_spdx_id() {
        assertNull(dto(license = null).toDomain().licenseSpdxId)
    }
}
