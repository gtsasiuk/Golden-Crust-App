package com.goldencrust.app

import android.app.Application
import com.goldencrust.app.di.initKoin
import org.koin.android.ext.koin.androidContext

class GoldenCrustApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@GoldenCrustApplication)
        }
    }
}