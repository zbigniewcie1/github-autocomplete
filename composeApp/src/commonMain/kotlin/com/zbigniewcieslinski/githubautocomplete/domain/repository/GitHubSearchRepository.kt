package com.zbigniewcieslinski.githubautocomplete.domain.repository

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

interface GitHubSearchRepository {
    suspend fun search(query: String): Result<List<SearchResult>>
}
