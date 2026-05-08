package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import app.cash.turbine.test
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.testing.FakeGitHubSearchRepository
import com.zbigniewcieslinski.githubautocomplete.testing.repositoryDetailsFixture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class RepositoryDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var fake: FakeGitHubSearchRepository
    private lateinit var useCase: GetRepositoryDetailsUseCase
    private lateinit var viewModel: RepositoryDetailViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        fake = FakeGitHubSearchRepository()
        useCase = GetRepositoryDetailsUseCase(fake)
        viewModel = RepositoryDetailViewModel(useCase)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_is_empty() =
        runTest(dispatcher) {
            val initial = viewModel.state.value
            assertEquals("", initial.owner)
            assertEquals("", initial.name)
            assertEquals(false, initial.isLoading)
            assertNull(initial.data)
            assertNull(initial.error)
        }

    @Test
    fun load_with_blank_owner_or_name_does_not_fetch() =
        runTest(dispatcher) {
            viewModel.load(owner = "", name = "")
            advanceUntilIdle()
            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun load_success_populates_data_and_clears_loading() =
        runTest(dispatcher) {
            val details = repositoryDetailsFixture(owner = "torvalds", name = "linux")
            fake.nextRepositoryDetails = Result.success(details)
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            val final = viewModel.state.value
            assertEquals(details, final.data)
            assertEquals(false, final.isLoading)
            assertNull(final.error)
        }

    @Test
    fun load_failure_with_search_error_sets_error_state() =
        runTest(dispatcher) {
            fake.nextRepositoryDetails = Result.failure(SearchError.Network())
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            val final = viewModel.state.value
            assertTrue(final.error is SearchError.Network)
            assertEquals(false, final.isLoading)
            assertNull(final.data)
        }

    @Test
    fun load_failure_with_generic_throwable_maps_to_unknown_error() =
        runTest(dispatcher) {
            fake.nextRepositoryDetails = Result.failure(IllegalStateException("boom"))
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            val error = viewModel.state.value.error
            assertTrue(error is SearchError.Unknown)
            assertEquals("boom", error.reason)
        }

    @Test
    fun load_with_same_owner_and_name_after_success_skips_refetch() =
        runTest(dispatcher) {
            fake.nextRepositoryDetails = Result.success(repositoryDetailsFixture())
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            fake.nextRepositoryDetails = Result.failure(IllegalStateException("must not be called"))
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun retry_requested_re_runs_fetch_with_current_owner_and_name() =
        runTest(dispatcher) {
            fake.nextRepositoryDetails = Result.failure(SearchError.Network())
            viewModel.load(owner = "torvalds", name = "linux")
            advanceUntilIdle()
            assertTrue(viewModel.state.value.error is SearchError.Network)
            val details = repositoryDetailsFixture(owner = "torvalds", name = "linux")
            fake.nextRepositoryDetails = Result.success(details)
            viewModel.onIntent(RepositoryDetailIntent.RetryRequested)
            advanceUntilIdle()
            assertEquals(details, viewModel.state.value.data)
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun open_url_clicked_emits_open_url_effect() =
        runTest(dispatcher) {
            viewModel.effects.test {
                viewModel.onIntent(RepositoryDetailIntent.OpenUrlClicked("https://github.com/torvalds/linux"))
                val effect = awaitItem()
                assertTrue(effect is RepositoryDetailEffect.OpenUrl)
                assertEquals("https://github.com/torvalds/linux", effect.url)
            }
        }
}
