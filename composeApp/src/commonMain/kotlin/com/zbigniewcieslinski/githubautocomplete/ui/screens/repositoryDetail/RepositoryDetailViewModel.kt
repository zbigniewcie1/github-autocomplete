package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailIntent.OpenUrlClicked
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailIntent.RetryRequested
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RepositoryDetailViewModel(
    private val getRepositoryDetails: GetRepositoryDetailsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(RepositoryDetailState())
    val state: StateFlow<RepositoryDetailState> = _state.asStateFlow()

    private val _effects = Channel<RepositoryDetailEffect>(Channel.BUFFERED)
    val effects: Flow<RepositoryDetailEffect> = _effects.receiveAsFlow()

    fun load(
        owner: String,
        name: String,
    ) {
        val state = getState()
        if (state.owner == owner && state.name == name && state.data != null) return
        updateState { copy(owner = owner, name = name) }
        fetch()
    }

    fun onIntent(intent: RepositoryDetailIntent) {
        when (intent) {
            is RetryRequested -> fetch()
            is OpenUrlClicked -> onOpenUrl(intent.url)
        }
    }

    private inline fun updateState(transform: RepositoryDetailState.() -> RepositoryDetailState) {
        _state.update(transform)
    }

    private fun getState(): RepositoryDetailState = _state.value

    private fun onOpenUrl(url: String) {
        viewModelScope.launch {
            _effects.send(RepositoryDetailEffect.OpenUrl(url))
        }
    }

    private fun fetch() {
        val state = getState()
        if (state.owner.isBlank() || state.name.isBlank()) return
        updateState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getRepositoryDetails(state.owner, state.name)
                .onSuccess { details ->
                    updateState { copy(data = details, isLoading = false, error = null) }
                }.onFailure { throwable ->
                    val mapped =
                        throwable as? SearchError
                            ?: SearchError.Unknown(throwable.message)
                    updateState { copy(isLoading = false, error = mapped) }
                }
        }
    }
}
