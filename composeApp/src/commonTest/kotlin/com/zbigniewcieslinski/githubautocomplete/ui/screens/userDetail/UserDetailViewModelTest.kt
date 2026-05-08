package com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail

import app.cash.turbine.test
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.testing.FakeGitHubSearchRepository
import com.zbigniewcieslinski.githubautocomplete.testing.userDetailsFixture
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
class UserDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var fake: FakeGitHubSearchRepository
    private lateinit var useCase: GetUserDetailsUseCase
    private lateinit var viewModel: UserDetailViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        fake = FakeGitHubSearchRepository()
        useCase = GetUserDetailsUseCase(fake)
        viewModel = UserDetailViewModel(useCase)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_is_empty() =
        runTest(dispatcher) {
            val initial = viewModel.state.value
            assertEquals("", initial.username)
            assertEquals(false, initial.isLoading)
            assertNull(initial.data)
            assertNull(initial.error)
        }

    @Test
    fun load_with_blank_username_does_not_fetch() =
        runTest(dispatcher) {
            viewModel.load(username = "")
            advanceUntilIdle()
            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun load_success_populates_data_and_clears_loading() =
        runTest(dispatcher) {
            val details = userDetailsFixture(login = "torvalds")
            fake.nextUserDetails = Result.success(details)
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            val final = viewModel.state.value
            assertEquals(details, final.data)
            assertEquals(false, final.isLoading)
            assertNull(final.error)
        }

    @Test
    fun load_failure_with_search_error_sets_error_state() =
        runTest(dispatcher) {
            fake.nextUserDetails = Result.failure(SearchError.RateLimit())
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            val final = viewModel.state.value
            assertTrue(final.error is SearchError.RateLimit)
            assertEquals(false, final.isLoading)
            assertNull(final.data)
        }

    @Test
    fun load_failure_with_generic_throwable_maps_to_unknown_error() =
        runTest(dispatcher) {
            fake.nextUserDetails = Result.failure(IllegalStateException("boom"))
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            val error = viewModel.state.value.error
            assertTrue(error is SearchError.Unknown)
            assertEquals("boom", error.reason)
        }

    @Test
    fun load_with_same_username_after_success_skips_refetch() =
        runTest(dispatcher) {
            fake.nextUserDetails = Result.success(userDetailsFixture(login = "torvalds"))
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            fake.nextUserDetails = Result.failure(IllegalStateException("must not be called"))
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun retry_requested_re_runs_fetch_with_current_username() =
        runTest(dispatcher) {
            fake.nextUserDetails = Result.failure(SearchError.Network())
            viewModel.load(username = "torvalds")
            advanceUntilIdle()
            assertTrue(viewModel.state.value.error is SearchError.Network)
            val details = userDetailsFixture(login = "torvalds")
            fake.nextUserDetails = Result.success(details)
            viewModel.onIntent(UserDetailIntent.RetryRequested)
            advanceUntilIdle()
            assertEquals(details, viewModel.state.value.data)
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun open_url_clicked_emits_open_url_effect() =
        runTest(dispatcher) {
            viewModel.effects.test {
                viewModel.onIntent(UserDetailIntent.OpenUrlClicked("https://github.com/torvalds"))
                val effect = awaitItem()
                assertTrue(effect is UserDetailEffect.OpenUrl)
                assertEquals("https://github.com/torvalds", effect.url)
            }
        }
}
