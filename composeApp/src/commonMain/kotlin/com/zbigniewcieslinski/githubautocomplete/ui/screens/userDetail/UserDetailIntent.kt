package com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail

sealed class UserDetailIntent {
    data object RetryRequested : UserDetailIntent()

    data class OpenUrlClicked(
        val url: String,
    ) : UserDetailIntent()
}

sealed class UserDetailEffect {
    data class OpenUrl(
        val url: String,
    ) : UserDetailEffect()
}
