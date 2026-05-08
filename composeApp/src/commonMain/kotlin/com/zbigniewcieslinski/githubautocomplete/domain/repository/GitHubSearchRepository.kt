package com.zbigniewcieslinski.githubautocomplete.domain.repository

import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails

interface GitHubSearchRepository {
    suspend fun search(query: String): Result<List<SearchResult>>

    suspend fun getUserDetails(login: String): Result<UserDetails>

    suspend fun getRepositoryDetails(
        owner: String,
        name: String,
    ): Result<RepositoryDetails>
}
