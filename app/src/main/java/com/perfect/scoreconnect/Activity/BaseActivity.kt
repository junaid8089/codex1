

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
import android.view.Window
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.Helper.AppSessionHelper
import com.perfect.scoreconnect.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


//.............new
open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private val sessionTimeout = 10 * 60 * 1000L // 10 minute
  //  private val sessionTimeout = 30 * 1000L // 30 seconds (half minute)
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
                      // finishAffinity()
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

//...................


/*open class BaseActivity : AppCompatActivity() {

    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private val sessionTimeout = 30 * 1000L // 30 seconds
    private val TAG = "BaseActivity"

    private var isSessionTimedOut = false
    private var hasSessionTimedOutOnce = false
    private var sessionDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Global touch hook (works inside dialogs too)
        window.callback = SessionTouchCallback(window.callback) {
            if (!isSessionTimedOut) {
                Log.e(TAG, "Global interaction detected. Resetting timer at ${getCurrentTimeStamp()}")
                resetUserSession()
            }
        }

        Log.e(TAG, "onCreate() at ${getCurrentTimeStamp()}")
        checkForTimeoutOnResume()
    }

    private fun checkForTimeoutOnResume() {
        val lastActiveTime = AppSessionHelper.getLastActiveTime(this)
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActiveTime

        Log.e(TAG, "checkForTimeoutOnResume() → Idle for ${elapsed / 1000}s at ${getCurrentTimeStamp()}")

        if (elapsed > sessionTimeout) {
            Log.e(TAG, "Session expired on resume. Showing timeout dialog.")
            onSessionTimeout()
        } else {
            Log.e(TAG, "Session still active. Starting session timer.")
            startUserSession()
        }
    }

    private fun startUserSession() {
        handler = Handler(Looper.getMainLooper())
        runnable = Runnable {
            onSessionTimeout()
        }
        resetUserSession()
    }

    private fun resetUserSession() {
        if (isSessionTimedOut) return
        handler?.removeCallbacks(runnable!!)
        handler?.postDelayed(runnable!!, sessionTimeout)
        AppSessionHelper.saveLastActiveTime(this)
    }

    private fun onSessionTimeout() {
        if (hasSessionTimedOutOnce || isFinishing || isDestroyed) {
            Log.e(TAG, "Skipping duplicate session timeout at ${getCurrentTimeStamp()}")
            return
        }

        hasSessionTimedOutOnce = true
        isSessionTimedOut = true
        handler?.removeCallbacks(runnable!!)
        Log.e(TAG, "Session timed out at ${getCurrentTimeStamp()}")

        runOnUiThread {
            if (!isFinishing && !isDestroyed) {
                sessionDialog = AlertDialog.Builder(this)
                    .setTitle("Session Timeout")
                    .setMessage("Your session has expired due to inactivity.")
                    .setCancelable(false)
                    .setPositiveButton("OK") { dialog, _ ->
                        dialog.dismiss()
                        sessionDialog = null
                        Log.e(TAG, "Dialog dismissed, navigating to Splash at ${getCurrentTimeStamp()}")
                        val intent = Intent(this, SplashActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                    .create()
                sessionDialog?.show()
            }
        }
    }

    override fun onDestroy() {
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
        handler?.removeCallbacks(runnable!!)
        sessionDialog?.dismiss()
        handler = null
        runnable = null
        super.onDestroy()
    }

    private fun getCurrentTimeStamp(): String {
        val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
        return sdf.format(Date())
    }

    class SessionTouchCallback(
        private val baseCallback: Window.Callback,
        private val onUserInteraction: () -> Unit
    ) : Window.Callback by baseCallback {

        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_DOWN) {
                onUserInteraction()
            }
            return baseCallback.dispatchTouchEvent(event)
        }
    }
}*/



