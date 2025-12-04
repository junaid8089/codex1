package com.perfect.scoreconnect.Helper

import AppLifecycleObserver
import android.content.Context
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication

class MyApplication : MultiDexApplication() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        MultiDex.install(this)

    }

    companion object {
        lateinit var lifecycleObserver: AppLifecycleObserver

        fun getCurrentActivity() = lifecycleObserver.currentActivity  // ✅ Get current activity

        fun isAppInForeground() = lifecycleObserver.isAppInForeground()  // ✅ Check if app is open
    }

    override fun onCreate() {
        super.onCreate()
        PreferenceHelper.init(this)
        lifecycleObserver = AppLifecycleObserver()
        registerActivityLifecycleCallbacks(lifecycleObserver)
    }
}