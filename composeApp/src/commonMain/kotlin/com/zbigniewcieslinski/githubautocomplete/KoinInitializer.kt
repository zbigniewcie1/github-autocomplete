package com.zbigniewcieslinski.githubautocomplete

import com.zbigniewcieslinski.githubautocomplete.di.appModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(additionalConfiguration: KoinAppDeclaration? = null): KoinApplication =
    startKoin {
        additionalConfiguration?.invoke(this)
        modules(appModule)
    }
