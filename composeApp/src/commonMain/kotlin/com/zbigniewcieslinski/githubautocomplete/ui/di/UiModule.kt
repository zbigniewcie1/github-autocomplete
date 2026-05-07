package com.zbigniewcieslinski.githubautocomplete.ui.di

import com.zbigniewcieslinski.githubautocomplete.ui.screens.home.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailViewModel
import com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail.UserDetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    viewModelOf(::AutocompleteViewModel)
    viewModelOf(::UserDetailViewModel)
    viewModelOf(::RepositoryDetailViewModel)
}
