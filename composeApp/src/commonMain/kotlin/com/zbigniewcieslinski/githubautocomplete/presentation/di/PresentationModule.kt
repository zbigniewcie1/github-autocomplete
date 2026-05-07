package com.zbigniewcieslinski.githubautocomplete.presentation.di

import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.RepositoryDetailViewModel
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.UserDetailViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    singleOf(::SearchGitHubUseCase)
    singleOf(::GetUserDetailsUseCase)
    singleOf(::GetRepositoryDetailsUseCase)
    viewModelOf(::AutocompleteViewModel)
    viewModelOf(::UserDetailViewModel)
    viewModelOf(::RepositoryDetailViewModel)
}
