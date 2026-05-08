package com.zbigniewcieslinski.githubautocomplete

import android.app.Application
import org.koin.android.ext.koin.androidContext

class GitHubApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@GitHubApp)
        }
    }
}
