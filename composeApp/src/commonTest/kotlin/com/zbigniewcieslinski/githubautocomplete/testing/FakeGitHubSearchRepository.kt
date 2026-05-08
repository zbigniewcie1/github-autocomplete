package com.zbigniewcieslinski.githubautocomplete.testing

import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository
import kotlinx.coroutines.delay

class FakeGitHubSearchRepository(
    var nextResult: Result<List<SearchResult>> = Result.success(emptyList()),
) : GitHubSearchRepository {
    var lastQuery: String? = null
        private set
    var callCount: Int = 0
        private set
    var delayBeforeReturn: Long = 0L

    var nextUserDetails: Result<UserDetails> =
        Result.failure(NotImplementedError("set nextUserDetails"))
    var nextRepositoryDetails: Result<RepositoryDetails> =
        Result.failure(NotImplementedError("set nextRepositoryDetails"))

    override suspend fun search(query: String): Result<List<SearchResult>> {
        lastQuery = query
        callCount += 1
        if (delayBeforeReturn > 0) delay(delayBeforeReturn)
        return nextResult
    }

    override suspend fun getUserDetails(login: String): Result<UserDetails> = nextUserDetails

    override suspend fun getRepositoryDetails(
        owner: String,
        name: String,
    ): Result<RepositoryDetails> = nextRepositoryDetails
}
