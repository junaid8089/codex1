package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.session.BaseActivity
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_faq.FAQ1
import kotlinx.android.synthetic.main.activity_faq.FAQ2
import kotlinx.android.synthetic.main.activity_faq.FAQ3
import kotlinx.android.synthetic.main.activity_faq.FAQ4
import kotlinx.android.synthetic.main.activity_faq.FAQ5
import kotlinx.android.synthetic.main.activity_faq.faq1
import kotlinx.android.synthetic.main.activity_faq.faq2
import kotlinx.android.synthetic.main.activity_faq.faq3
import kotlinx.android.synthetic.main.activity_faq.faq4
import kotlinx.android.synthetic.main.activity_faq.faq5
import kotlinx.android.synthetic.main.activity_faq.img1
import kotlinx.android.synthetic.main.activity_faq.img2
import kotlinx.android.synthetic.main.activity_faq.img3
import kotlinx.android.synthetic.main.activity_faq.img4
import kotlinx.android.synthetic.main.activity_faq.img5
import kotlinx.android.synthetic.main.activity_faq.imback

class FAQActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_faq)

        imback.setOnClickListener {
            val intent = Intent(this, MoreActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        setRegViews()
        applyTheme()
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        val c       = ThemeManager.resolve(this)
        val isDark  = c.isDark
        val dp      = resources.displayMetrics.density
        val bgColor   = ThemeManager.parseColor(if (isDark) "#0D1B2E" else "#FFFFFF")
        val cardBg    = ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain  = ThemeManager.parseColor(if (isDark) "#FFFFFF" else "#0F1B35")
        val textMuted = ThemeManager.parseColor(if (isDark) "#7A9AB8" else "#687483")
        val textQ     = ThemeManager.parseColor(if (isDark) "#E0E8F4" else "#3A3A3A")
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"

        // Root
        findViewById<View>(R.id.rl_main)?.setBackgroundColor(bgColor)
        findViewById<View>(R.id.faqHeroSection)?.setBackgroundColor(bgColor)

        // Toolbar — same styled shape as defaulters/demand list
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        findViewById<android.widget.LinearLayout>(R.id.topBarFaq)?.background = toolbarShape

        // Back button — same styled shape + tint as defaulters/demand list
        val btnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(android.graphics.Color.parseColor(btnBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
        }
        imback.background = btnShape
        imback.imageTintList = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        else null

        // Title lines
        findViewById<android.widget.TextView>(R.id.tvFaqLine1)?.setTextColor(textMain)
        findViewById<android.widget.TextView>(R.id.tvFaqLine2)?.setTextColor(textMain)

        // Section label
        findViewById<android.widget.TextView>(R.id.tvLoanMonitoring)?.setTextColor(textMain)

        // Cards background
        listOf(R.id.cardFaq1, R.id.cardFaq2, R.id.cardFaq3, R.id.cardFaq4, R.id.cardFaq5).forEach {
            findViewById<CardView>(it)?.setCardBackgroundColor(cardBg)
        }

        // Question text
        listOf(R.id.tvQ1, R.id.tvQ2, R.id.tvQ3, R.id.tvQ4, R.id.tvQ5).forEach {
            findViewById<android.widget.TextView>(it)?.setTextColor(textQ)
        }

        // Answer text
        listOf(R.id.faq1, R.id.faq2, R.id.faq3, R.id.faq4, R.id.faq5).forEach {
            findViewById<android.widget.TextView>(it)?.setTextColor(textMuted)
        }
    }

    private fun setRegViews() {
        FAQ1.setOnClickListener(this)
        FAQ2.setOnClickListener(this)
        FAQ3.setOnClickListener(this)
        FAQ4.setOnClickListener(this)
        FAQ5.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.FAQ1 -> {
                if (faq1.visibility == View.GONE) {
                    faq1.visibility = View.VISIBLE
                    faq2.visibility = View.GONE
                    faq3.visibility = View.GONE
                    faq4.visibility = View.GONE
                    faq5.visibility = View.GONE
                    img1.setImageResource(R.drawable.ic_arrow_down_white)
                    img2.setImageResource(R.drawable.ic_arrow_right_white)
                    img3.setImageResource(R.drawable.ic_arrow_right_white)
                    img4.setImageResource(R.drawable.ic_arrow_right_white)
                    img5.setImageResource(R.drawable.ic_arrow_right_white)
                } else {
                    faq1.visibility = View.GONE
                    img1.setImageResource(R.drawable.ic_arrow_right_white)
                }
            }
            R.id.FAQ2 -> {
                if (faq2.visibility == View.GONE) {
                    faq1.visibility = View.GONE
                    faq2.visibility = View.VISIBLE
                    faq3.visibility = View.GONE
                    faq4.visibility = View.GONE
                    faq5.visibility = View.GONE
                    img1.setImageResource(R.drawable.ic_arrow_right_white)
                    img2.setImageResource(R.drawable.ic_arrow_down_white)
                    img3.setImageResource(R.drawable.ic_arrow_right_white)
                    img4.setImageResource(R.drawable.ic_arrow_right_white)
                    img5.setImageResource(R.drawable.ic_arrow_right_white)
                } else {
                    faq2.visibility = View.GONE
                    img2.setImageResource(R.drawable.ic_arrow_right_white)
                }
            }
            R.id.FAQ3 -> {
                if (faq3.visibility == View.GONE) {
                    faq1.visibility = View.GONE
                    faq2.visibility = View.GONE
                    faq3.visibility = View.VISIBLE
                    faq4.visibility = View.GONE
                    faq5.visibility = View.GONE
                    img1.setImageResource(R.drawable.ic_arrow_right_white)
                    img2.setImageResource(R.drawable.ic_arrow_right_white)
                    img3.setImageResource(R.drawable.ic_arrow_down_white)
                    img4.setImageResource(R.drawable.ic_arrow_right_white)
                    img5.setImageResource(R.drawable.ic_arrow_right_white)
                } else {
                    faq3.visibility = View.GONE
                    img3.setImageResource(R.drawable.ic_arrow_right_white)
                }
            }
            R.id.FAQ4 -> {
                if (faq4.visibility == View.GONE) {
                    faq1.visibility = View.GONE
                    faq2.visibility = View.GONE
                    faq3.visibility = View.GONE
                    faq4.visibility = View.VISIBLE
                    faq5.visibility = View.GONE
                    img1.setImageResource(R.drawable.ic_arrow_right_white)
                    img2.setImageResource(R.drawable.ic_arrow_right_white)
                    img3.setImageResource(R.drawable.ic_arrow_right_white)
                    img4.setImageResource(R.drawable.ic_arrow_down_white)
                    img5.setImageResource(R.drawable.ic_arrow_right_white)
                } else {
                    faq4.visibility = View.GONE
                    img4.setImageResource(R.drawable.ic_arrow_right_white)
                }
            }
            R.id.FAQ5 -> {
                if (faq5.visibility == View.GONE) {
                    faq1.visibility = View.GONE
                    faq2.visibility = View.GONE
                    faq3.visibility = View.GONE
                    faq4.visibility = View.GONE
                    faq5.visibility = View.VISIBLE
                    img1.setImageResource(R.drawable.ic_arrow_right_white)
                    img2.setImageResource(R.drawable.ic_arrow_right_white)
                    img3.setImageResource(R.drawable.ic_arrow_right_white)
                    img4.setImageResource(R.drawable.ic_arrow_right_white)
                    img5.setImageResource(R.drawable.ic_arrow_down_white)
                } else {
                    faq5.visibility = View.GONE
                    img5.setImageResource(R.drawable.ic_arrow_right_white)
                }
            }
        }
    }
}
