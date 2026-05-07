package com.zbigniewcieslinski.githubautocomplete.data.repository

import com.zbigniewcieslinski.githubautocomplete.data.api.GitHubApiClient
import com.zbigniewcieslinski.githubautocomplete.data.api.mapper.toDomain
import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class GitHubSearchRepositoryImpl(
    private val apiClient: GitHubApiClient,
) : GitHubSearchRepository {

    override suspend fun search(query: String): Result<List<SearchResult>> =
        try {
            coroutineScope {
                val users = async { apiClient.searchUsers(query) }
                val repos = async { apiClient.searchRepositories(query) }
                val merged: List<SearchResult> =
                    users.await().items.map { it.toDomain() } +
                        repos.await().items.map { it.toDomain() }
                Result.success(merged)
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Result.failure(throwable.toAutocompleteError())
        }

    private fun Throwable.toAutocompleteError(): AutocompleteError = when {
        this is ResponseException && response.status == HttpStatusCode.Forbidden ->
            AutocompleteError.RateLimit
        this is HttpRequestTimeoutException ||
            this is SocketTimeoutException ||
            this is ConnectTimeoutException ||
            this is IOException ->
            AutocompleteError.Network
        else -> AutocompleteError.Unknown(message)
    }
}
