
package com.perfect.scoreconnect.Helper


import android.content.Context
import android.util.Log


object AppSessionHelper {
    private const val PREF_NAME = "SessionPrefs"
    private const val KEY_LAST_ACTIVE_TIME = "lastActiveTime"

    fun saveLastActiveTime(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis()).apply()
    }

    fun getLastActiveTime(context: Context): Long {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis())
    }

    fun resetSessionTime(context: Context) {
        Log.e("Reset","Session time out reset")
        saveLastActiveTime(context)
    }
}




