

//................. last

package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.*
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.Helper.AppSessionHelper
import com.perfect.scoreconnect.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/*open class BaseActivity : AppCompatActivity() {

    companion object {
        const val TIMEOUT: Long = 30000 // 30sec
        const val PREF_NAME = "SessionPrefs"
        const val KEY_SESSION_TIMEOUT = "sessionTimedOut"
        const val KEY_LAST_TOUCH_TIME = "lastTouchTime"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var sessionDialog: AlertDialog? = null
    private var dialogDisplayed = false

    private val prefs by lazy {
        getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private val idleCheckRunnable = object : Runnable {
        override fun run() {
            if (isSessionTimedOut()) return

            val now = System.currentTimeMillis()
            val lastTouch = prefs.getLong(KEY_LAST_TOUCH_TIME, now)
            val elapsed = now - lastTouch

            Log.e("BaseActivity 1", "Idle check running. Elapsed: ${elapsed / 1000}s")

            if (elapsed >= TIMEOUT) {
                Log.e("BaseActivity 2", "1 min idle detected → Session timed out")
                setSessionTimedOut(true)
                showSessionTimeoutDialog()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("BaseActivity 3", "onCreate")

        registerReceiver(
            screenReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
            }
        )
    }

    override fun onResume() {
        super.onResume()
        Log.e("BaseActivity 4", "onResume")

        if (isSessionTimedOut()) {
            Log.e("BaseActivity 5", "Session already timed out → show dialog")
            showSessionTimeoutDialog()
            return
        }

        val now = System.currentTimeMillis()
        val lastTouch = prefs.getLong(KEY_LAST_TOUCH_TIME, now)
        val elapsed = now - lastTouch

        if (elapsed >= TIMEOUT) {
            Log.e("BaseActivity 6", "Returned after ${elapsed / 1000}s → show dialog")
            setSessionTimedOut(true)
            showSessionTimeoutDialog()
        } else {
            Log.e("BaseActivity 7", "Returned in time → reset idle timer")
            handler.postDelayed(idleCheckRunnable, 1000)
        }
    }

    override fun onPause() {
        super.onPause()
        Log.e("BaseActivity 8", "onPause → Save last interaction time")
        prefs.edit().putLong(KEY_LAST_TOUCH_TIME, System.currentTimeMillis()).apply()
        handler.removeCallbacks(idleCheckRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("BaseActivity 9", "onDestroy")
        handler.removeCallbacks(idleCheckRunnable)
        unregisterReceiver(screenReceiver)
        dismissSessionDialog()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!isSessionTimedOut()) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong(KEY_LAST_TOUCH_TIME, now).apply()
            Log.e("BaseActivity 10", "User touch → Updated last interaction: $now")
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun showSessionTimeoutDialog() {
        if (dialogDisplayed || !isActivityValid()) {
            Log.e("BaseActivity 11", "Dialog already showing or activity invalid")
            return
        }

        runOnUiThread {
            if (!isActivityValid()) return@runOnUiThread

            dialogDisplayed = true
            Log.e("BaseActivity 12", "Showing session timeout dialog")

            sessionDialog = AlertDialog.Builder(this)
                .setTitle("Session Timeout")
                .setMessage("You were inactive for 1 minute. Please login again.")
                .setCancelable(false)
                .setPositiveButton("OK") { _, _ ->
                    Log.e("BaseActivity 13", "User clicked OK")
                    dialogDisplayed = false
                    setSessionTimedOut(false)
                    logoutUser()
                }
                .create()

            sessionDialog?.show()
        }
    }

    private fun dismissSessionDialog() {
        sessionDialog?.let {
            if (it.isShowing) {
                it.dismiss()
                Log.e("BaseActivity 14", "Dialog dismissed")
            }
        }
        sessionDialog = null
        dialogDisplayed = false
    }

    private fun logoutUser() {
        val intent = Intent(this, SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        Log.e("BaseActivity 15", "Logged out → Navigated to Splash")
    }

    private fun isActivityValid(): Boolean {
        val valid = !(isFinishing || isDestroyed)
        Log.e("BaseActivity 16", "Activity valid: $valid")
        return valid
    }

    private fun setSessionTimedOut(value: Boolean) {
        prefs.edit().putBoolean(KEY_SESSION_TIMEOUT, value).apply()
        Log.e("BaseActivity 17", "Session timeout set: $value")
    }

    private fun isSessionTimedOut(): Boolean {
        val value = prefs.getBoolean(KEY_SESSION_TIMEOUT, false)
        Log.e("BaseActivity 18", "Session timeout checked: $value")
        return value
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.e("BaseActivity 19", "Screen event: ${intent?.action}")
        }
    }
}*/

