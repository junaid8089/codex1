package com.perfect.scoreconnect.session

import android.os.Build
import android.view.ActionMode
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.SearchEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

internal class SessionWindowCallback(
    private val delegate: Window.Callback
) : Window.Callback {

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return delegate.dispatchKeyEvent(event)
    }

    override fun dispatchKeyShortcutEvent(event: KeyEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return delegate.dispatchKeyShortcutEvent(event)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return delegate.dispatchTouchEvent(event)
    }

    override fun dispatchTrackballEvent(event: MotionEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return delegate.dispatchTrackballEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        SessionManager.notifyUserInteraction(event)
        return delegate.dispatchGenericMotionEvent(event)
    }

    override fun dispatchPopulateAccessibilityEvent(event: AccessibilityEvent): Boolean {
        return delegate.dispatchPopulateAccessibilityEvent(event)
    }

    override fun onCreatePanelView(featureId: Int): View? = delegate.onCreatePanelView(featureId)

    override fun onCreatePanelMenu(featureId: Int, menu: Menu): Boolean {
        return delegate.onCreatePanelMenu(featureId, menu)
    }

    override fun onPreparePanel(featureId: Int, view: View?, menu: Menu): Boolean {
        return delegate.onPreparePanel(featureId, view, menu)
    }

    override fun onMenuOpened(featureId: Int, menu: Menu): Boolean {
        return delegate.onMenuOpened(featureId, menu)
    }

    override fun onMenuItemSelected(featureId: Int, item: MenuItem): Boolean {
        SessionManager.notifyUserInteraction()
        return delegate.onMenuItemSelected(featureId, item)
    }

    override fun onWindowAttributesChanged(attrs: WindowManager.LayoutParams) {
        delegate.onWindowAttributesChanged(attrs)
    }

    override fun onContentChanged() {
        delegate.onContentChanged()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        delegate.onWindowFocusChanged(hasFocus)
    }

    override fun onAttachedToWindow() {
        delegate.onAttachedToWindow()
    }

    override fun onDetachedFromWindow() {
        delegate.onDetachedFromWindow()
    }

    override fun onPanelClosed(featureId: Int, menu: Menu) {
        delegate.onPanelClosed(featureId, menu)
    }

    override fun onSearchRequested(): Boolean {
        SessionManager.notifyUserInteraction()
        return delegate.onSearchRequested()
    }

    override fun onSearchRequested(searchEvent: SearchEvent): Boolean {
        SessionManager.notifyUserInteraction()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            delegate.onSearchRequested(searchEvent)
        } else {
            delegate.onSearchRequested()
        }
    }

    override fun onWindowStartingActionMode(callback: ActionMode.Callback): ActionMode? {
        return delegate.onWindowStartingActionMode(callback)
    }

    override fun onWindowStartingActionMode(
        callback: ActionMode.Callback,
        type: Int
    ): ActionMode? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            delegate.onWindowStartingActionMode(callback, type)
        } else {
            delegate.onWindowStartingActionMode(callback)
        }
    }

    override fun onActionModeStarted(mode: ActionMode) {
        delegate.onActionModeStarted(mode)
    }

    override fun onActionModeFinished(mode: ActionMode) {
        delegate.onActionModeFinished(mode)
    }
}
