package com.zbigniewcieslinski.githubautocomplete.data.repository

import com.zbigniewcieslinski.githubautocomplete.network.GitHubApiClient
import com.zbigniewcieslinski.githubautocomplete.data.model.mapper.toDomain
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.io.IOException

class GitHubSearchRepositoryImpl(
    private val apiClient: GitHubApiClient,
) : GitHubSearchRepository {

    override suspend fun search(query: String): Result<List<SearchResult>> =
        runRequest {
            coroutineScope {

                val users = async { apiClient.searchUsers(query) }
                val repos = async { apiClient.searchRepositories(query) }

                users.await().items.map { it.toDomain() } +
                        repos.await().items.map { it.toDomain() }
            }
        }

    override suspend fun getUserDetails(login: String): Result<UserDetails> =
        runRequest { apiClient.getUser(login).toDomain() }

    override suspend fun getRepositoryDetails(
        owner: String,
        name: String
    ): Result<RepositoryDetails> =
        runRequest { apiClient.getRepository(owner, name).toDomain() }

    private suspend fun <T> runRequest(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Result.failure(throwable.toSearchError())
        }

    private fun Throwable.toSearchError(): SearchError = when {
        this is ResponseException && response.status == HttpStatusCode.Forbidden -> SearchError.RateLimit()
        anyInChain { it.isNetworkError() } -> SearchError.Network()
        else -> SearchError.Unknown(message)
    }

    private fun Throwable.isNetworkError(): Boolean =
        this is HttpRequestTimeoutException ||
                this is SocketTimeoutException ||
                this is ConnectTimeoutException ||
                this is IOException ||
                this::class.simpleName == "UnresolvedAddressException"

    private inline fun Throwable.anyInChain(predicate: (Throwable) -> Boolean): Boolean {
        var current: Throwable? = this
        while (current != null) {
            if (predicate(current)) return true
            current = current.cause
        }
        return false
    }
}
