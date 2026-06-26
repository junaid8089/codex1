package com.perfect.scoreconnect.Helper

import android.content.res.ColorStateList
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
import com.google.android.material.textfield.TextInputLayout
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

        // Bottom-sheet card — rounded top corners only
        rootView.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadii = floatArrayOf(
                20f * dp, 20f * dp,   // top-left
                20f * dp, 20f * dp,   // top-right
                0f, 0f,               // bottom-right
                0f, 0f                // bottom-left
            )
            setColor(Color.parseColor("#1A2535"))
        }
        // Drag handle
        rootView.findViewById<View>(R.id.viewDivider)
            ?.setBackgroundColor(Color.parseColor("#2A3650"))
        // Icon circle (logout_popup only)
        rootView.findViewById<LinearLayout>(R.id.ivIconWrapper)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#2A1515"))
                setStroke((1f * dp).toInt(), Color.parseColor("#4A2020"))
            }
        // Title
        rootView.findViewById<TextView>(R.id.tvDialogTitle)
            ?.setTextColor(Color.parseColor("#E8EDF5"))
        // Message
        rootView.findViewById<TextView>(R.id.tvDialogMessage)
            ?.setTextColor(Color.parseColor("#8E99A8"))
        // Cancel — quit_popup uses btn_No, logout_popup uses btnNo
        rootView.findViewById<Button>(R.id.btn_No)?.apply {
            setTextColor(Color.parseColor("#9AA3AE"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
        }
        rootView.findViewById<Button>(R.id.btnNo)?.apply {
            setTextColor(Color.parseColor("#9AA3AE"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
        }
    }

    /**
     * Apply dark/light theme to the session-expired bottom sheet.
     */
    fun applySessionTimeout(rootView: View, isDark: Boolean) {
        val dp = rootView.resources.displayMetrics.density

        // Bottom sheet background — top-only rounded corners
        rootView.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadii = floatArrayOf(
                20f * dp, 20f * dp,
                20f * dp, 20f * dp,
                0f, 0f,
                0f, 0f
            )
            setColor(if (isDark) Color.parseColor("#1A2535") else Color.WHITE)
        }

        // Drag handle
        rootView.findViewById<View>(R.id.viewDivider)
            ?.setBackgroundColor(Color.parseColor(if (isDark) "#2A3650" else "#E8ECF0"))

        // Icon circle
        rootView.findViewById<LinearLayout>(R.id.ivIconWrapper)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (isDark) Color.parseColor("#2A2010") else Color.parseColor("#FFF8E1"))
                setStroke((1f * dp).toInt(), Color.parseColor(if (isDark) "#5A4010" else "#FFE082"))
            }

        // Title
        rootView.findViewById<TextView>(R.id.dialog_title)
            ?.setTextColor(Color.parseColor(if (isDark) "#E8EDF5" else "#1F2933"))

        // Message
        rootView.findViewById<TextView>(R.id.dialog_message)
            ?.setTextColor(Color.parseColor(if (isDark) "#8E99A8" else "#7B8794"))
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

    /**
     * Apply dark/light theme to demand_filter_popup (Filter dialog).
     * Used in DemandListActivity and LoanListingActivity.
     */
    fun applyFilterPopup(rootView: View, isDark: Boolean) {
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // rl_main wrapper → first child is the card
        val card = (rootView as? ViewGroup)?.getChildAt(0) ?: rootView
        card.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 14f * dp
            setColor(Color.parseColor("#111D2E"))
        }

        val inputBg: () -> GradientDrawable = {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1E2D42"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2E3A4E"))
            }
        }
        val hintColor = ColorStateList.valueOf(Color.parseColor("#5A6A7A"))
        listOf(R.id.tv_demandCustName, R.id.tv_demandphone, R.id.tv_demandmodule).forEach { id ->
            rootView.findViewById<EditText>(id)?.let { et ->
                et.background = inputBg()
                et.setTextColor(Color.parseColor("#E8EDF5"))
                et.setHintTextColor(Color.parseColor("#5A6A7A"))
                // Compound drawable tints
                et.compoundDrawables.forEach { d -> d?.setTint(Color.parseColor("#5A6A7A")) }
                // TextInputLayout controls the floating hint — set it there too
                // TextInputEditText → FrameLayout (internal) → TextInputLayout
                (et.parent?.parent as? TextInputLayout)?.let { til ->
                    til.defaultHintTextColor = hintColor
                }
            }
        }
    }

    /**
     * Apply dark/light theme to defaulter_sort_popup and demand_sort_popup.
     * Used in LoanListingActivity and DemandListActivity.
     */
    fun applySortPopup(rootView: View, isDark: Boolean) {
        if (!isDark) return
        val dp = rootView.resources.displayMetrics.density

        // rl_main wrapper → first child is the card
        val card = (rootView as? ViewGroup)?.getChildAt(0) ?: rootView
        card.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 14f * dp
            setColor(Color.parseColor("#111D2E"))
        }

        // Asc/Desc toggle container
        rootView.findViewById<LinearLayout>(R.id.ll_sort_direction)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.parseColor("#1A2C3D"))
            }

        // Sort criteria card
        rootView.findViewById<LinearLayout>(R.id.ll_sort_criteria)?.let { criteria ->
            criteria.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#1A2C3D"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2A3650"))
            }
            // Theme each child: rows (LinearLayout) and dividers (View)
            for (i in 0 until criteria.childCount) {
                when (val child = criteria.getChildAt(i)) {
                    is LinearLayout -> {
                        // Row — find the label TextView and tint it
                        for (j in 0 until child.childCount) {
                            (child.getChildAt(j) as? TextView)
                                ?.setTextColor(Color.parseColor("#E8EDF5"))
                        }
                    }
                    is View -> {
                        // Divider line
                        child.setBackgroundColor(Color.parseColor("#2A3650"))
                    }
                }
            }
        }
    }
}
