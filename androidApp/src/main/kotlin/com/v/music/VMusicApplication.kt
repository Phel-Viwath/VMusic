package com.v.music

import android.app.Application
import com.v.music.di.initKoin
import com.v.music.di.platformModule
import org.koin.android.ext.koin.androidContext

class VMusicApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@VMusicApplication)
            modules(platformModule())
        }
    }
}