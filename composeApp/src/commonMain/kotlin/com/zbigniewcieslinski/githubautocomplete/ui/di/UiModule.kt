package com.zbigniewcieslinski.githubautocomplete.ui.di

import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetRepositoryDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.GetUserDetailsUseCase
import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.ui.screens.home.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailViewModel
import com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail.UserDetailViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    singleOf(::SearchGitHubUseCase)
    singleOf(::GetUserDetailsUseCase)
    singleOf(::GetRepositoryDetailsUseCase)
    viewModelOf(::AutocompleteViewModel)
    viewModelOf(::UserDetailViewModel)
    viewModelOf(::RepositoryDetailViewModel)
}
