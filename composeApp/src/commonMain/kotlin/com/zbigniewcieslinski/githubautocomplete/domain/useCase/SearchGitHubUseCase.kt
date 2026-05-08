package com.zbigniewcieslinski.githubautocomplete.domain.useCase

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository

class SearchGitHubUseCase(
    private val repository: GitHubSearchRepository,
) {
    companion object {
        const val MIN_QUERY_LENGTH = 3
        const val MAX_RESULTS = 50
    }

    suspend operator fun invoke(query: String): Result<List<SearchResult>> {
        if (query.length < MIN_QUERY_LENGTH) return Result.success(emptyList())

        return repository
            .search(query)
            .map { results ->
                results
                    .sortedBy { it.sortKey }
                    .take(MAX_RESULTS)
            }
    }
}
