package com.zbigniewcieslinski.githubautocomplete.data.di

import com.zbigniewcieslinski.githubautocomplete.data.api.GitHubApiClient
import com.zbigniewcieslinski.githubautocomplete.data.repository.GitHubSearchRepositoryImpl
import com.zbigniewcieslinski.githubautocomplete.domain.repository.GitHubSearchRepository
import org.koin.dsl.module

val dataModule = module {
    single { GitHubApiClient() }
    single<GitHubSearchRepository> { GitHubSearchRepositoryImpl(get()) }
}
