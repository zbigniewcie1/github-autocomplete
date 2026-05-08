package com.zbigniewcieslinski.githubautocomplete.data.repository

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.network.GitHubApiClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GitHubSearchRepositoryImplTest {
    private fun client(handler: io.ktor.client.engine.mock.MockRequestHandler): GitHubApiClient =
        GitHubApiClient(engineFactory = TestMockEngineFactory(handler))

    @Test
    fun search_combines_users_and_repositories_into_one_list() =
        runTest {
            val api =
                client { request ->
                    val path = request.url.encodedPath
                    val body = if (path.contains("users")) USERS_JSON else REPOS_JSON
                    respond(
                        content = ByteReadChannel(body),
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
            val repo = GitHubSearchRepositoryImpl(api)
            val result = repo.search("kotlin").getOrThrow()
            val users = result.filterIsInstance<SearchResult.User>()
            val repos = result.filterIsInstance<SearchResult.Repository>()
            assertEquals(1, users.size)
            assertEquals(1, repos.size)
            assertEquals("torvalds", users[0].login)
            assertEquals("linux", repos[0].name)
        }

    @Test
    fun search_maps_403_to_RateLimit_error() =
        runTest {
            val api = client { respondError(HttpStatusCode.Forbidden) }
            val repo = GitHubSearchRepositoryImpl(api)
            val result = repo.search("kotlin")
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is SearchError.RateLimit)
        }

    @Test
    fun search_returns_failure_when_one_endpoint_fails() =
        runTest {
            val api =
                client { request ->
                    if (request.url.encodedPath.contains("users")) {
                        respondError(HttpStatusCode.InternalServerError)
                    } else {
                        respond(
                            content = ByteReadChannel(REPOS_JSON),
                            status = HttpStatusCode.OK,
                            headers = headersOf("Content-Type", "application/json"),
                        )
                    }
                }
            val repo = GitHubSearchRepositoryImpl(api)
            assertTrue(repo.search("kotlin").isFailure)
        }
}

private class TestMockEngineFactory(
    private val handler: io.ktor.client.engine.mock.MockRequestHandler,
) : io.ktor.client.engine.HttpClientEngineFactory<io.ktor.client.engine.mock.MockEngineConfig> {
    override fun create(block: io.ktor.client.engine.mock.MockEngineConfig.() -> Unit): io.ktor.client.engine.HttpClientEngine =
        MockEngine(
            io.ktor.client.engine.mock
                .MockEngineConfig()
                .apply(block)
                .apply { addHandler(handler) },
        )
}

private const val USERS_JSON = """
{
  "total_count": 1,
  "incomplete_results": false,
  "items": [
    { "id": 1024025, "login": "torvalds", "avatar_url": "https://x/u/1", "html_url": "https://github.com/torvalds" }
  ]
}
"""

private const val REPOS_JSON = """
{
  "total_count": 1,
  "incomplete_results": false,
  "items": [
    {
      "id": 2325298, "name": "linux", "full_name": "torvalds/linux",
      "html_url": "https://github.com/torvalds/linux",
      "description": "Linux kernel source tree", "stargazers_count": 192345,
      "owner": { "login": "torvalds", "avatar_url": "https://x/u/1" }
    }
  ]
}
"""
