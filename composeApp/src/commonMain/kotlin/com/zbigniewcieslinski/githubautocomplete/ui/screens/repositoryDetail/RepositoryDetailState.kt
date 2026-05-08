package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError

data class RepositoryDetailState(
    val owner: String = "",
    val name: String = "",
    val isLoading: Boolean = false,
    val data: RepositoryDetails? = null,
    val error: SearchError? = null,
) {
    val showLoading: Boolean get() = isLoading && data == null
    val showError: Boolean get() = error != null && data == null
    val showContent: Boolean get() = data != null
}
