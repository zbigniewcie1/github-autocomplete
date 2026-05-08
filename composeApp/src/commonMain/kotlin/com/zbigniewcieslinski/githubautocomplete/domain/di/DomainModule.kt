package com.zbigniewcieslinski.githubautocomplete.domain.di

import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule =
    module {
        singleOf(::SearchGitHubUseCase)
        singleOf(::GetUserDetailsUseCase)
        singleOf(::GetRepositoryDetailsUseCase)
    }
