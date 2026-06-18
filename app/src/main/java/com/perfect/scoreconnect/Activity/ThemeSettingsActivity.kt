package com.perfect.scoreconnect.Activity

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.CompoundButton
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.session.BaseActivity
import kotlinx.android.synthetic.main.activity_theme_settings.img_theme_back
import kotlinx.android.synthetic.main.activity_theme_settings.rl_main
import kotlinx.android.synthetic.main.activity_theme_settings.switch_dark_mode
import kotlinx.android.synthetic.main.activity_theme_settings.tv_theme_subtitle
import kotlinx.android.synthetic.main.activity_theme_settings.tv_theme_title

class ThemeSettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_theme_settings)
        applyThemeColors()
        switch_dark_mode.isChecked = ThemeManager.isDarkMode(this)
        img_theme_back.setOnClickListener { finish() }
        switch_dark_mode.setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
            ThemeManager.setDarkMode(this, checked)
            applyThemeColors()
        }
    }

    private fun applyThemeColors() {
        val colors = ThemeManager.resolve(this)
        rl_main.setBackgroundColor(ThemeManager.parseColor(colors.bgColor))
        tv_theme_title.setTextColor(ThemeManager.parseColor(colors.textPrimary))
        tv_theme_subtitle.setTextColor(ThemeManager.parseColor(colors.textSecondary))
        img_theme_back.setColorFilter(ThemeManager.parseColor(colors.textPrimary))
    }
}
