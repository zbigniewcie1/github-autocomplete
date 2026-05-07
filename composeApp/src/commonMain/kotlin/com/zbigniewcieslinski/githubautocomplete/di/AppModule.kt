package com.zbigniewcieslinski.githubautocomplete.di

import com.zbigniewcieslinski.githubautocomplete.data.di.dataModule
import com.zbigniewcieslinski.githubautocomplete.presentation.di.presentationModule
import org.koin.dsl.module

val appModule = module {
    includes(
        dataModule,
        presentationModule,
    )
}
