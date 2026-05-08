package com.zbigniewcieslinski.githubautocomplete.testing

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

fun userFixture(
    login: String = "torvalds",
    id: Long = 1L,
    avatarUrl: String = "https://avatars.githubusercontent.com/u/$id",
    htmlUrl: String = "https://github.com/$login",
): SearchResult.User =
    SearchResult.User(
        id = id,
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl,
    )

fun repositoryFixture(
    name: String = "linux",
    id: Long = 100L,
    ownerLogin: String = "torvalds",
    description: String? = "Linux kernel source tree",
    stars: Int = 0,
): SearchResult.Repository =
    SearchResult.Repository(
        id = id,
        name = name,
        fullName = "$ownerLogin/$name",
        ownerLogin = ownerLogin,
        ownerAvatarUrl = "https://avatars.githubusercontent.com/u/$id",
        description = description,
        htmlUrl = "https://github.com/$ownerLogin/$name",
        stargazersCount = stars,
    )