//............


/*open class BaseActivity : AppCompatActivity() {

    companion object {
        const val TIMEOUT: Long = 30000 // 1 minute
        const val PREF_NAME = "SessionPrefs"
        const val KEY_LAST_TOUCH_TIME = "lastTouchTime"
        const val KEY_SESSION_TIMEOUT = "sessionTimedOut"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var dialogDisplayed = false

    private val prefs by lazy {
        getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private var lockTime: Long? = null
    private var unlockTime: Long? = null

    // Logs every second and checks timeout
    private val idleCheckRunnable = object : Runnable {
        override fun run() {
            if (isSessionTimedOut()) {
                Log.e("BaseActivity 1", "Idle check skipped → Session already timed out")
                return
            }

            val now = System.currentTimeMillis()
            val lastTouch = prefs.getLong(KEY_LAST_TOUCH_TIME, now)
            val elapsed = now - lastTouch

            Log.e("BaseActivity 2", "Idle check running. Elapsed: ${elapsed / 1000}s")

            if (elapsed >= TIMEOUT) {
                Log.e("BaseActivity 3", "Elapsed time exceeded → Showing session timeout dialog")
                setSessionTimedOut(true)
                showSessionTimeoutDialog()
            } else {
                handler.postDelayed(this, 1000) // Check again in 1 second
            }
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    lockTime = System.currentTimeMillis()
                    Log.e("BaseActivity 4", "Screen OFF → Lock time: $lockTime")
                    handler.removeCallbacks(idleCheckRunnable)
                }

                Intent.ACTION_SCREEN_ON -> {
                    unlockTime = System.currentTimeMillis()
                    Log.e("BaseActivity 5", "Screen ON → Unlock time: $unlockTime")
                    if (lockTime != null && unlockTime != null) {
                        val diff = unlockTime!! - lockTime!!
                        Log.e("BaseActivity 6", "Screen OFF duration: ${diff / 1000}s")
                        if (diff >= TIMEOUT) {
                            setSessionTimedOut(true)
                            showSessionTimeoutDialog()
                        }
                    }
                    resetIdleTimer()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("BaseActivity 7", "onCreate → Registering screen receiver")
        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        })
    }

    override fun onResume() {
        super.onResume()
        Log.e("BaseActivity 8", "onResume → Checking idle timeout")

        val now = System.currentTimeMillis()
        val lastTouch = prefs.getLong(KEY_LAST_TOUCH_TIME, now)
        val elapsed = now - lastTouch
        Log.e("BaseActivity 9", "Time since last touch: ${elapsed / 1000}s")

        if (isSessionTimedOut() || elapsed >= TIMEOUT) {
            Log.e("BaseActivity 10", "Timeout already occurred or detected on resume")
            setSessionTimedOut(true)
            showSessionTimeoutDialog()
        } else {
            Log.e("BaseActivity 11", "Resumed within time → Resetting idle timer")
            resetIdleTimer()
        }
    }

    override fun onPause() {
        super.onPause()
        Log.e("BaseActivity 12", "onPause → Saving last interaction time")
        prefs.edit().putLong(KEY_LAST_TOUCH_TIME, System.currentTimeMillis()).apply()
        handler.removeCallbacks(idleCheckRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("BaseActivity 13", "onDestroy → Cleanup")
        handler.removeCallbacks(idleCheckRunnable)
        unregisterReceiver(screenReceiver)
    }

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (!isSessionTimedOut()) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong(KEY_LAST_TOUCH_TIME, now).apply()
            Log.e("BaseActivity 14", "User touch → Updated lastTouchTime: $now")
            resetIdleTimer()
        } else {
            Log.e("BaseActivity 15", "Touch ignored → Session already timed out")
        }
        return super.dispatchTouchEvent(event)
    }

    private fun resetIdleTimer() {
        if (isSessionTimedOut() || dialogDisplayed) {
            Log.e("BaseActivity 16", "Idle timer not reset → Session timed out or dialog shown")
            return
        }
        Log.e("BaseActivity 17", "Idle timer reset → Starting 1s idle check loop")
        handler.removeCallbacks(idleCheckRunnable)
        handler.postDelayed(idleCheckRunnable, 1000)
    }

    private fun showSessionTimeoutDialog() {
        if (dialogDisplayed || isFinishing || isDestroyed) {
            Log.e("BaseActivity 18", "Cannot show dialog → Already shown or activity finishing")
            return
        }

        runOnUiThread {
            try {
                dialogDisplayed = true
                Log.e("BaseActivity 19", "Showing session timeout dialog")
                AlertDialog.Builder(this)
                    .setTitle("Session Timeout")
                    .setMessage("You were inactive for 1 minute. Please login again.")
                    .setCancelable(false)
                    .setPositiveButton("OK") { _, _ ->
                        Log.e("BaseActivity 20", "User acknowledged session timeout dialog")
                        dialogDisplayed = false
                        setSessionTimedOut(false)
                        logoutUser()
                    }
                    .show()
            } catch (e: Exception) {
                Log.e("BaseActivity 21", "Error showing dialog: ${e.message}")
            }
        }
    }

    private fun logoutUser() {
        Log.e("BaseActivity 22", "Logging out user → Navigating to SplashActivity")
        val intent = Intent(this, SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setSessionTimedOut(value: Boolean) {
        prefs.edit().putBoolean(KEY_SESSION_TIMEOUT, value).apply()
        Log.e("BaseActivity 23", "Session timeout flag set to: $value")
    }

    private fun isSessionTimedOut(): Boolean {
        val value = prefs.getBoolean(KEY_SESSION_TIMEOUT, false)
        Log.e("BaseActivity 24", "Session timeout flag checked: $value")
        return value
    }
}*/

