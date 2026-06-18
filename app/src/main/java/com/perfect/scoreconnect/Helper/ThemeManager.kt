package com.perfect.scoreconnect.Helper

import android.content.Context
import android.graphics.Color

object ThemeManager {

    private const val PREF_DARK_MODE = "isDarkMode"

    data class ResolvedColors(
        val bgColor: String,
        val buttonColor: String,
        val inputBgColor: String,
        val textPrimary: String,
        val textSecondary: String,
        val inputTextColor: String,
        val inputHintColor: String,
        val isDark: Boolean,
    )

    private val light = ResolvedColors(
        bgColor        = "#EEF4F9",
        buttonColor    = "#1B3D6E",
        inputBgColor   = "#FFFFFF",
        textPrimary    = "#111111",
        textSecondary  = "#666666",
        inputTextColor = "#111111",
        inputHintColor = "#AAAAAA",
        isDark         = false,
    )

    private val dark = ResolvedColors(
        bgColor        = "#0D1B2E",
        buttonColor    = "#5B9BD5",
        inputBgColor   = "#1E2D42",
        textPrimary    = "#FFFFFF",
        textSecondary  = "#AAAAAA",
        inputTextColor = "#FFFFFF",
        inputHintColor = "#777777",
        isDark         = true,
    )

    fun saveDarkMode(context: Context, dark: Boolean) {
        context.getSharedPreferences(Config.SHARED_PREF38, Context.MODE_PRIVATE)
            .edit().putBoolean(PREF_DARK_MODE, dark).apply()
    }

    fun isDarkMode(context: Context): Boolean =
        context.getSharedPreferences(Config.SHARED_PREF38, Context.MODE_PRIVATE)
            .getBoolean(PREF_DARK_MODE, false)

    fun resolve(context: Context): ResolvedColors =
        if (isDarkMode(context)) dark else light

    fun parseColor(hex: String): Int = Color.parseColor(hex)
}
