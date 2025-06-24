

//................. last

package com.perfect.scoreconnect.Activity

import NetworkMonitor
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.*
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import com.perfect.scoreconnect.Helper.AppSessionHelper

import com.perfect.scoreconnect.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


//.............new
/*open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private val sessionTimeout = 10 * 1000L // 30 seconds
    private val TAG = "BaseActivity"

    private var isSessionTimedOut = false
    private var sessionDialog: AlertDialog? = null
    private var hasSessionTimedOutOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e(TAG, "onCreate() at ${getCurrentTimeStamp()}")
        checkForTimeoutOnResume()
        startUserSession()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!isSessionTimedOut) {
            Log.e(TAG, "User interaction detected. Resetting timer at ${getCurrentTimeStamp()}")
            resetUserSession()
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun startUserSession() {
        handler = Handler(Looper.getMainLooper())
        runnable = Runnable {
            onSessionTimeout()
        }
        resetUserSession()
    }

    private fun resetUserSession() {
        handler?.removeCallbacks(runnable ?: return)
        handler?.postDelayed(runnable!!, sessionTimeout)
        AppSessionHelper.saveLastActiveTime(this)
    }

    private fun checkForTimeoutOnResume() {
        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActiveTime

        Log.e(TAG, "checkForTimeoutOnResume() → Idle for ${elapsed / 1000}s at ${getCurrentTimeStamp()}")

        if (elapsed > sessionTimeout) {
            onSessionTimeout()
        }
    }

    @SuppressLint("MissingInflatedId")
    private fun onSessionTimeout() {
        if (hasSessionTimedOutOnce || isFinishing || isDestroyed) {
            Log.e(TAG, "Skipping duplicate or invalid session timeout call")
            return
        }

        hasSessionTimedOutOnce = true
        isSessionTimedOut = true

        handler?.removeCallbacks(runnable ?: return)
        Log.e(TAG, "Session timed out at ${getCurrentTimeStamp()}")

        runOnUiThread {
            if (!isFinishing) {
                val dialogView = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)
                val dialogBuilder = AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setCancelable(false)

                sessionDialog = dialogBuilder.create()
                sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

                dialogView.findViewById<TextView>(R.id.submit).setOnClickListener {
                    sessionDialog?.dismiss()
                    sessionDialog = null

                    Log.e(TAG, "Dialog dismissed, navigating to Splash at ${getCurrentTimeStamp()}")

                    // ✅ Reset timeout state
                    hasSessionTimedOutOnce = false
                    isSessionTimedOut = false
                    startUserSession() // ✅ Start new session timer

                    // Navigate to SplashActivity
                    val intent = Intent(this, SplashActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }

                sessionDialog?.show()
            }
        }
    }

    override fun onDestroy() {
        handler?.removeCallbacks(runnable ?: return)
        sessionDialog?.dismiss()
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
        super.onDestroy()
    }

    private fun getCurrentTimeStamp(): String {
        val sdf = SimpleDateFormat("HH:mm:ss a", Locale.getDefault())
        return sdf.format(Date())
    }
}*/

open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private val sessionTimeout = 10 * 60 * 1000L // 10 minute
   // private val sessionTimeout = 10 * 1000L // 10 seconds for test
    private val TAG = "BaseActivity"

    private var sessionDialog: AlertDialog? = null

    // Use companion object to persist across lifecycles
    companion object {
        var hasSessionTimedOutOnce = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e(TAG, "onCreate() at ${getCurrentTimeStamp()}")
        startUserSession()
    }

    override fun onResume() {
        super.onResume()
        Log.e(TAG, "onResume() at ${getCurrentTimeStamp()}")
        checkForTimeoutOnResume()

        // 🔁 Restore session popup if already timed out
        if (hasSessionTimedOutOnce && sessionDialog == null) {
            Log.e(TAG, "Restoring session popup")
            showSessionTimeoutPopup()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!hasSessionTimedOutOnce) {
            Log.e(TAG, "User interaction detected. Resetting timer at ${getCurrentTimeStamp()}")
            resetUserSession()
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun startUserSession() {
        handler = Handler(Looper.getMainLooper())
        runnable = Runnable {
            onSessionTimeout()
        }
        resetUserSession()
    }

    private fun resetUserSession() {
        handler?.removeCallbacks(runnable ?: return)
        handler?.postDelayed(runnable!!, sessionTimeout)
        AppSessionHelper.saveLastActiveTime(this)
    }

    private fun checkForTimeoutOnResume() {
        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActiveTime

        Log.e(TAG, "checkForTimeoutOnResume() → Idle for ${elapsed / 1000}s at ${getCurrentTimeStamp()}")

        if (elapsed > sessionTimeout) {
            onSessionTimeout()
        }
    }

    private fun onSessionTimeout() {
        if (hasSessionTimedOutOnce || isFinishing || isDestroyed) {
            Log.e(TAG, "Skipping duplicate or invalid session timeout call")
            return
        }

        hasSessionTimedOutOnce = true
        handler?.removeCallbacks(runnable ?: return)
        Log.e(TAG, "Session timed out at ${getCurrentTimeStamp()}")

        runOnUiThread {
            showSessionTimeoutPopup()
        }
    }

    @SuppressLint("MissingInflatedId")
    private fun showSessionTimeoutPopup() {
        if (sessionDialog != null || isFinishing || isDestroyed) return

        val dialogView = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)
        val dialogBuilder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)

        sessionDialog = dialogBuilder.create()
        sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.submit).setOnClickListener {
            sessionDialog?.dismiss()
            sessionDialog = null

            Log.e(TAG, "Dialog dismissed, navigating to Splash at ${getCurrentTimeStamp()}")

            // ✅ Reset timeout state
            hasSessionTimedOutOnce = false
            startUserSession()

            // Navigate to SplashActivity
            val intent = Intent(this, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        sessionDialog?.show()
    }

    override fun onDestroy() {
        handler?.removeCallbacks(runnable ?: return)
        sessionDialog?.dismiss()
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
        super.onDestroy()
    }

    private fun getCurrentTimeStamp(): String {
        val sdf = SimpleDateFormat("HH:mm:ss a", Locale.getDefault())
        return sdf.format(Date())
    }
}










