package com.zbigniewcieslinski.githubautocomplete

import android.app.Application
import org.koin.android.ext.koin.androidContext

class GitHubAutocompleteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@GitHubAutocompleteApplication)
        }
    }
}
