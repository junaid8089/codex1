

//................. last

package com.perfect.scoreconnect.Activity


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
import com.perfect.scoreconnect.Helper.IdleUtil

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

/*open class BaseActivity : AppCompatActivity() {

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
}*/

//........just working

/*open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private val sessionTimeout = 10 * 1000L // 10 sec for test
    private val TAG = "BaseActivity"

    private var sessionDialog: AlertDialog? = null
    private var screenOffTime: Long = 0

    companion object {
        var hasSessionTimedOutOnce = false
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    screenOffTime = System.currentTimeMillis()
                    handler?.removeCallbacks(runnable ?: return)
                    Log.e(TAG, "Screen turned off at $screenOffTime")
                }

                Intent.ACTION_SCREEN_ON -> {
                    val now = System.currentTimeMillis()
                    val diff = now - screenOffTime
                    Log.e(TAG, "Screen turned on. Off duration: ${diff / 1000}s")
                    if (diff >= sessionTimeout) {
                        onSessionTimeout()
                    } else {
                        resetUserSession()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        })
        startUserSession()
        Log.e(TAG, "onCreate() at ${getCurrentTimeStamp()}")
    }

    override fun onResume() {
        super.onResume()
        Log.e(TAG, "onResume() at ${getCurrentTimeStamp()}")
        checkForTimeoutOnResume()

        if (hasSessionTimedOutOnce && sessionDialog == null) {
            showSessionTimeoutPopup()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!hasSessionTimedOutOnce) {
            resetUserSession()
            Log.e(TAG, "User interaction → reset timer at ${getCurrentTimeStamp()}")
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
        val elapsed = System.currentTimeMillis() - lastActiveTime
        Log.e(TAG, "checkForTimeoutOnResume() → Idle for ${elapsed / 1000}s")
        if (elapsed > sessionTimeout) {
            onSessionTimeout()
        }
    }

    private fun onSessionTimeout() {
        if (hasSessionTimedOutOnce || isFinishing || isDestroyed) {
            Log.e(TAG, "Session timeout skipped (already handled or activity invalid)")
            return
        }

        // Prevent false trigger if recently active
        val now = System.currentTimeMillis()
        val lastActive = AppSessionHelper.getLastActiveTime(this)
        if (now - lastActive < sessionTimeout) {
            Log.e(TAG, "False trigger ignored: user was recently active")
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

            hasSessionTimedOutOnce = false
            startUserSession()

            val intent = Intent(this, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            Log.e(TAG, "Navigated to Splash after session timeout at ${getCurrentTimeStamp()}")
        }

        sessionDialog?.show()
        Log.e(TAG, "Session timeout dialog shown.")
    }

    override fun onDestroy() {
        super.onDestroy()
        handler?.removeCallbacks(runnable ?: return)
        sessionDialog?.dismiss()
        unregisterReceiver(screenReceiver)
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
    }

    private fun getCurrentTimeStamp(): String {
        val sdf = SimpleDateFormat("HH:mm:ss a", Locale.getDefault())
        return sdf.format(Date())
    }
    override fun onPause() {
        super.onPause()
        AppSessionHelper.saveLastActiveTime(this)
        handler?.removeCallbacks(runnable ?: return)
        Log.e(TAG, "onPause() → saved time and stopped timer at ${getCurrentTimeStamp()}")
    }
}*/




