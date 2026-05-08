package com.zbigniewcieslinski.githubautocomplete.network

import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositoryDetailDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.RepositorySearchResponseDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserDetailDto
import com.zbigniewcieslinski.githubautocomplete.data.model.dto.UserSearchResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

expect fun httpClientEngineFactory(): HttpClientEngineFactory<*>

class GitHubApiClient(
    engineFactory: HttpClientEngineFactory<*> = httpClientEngineFactory(),
) {
    companion object {
        const val BASE_URL = "https://api.github.com"
        const val PER_PAGE = 30
    }

    private val client: HttpClient =
        HttpClient(engineFactory) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    },
                )
            }
            install(Logging) {
                level = LogLevel.INFO
            }
        }

    suspend fun searchUsers(query: String): UserSearchResponseDto =
        client
            .get("$BASE_URL/search/users") {
                parameter("q", query)
                parameter("per_page", PER_PAGE)
            }.body()

    suspend fun searchRepositories(query: String): RepositorySearchResponseDto =
        client
            .get("$BASE_URL/search/repositories") {
                parameter("q", query)
                parameter("per_page", PER_PAGE)
            }.body()

    suspend fun getUser(login: String): UserDetailDto = client.get("$BASE_URL/users/$login").body()

    suspend fun getRepository(
        owner: String,
        name: String,
    ): RepositoryDetailDto = client.get("$BASE_URL/repos/$owner/$name").body()
}
