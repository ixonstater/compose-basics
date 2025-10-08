package com.example.learningcompose

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LearningApplication : Application() {
    private var globalData: String = ""

    override fun onCreate() {
        super.onCreate()
        // Initialize global resources or third-party SDKs here
        globalData = "This is global data accessible throughout the app."
    }

    fun getGlobalData(): String {
        return globalData
    }

    fun setGlobalData(data: String) {
        this.globalData = data
    }
}