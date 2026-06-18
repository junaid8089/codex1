package com.perfect.scoreconnect.Helper

import android.content.Context
import android.graphics.Color

object ThemeManager {
    private const val PREF_NAME = "scoreconnect_theme"
    private const val KEY_DARK_MODE = "dark_mode"

    data class ThemeColors(
        val isDark: Boolean,
        val bgColor: String,
        val textPrimary: String,
        val textSecondary: String,
        val inputBgColor: String,
        val inputTextColor: String,
        val inputHintColor: String,
        val buttonColor: String
    )

    fun resolve(context: Context): ThemeColors {
        return if (isDarkMode(context)) {
            ThemeColors(
                isDark = true,
                bgColor = "#0D1B2E",
                textPrimary = "#FFFFFF",
                textSecondary = "#9EB0C3",
                inputBgColor = "#1A2E45",
                inputTextColor = "#FFFFFF",
                inputHintColor = "#6B84A0",
                buttonColor = "#1B4070"
            )
        } else {
            ThemeColors(
                isDark = false,
                bgColor = "#F0F4F8",
                textPrimary = "#1F2933",
                textSecondary = "#7B8794",
                inputBgColor = "#FFFFFF",
                inputTextColor = "#1F2933",
                inputHintColor = "#9AA5B1",
                buttonColor = "#145C8A"
            )
        }
    }

    fun isDarkMode(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }

    fun parseColor(color: String): Int {
        return try {
            Color.parseColor(color)
        } catch (e: IllegalArgumentException) {
            Color.BLACK
        }
    }
}
