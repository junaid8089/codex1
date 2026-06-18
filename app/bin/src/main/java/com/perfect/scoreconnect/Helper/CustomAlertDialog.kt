package com.perfect.scoreconnect.Helper

import android.app.Activity
import com.perfect.scoreconnect.session.SessionDialog
import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.perfect.scoreconnect.R

object CustomAlertDialog {

    fun showOpenDialog(context: Context) {
        val builder = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(context)
        val view = LayoutInflater.from(context).inflate(R.layout.alert_layout, null)
        builder.setView(view)
        builder.setPositiveButton("Done") { dialog, which ->
            dialog.dismiss(); }
            builder.setNegativeButton("Cancel") { dialog, which -> dialog.dismiss() }
            val alertDialog = builder.create()
            alertDialog.show()
        }

    fun show(
        context: Context,
        type: DialogType,
        title: String = "",
        message: String,
        buttonText: String = "Close",
        iconRes: Int? = null,   // <-- Added optional icon param
        onClick: (() -> Unit)? = null
    ) {
        if (context is Activity && (context.isFinishing || context.isDestroyed)) return

        val dialog = SessionDialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.alert_referencenumber)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setDimAmount(0.50f)

        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

//        val width = (300 * context.resources.displayMetrics.density).toInt()
//        val height = (250 * context.resources.displayMetrics.density).toInt()
//        dialog.window?.setLayout(width, height)

        val width = (300 * context.resources.displayMetrics.density).toInt()
        val height = WindowManager.LayoutParams.WRAP_CONTENT  // always wrap content
        dialog.window?.setLayout(width, height)

        val imgIcon = dialog.findViewById<ImageView>(R.id.imgIcon)
        val txtTitle = dialog.findViewById<TextView>(R.id.txtReference)
        val txtMessage = dialog.findViewById<TextView>(R.id.txtMessage)
        val btnAction = dialog.findViewById<Button>(R.id.btn_Yes)

        if (title.equals("")){
            txtTitle.visibility = View.GONE
        }
        Log.e("CustomAlertDialog  ","00022200000311   message : "+message +"\n title : "+title+"\n title : "+title)
        txtMessage.text = message
        txtTitle?.text = title
        btnAction.text = buttonText

        // Pick icon: custom → fallback based on type
        imgIcon?.setImageResource(
            iconRes ?: when (type) {
                DialogType.NORMAL -> R.drawable.qr_code
                DialogType.WARNING -> R.drawable.qr_code
                DialogType.ERROR -> R.drawable.qr_code
            }
        )

        when (type) {
            DialogType.NORMAL -> {
                btnAction.setBackgroundResource(R.drawable.btn_background_normal)
              //  txtMessage.setTextColor(Color.parseColor("#1E1E1E"))
            }

            DialogType.WARNING -> {
                btnAction.setBackgroundResource(R.drawable.btn_background_warning)
               // txtMessage.setTextColor(Color.parseColor("#B26A00"))
            }

            DialogType.ERROR -> {
                btnAction.setBackgroundResource(R.drawable.btn_background_error)
               // txtMessage.setTextColor(Color.parseColor("#B00020"))
            }
        }

        btnAction.setOnClickListener {
            dialog.dismiss()
            onClick?.invoke()
        }

        dialog.show()
    }

}
