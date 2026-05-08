package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.testing.userFixture
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchStateTest {
    @Test
    fun shouldShowTypingHint_when_query_below_min_length() {
        val state = SearchState(query = "ab")
        assertTrue(state.shouldShowTypingHint)
        assertFalse(state.shouldShowResults)
    }

    @Test
    fun shouldShowNoResultsMessage_when_results_empty_and_no_loading_or_error() {
        val state =
            SearchState(query = "abc", isSearching = false, results = emptyList(), error = null)
        assertTrue(state.shouldShowNoResultsMessage)
        assertFalse(state.shouldShowTypingHint)
    }

    @Test
    fun shouldShowResults_when_results_present_and_no_loading_or_error() {
        val state =
            SearchState(
                query = "abc",
                isSearching = false,
                results = listOf(userFixture()),
                error = null,
            )
        assertTrue(state.shouldShowResults)
        assertFalse(state.shouldShowNoResultsMessage)
    }

    @Test
    fun shouldShowError_when_error_present_and_not_loading() {
        val state = SearchState(query = "abc", error = SearchError.Network())
        assertTrue(state.shouldShowError)
        assertFalse(state.shouldShowResults)
    }

    @Test
    fun shouldShowError_false_when_loading_even_with_error() {
        val state =
            SearchState(query = "abc", isSearching = true, error = SearchError.Network())
        assertFalse(state.shouldShowError)
    }
}
