package com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.AutocompleteError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.presentation.state.UserDetailEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.UserDetailIntent
import com.zbigniewcieslinski.githubautocomplete.presentation.state.UserDetailState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserDetailViewModel(
    private val getUserDetails: GetUserDetailsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(UserDetailState())
    val state: StateFlow<UserDetailState> = _state.asStateFlow()

    private val _effects = Channel<UserDetailEffect>(Channel.BUFFERED)
    val effects: Flow<UserDetailEffect> = _effects.receiveAsFlow()

    fun load(login: String) {
        if (_state.value.login == login && _state.value.data != null) return
        _state.update { it.copy(login = login) }
        fetch()
    }

    fun onIntent(intent: UserDetailIntent) {
        when (intent) {
            UserDetailIntent.RetryRequested -> fetch()
            is UserDetailIntent.OpenUrlClicked -> viewModelScope.launch {
                _effects.send(UserDetailEffect.OpenUrl(intent.url))
            }
        }
    }

    private fun fetch() {
        val login = _state.value.login
        if (login.isBlank()) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getUserDetails(login)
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
