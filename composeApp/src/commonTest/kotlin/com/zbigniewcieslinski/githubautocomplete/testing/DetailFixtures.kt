package com.zbigniewcieslinski.githubautocomplete.testing

import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails

fun userDetailsFixture(
    login: String = "torvalds",
    name: String? = "Linus Torvalds",
    bio: String? = null,
    blog: String? = null,
    hireable: Boolean = false,
): UserDetails =
    UserDetails(
        login = login,
        avatarUrl = "https://avatars.githubusercontent.com/u/1",
        htmlUrl = "https://github.com/$login",
        type = "User",
        name = name,
        bio = bio,
        company = null,
        location = null,
        blog = blog,
        twitterUsername = null,
        email = null,
        publicRepos = 0,
        followers = 0,
        following = 0,
        createdAt = null,
        hireable = hireable,
    )

fun repositoryDetailsFixture(
    owner: String = "torvalds",
    name: String = "linux",
    description: String? = null,
    homepage: String? = null,
    parentFullName: String? = null,
): RepositoryDetails =
    RepositoryDetails(
        id = 1L,
        name = name,
        fullName = "$owner/$name",
        ownerLogin = owner,
        ownerAvatarUrl = "https://avatars.githubusercontent.com/u/1",
        description = description,
        htmlUrl = "https://github.com/$owner/$name",
        homepage = homepage,
        stargazersCount = 0,
        forksCount = 0,
        watchersCount = 0,
        openIssuesCount = 0,
        subscribersCount = 0,
        language = null,
        topics = emptyList(),
        licenseSpdxId = null,
        defaultBranch = null,
        archived = false,
        disabled = false,
        fork = false,
        parentFullName = parentFullName,
        pushedAt = null,
        createdAt = null,
    )
