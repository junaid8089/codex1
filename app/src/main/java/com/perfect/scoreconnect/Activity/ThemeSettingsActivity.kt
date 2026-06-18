package com.perfect.scoreconnect.Activity

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.*
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.session.BaseActivity

class ThemeSettingsActivity : BaseActivity(), View.OnClickListener {

    private var isDark = false

    private lateinit var previewRoot: LinearLayout
    private lateinit var previewHeading: TextView
    private lateinit var previewSubtitle: TextView
    private lateinit var previewInputRow: LinearLayout
    private lateinit var previewButton: TextView
    private lateinit var previewPolicy: TextView
    private lateinit var btnLight: TextView
    private lateinit var btnDark: TextView
    private lateinit var btnApply: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_theme_settings)

        isDark = ThemeManager.isDarkMode(this)

        previewRoot     = findViewById(R.id.ll_preview)
        previewHeading  = findViewById(R.id.tv_preview_heading)
        previewSubtitle = findViewById(R.id.tv_preview_subtitle)
        previewInputRow = findViewById(R.id.ll_preview_input)
        previewButton   = findViewById(R.id.tv_preview_button)
        previewPolicy   = findViewById(R.id.tv_preview_policy)
        btnLight        = findViewById(R.id.btn_mode_light)
        btnDark         = findViewById(R.id.btn_mode_dark)
        btnApply        = findViewById(R.id.btn_apply_theme)

        findViewById<View>(R.id.img_theme_back).setOnClickListener(this)
        btnApply.setOnClickListener(this)
        btnLight.setOnClickListener { setMode(false) }
        btnDark.setOnClickListener  { setMode(true)  }

        refreshUI()
    }

    private fun setMode(dark: Boolean) {
        isDark = dark
        refreshUI()
    }

    private fun refreshUI() {
        val dp = resources.displayMetrics.density
        val bg     = if (isDark) "#0D1B2E" else "#EEF4F9"
        val btn    = if (isDark) "#5B9BD5" else "#1B3D6E"
        val inBg   = if (isDark) "#1E2D42" else "#FFFFFF"
        val txtP   = if (isDark) "#FFFFFF" else "#111111"
        val txtS   = if (isDark) "#AAAAAA" else "#666666"
        val border = if (isDark) "#444444" else "#CCCCCC"
        val active = if (isDark) "#5B9BD5" else "#1B3D6E"

        // Mode toggle button styles
        fun activeShape() = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 8f * dp
            setColor(Color.parseColor(active))
        }
        fun inactiveShape() = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 8f * dp
            setColor(Color.parseColor("#E0E0E0"))
        }

        btnLight.background = if (!isDark) activeShape() else inactiveShape()
        btnDark.background  = if (isDark)  activeShape() else inactiveShape()
        btnLight.setTextColor(if (!isDark) Color.WHITE else Color.parseColor("#555555"))
        btnDark.setTextColor(if (isDark)   Color.WHITE else Color.parseColor("#555555"))

        // Preview
        previewRoot.setBackgroundColor(Color.parseColor(bg))
        previewHeading.setTextColor(Color.parseColor(txtP))
        previewSubtitle.setTextColor(Color.parseColor(txtS))
        previewPolicy.setTextColor(Color.parseColor(txtS))

        val inputShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.parseColor(inBg))
            setStroke((1.5f * dp).toInt(), Color.parseColor(border))
        }
        previewInputRow.background = inputShape

        val btnShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(Color.parseColor(btn))
        }
        previewButton.background = btnShape

        val applyShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(Color.parseColor(btn))
        }
        btnApply.background = applyShape
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.img_theme_back -> finish()
            R.id.btn_apply_theme -> {
                ThemeManager.saveDarkMode(this, isDark)
                Toast.makeText(this, "Theme applied", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
