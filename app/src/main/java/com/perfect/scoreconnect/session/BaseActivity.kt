package com.perfect.scoreconnect.session

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity

open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.resetTimer()
    }

    override fun onResume() {
        super.onResume()
        SessionManager.resetTimer()
    }

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        SessionManager.notifyUserInteraction(event)
        return super.dispatchTouchEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        SessionManager.notifyUserInteraction(event)
        return super.dispatchKeyEvent(event)
    }
}
