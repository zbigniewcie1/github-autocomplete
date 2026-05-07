package com.zbigniewcieslinski.githubautocomplete.presentation.di

import com.zbigniewcieslinski.githubautocomplete.domain.useCase.SearchGitHubUseCase
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.AutocompleteViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    singleOf(::SearchGitHubUseCase)
    viewModelOf(::AutocompleteViewModel)
}
