package com.zbigniewcieslinski.githubautocomplete.domain.useCase

import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository

class GetRepositoryDetailsUseCase(
    private val repository: GitHubSearchRepository,
) {
    suspend operator fun invoke(
        owner: String,
        name: String,
    ): Result<RepositoryDetails> = repository.getRepositoryDetails(owner, name)
}
