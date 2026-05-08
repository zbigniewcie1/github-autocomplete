package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import app.cash.turbine.test
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.testing.FakeGitHubSearchRepository
import com.zbigniewcieslinski.githubautocomplete.testing.repositoryFixture
import com.zbigniewcieslinski.githubautocomplete.testing.userFixture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var fake: FakeGitHubSearchRepository
    private lateinit var useCase: SearchGitHubUseCase
    private lateinit var viewModel: SearchViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        fake = FakeGitHubSearchRepository()
        useCase = SearchGitHubUseCase(fake)
        viewModel = SearchViewModel(useCase)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_is_idle_with_empty_query() =
        runTest(dispatcher) {
            val initial = viewModel.state.value
            assertEquals("", initial.query)
            assertTrue(initial.results.isEmpty())
            assertEquals(false, initial.isSearching)
            assertNull(initial.error)
        }

    @Test
    fun query_below_min_length_does_not_trigger_search() =
        runTest(dispatcher) {
            viewModel.onIntent(SearchIntent.QueryChanged("ab"))
            advanceTimeBy(500)
            advanceUntilIdle()
            assertEquals(0, fake.callCount)
        }

    @Test
    fun query_at_min_length_triggers_search_after_debounce() =
        runTest(dispatcher) {
            fake.nextResult = Result.success(listOf(userFixture()))
            viewModel.onIntent(SearchIntent.QueryChanged("abc"))
            advanceTimeBy(299)
            assertEquals(0, fake.callCount)
            advanceTimeBy(2)
            advanceUntilIdle()
            assertEquals(1, fake.callCount)
            assertEquals("abc", fake.lastQuery)
        }

    @Test
    fun rapid_query_changes_only_fire_latest_search() =
        runTest(dispatcher) {
            fake.nextResult = Result.success(emptyList())
            viewModel.onIntent(SearchIntent.QueryChanged("ab"))
            advanceTimeBy(150)
            viewModel.onIntent(SearchIntent.QueryChanged("abc"))
            advanceTimeBy(150)
            viewModel.onIntent(SearchIntent.QueryChanged("abcd"))
            advanceUntilIdle()
            assertEquals(1, fake.callCount)
            assertEquals("abcd", fake.lastQuery)
        }

    @Test
    fun successful_search_updates_results_and_clears_loading() =
        runTest(dispatcher) {
            val results = listOf(userFixture(login = "alice"), repositoryFixture(name = "kotlin"))
            fake.nextResult = Result.success(results)
            viewModel.onIntent(SearchIntent.QueryChanged("kot"))
            advanceUntilIdle()
            val final = viewModel.state.value
            assertEquals(2, final.results.size)
            assertEquals(false, final.isSearching)
            assertNull(final.error)
        }

    @Test
    fun failed_search_sets_error_state() =
        runTest(dispatcher) {
            fake.nextResult = Result.failure(SearchError.Network())
            viewModel.onIntent(SearchIntent.QueryChanged("abc"))
            advanceUntilIdle()
            val final = viewModel.state.value
            assertTrue(final.error is SearchError.Network)
            assertEquals(false, final.isSearching)
        }

    @Test
    fun retry_requested_re_runs_search_with_current_query() =
        runTest(dispatcher) {
            fake.nextResult = Result.failure(SearchError.Network())
            viewModel.onIntent(SearchIntent.QueryChanged("abc"))
            advanceUntilIdle()
            assertEquals(1, fake.callCount)
            fake.nextResult = Result.success(listOf(userFixture()))
            viewModel.onIntent(SearchIntent.RetryRequested)
            advanceUntilIdle()
            assertEquals(2, fake.callCount)
            assertEquals("abc", fake.lastQuery)
        }

    @Test
    fun query_cleared_resets_state() =
        runTest(dispatcher) {
            fake.nextResult = Result.success(listOf(userFixture()))
            viewModel.onIntent(SearchIntent.QueryChanged("abc"))
            advanceUntilIdle()
            viewModel.onIntent(SearchIntent.QueryCleared)
            advanceUntilIdle()
            val s = viewModel.state.value
            assertEquals("", s.query)
            assertTrue(s.results.isEmpty())
            assertNull(s.error)
        }

    @Test
    fun result_clicked_emits_open_result_effect_with_search_result() =
        runTest(dispatcher) {
            val user = userFixture(login = "torvalds")
            viewModel.effects.test {
                viewModel.onIntent(SearchIntent.ResultClicked(user))
                val effect = awaitItem()
                assertTrue(effect is SearchEffect.OpenResult)
                assertEquals(user, effect.result)
            }
        }
}
