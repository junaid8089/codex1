package com.perfect.scoreconnect.Helper

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.R

object PopupThemeHelper {

    /**
     * Make the dialog window background transparent so rounded card corners don't bleed.
     * Call immediately after dialog.show() or dialog.setContentView().
     * Applies in both light AND dark mode.
     */
    fun transparentWindow(window: Window?) {
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    /**
     * Apply dark/light theme to quit_popup and logout_popup.
     * Pass window to also fix rounded-corner bleed (light + dark).
     */
    fun applyQuitLogout(rootView: View, isDark: Boolean, window: Window? = null) {
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // Card background
        rootView.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f * dp
            setColor(Color.parseColor("#1A2535"))
        }
        // Title
        rootView.findViewById<TextView>(R.id.tvDialogTitle)
            ?.setTextColor(Color.parseColor("#E8EDF5"))
        // Divider
        rootView.findViewById<View>(R.id.viewDivider)
            ?.setBackgroundColor(Color.parseColor("#2A3650"))
        // Message
        rootView.findViewById<TextView>(R.id.tvDialogMessage)
            ?.setTextColor(Color.parseColor("#8E99A8"))
        // Cancel — quit_popup uses btn_No, logout_popup uses btnNo
        rootView.findViewById<Button>(R.id.btn_No)
            ?.setTextColor(Color.parseColor("#9AA3AE"))
        rootView.findViewById<Button>(R.id.btnNo)
            ?.setTextColor(Color.parseColor("#9AA3AE"))
    }

    /**
     * Apply dark/light theme to reminder_popup.
     * Pass window to also fix rounded-corner bleed (light + dark).
     */
    fun applyReminder(rootView: View, isDark: Boolean, window: Window? = null) {
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // Card background
        rootView.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 14f * dp
            setColor(Color.parseColor("#1A2535"))
        }
        // Icon circle background
        rootView.findViewById<View>(R.id.bgIconCircle)
            ?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#0E2233"))
        }
        // Icon tint
        rootView.findViewById<ImageView>(R.id.ivDialogIcon)
            ?.setColorFilter(Color.parseColor("#6EC6F5"))
        // Title
        rootView.findViewById<TextView>(R.id.tvDialogTitle)
            ?.setTextColor(Color.parseColor("#E8EDF5"))
        // Divider
        rootView.findViewById<View>(R.id.viewDivider)
            ?.setBackgroundColor(Color.parseColor("#2A3650"))
        // Subtitle
        rootView.findViewById<TextView>(R.id.tvDialogSubtitle)
            ?.setTextColor(Color.parseColor("#8E99A8"))
        // Input fields
        val inputBg: () -> GradientDrawable = {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
        }
        rootView.findViewById<EditText>(R.id.etdate)?.let {
            it.background = inputBg()
            it.setTextColor(Color.parseColor("#E8EDF5"))
        }
        rootView.findViewById<EditText>(R.id.ettime)?.let {
            it.background = inputBg()
            it.setTextColor(Color.parseColor("#E8EDF5"))
        }
        rootView.findViewById<EditText>(R.id.etdis)?.let {
            it.background = inputBg()
            it.setTextColor(Color.parseColor("#E8EDF5"))
        }
        // Cancel button
        rootView.findViewById<LinearLayout>(R.id.ll_cancel)?.let { cancel ->
            cancel.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 12f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
            (cancel.getChildAt(0) as? TextView)
                ?.setTextColor(Color.parseColor("#8E99A8"))
        }
    }

    /**
     * Apply dark/light theme to searchuser_popup.
     * Pass window to fix rounded-corner bleed (light + dark).
     */
    fun applySelectUser(rootView: View, isDark: Boolean, window: Window? = null) {
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // rl_main is a RelativeLayout wrapper; the actual card is its first child LinearLayout
        val card = (rootView as? ViewGroup)?.getChildAt(0) ?: rootView
        card.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 14f * dp
            setColor(Color.parseColor("#111D2E"))
        }
        rootView.findViewById<View>(R.id.bgIconCircle)
            ?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#1A3A55"))
        }
        // Title already white in gradient header — no change needed
        // Search bar
        rootView.findViewById<View>(R.id.llsearch)?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f * dp
            setColor(Color.parseColor("#1A2C3D"))
            setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
        }
        rootView.findViewById<EditText>(R.id.etsearch)?.let {
            it.setTextColor(Color.parseColor("#E8EDF5"))
            it.setHintTextColor(Color.parseColor("#5A6A7A"))
        }
    }

    /**
     * Apply dark/light theme to todolist_popup (Assign Task dialog).
     */
    fun applyTodolistPopup(rootView: View, isDark: Boolean, window: Window? = null) {
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // rl_main is a RelativeLayout wrapper; the actual card is its first child LinearLayout
        val card = (rootView as? ViewGroup)?.getChildAt(0) ?: rootView
        card.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 14f * dp
            setColor(Color.parseColor("#111D2E"))
        }
        // User info card
        rootView.findViewById<View>(R.id.edt_txt_name)?.let { et ->
            (et.parent as? View)?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#0E2233"))
                setStroke((1f * dp).toInt(), Color.parseColor("#1A3A55"))
            }
            (et as? EditText)?.setTextColor(Color.parseColor("#D9EAF5"))
        }
        // Radio group container
        rootView.findViewById<View>(R.id.rvfiltertype)?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 8f * dp
            setColor(Color.parseColor("#1A2C3D"))
        }
        // Branch field
        rootView.findViewById<EditText>(R.id.edt_txt_branch)?.let {
            it.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
            it.setTextColor(Color.parseColor("#E8EDF5"))
            it.setHintTextColor(Color.parseColor("#5A6A7A"))
        }
        // Assignee field container
        rootView.findViewById<EditText>(R.id.edt_txt_assignedto)?.let { et ->
            (et.parent as? View)?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
            et.setTextColor(Color.parseColor("#E8EDF5"))
            et.setHintTextColor(Color.parseColor("#5A6A7A"))
        }
        // Cancel button
        rootView.findViewById<LinearLayout>(R.id.ll_cancel)?.let { cancel ->
            cancel.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
            (cancel.getChildAt(0) as? TextView)?.setTextColor(Color.parseColor("#8E99A8"))
        }
    }
}
