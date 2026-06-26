package com.perfect.scoreconnect.Activity

import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_login.etMobileno
import kotlinx.android.synthetic.main.activity_otp.et_otp1
import kotlinx.android.synthetic.main.activity_otp.et_otp2
import kotlinx.android.synthetic.main.activity_otp.et_otp3
import kotlinx.android.synthetic.main.activity_otp.et_otp4
import kotlinx.android.synthetic.main.activity_otp.et_otp5
import kotlinx.android.synthetic.main.activity_otp.et_otp6
import kotlinx.android.synthetic.main.activity_otp.tv_back
import kotlinx.android.synthetic.main.activity_otp.tv_resend
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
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

class OtpActivity : BaseActivity(), View.OnClickListener {

    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    var FK_OdMonUsers: String=""
    var FK_Customer: String=""
    var Mobileno: String=""
    var strIMEI: String=""
    private var varOtp:String=""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_otp)
        applyColorTheme()
        setRegViews()
        edtFocus()

         FK_OdMonUsers =intent.getStringExtra("FK_OdMonUsers")!!
         FK_Customer =intent.getStringExtra("FK_Customer")!!
         Mobileno =intent.getStringExtra("Mobileno")!!
         strIMEI =intent.getStringExtra("strIMEI")!!

        Log.e("ssswweeqqaa","vvvvbbbnnmm "+Mobileno +strIMEI)

        et_otp1.requestFocus()
        delFocus()
        disableResendButtonTemporarily()
    }


    private fun delFocus() {
        et_otp6.setOnKeyListener { v, keyCode, event ->
            // You can identify which key pressed buy checking keyCode value
            // with KeyEvent.KEYCODE_
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                // this is for backspace
                // Toast.makeText(applicationContext, "clicked", Toast.LENGTH_LONG).show()
                if (et_otp6.length() == 0) {
                    et_otp5.requestFocus()
                }

                Log.e("IME_TEST", "DEL KEY")
            }
            false
        }

        et_otp5.setOnKeyListener { v, keyCode, event ->
            // You can identify which key pressed buy checking keyCode value
            // with KeyEvent.KEYCODE_
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                // this is for backspace
                // Toast.makeText(applicationContext, "clicked", Toast.LENGTH_LONG).show()
                if (et_otp5.length() == 0) {
                    et_otp4.requestFocus()
                }

                Log.e("IME_TEST", "DEL KEY")
            }
            false
        }

        et_otp4.setOnKeyListener { v, keyCode, event ->
            // You can identify which key pressed buy checking keyCode value
            // with KeyEvent.KEYCODE_
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                // this is for backspace
                // Toast.makeText(applicationContext, "clicked", Toast.LENGTH_LONG).show()
                if (et_otp4.length() == 0) {
                    et_otp3.requestFocus()
                }

                Log.e("IME_TEST", "DEL KEY")
            }
            false
        }

        et_otp3.setOnKeyListener { v, keyCode, event ->
            // You can identify which key pressed buy checking keyCode value
            // with KeyEvent.KEYCODE_
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                // this is for backspace
                //  Toast.makeText(applicationContext, "clicked", Toast.LENGTH_LONG).show()
                if (et_otp3.length() == 0) {
                    et_otp2.requestFocus()
                }

                Log.e("IME_TEST", "DEL KEY")
            }
            false
        }

        et_otp2.setOnKeyListener { v, keyCode, event ->
            // You can identify which key pressed buy checking keyCode value
            // with KeyEvent.KEYCODE_
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                // this is for backspace
                // Toast.makeText(applicationContext, "clicked", Toast.LENGTH_LONG).show()
                if (et_otp2.length() == 0) {
                    et_otp1.requestFocus()
                }

                Log.e("IME_TEST", "DEL KEY")
            }
            false
        }
    }
    private fun edtFocus() {
        et_otp1.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (et_otp1.length() != 0) {
                    et_otp2.requestFocus()
                }

            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
        et_otp2.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (et_otp2.length() != 0) {
                    et_otp3.requestFocus()
                }
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
        et_otp3.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (et_otp3.length() != 0) {
                    et_otp4.requestFocus()
                }
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
        et_otp4.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (et_otp4.length() != 0) {
                    et_otp5.requestFocus()
                }
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
        et_otp5.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                if (et_otp5.length() != 0) {
                    et_otp6.requestFocus()
                }
            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
        et_otp6.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                varOtp =et_otp1.text.toString()+et_otp2.text.toString()+et_otp3.text.toString()+et_otp4.text.toString()+et_otp5.text.toString()+et_otp6.text.toString()
                var s =varOtp
                if (s.length == 6){
                    Log.i("OTP",s)
                    OtpVerification(s)
                }

            }
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })
    }

    private fun applyColorTheme() {
        val tm = com.perfect.scoreconnect.Helper.ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density

        // Root background
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(tm.parseColor(c.bgColor))

        // Heading + subtitle text
        findViewById<android.widget.TextView>(R.id.tv_otp1)
            .setTextColor(tm.parseColor(c.textPrimary))
        findViewById<android.widget.TextView>(R.id.tv_otp2)
            .setTextColor(tm.parseColor(c.textSecondary))
        (findViewById<android.view.View?>(R.id.tv_otp3) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))

        // OTP digit boxes
        val otpBorderColor = android.graphics.Color.parseColor(
            if (c.isDark) "#555555" else "#CCCCCC"
        )
        val otpIds = listOf(R.id.et_otp1, R.id.et_otp2, R.id.et_otp3,
                            R.id.et_otp4, R.id.et_otp5, R.id.et_otp6)
        otpIds.forEach { id ->
            val et = findViewById<android.widget.EditText>(id)
            et.setTextColor(tm.parseColor(c.inputTextColor))
            val shape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(tm.parseColor(c.inputBgColor))
                setStroke((2f * dp).toInt(), otpBorderColor)
                cornerRadius = 5f * dp
            }
            et.background = shape
        }
    }

    private fun setRegViews() {
        tv_resend.setOnClickListener(this)
        tv_back.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when(v.id){
            R.id.tv_resend->{
               /* val intent= Intent(this, HomeActivity::class.java)
                startActivity(intent)*/
                Resend_otp()

                et_otp1.text.clear()
                et_otp2.text.clear()
                et_otp3.text.clear()
                et_otp4.text.clear()
                et_otp5.text.clear()
                et_otp6.text.clear()
                disableResendButtonTemporarily()
            }
            R.id.tv_back->{
                val intent= Intent(this, SplashActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun Resend_otp() {
        try {

            when(ConnectivityUtils.isConnected(this)) {
                true -> {
                    progressDialog = ProgressDialog(this@OtpActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
                    val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    try{
                        val client = OkHttpClient.Builder()
                            .sslSocketFactory(getSSLSocketFactory())
                            .hostnameVerifier(getHostnameVerifier())
                            .build()
                        val gson = GsonBuilder()
                            .setLenient()
                            .create()
                        val retrofit = Retrofit.Builder()
                            .baseUrl(Config.BASE_URL)
                            .addConverterFactory(ScalarsConverterFactory.create())
                            .addConverterFactory(GsonConverterFactory.create(gson))
                            .client(client)
                            .build()

                        val apiService = retrofit.create(ApiInterface::class.java!!)
                        val requestObject1 = JSONObject()
                        try {
                            requestObject1.put("Reqmode", "1")
                            requestObject1.put("User_MobileNumber", Mobileno)
                            requestObject1.put("IMEI", strIMEI)
                            requestObject1.put("BankKey",  commonCode)
                            requestObject1.put("CommonAPIURL",CommonAPIURL)
                            requestObject1.put("CommonAPI", CommonAPI)

                            Log.e("TAG","requestObject1   251  "+requestObject1)

                        } catch (e: Exception) {
                            progressDialog!!.dismiss()
                            e.printStackTrace()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }

                        val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                        Log.e("TAG","BODY_LOGIN 263    "+body.toString())
                        val call = apiService.getLogin("perfect_url","",body)
                        call.enqueue(object: retrofit2.Callback<String> {
                            override fun onResponse(call: retrofit2.Call<String>, response:
                            Response<String>
                            ) {

                                Log.e("TAG","RESPONSE  270     "+response.body())
                                try {
                                    progressDialog!!.dismiss()
                                    val jObject = JSONObject(response.body())
                                    if (jObject.getString("StatusCode") == "0") {

                                        val jobjt = jObject.getJSONObject("UserLoginInfodet")
                                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
                                        val TokenEditer = TokenSP.edit()
                                        TokenEditer.putString("Token", jobjt.getString("Token"))
                                        TokenEditer.commit()

                                        val sslcrtfcte = Config.CERT_NAME
                                        val CrtfcteSP = applicationContext.getSharedPreferences(Config.SHARED_PREF26,0)
                                        val CrtfcteSPEditer = CrtfcteSP.edit()
                                        CrtfcteSPEditer.putString("sslcertificate",sslcrtfcte)
                                        CrtfcteSPEditer.commit()

                                    } else if(jObject.getString("StatusCode") == "-8") {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OtpActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("Please Update License.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    } else {
                                        val jobjt = jObject.getJSONObject("UserLoginInfodet")
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OtpActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                } catch (e: Exception) {
                                    Log.e("TAG","3341     "+e.toString())
                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()
                                    e.printStackTrace()
                                }
                            }
                            override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                                progressDialog!!.dismiss()
                                Log.e("TAG","3342     "+t.message)
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                            }
                        })

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        Log.e("TAG","3343    "+e.toString())
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                }
                false -> {
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                    mySnackbar.show()
                }
            }
        }catch (e:java.lang.Exception)
        {
            e.printStackTrace()
        }


    }

    private fun disableResendButtonTemporarily() {
        tv_resend.isEnabled = false
        tv_resend.setTextColor(Color.GRAY) // change text color to gray

        object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                tv_resend.text = "Resend in ${secondsRemaining}s"
            }

            override fun onFinish() {
                tv_resend.isEnabled = true
                tv_resend.setTextColor(ContextCompat.getColor(this@OtpActivity, R.color.blue_500)) // Replace with original color
                tv_resend.text = "Resend OTP"
            }
        }.start()
    }

    private fun OtpVerification(varOtp: String) {
        Log.i("otp2",varOtp)
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@OtpActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try{
                    val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "2")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers)
                        requestObject1.put("FK_Customer", FK_Customer)
                        requestObject1.put("OTP", varOtp)
                        requestObject1.put("BankKey",  commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e("reqstOTP  2701  ",requestObject1.toString())
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOTPVerification("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("OTP Response  2702   ",response.body())
                                val jobjt = jObject.getJSONObject("UserLoginInfodet")

                                et_otp1.text.clear()
                                et_otp2.text.clear()
                                et_otp3.text.clear()
                                et_otp4.text.clear()
                                et_otp5.text.clear()
                                et_otp6.text.clear()

                                et_otp1.requestFocus()
                                if (jObject.getString("StatusCode") == "0") {

                                    if(jobjt.getString("UserType") == "1"||jobjt.getString("UserType") == "2"){

                                        val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                        val UserIDSPEditer = UserIDSP.edit()
                                        UserIDSPEditer.putString("strUserId", jobjt.getString("User_ID"))
                                        UserIDSPEditer.commit()
                                    }
                                    else{

                                        val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                        val UserIDSPEditer = UserIDSP.edit()
                                        UserIDSPEditer.putString("strUserId", jobjt.getString("FK_OdMonUsers"))
                                        UserIDSPEditer.commit()
                                    }

                                    val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
                                    val loginEditer = loginSP.edit()
                                    loginEditer.putString("loginsession", "OTP")
                                    loginEditer.commit()

                                    val FK_OdMonUsersAdminSP = applicationContext.getSharedPreferences(Config.SHARED_PREF20,0)
                                    val FK_OdMonUsersAdminEditer = FK_OdMonUsersAdminSP.edit()
                                    FK_OdMonUsersAdminEditer.putString("FK_OdMonUsersAdmin", jobjt.getString("FK_OdMonUsers"))
                                    FK_OdMonUsersAdminEditer.commit()

                                    val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
                                    val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
                                    FK_OdMonUsersEditer.putString("FK_OdMonUsers", jobjt.getString("FK_OdMonUsers"))
                                    FK_OdMonUsersEditer.commit()


                                    val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
                                    val FK_CustomerEditer = FK_CustomerSP.edit()
                                    FK_CustomerEditer.putString("FK_Customer", jobjt.getString("FK_Customer"))
                                    FK_CustomerEditer.commit()


                                    val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
                                    val TokenEditer = TokenSP.edit()
                                    TokenEditer.putString("Token", jobjt.getString("Token"))
                                    TokenEditer.commit()

                                    val CustNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
                                    val CustnameEditer = CustNameSP.edit()
                                    CustnameEditer.putString("CustomerName", jobjt.getString("CustomerName"))
                                    CustnameEditer.commit()

                                    val CustID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
                                    val CustID_AreaEditer = CustID_AreaSP.edit()
                                    CustID_AreaEditer.putString("ID_Area", jobjt.getString("ID_Area"))
                                    CustID_AreaEditer.commit()

                                    val CustAreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
                                    val CustAreaEditer = CustAreaSP.edit()
                                    CustAreaEditer.putString("AreaName", jobjt.getString("AreaName"))
                                    CustAreaEditer.commit()


                                    val CustTypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
                                    val CustTypeCodeEditer = CustTypeCodeSP.edit()
                                    CustTypeCodeEditer.putString("TypeCode", jobjt.getString("TypeCode"))
                                    CustTypeCodeEditer.commit()


                                    val CustTypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
                                    val CustTypeNameEditer = CustTypeNameSP.edit()
                                    CustTypeNameEditer.putString("TypeName", jobjt.getString("TypeName"))
                                    CustTypeNameEditer.commit()


                                    val CustSubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
                                    val CustSubModuleEditer = CustSubModuleSP.edit()
                                    CustSubModuleEditer.putString("SubModule", jobjt.getString("SubModule"))
                                    CustSubModuleEditer.commit()


                                    val CustBranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
                                    val CustBranchEditer = CustBranchSP.edit()
                                    CustBranchEditer.putString("Branch", jobjt.getString("Branch"))
                                    CustBranchEditer.commit()

                                    val CustDesignationSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
                                    val CustDesignationEditer = CustDesignationSP.edit()
                                    CustDesignationEditer.putString("Designation", jobjt.getString("Designation"))
                                    CustDesignationEditer.commit()

                                    val CustCusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF12,0)
                                    val CustCusImageEditer = CustCusImageSP.edit()
                                    CustCusImageEditer.putString("CusImage", jobjt.getString("CusImage"))
                                    CustCusImageEditer.commit()

                                    val UserTypeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF16,0)
                                    val UserTypeEditer = UserTypeSP.edit()
                                    UserTypeEditer.putString("UserType", jobjt.getString("UserType"))
                                    UserTypeEditer.commit()

                                    val BranchCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF17,0)
                                    val BranchCodeEditer = BranchCodeSP.edit()
                                    BranchCodeEditer.putString("BranchCode", jobjt.getString("BranchCode"))
                                    BranchCodeEditer.commit()

                                    val AccountSearchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF27,0)
                                    val AccountSearchEditer = AccountSearchSP.edit()
                                    AccountSearchEditer.putString("AccountSearch", jobjt.getString("AccountSearch"))
                                    AccountSearchEditer.commit()

                                   intent = Intent(applicationContext, SetMpinActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }
                               else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OtpActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@OtpActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OtpActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }

    }

    private fun dologoutchanges() {


        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13,0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15,0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { hostname, session -> true }
    }

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return originalTrustManager.acceptedIssuers
            }

            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.size > 0) {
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
                    if (certs != null && certs.size > 0) {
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
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput =
            applicationContext.assets.open(Config.CERT_NAME)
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

    private fun quit() {
        try {
            val dialog1 = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            dialog1.setContentView(R.layout.quit_popup)
            dialog1.setCancelable(false)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyQuitLogout(
                dialog1.findViewById<android.view.View>(R.id.rl_main)!!,
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this),
                dialog1.window
            )
            val btn_Yes = dialog1.findViewById<Button>(R.id.btn_Yes)!!
            val btn_No  = dialog1.findViewById<Button>(R.id.btn_No)!!
            btn_No.setOnClickListener { dialog1.dismiss() }
            btn_Yes.setOnClickListener {
                dialog1.dismiss()
                finish()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                    finishAffinity()
                }
            }
            dialog1.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onBackPressed() {
            quit()
    }

}
