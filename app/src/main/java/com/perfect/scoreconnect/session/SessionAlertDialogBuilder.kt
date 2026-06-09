package com.perfect.scoreconnect.session

import android.content.Context

class SessionAlertDialogBuilder : android.app.AlertDialog.Builder {
    constructor(context: Context?) : super(context!!)

    constructor(context: Context?, themeResId: Int) : super(context!!, themeResId)

    override fun create(): android.app.AlertDialog {
        return super.create().also { dialog ->
            dialog.setOnShowListener {
                SessionManager.trackDialog(dialog)
            }
        }
    }

    override fun show(): android.app.AlertDialog {
        return super.show().also { dialog ->
            SessionManager.trackDialog(dialog)
        }
    }
}

class SessionAppCompatAlertDialogBuilder : androidx.appcompat.app.AlertDialog.Builder {
    constructor(context: Context?) : super(context!!)

    constructor(context: Context?, themeResId: Int) : super(context!!, themeResId)

    override fun create(): androidx.appcompat.app.AlertDialog {
        return super.create().also { dialog ->
            dialog.setOnShowListener {
                SessionManager.trackDialog(dialog)
            }
        }
    }

    override fun show(): androidx.appcompat.app.AlertDialog {
        return super.show().also { dialog ->
            SessionManager.trackDialog(dialog)
        }
    }
}