//...............

/*open class BaseActivity : AppCompatActivity() {

    companion object {
        const val TIMEOUT: Long = 30000 // 1 minute
        const val PREF_NAME = "SessionPrefs"
        const val KEY_LAST_TOUCH_TIME = "lastTouchTime"
        const val KEY_SESSION_TIMEOUT = "sessionTimedOut"
    }

    private val handler = Handler(Looper.getMainLooper())
    private val idleRunnable = Runnable {
        Log.e("BaseActivity", "IdleRunnable executed → checking session timeout")
        if (!dialogDisplayed && !isSessionTimedOut()) {
            Log.e("BaseActivity", "No dialog shown yet & session not timed out → showing dialog")
            setSessionTimedOut(true)
            showSessionTimeoutDialog()
        }
    }

    private var lockTime: Long? = null
    private var unlockTime: Long? = null
    private var dialogDisplayed = false

    private val prefs by lazy {
        getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.e("BaseActivity", "Screen event received: ${intent?.action}")
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    lockTime = System.currentTimeMillis()
                    Log.e("BaseActivity", "Screen OFF at: $lockTime")
                    handler.removeCallbacks(idleRunnable)
                }

                Intent.ACTION_SCREEN_ON -> {
                    unlockTime = System.currentTimeMillis()
                    Log.e("BaseActivity", "Screen ON at: $unlockTime")
                    if (lockTime != null && unlockTime != null) {
                        val diff = unlockTime!! - lockTime!!
                        Log.e("BaseActivity", "Screen OFF duration: ${diff / 1000}s")
                        if (diff >= TIMEOUT) {
                            Log.e("BaseActivity", "Inactivity ≥ TIMEOUT → Session timed out")
                            setSessionTimedOut(true)
                            showSessionTimeoutDialog()
                        }
                    }
                    resetIdleTimer()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("BaseActivity", "onCreate → Registering screenReceiver")
        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        })
    }

    override fun onResume() {
        super.onResume()
        Log.e("BaseActivity", "onResume → Checking idle timeout")
        val now = System.currentTimeMillis()
        val lastTouch = prefs.getLong(KEY_LAST_TOUCH_TIME, now)
        val elapsed = now - lastTouch
        Log.e("BaseActivity", "Time since last touch: ${elapsed / 1000}s")

        if (isSessionTimedOut() || elapsed >= TIMEOUT) {
            Log.e("BaseActivity", "Timeout already occurred or detected on resume")
            setSessionTimedOut(true)
            showSessionTimeoutDialog()
        } else {
            Log.e("BaseActivity", "Resume within allowed time → Resetting idle timer")
            resetIdleTimer()
        }
    }

    override fun onPause() {
        super.onPause()
        Log.e("BaseActivity", "onPause → Saving last interaction time")
        handler.removeCallbacks(idleRunnable)
        prefs.edit().putLong(KEY_LAST_TOUCH_TIME, System.currentTimeMillis()).apply()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("BaseActivity", "onDestroy → Cleanup")
        handler.removeCallbacks(idleRunnable)
        unregisterReceiver(screenReceiver)
    }

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (!isSessionTimedOut()) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong(KEY_LAST_TOUCH_TIME, now).apply()
            Log.e("BaseActivity", "User touch detected → Updated lastTouchTime: $now")
            resetIdleTimer()
        } else {
            Log.e("BaseActivity", "Touch ignored → Session already timed out")
        }
        return super.dispatchTouchEvent(event)
    }

     fun resetIdleTimer() {
        if (isSessionTimedOut() || dialogDisplayed) {
            Log.e("BaseActivity", "Idle timer not reset → session timed out or dialog already shown")
            return
        }
        Log.e("BaseActivity", "Idle timer reset to $TIMEOUT ms")
        handler.removeCallbacks(idleRunnable)
        handler.postDelayed(idleRunnable, TIMEOUT)

    }

    private fun showSessionTimeoutDialog() {
        if (dialogDisplayed || isFinishing || isDestroyed) {
            Log.e("BaseActivity", "Cannot show dialog → already shown or activity finishing/destroyed")
            return
        }

        runOnUiThread {
            try {
                dialogDisplayed = true
                Log.e("BaseActivity", "Showing session timeout dialog now")
                AlertDialog.Builder(this)
                    .setTitle("Session Timeout")
                    .setMessage("You were inactive for 1 minute. Please login again.")
                    .setCancelable(false)
                    .setPositiveButton("OK") { _, _ ->
                        Log.e("BaseActivity", "User acknowledged dialog → logging out")
                        dialogDisplayed = false
                        setSessionTimedOut(false)
                        resetIdleTimer()
                        logoutUser()
                    }
                    .show()
            } catch (e: Exception) {
                Log.e("BaseActivity", "Error showing dialog: ${e.message}")
            }
        }
    }

    private fun logoutUser() {
        Log.e("BaseActivity", "Logging out user → Navigating to SplashActivity")
        val intent = Intent(this, SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setSessionTimedOut(value: Boolean) {
        prefs.edit().putBoolean(KEY_SESSION_TIMEOUT, value).apply()
        Log.e("BaseActivity", "Session timeout flag set to: $value")
    }

    private fun isSessionTimedOut(): Boolean {
        val value = prefs.getBoolean(KEY_SESSION_TIMEOUT, false)
        Log.e("BaseActivity", "Session timeout flag checked: $value")
        return value
    }
}*/