open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
 //   private val sessionTimeout = 10 * 1000L // 10 seconds for testing
    private val sessionTimeout = 10 * 60 * 1000L // 10 minute
    private val TAG = "BaseActivity"

    private var sessionDialog: AlertDialog? = null

    companion object {
        // This flag indicates that the session has officially timed out.
        var hasSessionTimedOut = false
    }

    // Screen On/Off receiver remains useful for that specific scenario
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // No need to handle screen on/off separately if onResume/onPause logic is solid.
            // However, if you need specific logic for screen off, you can keep it.
            // For now, we rely on the robust onPause/onResume.
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // You can still register the receiver if you have specific needs for it.
        // registerReceiver(screenReceiver, ...)
        initializeSessionTimer()
    }

    // ----------------------------------------------------------------------------------
    //  CORE SESSION LOGIC
    // ----------------------------------------------------------------------------------

    /**
     * Called when the activity is no longer in the foreground.
     * This is the perfect place to stop the in-app timer and record the time.
     */
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause(): App is going to background or another activity.")
        // Stop the in-app inactivity timer.
        handler?.removeCallbacks(runnable ?: return)
        // Save the exact time we went into the background.
        AppSessionHelper.saveLastActiveTime(this)
    }

    /**
     * Called when the activity is coming to the foreground.
     * This is where we check if a timeout occurred while the app was in the background.
     */
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume(): App is coming to foreground.")

        // If the session has already timed out, just show the dialog and do nothing else.
        if (hasSessionTimedOut) {
            showSessionTimeoutPopup()
            return
        }

        // Calculate how long the app was in the background.
        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val elapsed = System.currentTimeMillis() - lastActiveTime

        Log.d(TAG, "Time elapsed since last active: ${elapsed / 1000} seconds")

        if (elapsed >= sessionTimeout) {
            // Timeout occurred while in the background.
            Log.d(TAG, "Session has timed out while in the background.")
            triggerSessionTimeout()
        } else {
            // Came back in time, so restart the in-app inactivity timer.
            Log.d(TAG, "Session is still valid. Restarting in-app timer.")
            resetUserSessionTimer()
        }
    }

    /**
     * Any user interaction should reset the in-app inactivity timer.
     */
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!hasSessionTimedOut) {
            resetUserSessionTimer()
        }
        return super.dispatchTouchEvent(ev)
    }

    // ----------------------------------------------------------------------------------
    //  HELPER METHODS
    // ----------------------------------------------------------------------------------

    /**
     * Sets up the handler and runnable for the first time.
     */
    private fun initializeSessionTimer() {
        handler = Handler(Looper.getMainLooper())
        runnable = Runnable {
            Log.d(TAG, "In-app inactivity timer fired.")
            triggerSessionTimeout()
        }
    }

    /**
     * Resets the in-app inactivity timer. This should be called on user interaction.
     * Note: This does NOT save the last active time.
     */
    private fun resetUserSessionTimer() {
        handler?.removeCallbacks(runnable ?: return)
        handler?.postDelayed(runnable!!, sessionTimeout)
    }

    /**
     * This is the single function to call when a timeout is detected.
     * It sets the flag and shows the popup.
     */
    private fun triggerSessionTimeout() {
        // Prevent this from running multiple times or if the activity is finishing.
        if (hasSessionTimedOut || isFinishing || isDestroyed) {
            return
        }

        Log.e(TAG, "SESSION TIMEOUT! at ${getCurrentTimeStamp()}")
        hasSessionTimedOut = true

        // Stop any pending timers.
        handler?.removeCallbacks(runnable ?: return)

        // Show the dialog on the main thread.
        runOnUiThread {
            showSessionTimeoutPopup()
        }
    }

    @SuppressLint("MissingInflatedId")
    private fun showSessionTimeoutPopup() {
        if (sessionDialog?.isShowing == true || isFinishing) {
            return // Don't show if another dialog is already up or activity is gone.
        }

        val dialogView = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)
        val dialogBuilder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)

        sessionDialog = dialogBuilder.create()
        sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.submit).setOnClickListener {
            sessionDialog?.dismiss()
            sessionDialog = null

            // Reset the state and restart the app
            hasSessionTimedOut = false
            val intent = Intent(this, SplashActivity::class.java) // Assuming you have a SplashActivity
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        sessionDialog?.show()
        Log.d(TAG, "Session timeout dialog shown.")
    }

    override fun onDestroy() {
        super.onDestroy()
        handler?.removeCallbacks(runnable ?: return)
        sessionDialog?.dismiss()
        // unregisterReceiver(screenReceiver)
    }

    private fun getCurrentTimeStamp(): String {
        return SimpleDateFormat("HH:mm:ss a", Locale.getDefault()).format(Date())
    }
}


