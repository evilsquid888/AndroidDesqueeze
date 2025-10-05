package com.desqueeze

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DesqueezeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}