//.............new
open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
  //  private val sessionTimeout = 10 * 60 * 1000L // 10 minute
    private val sessionTimeout = 30 * 1000L // 30 seconds (half minute)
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
        handler?.removeCallbacks(runnable!!)
        handler?.postDelayed(runnable!!, sessionTimeout)
        AppSessionHelper.saveLastActiveTime(this)
    }

    private fun checkForTimeoutOnResume() {
        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActiveTime

        Log.e(TAG, "checkForTimeoutOnResume() → Idle for ${elapsed / 1000}s at ${getCurrentTimeStamp()}")

        if ((currentTime - lastActiveTime) > sessionTimeout) {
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

           handler?.removeCallbacks(runnable!!)
           isSessionTimedOut = true
           Log.e(TAG, "Session timed out at ${getCurrentTimeStamp()}")
           runOnUiThread {
               if (!isFinishing) {
                   val dialogView = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)
                   val dialogBuilder = AlertDialog.Builder(this)
                       .setView(dialogView)
                       .setCancelable(false)

                   sessionDialog = dialogBuilder.create()
                   sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

                   // Set actions
                   dialogView.findViewById<TextView>(R.id.submit).setOnClickListener {
                       sessionDialog?.dismiss()
                       sessionDialog = null

                       Log.e(TAG, "Dialog dismissed, navigating to Splash at ${getCurrentTimeStamp()}")
                       val intent = Intent(this, SplashActivity::class.java)
                       intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                       startActivity(intent)
                       finish()
                   }

                   sessionDialog?.show()
               }
           }
       }

    override fun onDestroy() {
        handler?.removeCallbacks(runnable!!)
        sessionDialog?.dismiss()
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
        super.onDestroy()
    }
    private fun getCurrentTimeStamp(): String {
        val sdf = SimpleDateFormat("HH:mm:ss a", Locale.getDefault())
        return sdf.format(Date())
    }
}




