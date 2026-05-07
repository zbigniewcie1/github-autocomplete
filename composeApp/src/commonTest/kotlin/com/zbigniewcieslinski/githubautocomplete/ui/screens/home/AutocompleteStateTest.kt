package com.zbigniewcieslinski.githubautocomplete.ui.screens.home

import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.testing.userFixture
import com.zbigniewcieslinski.githubautocomplete.ui.screens.home.AutocompleteState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutocompleteStateTest {
    @Test
    fun showInitialHint_when_query_below_min_length() {
        val state = AutocompleteState(query = "ab")
        assertTrue(state.showInitialHint)
        assertFalse(state.showResults)
    }

    @Test
    fun showEmpty_when_results_empty_and_no_loading_or_error() {
        val state =
            AutocompleteState(query = "abc", isLoading = false, results = emptyList(), error = null)
        assertTrue(state.showEmpty)
        assertFalse(state.showInitialHint)
    }

    @Test
    fun showResults_when_results_present_and_no_loading_or_error() {
        val state = AutocompleteState(
            query = "abc",
            isLoading = false,
            results = listOf(userFixture()),
            error = null,
        )
        assertTrue(state.showResults)
        assertFalse(state.showEmpty)
    }

    @Test
    fun showError_when_error_present_and_not_loading() {
        val state = AutocompleteState(query = "abc", error = AutocompleteError.Network)
        assertTrue(state.showError)
        assertFalse(state.showResults)
    }

    @Test
    fun showError_false_when_loading_even_with_error() {
        val state =
            AutocompleteState(query = "abc", isLoading = true, error = AutocompleteError.Network)
        assertFalse(state.showError)
    }
}
