package com.perfect.scoreconnect.Helper

import android.content.Context
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import com.perfect.scoreconnect.R

object CustomAlertDialog {

    fun showOpenDialog(context: Context) {
        val builder = AlertDialog.Builder(context)
        val view = LayoutInflater.from(context).inflate(R.layout.alert_layout, null)
        builder.setView(view)
        builder.setPositiveButton("Done") { dialog, which ->
            dialog.dismiss(); }
            builder.setNegativeButton("Cancel") { dialog, which -> dialog.dismiss() }
            val alertDialog = builder.create()
            alertDialog.show()
        }

}
