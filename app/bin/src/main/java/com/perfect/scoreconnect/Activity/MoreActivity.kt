package com.perfect.scoreconnect.Activity

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import com.perfect.scoreconnect.session.SessionDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.os.Bundle
import android.provider.CalendarContract
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RatingBar
import com.perfect.scoreconnect.session.BaseActivity
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.multidex.BuildConfig
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.TimeZone
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class MoreActivity : BaseActivity(), View.OnClickListener {

    private val TAG = "MoreActivity"
    var mailSubject = "Complaints"
    private var showPin = false
    private var progressDialog: ProgressDialog? = null
    private lateinit var tvVersion: android.widget.TextView
    private var etdate: TextView? = null
    private var ettime: TextView? = null
    private var yr = 0
    private var month = 0
    private var day = 0
    private var hr = 0
    private var min = 0
    private var mYear = 0
    private var mMonth = 0
    private var mDay = 0
    private var mHour = 0
    private var mMinute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_more)
        tvVersion = findViewById(R.id.tv_version)
        tvVersion.text = "Version  :  " + BuildConfig.VERSION_NAME
        setRegViews()
    }
    private fun setRegViews() {
        findViewById<View>(R.id.img_more_back).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_set_reminder).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_reports).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_offline).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_accountsearch).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_starperformer).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_changempin).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_share).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_logout).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_quit).setOnClickListener(this)
        findViewById<View>(R.id.tv_abt_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_contact_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_rate_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_feed_back).setOnClickListener(this)
        findViewById<View>(R.id.tv_faq).setOnClickListener(this)
        val accountSearchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF27, 0)
        findViewById<View>(R.id.tv_more_accountsearch).visibility =
            if (accountSearchSP.getString("AccountSearch", null).equals("true")) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.img_more_back -> finish()
            R.id.tv_more_set_reminder -> setReminder()
            R.id.tv_more_reports -> {
                val intent = Intent(this, ReportActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_offline -> {
                val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
                val fromEditer = fromSP.edit()
                fromEditer.putString("From", "HOME")
                fromEditer.commit()
                val intent = Intent(this, OfflineModeActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_accountsearch -> {
                val intent = Intent(this, AccountSearchActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_starperformer -> {
                val intent = Intent(this, StarPerformerListingActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_changempin -> {
                showChangeMpinDialog()
            }
            R.id.tv_more_share -> {
                val shareIntent = Intent()
                shareIntent.action = Intent.ACTION_SEND
                shareIntent.type = "text/plain"
                shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.about_us))
                startActivity(Intent.createChooser(shareIntent, "Invite this App to your friends"))
            }
            R.id.tv_more_logout -> doLogout()
            R.id.tv_more_quit -> quit()
            R.id.tv_abt_us -> {
                val intent = Intent(this, AboutUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_contact_us -> {
                val intent = Intent(this, ContactUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_rate_us -> {
                showRateUsk()
            }
            R.id.tv_feed_back -> {
                showFeedBack()
            }
            R.id.tv_faq -> {
                val intent = Intent(this, FAQActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun setReminder() {
        try {
            val builder = android.app.AlertDialog.Builder(this)
            val inflater1 = this.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.reminder_setter, null)
            val llOk = layout.findViewById(R.id.ll_ok) as LinearLayout
            val llCancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
            etdate = layout.findViewById(R.id.etdate) as TextView
            ettime = layout.findViewById(R.id.ettime) as TextView
            val etdis = layout.findViewById(R.id.etdis) as EditText

            etdate!!.keyListener = null
            ettime!!.keyListener = null

            builder.setView(layout)
            val alertDialog = builder.create()
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val sdf1 = SimpleDateFormat("hh:mm a")
            val sdf2 = SimpleDateFormat("hh:mm")

            yr = c.get(Calendar.YEAR)
            month = c.get(Calendar.MONTH)
            day = c.get(Calendar.DAY_OF_MONTH)
            etdate!!.text = sdf.format(c.time)
            ettime!!.text = sdf1.format(c.time)

            val split = sdf2.format(c.time).split((":").toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            hr = Integer.parseInt(split[0])
            min = Integer.parseInt(split[1])

            ettime!!.setOnClickListener { timeSelector() }
            etdate!!.setOnClickListener { dateSelector() }

            llCancel.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                alertDialog.dismiss()
            }
            llOk.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), " Reminder")
                alertDialog.dismiss()
            }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addEvent(
        iyr: Int,
        imnth: Int,
        iday: Int,
        ihour: Int,
        imin: Int,
        descriptn: String,
        title: String
    ) {
        val cr = contentResolver
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues()
        values.put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
        values.put(CalendarContract.Events.DTEND, endTime.timeInMillis)
        values.put(CalendarContract.Events.TITLE, title)
        values.put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")
        values.put(CalendarContract.Events.CALENDAR_ID, 1)
        values.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        values.put(CalendarContract.Events.EVENT_LOCATION, "India")

        try {
            val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
            val reminders = ContentValues()
            reminders.put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
            reminders.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
            reminders.put(CalendarContract.Reminders.MINUTES, 10)
            cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val builder = android.app.AlertDialog.Builder(this)
        builder.setMessage("Reminder set successfully.")
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }

    private fun timeSelector() {
        val c = Calendar.getInstance()
        mHour = c.get(Calendar.HOUR_OF_DAY)
        mMinute = c.get(Calendar.MINUTE)
        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                val strDate = String.format(
                    "%02d:%02d %s", if (hourOfDay == 0) 12 else hourOfDay,
                    minute, if (hourOfDay < 12) "am" else "pm"
                )
                ettime!!.text = strDate
                hr = hourOfDay
                min = minute
            }, mHour, mMinute, false
        )
        timePickerDialog.show()
    }

    private fun dateSelector() {
        try {
            val c = Calendar.getInstance()
            mYear = c.get(Calendar.YEAR)
            mMonth = c.get(Calendar.MONTH)
            mDay = c.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(
                this,
                DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
                    yr = year
                    month = monthOfYear
                    day = dayOfMonth
                    etdate!!.text = dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                }, mYear, mMonth, mDay
            )
            datePickerDialog.datePicker.minDate = c.timeInMillis
            datePickerDialog.show()
        } catch (e: ParseException) {
            e.printStackTrace()
        }
    }

    private fun doLogout() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.logout_popup)
        val btnYes = dialog.findViewById(R.id.btn_Yes) as Button
        val btnNo = dialog.findViewById(R.id.btn_No) as Button
        btnNo.setOnClickListener { dialog.dismiss() }
        btnYes.setOnClickListener {
            dialog.dismiss()
            Config.dologoutchanges(this@MoreActivity)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        dialog.show()
    }

    private fun quit() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.quit_popup)
        val btnYes = dialog.findViewById(R.id.btn_Yes) as Button
        val btnNo = dialog.findViewById(R.id.btn_No) as Button
        btnNo.setOnClickListener { dialog.dismiss() }
        btnYes.setOnClickListener {
            dialog.dismiss()
            finishAffinity()
        }
        dialog.show()
    }

    private fun showChangeMpinDialog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.activity_changempin)

        val chngempinBtn = dialog.findViewById(R.id.btnChangempin) as Button
        val etxtOldPin = dialog.findViewById(R.id.etxt_OldPin) as EditText
        val etxtConfirmPin = dialog.findViewById(R.id.etxt_ConfirmPin) as EditText
        val etxtNewPin = dialog.findViewById(R.id.etxt_NewPin) as EditText
        val imgvPin1 = dialog.findViewById(R.id.imgv_pin1) as ImageView
        val imgvPin2 = dialog.findViewById(R.id.imgv_pin2) as ImageView
        val imgvPin3 = dialog.findViewById(R.id.imgv_pin3) as ImageView
        val btnClose = dialog.findViewById<View>(R.id.btn_close)

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        etxtOldPin.transformationMethod = PasswordTransformationMethod()
        etxtNewPin.transformationMethod = PasswordTransformationMethod()
        etxtConfirmPin.transformationMethod = PasswordTransformationMethod()
        imgvPin1.setBackgroundResource(R.drawable.ic_visibility_off)
        imgvPin2.setBackgroundResource(R.drawable.ic_visibility_off)
        imgvPin3.setBackgroundResource(R.drawable.ic_visibility_off)

        imgvPin1.setOnClickListener {
            togglePinVisibility(etxtOldPin, imgvPin1)
        }
        imgvPin2.setOnClickListener {
            togglePinVisibility(etxtNewPin, imgvPin2)
        }
        imgvPin3.setOnClickListener {
            togglePinVisibility(etxtConfirmPin, imgvPin3)
        }

        chngempinBtn.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@MoreActivity, it)
            val oldpin = etxtOldPin.text.toString()
            val newpin = etxtNewPin.text.toString()
            val confirm = etxtConfirmPin.text.toString()

            if (oldpin.trim().length != 6) {
                Toast.makeText(applicationContext, "Please enter 6 digit Old PIN", Toast.LENGTH_LONG).show()
            } else if (newpin.trim().length != 6) {
                Toast.makeText(applicationContext, "Please enter minimum 6 digit New PIN", Toast.LENGTH_LONG).show()
            } else if (confirm.trim().isEmpty()) {
                Toast.makeText(applicationContext, "Please enter Confirm New PIN", Toast.LENGTH_LONG).show()
            } else if (newpin != confirm) {
                Toast.makeText(applicationContext, "Pin mismatch", Toast.LENGTH_LONG).show()
            } else {
                changeMPIN(confirm, oldpin, dialog)
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun togglePinVisibility(editText: EditText, imageView: ImageView) {
        if (editText.transformationMethod is PasswordTransformationMethod) {
            editText.transformationMethod = null
            imageView.setBackgroundResource(R.drawable.ic_visibility)
        } else {
            editText.transformationMethod = PasswordTransformationMethod()
            imageView.setBackgroundResource(R.drawable.ic_visibility_off)
        }
        editText.setSelection(editText.text.length)
    }

    private fun changeMPIN(confirm: String, oldpin: String, dialog: Dialog) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val commonApiPref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val commonAPI = commonApiPref.getString("CommonAPI", null)
                val commonApiUrlPref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val commonAPIURL = commonApiUrlPref.getString("CommonAPIURL", null)
                val commonCodePref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = commonCodePref.getString("commonappcode", null)

                progressDialog = ProgressDialog(this@MoreActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()

                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder().setLenient().create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()
                    val sharedPref1 = getSharedPreferences(Config.SHARED_PREF1, 0)
                    val sharedPref2 = getSharedPreferences(Config.SHARED_PREF2, 0)
                    val odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    val customer = sharedPref2.getString("FK_Customer", null)
                    val tokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                    val token = tokenSP.getString("Token", null) ?: ""

                    val requestObject = JSONObject()
                    requestObject.put("Token", tokenSP.getString("Token", null))
                    requestObject.put("Reqmode", "5")
                    requestObject.put("FK_OdMonUsers", odmonuser)
                    requestObject.put("OldMPIN", oldpin)
                    requestObject.put("MPIN", confirm)
                    requestObject.put("FK_customer", customer)
                    requestObject.put("BankKey", commonCode)
                    requestObject.put("CommonAPIURL", commonAPIURL)
                    requestObject.put("CommonAPI", commonAPI)
                    Log.e(TAG, "requestObject1   changeMPIN    $requestObject")

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject.toString()
                    )
                    val apiService = retrofit.create(ApiInterface::class.java)
                    val call = apiService.getChangeMPIN("perfect_url", token, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            progressDialog?.dismiss()
                            try {
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("MPINInfodet")
                                if (jObject.getString("StatusCode") == "0") {
                                    val mpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
                                    val mpinEditer = mpinSP.edit()
                                    mpinEditer.putString("Mpin", jobjt.getString("MPIN"))
                                    mpinEditer.commit()
                                    dialog.dismiss()
                                    Toast.makeText(applicationContext, jobjt.getString("ResponseMessage"), Toast.LENGTH_LONG).show()
                                } else if (jObject.getString("StatusCode") == "1") {
                                    showMessageDialog(jobjt.getString("ResponseMessage")) {
                                        Config.dologoutchanges(this@MoreActivity)
                                        startActivity(Intent(this@MoreActivity, SplashActivity::class.java))
                                        finish()
                                    }
                                } else {
                                    showMessageDialog(jobjt.getString("ResponseMessage"))
                                }
                            } catch (e: Exception) {
                                showTechnicalIssue(e)
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog?.dismiss()
                            showTechnicalIssue(t)
                        }
                    })
                } catch (e: Exception) {
                    progressDialog?.dismiss()
                    showTechnicalIssue(e)
                }
            }
            false -> {
                Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showMessageDialog(message: String, onOk: (() -> Unit)? = null) {
        val dialogBuilder = android.app.AlertDialog.Builder(this@MoreActivity, R.style.MyDialogTheme)
        dialogBuilder.setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                dialog.dismiss()
                onOk?.invoke()
            })
        val alert = dialogBuilder.create()
        alert.show()
        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        pbutton.setTextColor(Color.RED)
    }

    private fun showTechnicalIssue(error: Throwable) {
        Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
        Log.e(TAG, "Some technical issues. ${error.message}", error)
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { _, _ -> true }
    }

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return originalTrustManager.acceptedIssuers
            }

            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkClientTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkClientTrusted", e.toString())
                }
            }

            override fun checkServerTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkServerTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkServerTrusted", e.toString())
                }
            }
        })
    }

    @Throws(
        CertificateException::class,
        KeyStoreException::class,
        IOException::class,
        NoSuchAlgorithmException::class,
        KeyManagementException::class
    )
    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        val caInput = applicationContext.assets.open(Config.CERT_NAME)
        val ca = cf.generateCertificate(caInput)
        caInput.close()
        val keyStore = KeyStore.getInstance("BKS")
        keyStore.load(null, null)
        keyStore.setCertificateEntry("ca", ca)
        val tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm()
        val tmf = TrustManagerFactory.getInstance(tmfAlgorithm)
        tmf.init(keyStore)
        val wrappedTrustManagers = getWrappedTrustManagers(tmf.trustManagers)
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, wrappedTrustManagers, null)
        return sslContext.socketFactory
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
