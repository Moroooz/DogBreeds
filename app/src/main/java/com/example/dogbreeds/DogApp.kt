package com.example.dogbreeds

import android.app.Application
import com.example.dogbreeds.di.AppDependencies

class DogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDependencies.init(this)
    }
}
