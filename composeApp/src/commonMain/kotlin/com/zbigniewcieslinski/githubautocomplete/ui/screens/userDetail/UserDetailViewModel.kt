package com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail.UserDetailIntent.OpenUrlClicked
import com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail.UserDetailIntent.RetryRequested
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

    fun load(username: String) {
        val state = getState()
        if (state.username == username && state.data != null) return
        updateState { copy(username = username) }
        fetch()
    }

    fun onIntent(intent: UserDetailIntent) {
        when (intent) {
            is RetryRequested -> fetch()
            is OpenUrlClicked -> onOpenUrl(intent.url)
        }
    }

    private inline fun updateState(transform: UserDetailState.() -> UserDetailState) {
        _state.update(transform)
    }

    private fun getState(): UserDetailState = _state.value

    private fun onOpenUrl(url: String) {
        viewModelScope.launch {
            _effects.send(UserDetailEffect.OpenUrl(url))
        }
    }

    private fun fetch() {
        val username = getState().username
        if (username.isBlank()) return
        updateState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            getUserDetails(username)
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
