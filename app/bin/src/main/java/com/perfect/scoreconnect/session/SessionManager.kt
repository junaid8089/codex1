package com.perfect.scoreconnect.session

import android.app.Activity
import android.app.Application
import android.app.Dialog
import com.perfect.scoreconnect.session.SessionDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Window
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.PreferenceHelper
import java.lang.ref.WeakReference
import java.util.Collections

object SessionManager : Application.ActivityLifecycleCallbacks {
    val TAG: String = "SessionManager"

//    private const val DEFAULT_TIMEOUT_MILLIS = 1 * 60 * 1000L
    private const val DEFAULT_TIMEOUT_MILLIS = 20 * 1000L

    private val mainHandler = Handler(Looper.getMainLooper())
    private val activities = Collections.synchronizedSet(mutableSetOf<Activity>())

    private var appContext: Application? = null
    private var currentActivityRef: WeakReference<Activity>? = null
    private var timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS
    private var foregroundActivityCount = 0
    private var backgroundStartedAtMillis = 0L
    private var pendingTimeoutOnResume = false
    private var initialized = false
    private var timerRunning = false
    private var timeoutDialogShowing = false
    private var sessionExpired = false

    private val timeoutRunnable = Runnable {
        handleTimeout()
    }

    fun init(application: Application, timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS) {
        if (initialized) return

        initialized = true
        appContext = application
        this.timeoutMillis = timeoutMillis
        application.registerActivityLifecycleCallbacks(this)
    }

    fun configureTimeout(timeoutMillis: Long) {
        require(timeoutMillis > 0L) { "Timeout duration must be greater than zero." }
        this.timeoutMillis = timeoutMillis
        resetTimer()
    }

    fun resetTimer() {
        Log.d(TAG,"0000025000   resetTimer")
        if (!initialized || sessionExpired || foregroundActivityCount <= 0) return

        timerRunning = true
        mainHandler.removeCallbacks(timeoutRunnable)
        mainHandler.postDelayed(timeoutRunnable, timeoutMillis)
    }

    fun notifyUserInteraction() {
        Log.d(TAG,"0000025000   notifyUserInteraction")
        resetTimer()
    }

    fun notifyUserInteraction(event: MotionEvent?) {
        Log.d(TAG,"0000025000   notifyUserInteraction")
        if (event != null) resetTimer()
    }

    fun notifyUserInteraction(event: KeyEvent?) {
        Log.d(TAG,"0000025000   notifyUserInteraction")
        if (event != null) resetTimer()
    }

    fun isTimeoutDialogShowing(): Boolean = timeoutDialogShowing

    fun setTimeoutDialogShowing(showing: Boolean) {
        timeoutDialogShowing = showing
    }

    fun expireSessionNow() {
        handleTimeout()
    }

    fun trackDialog(dialog: Dialog) {
        Log.d(TAG,"0000025000   trackDialog")
        trackWindow(dialog.window)
    }

    fun trackWindow(window: Window?) {
        if (window == null) return

        val callback = window.callback
        if (callback is SessionWindowCallback) return
        window.callback = SessionWindowCallback(callback)
    }

    fun clearSessionAndExit(activity: Activity) {
        Log.d(TAG,"0000025000   clearSessionAndExit")
        stopTimer()
        sessionExpired = true
        timeoutDialogShowing = false

        activity.finishAffinity()
        android.os.Process.killProcess(android.os.Process.myPid())
        System.exit(0)

//        Config.dologoutchanges(activity.applicationContext)
//        PreferenceHelper.clear()
//
//        synchronized(activities) {
//            activities.toList().forEach { runningActivity ->
//                if (!runningActivity.isFinishing) {
//                    runningActivity.finish()
//                }
//            }
//        }
//
//        activity.finishAffinity()
//        Runtime.getRuntime().exit(0)
    }

    private fun handleTimeout() {
        Log.d(TAG,"0000025000   handleTimeout")
        if (sessionExpired || timeoutDialogShowing || foregroundActivityCount <= 0) return

        stopTimer()
        val activity = currentActivityRef?.get()
        if (activity == null || activity.isFinishing) return

        sessionExpired = true
        TimeoutDialog.show(activity)
    }

    private fun stopTimer() {
        timerRunning = false
        mainHandler.removeCallbacks(timeoutRunnable)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        activities.add(activity)
        installWindowCallback(activity)
    }

    override fun onActivityStarted(activity: Activity) {
        val wasInBackground = foregroundActivityCount == 0
        foregroundActivityCount++

        if (wasInBackground && backgroundStartedAtMillis > 0L && !sessionExpired) {
            val backgroundDuration = System.currentTimeMillis() - backgroundStartedAtMillis
            pendingTimeoutOnResume = backgroundDuration >= timeoutMillis
        }
        backgroundStartedAtMillis = 0L
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivityRef = WeakReference(activity)
        installWindowCallback(activity)
        if (pendingTimeoutOnResume) {
            pendingTimeoutOnResume = false
            handleTimeout()
        } else if (!sessionExpired) {
            resetTimer()
        }
    }

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) {
        foregroundActivityCount = (foregroundActivityCount - 1).coerceAtLeast(0)
        if (foregroundActivityCount == 0) {
            backgroundStartedAtMillis = System.currentTimeMillis()
            stopTimer()
        }
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        activities.remove(activity)
        if (currentActivityRef?.get() == activity) {
            currentActivityRef = null
        }
    }

    private fun installWindowCallback(activity: Activity) {
        trackWindow(activity.window)
    }
}
