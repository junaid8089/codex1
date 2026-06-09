package com.perfect.scoreconnect.Activity

import com.perfect.scoreconnect.session.SessionDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RatingBar
import com.perfect.scoreconnect.session.BaseActivity
import androidx.multidex.BuildConfig
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_more.tv_abt_us
import kotlinx.android.synthetic.main.activity_more.tv_contact_us
import kotlinx.android.synthetic.main.activity_more.tv_faq
import kotlinx.android.synthetic.main.activity_more.tv_feed_back
import kotlinx.android.synthetic.main.activity_more.tv_rate_us
import kotlinx.android.synthetic.main.activity_more.tv_version


class MoreActivity : BaseActivity(), View.OnClickListener {

    var mailSubject = "Complaints"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_more)
        tv_version.setText("Version  :  "+ BuildConfig.VERSION_NAME)
        setRegViews()
    }
    private fun setRegViews() {
        tv_abt_us.setOnClickListener(this)
        tv_contact_us.setOnClickListener(this)
        tv_rate_us.setOnClickListener(this)
        tv_feed_back.setOnClickListener(this)
        tv_faq.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.tv_abt_us->{
                val intent=Intent(this, AboutUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_contact_us->{
                val intent=Intent(this, ContactUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_rate_us->{
                showRateUsk()
            }
            R.id.tv_feed_back->{
                showFeedBack()
            }
            R.id.tv_faq->{
                val intent=Intent(this, FAQActivity::class.java)
                startActivity(intent)
            }
        }
    }
    private fun sendMail(subject: String, msg: String)
    {
        val to = "pssappfeedback@gmail.com"
        val subject = subject
        val message = msg

        val intent = Intent(Intent.ACTION_SEND)
        val addressees = arrayOf(to)
        intent.putExtra(Intent.EXTRA_EMAIL, addressees)
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        intent.putExtra(Intent.EXTRA_TEXT, message)
        intent.setType("message/rfc822")
        startActivity(Intent.createChooser(intent, "Send Email using:"))
    }
    private fun showFeedBack()
    {
        val dialog = SessionDialog(this)
        dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog .setCancelable(false)
        dialog .setContentView(R.layout.feed_back)
        val msg = dialog .findViewById(R.id.etMSG) as EditText
        val rb_compl = dialog .findViewById(R.id.rb_complaints) as RadioButton
        rb_compl.setOnClickListener{
            mailSubject = "Complaints"
        }
        val rb_sugg = dialog .findViewById(R.id.rb_suggetions) as RadioButton
        rb_sugg.setOnClickListener{
            mailSubject = "Suggetions"
        }
        val rb_oth = dialog .findViewById(R.id.rb_others) as RadioButton
        rb_oth.setOnClickListener{
            mailSubject = "Others"
        }

        val yesBtn = dialog .findViewById(R.id.btnOk) as Button
        yesBtn.setOnClickListener {

            Config.Utils.hideSoftKeyBoard(this@MoreActivity,it)
            if (msg.text.toString().equals("")){
                msg.setError("Please type your feedback here" )
            }
            else{
                sendMail(getString(R.string.app_name) + " - "+ mailSubject,msg.text.toString())
                dialog .dismiss()
            }
        }
        val closeBtn = dialog .findViewById(R.id.btn_close) as Button
        closeBtn.setOnClickListener {
            dialog .dismiss()
        }
        dialog .show()
    }

    private fun showRateUsk()
    {
        val dialog = SessionDialog(this)
        dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog .setCancelable(false)
        dialog .setContentView(R.layout.rate_us)
        val rateStar = dialog .findViewById(R.id.ratingBar) as RatingBar
        val yesBtn = dialog .findViewById(R.id.btnOk) as Button
        yesBtn.setOnClickListener {
            sendMail("Rating","Rating for "+ getString(R.string.app_name) +" app is "+rateStar.rating.toString() + " stars")
            dialog .dismiss()
        }
        val closeBtn = dialog .findViewById(R.id.btn_close) as Button
        closeBtn.setOnClickListener {
            dialog .dismiss()
        }
        dialog .show()
    }
}
