package com.zbigniewcieslinski.githubautocomplete.ui.repositoryDetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.ui.repositoryDetail.RepositoryDetailEffect
import com.zbigniewcieslinski.githubautocomplete.ui.repositoryDetail.RepositoryDetailIntent
import com.zbigniewcieslinski.githubautocomplete.ui.repositoryDetail.RepositoryDetailState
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

    fun load(owner: String, name: String) {
        val current = _state.value
        if (current.owner == owner && current.name == name && current.data != null) return
        _state.update { it.copy(owner = owner, name = name) }
        fetch()
    }

    fun onIntent(intent: RepositoryDetailIntent) {
        when (intent) {
            RepositoryDetailIntent.RetryRequested -> fetch()
            is RepositoryDetailIntent.OpenUrlClicked -> viewModelScope.launch {
                _effects.send(RepositoryDetailEffect.OpenUrl(intent.url))
            }
        }
    }

    private fun fetch() {
        val owner = _state.value.owner
        val name = _state.value.name
        if (owner.isBlank() || name.isBlank()) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getRepositoryDetails(owner, name)
                .onSuccess { details ->
                    _state.update { it.copy(data = details, isLoading = false, error = null) }
                }
                .onFailure { throwable ->
                    val mapped = throwable as? AutocompleteError
                        ?: AutocompleteError.Unknown(throwable.message)
                    _state.update { it.copy(isLoading = false, error = mapped) }
                }
        }
    }
}
