package com.zbigniewcieslinski.githubautocomplete.data.di

import com.zbigniewcieslinski.githubautocomplete.data.repository.GitHubSearchRepositoryImpl
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository
import com.zbigniewcieslinski.githubautocomplete.network.GitHubApiClient
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule =
    module {
        single { GitHubApiClient() }
        singleOf(::GitHubSearchRepositoryImpl) { bind<GitHubSearchRepository>() }
    }
