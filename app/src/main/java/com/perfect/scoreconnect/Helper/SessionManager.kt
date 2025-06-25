
package com.perfect.scoreconnect.Helper
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.TextView
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.R


object SessionManager {
    private const val TIMEOUT_MS = 10 * 1000L // Change to 10 * 60 * 1000L for production

    private var handler: Handler? = null
    private var timeoutRunnable: Runnable? = null
    private var lastUserInteractionTime = System.currentTimeMillis()

    var currentActivity: Activity? = null
    private var sessionDialog: AlertDialog? = null
    var hasTimedOut = false

    fun startSession(activity: Activity) {
        currentActivity = activity
        if (handler == null) {
            handler = Handler(Looper.getMainLooper())
        }

        if (timeoutRunnable == null) {
            timeoutRunnable = Runnable {
                if (!hasTimedOut) {
                    hasTimedOut = true
                    showSessionPopup()
                }
            }
        }

        resetTimer()
    }

    fun resetTimer() {
        if (hasTimedOut) return // Avoid resetting after timeout

        handler?.removeCallbacks(timeoutRunnable!!)
        handler?.postDelayed(timeoutRunnable!!, TIMEOUT_MS)
        lastUserInteractionTime = System.currentTimeMillis()
    }

    fun checkTimeoutOnResume() {
        val idleTime = System.currentTimeMillis() - lastUserInteractionTime
        if (idleTime > TIMEOUT_MS && !hasTimedOut) {
            hasTimedOut = true
            showSessionPopup()
        }
    }

    private fun showSessionPopup() {
        val activity = currentActivity ?: return

        if (sessionDialog?.isShowing == true || activity.isFinishing || activity.isDestroyed) return

        val dialogView = LayoutInflater.from(activity).inflate(R.layout.session_timeout, null)
        sessionDialog = AlertDialog.Builder(activity)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        sessionDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.submit).setOnClickListener {
            sessionDialog?.dismiss()
            sessionDialog = null
            hasTimedOut = false
            resetTimer()

            val intent = Intent(activity, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            activity.startActivity(intent)
        }

        sessionDialog?.show()
    }

    fun stopSession() {
        handler?.removeCallbacks(timeoutRunnable ?: return)
        sessionDialog?.dismiss()
        sessionDialog = null
        currentActivity = null
    }
}
