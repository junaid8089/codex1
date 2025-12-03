package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.*
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.Helper.AppSessionHelper
import com.perfect.scoreconnect.R
import java.text.SimpleDateFormat
import java.util.*

open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null

    private val sessionTimeout = 20000L   // 10 minutes
    // private val sessionTimeout = 20000L  // For testing

    private var sessionDialog: AlertDialog? = null

    companion object {
        var hasSessionTimedOut = false
        private const val TAG = "BaseActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "BaseActivity initialized")
        initializeSessionTimer()
        installGlobalTouchHook()
    }

    @SuppressLint("PrivateApi")
    private fun installGlobalTouchHook() {

        try {
            val windowCallback = window.callback

            window.callback = object : Window.Callback by windowCallback {
                override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
                    restartSessionTimer()
                    Log.d(TAG, "Touch anywhere (including dialogs) → Timer restarted")
                    return windowCallback.dispatchTouchEvent(event)
                }
            }

            Log.i(TAG, "Global touch hook installed successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to install global touch hook", e)
        }
    }


    override fun onPause() {
        super.onPause()
        handler?.removeCallbacks(runnable!!)
        AppSessionHelper.saveLastActiveTime(this)
        Log.d(TAG, "App moved to background → Timer paused & last active time stored")
    }

    override fun onResume() {
        super.onResume()

        Log.d(TAG, "App returned to foreground → Validating timeout...")

        if (hasSessionTimedOut) {
            Log.w(TAG, "Session already expired before resume → Showing popup")
            showSessionTimeoutPopup()
            return
        }

        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val elapsed = System.currentTimeMillis() - lastActiveTime

        Log.d(TAG, "Time inactive: ${elapsed / 1000}s (Timeout set: ${sessionTimeout / 1000}s)")

        if (elapsed >= sessionTimeout) {
            Log.e(TAG, "Timeout detected while app was in background")
            triggerSessionTimeout()
        } else {
            Log.d(TAG, "Session still valid → Restarting timer")
            Log.e(TAG, "Session still valid → Restarting timer")
            restartSessionTimer()
        }


    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        restartSessionTimer()
        Log.v(TAG, "User interaction detected → Timer refreshed")
        Log.e(TAG, "User interaction detected → Timer refreshed")
        return super.dispatchTouchEvent(ev)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        restartSessionTimer()
        Log.v(TAG, "UserInteraction callback triggered → Timer refreshed")
        Log.e(TAG, "UserInteraction callback triggered → Timer refreshed")
    }

    private fun initializeSessionTimer() {
        handler = Handler(Looper.getMainLooper())
        runnable = Runnable {
            Log.e(TAG, "No interaction detected within timeout limit → Triggering session timeout")
            triggerSessionTimeout()
        }
        Log.i(TAG, "Session timer system initialized")
    }

    fun restartSessionTimer() {
        if (hasSessionTimedOut) return

        handler?.removeCallbacks(runnable!!)
        handler?.postDelayed(runnable!!, sessionTimeout)

        Log.d(TAG, "⟳ Session timer restarted (New expiry at: ${futureTimeStamp(sessionTimeout)})")
    }

    private fun triggerSessionTimeout() {
        if (isFinishing || isDestroyed || hasSessionTimedOut) return

        hasSessionTimedOut = true
        handler?.removeCallbacks(runnable!!)

        Log.e(TAG, "🚨 SESSION EXPIRED at ${getCurrentTimeStamp()}")

        runOnUiThread { showSessionTimeoutPopup() }
    }

    @SuppressLint("InflateParams")
    private fun showSessionTimeoutPopup() {
        if (sessionDialog?.isShowing == true) {
            Log.w(TAG, "Popup already visible — ignoring request")
            return
        }

        val view = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)

        sessionDialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()

        sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        view.findViewById<TextView>(R.id.submit).setOnClickListener {
            sessionDialog?.dismiss()
            sessionDialog = null
            hasSessionTimedOut = false

            Log.i(TAG, "User acknowledged timeout → Restarting app")

            val intent = Intent(this, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        sessionDialog?.show()
        Log.w(TAG, "🚨 Session timeout popup displayed")
    }

    override fun onDestroy() {
        super.onDestroy()
        handler?.removeCallbacks(runnable!!)
        sessionDialog?.dismiss()
        Log.i(TAG, "BaseActivity destroyed → Timer cleared and dialog closed")
    }


    private fun getCurrentTimeStamp(): String =
        SimpleDateFormat("HH:mm:ss a", Locale.getDefault()).format(Date())

    private fun futureTimeStamp(delay: Long): String =
        SimpleDateFormat("HH:mm:ss a", Locale.getDefault()).format(Date(System.currentTimeMillis() + delay))
}


fun AlertDialog.trackUserInteraction(activity: BaseActivity) {
    this.setOnShowListener {
        val root = window?.decorView ?: return@setOnShowListener
        attachTouchListenerRecursive(root, activity)
    }
}

private fun attachTouchListenerRecursive(view: View, activity: BaseActivity) {
    // Detect touch
    view.setOnTouchListener { _, _ ->
        activity.restartSessionTimer()
        Log.d("BaseActivity", "Touch inside dialog → Timer refreshed")
        false
    }

    // Detect focus change (for EditText)
    view.setOnFocusChangeListener { _, hasFocus ->
        if (hasFocus) {
            Log.d("BaseActivity", "EditText or view focused → Timer refreshed")
            activity.restartSessionTimer()
        }
    }

    // Apply recursively to child views
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            attachTouchListenerRecursive(view.getChildAt(i), activity)
        }
    }
}
