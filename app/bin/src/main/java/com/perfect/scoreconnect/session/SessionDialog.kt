package com.perfect.scoreconnect.session

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent

open class SessionDialog : Dialog {

    constructor(context: Context?) : super(context!!)

    constructor(context: Context?, themeResId: Int) : super(context!!, themeResId)

    protected constructor(
        context: Context?,
        cancelable: Boolean,
        cancelListener: DialogInterface.OnCancelListener?
    ) : super(context!!, cancelable, cancelListener)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.trackDialog(this)
    }

    override fun show() {
        super.show()
        SessionManager.trackDialog(this)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        SessionManager.notifyUserInteraction(ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return super.dispatchKeyEvent(event)
    }
}
