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
        val c = ThemeManager.resolve(this)
        val isDark = c.isDark

        val bgColor      = ThemeManager.parseColor(if (isDark) "#0D1B2E" else "#EEF1F8")
        val cardBg       = ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val cardBorder   = ThemeManager.parseColor(if (isDark) "#1E3248" else "#FFFFFF")
        val textMain     = ThemeManager.parseColor(c.textPrimary)
        val textMuted    = ThemeManager.parseColor(c.textSecondary)
        val sectionBg    = ThemeManager.parseColor(if (isDark) "#111D2C" else "#FFFFFF")

        // Root background
        findViewById<View>(R.id.rl_main)?.setBackgroundColor(bgColor)

        // Top bar
        findViewById<View>(R.id.topBar)?.setBackgroundColor(bgColor)

        // About section background
        findViewById<View>(R.id.aboutSection)?.setBackgroundColor(bgColor)

        // About text colors
        findViewById<View>(R.id.leftContent)?.let { ll ->
            applyTextColors(ll, textMain, textMuted)
        }

        // Objectives section background
//        findViewById<View>(R.id.objectivesSection)?.setBackgroundColor(sectionBg)

        // Objective cards
        listOf(R.id.cardTracking, R.id.cardCashFlow, R.id.cardDecrease).forEach { cardId ->
            findViewById<CardView>(cardId)?.setCardBackgroundColor(cardBg)
        }

        // Objective title text colors
//        listOf(R.id.tvHike, R.id.tvTracking, R.id.tvCashFlow, R.id.tvDecrease).forEach { tvId ->
//            findViewById<android.widget.TextView>(tvId)?.setTextColor(textMain)
//        }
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
