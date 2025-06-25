package com.perfect.scoreconnect.Helper

import android.app.Activity
import android.app.ActivityManager
import android.app.Dialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Window
import android.widget.TextView
import com.perfect.scoreconnect.R

import java.util.*

object IdleUtil {

    private const val LOGOUT_TIME: Long = 10 * 1000L // 30 seconds
    private var lastUserInteractionTime = System.currentTimeMillis()
    private var isTimedOut = false

    private var activity: Activity? = null
    private var dialog: Dialog? = null

    fun startSession(context: Context, act: Activity) {
        lastUserInteractionTime = System.currentTimeMillis()
        isTimedOut = false
        activity = act
        Log.e("IdleUtil", "Session started at ${time()}")
    }

    fun resetTimer() {
        lastUserInteractionTime = System.currentTimeMillis()
        Log.e("IdleUtil", "Timer reset at ${time()}")
    }

    fun checkTimeoutOnResume() {
        val now = System.currentTimeMillis()
        val idleDuration = now - lastUserInteractionTime
        Log.e("IdleUtil", "Checking session resume: idle ${idleDuration / 1000}s")

        if (idleDuration > LOGOUT_TIME && !isTimedOut) {
            isTimedOut = true
            Log.e("IdleUtil", "Session timed out! Showing popup.")
            showTimeoutDialog()
        }
    }

    private fun showTimeoutDialog() {
        val act = activity ?: return
        if (dialog?.isShowing == true) return
        if (act.isFinishing || act.isDestroyed) {
            Log.e("IdleUtil", "Can't show dialog: activity is finishing or destroyed.")
            return
        }

        dialog = Dialog(act)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(R.layout.session_alert)

        dialog?.findViewById<TextView>(R.id.submit)?.setOnClickListener {
            dialog?.dismiss()
            dialog = null
            act.finishAffinity()
        }

        dialog?.show()
        Log.e("IdleUtil", "Session dialog shown at ${time()}")
    }

    fun clearSession() {
        dialog?.dismiss()
        dialog = null
        activity = null
        Log.e("IdleUtil", "Session cleared")
    }

    private fun time(): String {
        return java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
    }
}