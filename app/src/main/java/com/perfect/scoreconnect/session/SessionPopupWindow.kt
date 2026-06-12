package com.perfect.scoreconnect.session

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.PopupWindow

open class SessionPopupWindow : PopupWindow {

    constructor(context: Context) : super(context) {
        installTouchTracking()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        installTouchTracking()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
        super(context, attrs, defStyleAttr) {
        installTouchTracking()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) :
        super(context, attrs, defStyleAttr, defStyleRes) {
        installTouchTracking()
    }

    constructor() : super() {
        installTouchTracking()
    }

    constructor(contentView: View?) : super(contentView) {
        installTouchTracking()
    }

    constructor(width: Int, height: Int) : super(width, height) {
        installTouchTracking()
    }

    constructor(contentView: View?, width: Int, height: Int) :
        super(contentView, width, height) {
        installTouchTracking()
    }

    constructor(contentView: View?, width: Int, height: Int, focusable: Boolean) :
        super(contentView, width, height, focusable) {
        installTouchTracking()
    }

    override fun setContentView(contentView: View?) {
        super.setContentView(contentView)
        installTouchTracking()
    }

    override fun showAsDropDown(anchor: View?) {
        installTouchTracking()
        super.showAsDropDown(anchor)
    }

    override fun showAsDropDown(anchor: View?, xoff: Int, yoff: Int) {
        installTouchTracking()
        super.showAsDropDown(anchor, xoff, yoff)
    }

    override fun showAsDropDown(anchor: View?, xoff: Int, yoff: Int, gravity: Int) {
        installTouchTracking()
        super.showAsDropDown(anchor, xoff, yoff, gravity)
    }

    override fun showAtLocation(parent: View?, gravity: Int, x: Int, y: Int) {
        installTouchTracking()
        super.showAtLocation(parent, gravity, x, y)
    }

    private fun installTouchTracking() {
        setTouchInterceptor { _: View?, event: MotionEvent? ->
            SessionManager.notifyUserInteraction(event)
            false
        }
    }
}
