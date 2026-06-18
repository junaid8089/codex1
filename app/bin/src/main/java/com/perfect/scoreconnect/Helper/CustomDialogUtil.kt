import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.perfect.scoreconnect.R

object CustomDialogUtil {

    fun showRoundedDialog(
        context: Context,
        title: String? = "",
        message: String? = "",
        imageResId: Int? = null, // Optional image
        onOkClick: (() -> Unit)? = null,
        onCancelClick: (() -> Unit)? = null
    ) {
        val dialogView: View = LayoutInflater.from(context).inflate(R.layout.dialog_warning, null)

        val tvTitle = dialogView.findViewById<TextView>(R.id.dialog_title)
        val tvMessage = dialogView.findViewById<TextView>(R.id.dialog_message)
        val btnOk = dialogView.findViewById<Button>(R.id.dialog_ok_button)
        val btnCancel = dialogView.findViewById<Button>(R.id.dialog_cancel_button)
        val img = dialogView.findViewById<ImageView>(R.id.dialog_image)

        tvTitle.text = title
        tvMessage.text = message

        if (title.equals("")) {
            tvTitle.visibility = View.GONE
        }
        if (tvMessage.equals("")) {
            tvMessage.visibility = View.GONE
        }

        if (imageResId != null) {
            img.setImageResource(imageResId)
            img.visibility = View.VISIBLE
        }

        if (imageResId != null) {
            img.setImageResource(imageResId)
            img.visibility = View.VISIBLE
        }

        val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnOk.setOnClickListener {
            dialog.dismiss()
            onOkClick?.invoke()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
            onCancelClick?.invoke()
        }

        dialog.show()

        // Set width to 80% of screen
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.8).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    fun showSuccessDialog(
        context: Context,
        title: String? = "",
        message: String? = "",
        imageResId: Int? = null, // Optional image
        onOkClick: (() -> Unit)? = null
    ) {
        val dialogView: View = LayoutInflater.from(context).inflate(R.layout.dialog_success, null)

        val tvTitle = dialogView.findViewById<TextView>(R.id.dialog_title)
        val tvMessage = dialogView.findViewById<TextView>(R.id.dialog_message)
        val btnOk = dialogView.findViewById<Button>(R.id.dialog_ok_button)
        val img = dialogView.findViewById<ImageView>(R.id.dialog_image)


        tvTitle.text = title
        tvMessage.text = message

        if (title.equals("")) {
            tvTitle.visibility = View.GONE
        }
        if (tvMessage.equals("")) {
            tvMessage.visibility = View.GONE
        }

        if (imageResId != null) {
            img.setImageResource(imageResId)
            img.visibility = View.VISIBLE
        }

        val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnOk.setOnClickListener {
            dialog.dismiss()
            onOkClick?.invoke()
        }



        dialog.show()

        // Set width to 80% of screen
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.8).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
