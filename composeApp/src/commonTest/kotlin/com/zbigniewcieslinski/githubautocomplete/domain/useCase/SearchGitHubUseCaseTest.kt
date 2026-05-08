package com.zbigniewcieslinski.githubautocomplete.domain.useCase

import com.zbigniewcieslinski.githubautocomplete.testing.FakeGitHubSearchRepository
import com.zbigniewcieslinski.githubautocomplete.testing.repositoryFixture
import com.zbigniewcieslinski.githubautocomplete.testing.userFixture
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchGitHubUseCaseTest {
    private lateinit var fake: FakeGitHubSearchRepository
    private lateinit var useCase: SearchGitHubUseCase

    @BeforeTest
    fun setup() {
        fake = FakeGitHubSearchRepository()
        useCase = SearchGitHubUseCase(fake)
    }

    @Test
    fun invoke_with_blank_query_returns_empty_list_without_calling_repository() =
        runTest {
            val result = useCase("")
            assertTrue(result.isSuccess)
            assertTrue(result.getOrNull()!!.isEmpty())
            assertEquals(0, fake.callCount)
        }

    @Test
    fun invoke_with_query_below_min_length_returns_empty_list() =
        runTest {
            useCase("ab")
            assertEquals(0, fake.callCount)
        }

    @Test
    fun invoke_delegates_to_repository_when_query_meets_min_length() =
        runTest {
            fake.nextResult = Result.success(listOf(userFixture()))
            useCase("kotlin")
            assertEquals(1, fake.callCount)
            assertEquals("kotlin", fake.lastQuery)
        }

    @Test
    fun invoke_sorts_results_alphabetically_by_sortKey() =
        runTest {
            fake.nextResult =
                Result.success(
                    listOf(
                        userFixture(login = "Charlie", id = 1L),
                        repositoryFixture(name = "alpha", id = 2L),
                        userFixture(login = "bob", id = 3L),
                    ),
                )
            val result = useCase("abc").getOrThrow()
            assertEquals(listOf("alpha", "bob", "charlie"), result.map { it.sortKey })
        }

    @Test
    fun invoke_caps_results_at_max_results_50() =
        runTest {
            val many = (1..75).map { userFixture(login = "user-$it", id = it.toLong()) }
            fake.nextResult = Result.success(many)
            val result = useCase("user").getOrThrow()
            assertEquals(50, result.size)
        }

    @Test
    fun invoke_propagates_repository_failure() =
        runTest {
            val boom = RuntimeException("boom")
            fake.nextResult = Result.failure(boom)
            val result = useCase("kotlin")
            assertTrue(result.isFailure)
            assertEquals(boom, result.exceptionOrNull())
        }
}
