package com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteIntent
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteState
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
class AutocompleteViewModel(
    private val searchGitHub: SearchGitHubUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AutocompleteState())
    val state: StateFlow<AutocompleteState> = _state.asStateFlow()

    private val _effects = Channel<AutocompleteEffect>(Channel.BUFFERED)
    val effects: Flow<AutocompleteEffect> = _effects.receiveAsFlow()

    init { observeQuery() }

    fun onIntent(intent: AutocompleteIntent) {
        when (intent) {
            is AutocompleteIntent.QueryChanged -> onQueryChanged(intent.query)
            is AutocompleteIntent.QueryCleared -> onQueryChanged("")
            is AutocompleteIntent.RetryRequested -> onRetry()
            is AutocompleteIntent.SearchOpened -> _state.update { it.copy(isSearchActive = true) }
            is AutocompleteIntent.SearchClosed -> closeSearch()
            is AutocompleteIntent.ResultClicked -> viewModelScope.launch {
                closeSearch()
                _effects.send(AutocompleteEffect.OpenResult(intent.result))
            }
        }
    }

    private fun closeSearch() {
        _state.update {
            it.copy(
                isSearchActive = false,
                query = "",
                results = emptyList(),
                error = null,
            )
        }
    }

    private fun onQueryChanged(query: String) {
        _state.update { it.copy(query = query, error = null) }
    }

    private fun onRetry() {
        viewModelScope.launch { performSearch(_state.value.query) }
    }

    private fun observeQuery() {
        state.map { it.query }
            .distinctUntilChanged()
            .debounce(DEBOUNCE_MS)
            .flatMapLatest { query -> searchFlow(query) }
            .launchIn(viewModelScope)
    }

    private fun searchFlow(query: String): Flow<Unit> = flow {
        performSearch(query)
        emit(Unit)
    }

    private suspend fun performSearch(query: String) {
        if (query.length < SearchGitHubUseCase.MIN_QUERY_LENGTH) {
            _state.update { it.copy(isLoading = false, results = emptyList(), error = null) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        searchGitHub(query)
            .onSuccess { results ->
                _state.update { it.copy(results = results, isLoading = false, error = null) }
            }
            .onFailure { throwable ->
                val mapped = throwable as? AutocompleteError ?: AutocompleteError.Unknown(throwable.message)
                _state.update { it.copy(isLoading = false, error = mapped) }
            }
    }

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
