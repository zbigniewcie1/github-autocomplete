package com.zbigniewcieslinski.githubautocomplete.data.model.mapper

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserDto
import kotlin.test.Test
import kotlin.test.assertEquals

class UserMapperTest {
    @Test
    fun maps_all_fields_to_search_result_user() {
        val dto =
            UserDto(
                id = 42L,
                login = "torvalds",
                avatarUrl = "https://avatars.githubusercontent.com/u/42",
                htmlUrl = "https://github.com/torvalds",
            )

        val result = dto.toDomain()

        assertEquals(42L, result.id)
        assertEquals("torvalds", result.login)
        assertEquals("https://avatars.githubusercontent.com/u/42", result.avatarUrl)
        assertEquals("https://github.com/torvalds", result.htmlUrl)
    }
}
