package com.continuum

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import com.continuum.di.appModule

class ContinuumApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin { androidContext(this@ContinuumApp); modules(appModule) }
    }
}
