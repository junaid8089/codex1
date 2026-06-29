package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.session.BaseActivity
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_about_us.*

class AboutUsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_about_us)

        // Set progress values
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ProgressLoanStatus.setProgress(100, true)
            ProgressLoanHike.setProgress(80, true)
            ProgressDecreaseTime.setProgress(75, true)
            ProgressLoanGuaranteedCashFlow.setProgress(50, true)
        } else {
            ProgressLoanHike.progress = 80
            ProgressLoanStatus.progress = 100
            ProgressLoanGuaranteedCashFlow.progress = 50
            ProgressDecreaseTime.progress = 75
        }

        // Back arrow → MoreActivity
        imback.setOnClickListener {
            val intent = Intent(this, MoreActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        applyTheme()
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        val c      = ThemeManager.resolve(this)
        val isDark = c.isDark
        val dp     = resources.displayMetrics.density

        val bgColor   = ThemeManager.parseColor(if (isDark) "#0D1B2E" else "#EEF1F8")
        val cardBg    = ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain  = ThemeManager.parseColor(c.textPrimary)
        val textMuted = ThemeManager.parseColor(c.textSecondary)
        val sectionBg = ThemeManager.parseColor(if (isDark) "#111D2C" else "#FFFFFF")
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"

        // Root + hero background
        findViewById<View>(R.id.rl_main)?.setBackgroundColor(bgColor)
        findViewById<View>(R.id.aboutSection)?.setBackgroundColor(bgColor)

        // Toolbar — styled shape matching other screens
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        findViewById<android.widget.LinearLayout>(R.id.topBar)?.background = toolbarShape

        // Toolbar title
        findViewById<android.widget.TextView>(R.id.tvAboutTitle)?.setTextColor(textMain)

        // Back button — same shape + tint as other screens
        val btnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(android.graphics.Color.parseColor(btnBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
        }
        imback.background = btnShape
        imback.imageTintList = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null

        // Description card text colors
        findViewById<View>(R.id.leftContent)?.let { ll ->
            applyTextColors(ll, textMain, textMuted)
        }

        // Justified text — requires API 26+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            findViewById<android.widget.TextView>(R.id.tvAboutDesc)
                ?.justificationMode = android.text.Layout.JUSTIFICATION_MODE_INTER_WORD
        }

        // Description card background (leftContent sits inside an unnamed CardView)
        (findViewById<View>(R.id.leftContent)?.parent as? CardView)
            ?.setCardBackgroundColor(cardBg)

        // Objectives section background
        findViewById<View>(R.id.objectivesSection)?.setBackgroundColor(sectionBg)

        // Objectives header text
        findViewById<android.widget.TextView>(R.id.tvObjHeader)?.setTextColor(textMain)

        // Objective cards (all 4)
        listOf(R.id.cardHike, R.id.cardTracking, R.id.cardCashFlow, R.id.cardDecrease).forEach { id ->
            findViewById<CardView>(id)?.setCardBackgroundColor(cardBg)
        }

        // Objective title text colors
        listOf(R.id.tvHike, R.id.tvTracking, R.id.tvCashFlow, R.id.tvDecrease).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(textMain)
        }
    }

    /** Recursively tint all TextViews in a ViewGroup */
    private fun applyTextColors(view: View, primary: Int, secondary: Int) {
        if (view is android.widget.TextView) {
            view.setTextColor(primary)
        } else if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                applyTextColors(view.getChildAt(i), primary, secondary)
            }
        }
    }
}
