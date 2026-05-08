package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserDetailDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UserDetailMapperTest {

    private fun dto(
        blog: String? = null,
        hireable: Boolean? = null,
    ) = UserDetailDto(
        login = "torvalds",
        avatarUrl = "https://avatars.githubusercontent.com/u/1",
        htmlUrl = "https://github.com/torvalds",
        type = "User",
        name = "Linus",
        bio = "engineer",
        company = "Linux Foundation",
        location = "Portland",
        blog = blog,
        twitterUsername = "linus",
        email = null,
        publicRepos = 5,
        followers = 200,
        following = 0,
        createdAt = "2011-09-03T15:26:22Z",
        hireable = hireable,
    )

    @Test
    fun maps_all_fields_to_user_details() {
        val result = dto(blog = "https://torvalds.dev", hireable = true).toDomain()

        assertEquals("torvalds", result.login)
        assertEquals("https://avatars.githubusercontent.com/u/1", result.avatarUrl)
        assertEquals("https://github.com/torvalds", result.htmlUrl)
        assertEquals("User", result.type)
        assertEquals("Linus", result.name)
        assertEquals("engineer", result.bio)
        assertEquals("Linux Foundation", result.company)
        assertEquals("Portland", result.location)
        assertEquals("https://torvalds.dev", result.blog)
        assertEquals("linus", result.twitterUsername)
        assertNull(result.email)
        assertEquals(5, result.publicRepos)
        assertEquals(200, result.followers)
        assertEquals(0, result.following)
        assertEquals("2011-09-03T15:26:22Z", result.createdAt)
        assertEquals(true, result.hireable)
    }

    @Test
    fun blank_blog_maps_to_null() {
        assertNull(dto(blog = "   ").toDomain().blog)
        assertNull(dto(blog = "").toDomain().blog)
    }

    @Test
    fun null_blog_maps_to_null() {
        assertNull(dto(blog = null).toDomain().blog)
    }

    @Test
    fun null_hireable_coerces_to_false() {
        assertEquals(false, dto(hireable = null).toDomain().hireable)
    }

    @Test
    fun false_hireable_stays_false() {
        assertEquals(false, dto(hireable = false).toDomain().hireable)
    }
}
