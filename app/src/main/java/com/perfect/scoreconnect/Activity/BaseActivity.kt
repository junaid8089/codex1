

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
 //   private val sessionTimeout = 10 * 60 * 1000L // 10 minute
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
}*/

//...................


open class BaseActivity : AppCompatActivity() {
    private val sessionTimeout = 10 * 60 * 1000L // 10 minute
  //  private val sessionTimeout = 30 * 1000L // 30 seconds
    private val TAG = "BaseActivity"

    private var sessionHandler: Handler? = null
    private var sessionRunnable: Runnable? = null

    private var isSessionTimedOut = false
    private var hasSessionTimedOutOnce = false
    private var sessionDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e(TAG, "onCreate() at ${getCurrentTimeStamp()}")
    }

    override fun onResume() {
        super.onResume()
        Log.e(TAG, "onResume() at ${getCurrentTimeStamp()}")
        checkTimeoutFromBackground()
        startIdleTimer()
    }

    override fun onPause() {
        super.onPause()
        Log.e(TAG, "onPause() - Saving lastActiveTime")
        AppSessionHelper.saveLastActiveTime(this)
        stopIdleTimer()
    }

    override fun onDestroy() {
        Log.e(TAG, "onDestroy() at ${getCurrentTimeStamp()}")
        stopIdleTimer()
        sessionDialog?.dismiss()
        sessionDialog = null
        super.onDestroy()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (!isSessionTimedOut) {
            Log.e(TAG, "User touch - reset idle timer at ${getCurrentTimeStamp()}")
            resetIdleTimer()
            AppSessionHelper.saveLastActiveTime(this)
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun checkTimeoutFromBackground() {
        val lastActive = AppSessionHelper.getLastActiveTime(this)
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActive

        Log.e(TAG, "Time since background = ${elapsed / 1000}s s at ${getCurrentTimeStamp()}")

        if (elapsed >= sessionTimeout) {
            onSessionTimeout()
        } else {
            isSessionTimedOut = false
            hasSessionTimedOutOnce = false
        }
    }

    private fun startIdleTimer() {
        sessionHandler = Handler(Looper.getMainLooper())
        sessionRunnable = Runnable {
            onSessionTimeout()
        }
        resetIdleTimer()
    }

    private fun resetIdleTimer() {
        sessionHandler?.removeCallbacks(sessionRunnable!!)
        sessionHandler?.postDelayed(sessionRunnable!!, sessionTimeout)
    }

    private fun stopIdleTimer() {
        sessionHandler?.removeCallbacksAndMessages(null)
        sessionHandler = null
        sessionRunnable = null
    }

    @SuppressLint("MissingInflatedId")
    private fun onSessionTimeout() {
        if (hasSessionTimedOutOnce || isFinishing || isDestroyed) {
            Log.e(TAG, "Skipping timeout → Already shown or activity gone")
            return
        }

        hasSessionTimedOutOnce = true
        isSessionTimedOut = true

        Log.e(TAG, "Session timed out at ${getCurrentTimeStamp()}")


        runOnUiThread {
            if (!isFinishing && !isDestroyed) {
                val view = LayoutInflater.from(this).inflate(R.layout.session_timeout, null)
                val dialog = AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(false)
                    .create()

                dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

                view.findViewById<TextView>(R.id.submit).setOnClickListener {
                    dialog.dismiss()
                    sessionDialog = null
                    Log.e(TAG, "Session dialog dismissed → Navigating to Splash")
                    val intent = Intent(this, SplashActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }

                sessionDialog = dialog
                sessionDialog?.show()
            }
        }
    }

    private fun getCurrentTimeStamp(): String {
        return SimpleDateFormat("HH:mm:ss a", Locale.getDefault()).format(Date())
    }
}






