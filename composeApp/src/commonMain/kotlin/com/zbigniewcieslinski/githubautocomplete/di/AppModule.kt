package com.zbigniewcieslinski.githubautocomplete.di

import com.zbigniewcieslinski.githubautocomplete.data.di.dataModule
import com.zbigniewcieslinski.githubautocomplete.ui.di.uiModule
import org.koin.dsl.module

val appModule = module {
    includes(
        dataModule,
        uiModule,
    )
}
