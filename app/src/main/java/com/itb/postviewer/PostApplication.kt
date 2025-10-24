package com.itb.postviewer

import android.app.Application
import com.itb.postviewer.di.appModule
import com.itb.postviewer.di.dataModule
import com.itb.postviewer.di.domainModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class PostApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            // Log Koin events to the console
            androidLogger()
            // Pass the Android context to Koin
            androidContext(this@PostApplication)
            // Load our modules
            modules(appModule, dataModule, domainModule)
        }
    }
}