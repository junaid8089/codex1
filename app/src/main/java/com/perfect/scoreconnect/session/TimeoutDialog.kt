package com.perfect.scoreconnect.session

import android.app.Activity
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R

object TimeoutDialog {

    private const val MESSAGE = "Your session has expired due to inactivity."

    fun show(activity: Activity) {
        if (activity.isFinishing || SessionManager.isTimeoutDialogShowing()) return

        SessionManager.setTimeoutDialogShowing(true)

        val dialog = BottomSheetDialog(activity, R.style.CompactBottomSheetDialog)
        dialog.setContentView(R.layout.dialog_session_expired)
        dialog.setCancelable(false)

        val rootView = dialog.findViewById<android.view.View>(R.id.session_expired_layout)!!
        val isDark = ThemeManager.isDarkMode(activity)
        PopupThemeHelper.applySessionTimeout(rootView, isDark)

        val btnQuit = dialog.findViewById<Button>(R.id.dialog_quit_button)!!
        btnQuit.setOnClickListener {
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
