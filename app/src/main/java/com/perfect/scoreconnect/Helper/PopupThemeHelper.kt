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

    /** Normal input background for reminder fields — call wherever setBackgroundResource resets it. */
    fun reminderInputBg(isDark: Boolean, dp: Float) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 8f * dp
        setColor(Color.parseColor(if (isDark) "#1A2E45" else "#FFFFFF"))
        setStroke((1f * dp).toInt(), Color.parseColor(if (isDark) "#2A4060" else "#D8DEE9"))
    }

    /** Active/focused input background (calendar or time picker open). */
    fun reminderInputActiveBg(isDark: Boolean, dp: Float) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 8f * dp
        setColor(Color.parseColor(if (isDark) "#1B3A5C" else "#EEF2FF"))
        setStroke((1f * dp).toInt(), Color.parseColor("#3B5BDB"))
    }

    /**
     * Apply dark/light theme to reminder_setter.xml bottom sheet.
     * Call after setContentView / inflate, before show().
     */
    fun applyReminderSetter(rootView: View, isDark: Boolean) {
        val dp = rootView.resources.displayMetrics.density

        val sheetBg   = if (isDark) "#162233" else "#FFFFFF"
        val sectionBg = if (isDark) "#1A2E45" else "#F3F6FB"
        val inputBg   = if (isDark) "#1A2E45" else "#FFFFFF"
        val inputBdr  = if (isDark) "#2A4060" else "#D8DEE9"
        val chipBg    = if (isDark) "#1E3450" else "#EEF2FF"
        val chipBdr   = if (isDark) "#2A4060" else "#C7D0F8"
        val chipText  = if (isDark) "#FFFFFF" else "#1C2530"
        val timeValBg = if (isDark) "#1E3450" else "#F3F6FB"
        val timeValBdr= if (isDark) "#2A4060" else "#D8DEE9"
        val textMain  = if (isDark) "#FFFFFF" else "#1C2530"
        val textMuted = if (isDark) "#7A9AB8" else "#566272"
        val textHint  = if (isDark) "#4A6A8A" else "#98A2B1"
        val cancelBg  = if (isDark) "#1E3450" else "#F3F6FB"
        val cancelBdr = if (isDark) "#2A4060" else "#D8DEE9"
        val cancelTxt = if (isDark) "#C0CEDF" else "#111827"

        fun shapeFill(hex: String, radius: Float = 10f) = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius * dp
            setColor(Color.parseColor(hex))
        }
        fun shapeStroke(bgHex: String, bdrHex: String, radius: Float = 10f) = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius * dp
            setColor(Color.parseColor(bgHex))
            setStroke((1f * dp).toInt(), Color.parseColor(bdrHex))
        }

        // Root sheet background
        rootView.background = shapeFill(sheetBg, 16f)

        // Handle bar
        (rootView as? ViewGroup)?.getChildAt(0)
            ?.background = shapeFill(if (isDark) "#2E4460" else "#DEE2E6", 4f)

        // Recursively tint all plain TextViews (no backgrounds) to textMain
        tintLabels(rootView, Color.parseColor(textMain), Color.parseColor(textMuted))

        // Input fields: date, time, description
        val iconTint = if (isDark)
            android.content.res.ColorStateList.valueOf(Color.parseColor("#7A9AB8")) else null
        val inputDrawable = { shapeStroke(inputBg, inputBdr, 8f) }
        rootView.findViewById<EditText>(R.id.etdate)?.apply {
            background = inputDrawable()
            setTextColor(Color.parseColor(textMain))
            setHintTextColor(Color.parseColor(textHint))
            compoundDrawableTintList = iconTint
        }
        rootView.findViewById<EditText>(R.id.ettime)?.apply {
            background = inputDrawable()
            setTextColor(Color.parseColor(textMain))
            setHintTextColor(Color.parseColor(textHint))
            compoundDrawableTintList = iconTint
        }
        rootView.findViewById<EditText>(R.id.etdis)?.apply {
            background = inputDrawable()
            setTextColor(Color.parseColor(textMain))
            setHintTextColor(Color.parseColor(textHint))
        }

        // Calendar container background
        rootView.findViewById<LinearLayout>(R.id.ll_reminder_calendar)
            ?.background = shapeStroke(sectionBg, inputBdr, 12f)

        // Month / year chips
        rootView.findViewById<TextView>(R.id.tv_calendar_month)?.apply {
            background = shapeStroke(chipBg, chipBdr, 8f)
            setTextColor(Color.parseColor(chipText))
        }
        rootView.findViewById<TextView>(R.id.tv_calendar_year)?.apply {
            background = shapeStroke(chipBg, chipBdr, 8f)
            setTextColor(Color.parseColor(chipText))
        }

        // Calendar nav arrows
        rootView.findViewById<TextView>(R.id.tv_calendar_prev)
            ?.setTextColor(Color.parseColor(textMuted))
        rootView.findViewById<TextView>(R.id.tv_calendar_next)
            ?.setTextColor(Color.parseColor(textMuted))

        // Time picker container
        rootView.findViewById<LinearLayout>(R.id.ll_reminder_time_picker)
            ?.background = shapeStroke(sectionBg, inputBdr, 12f)

        // Time value boxes: hour, minute, ampm
        val timeValDrawable = { shapeStroke(timeValBg, timeValBdr, 6f) }
        rootView.findViewById<EditText>(R.id.tv_time_hour)?.apply {
            background = timeValDrawable()
            setTextColor(Color.parseColor(textMain))
        }
        rootView.findViewById<EditText>(R.id.tv_time_minute)?.apply {
            background = timeValDrawable()
            setTextColor(Color.parseColor(textMain))
        }
        rootView.findViewById<TextView>(R.id.tv_time_ampm)?.apply {
            background = timeValDrawable()
            setTextColor(Color.parseColor(textMain))
        }

        // Time up/down arrow buttons
        listOf(R.id.tv_hour_up, R.id.tv_hour_down,
               R.id.tv_minute_up, R.id.tv_minute_down,
               R.id.tv_ampm_up, R.id.tv_ampm_down).forEach { id ->
            rootView.findViewById<TextView>(id)
                ?.setTextColor(Color.parseColor(textMuted))
        }

        // Time picker Reset button
        rootView.findViewById<TextView>(R.id.tv_time_reset)
            ?.background = shapeStroke(cancelBg, cancelBdr, 8f)
        rootView.findViewById<TextView>(R.id.tv_time_reset)
            ?.setTextColor(Color.parseColor(cancelTxt))

        // Time picker OK button — always blue
        rootView.findViewById<TextView>(R.id.tv_time_ok)
            ?.background = shapeFill("#3B5BDB", 8f)

        // Cancel button
        rootView.findViewById<LinearLayout>(R.id.ll_cancel)?.apply {
            background = shapeStroke(cancelBg, cancelBdr, 12f)
            (getChildAt(0) as? TextView)?.setTextColor(Color.parseColor(cancelTxt))
        }

        // OK / Set Reminder button — always blue
        rootView.findViewById<LinearLayout>(R.id.ll_ok)
            ?.background = shapeFill("#3B5BDB", 12f)
    }

    /** Recursively tint TextViews that don't have a set background drawable (plain labels). */
    private fun tintLabels(view: View, primary: Int, muted: Int) {
        if (view is TextView && view.background == null) {
            view.setTextColor(primary)
        } else if (view is ViewGroup) {
            for (i in 0 until view.childCount) tintLabels(view.getChildAt(i), primary, muted)
        }
    }
}
