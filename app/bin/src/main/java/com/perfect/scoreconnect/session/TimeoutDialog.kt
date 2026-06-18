package com.perfect.scoreconnect.session

import android.app.Activity
import android.content.DialogInterface
import android.graphics.Color
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.appcompat.app.AlertDialog
import com.perfect.scoreconnect.R

object TimeoutDialog {

    private const val MESSAGE = "Your session has expired due to inactivity."

    fun show(activity: Activity) {
        if (activity.isFinishing || SessionManager.isTimeoutDialogShowing()) return

        SessionManager.setTimeoutDialogShowing(true)

        val dialog = com.perfect.scoreconnect.session.SessionDialog(activity)
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_session_expired)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))

        val btnOk = dialog.findViewById<android.widget.LinearLayout>(R.id.dialog_quit_button)
        
        btnOk.setOnClickListener {
            dialog.dismiss()
            SessionManager.clearSessionAndExit(activity)
        }

        dialog.setOnDismissListener {
            SessionManager.setTimeoutDialogShowing(false)
        }

        dialog.setOnKeyListener { _, keyCode, event ->
            if (keyCode != KeyEvent.KEYCODE_BACK) {
                SessionManager.notifyUserInteraction(event)
            }
            keyCode == KeyEvent.KEYCODE_BACK
        }

        dialog.show()

        dialog.window?.decorView?.setOnTouchListener { _, event: MotionEvent ->
            SessionManager.notifyUserInteraction(event)
            false
        }
    }
}
