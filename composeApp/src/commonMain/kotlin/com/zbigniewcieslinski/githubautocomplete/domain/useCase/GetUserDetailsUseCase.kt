package com.zbigniewcieslinski.githubautocomplete.domain.useCase

import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository

class GetUserDetailsUseCase(
    private val repository: GitHubSearchRepository,
) {
    suspend operator fun invoke(login: String): Result<UserDetails> =
        repository.getUserDetails(login)
}
