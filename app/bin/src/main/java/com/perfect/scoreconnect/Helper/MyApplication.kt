package com.perfect.scoreconnect.Helper

import AppLifecycleObserver
import android.content.Context
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication
import com.perfect.scoreconnect.session.SessionManager

class MyApplication : MultiDexApplication() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        MultiDex.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        PreferenceHelper.init(this)
        lifecycleObserver = AppLifecycleObserver()
        registerActivityLifecycleCallbacks(lifecycleObserver)
        SessionManager.init(this, SESSION_TIMEOUT_MILLIS)
    }

    companion object {
        private const val SESSION_TIMEOUT_MILLIS = 5 * 60 * 1000L
//        private const val SESSION_TIMEOUT_MILLIS = 30 * 1000L

        lateinit var lifecycleObserver: AppLifecycleObserver

        fun getCurrentActivity() = lifecycleObserver.currentActivity

        fun isAppInForeground() = lifecycleObserver.isAppInForeground()
    }
}
