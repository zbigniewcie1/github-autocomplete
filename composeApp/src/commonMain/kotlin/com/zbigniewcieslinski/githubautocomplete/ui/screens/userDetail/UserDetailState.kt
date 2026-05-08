package com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail

import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails

data class UserDetailState(
    val username: String = "",
    val isLoading: Boolean = false,
    val data: UserDetails? = null,
    val error: SearchError? = null,
) {
    val showLoading: Boolean get() = isLoading && data == null
    val showError: Boolean get() = error != null && data == null
    val showContent: Boolean get() = data != null
}

sealed class UserDetailIntent {
    data object RetryRequested : UserDetailIntent()
    data class OpenUrlClicked(val url: String) : UserDetailIntent()
}

sealed class UserDetailEffect {
    data class OpenUrl(val url: String) : UserDetailEffect()
}
