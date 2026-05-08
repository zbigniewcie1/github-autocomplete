package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.QueryChanged
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.QueryCleared
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.ResultClicked
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.RetryRequested
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.SearchClosed
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.SearchOpened
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchGitHub: SearchGitHubUseCase,
) : ViewModel() {
    companion object {
        private const val DEBOUNCE_MS = 300L
    }

    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects: Flow<SearchEffect> = _effects.receiveAsFlow()

    init {
        observeQuery()
    }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is QueryChanged -> onQueryChanged(intent.query)
            is QueryCleared -> onQueryChanged("")
            is RetryRequested -> onRetry()
            is SearchOpened -> openSearch()
            is SearchClosed -> closeSearch()
            is ResultClicked -> onResultClicked(intent.result)
        }
    }

    private inline fun updateState(transform: SearchState.() -> SearchState) {
        _state.update(transform)
    }

    private fun getState(): SearchState = _state.value

    private fun openSearch() {
        updateState { copy(isSearchOpen = true) }
    }

    private fun closeSearch() {
        updateState {
            copy(
                isSearchOpen = false,
                query = "",
                results = emptyList(),
                error = null,
            )
        }
    }

    private fun onQueryChanged(query: String) {
        updateState { copy(query = query, error = null) }
    }

    private fun onRetry() {
        val state = getState()
        viewModelScope.launch { performSearch(state.query) }
    }

    private fun onResultClicked(result: SearchResult) {
        viewModelScope.launch {
            _effects.send(SearchEffect.OpenResult(result))
        }
    }

    private fun observeQuery() {
        state
            .map { it.query }
            .distinctUntilChanged()
            .debounce(DEBOUNCE_MS)
            .flatMapLatest { query -> searchFlow(query) }
            .launchIn(viewModelScope)
    }

    private fun searchFlow(query: String): Flow<Unit> =
        flow {
            performSearch(query)
            emit(Unit)
        }

    private suspend fun performSearch(query: String) {
        if (query.length < SearchGitHubUseCase.MIN_QUERY_LENGTH) {
            updateState { copy(isSearching = false, results = emptyList(), error = null) }
            return
        }
        updateState { copy(isSearching = true, error = null) }
        searchGitHub(query)
            .onSuccess { results ->
                updateState { copy(results = results, isSearching = false, error = null) }
            }.onFailure { throwable ->
                val mapped = throwable as? SearchError ?: SearchError.Unknown(throwable.message)
                updateState { copy(isSearching = false, error = mapped) }
            }
    }
}
