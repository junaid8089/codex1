package com.perfect.scoreconnect.Activity

import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.session.BaseActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.utils.AlertClass
import kotlinx.android.synthetic.main.activity_mpin.eight
import kotlinx.android.synthetic.main.activity_mpin.et_1
import kotlinx.android.synthetic.main.activity_mpin.et_2
import kotlinx.android.synthetic.main.activity_mpin.et_3
import kotlinx.android.synthetic.main.activity_mpin.et_4
import kotlinx.android.synthetic.main.activity_mpin.et_5
import kotlinx.android.synthetic.main.activity_mpin.et_6
import kotlinx.android.synthetic.main.activity_mpin.five
import kotlinx.android.synthetic.main.activity_mpin.four
import kotlinx.android.synthetic.main.activity_mpin.img_fingerprint
import kotlinx.android.synthetic.main.activity_mpin.nine
import kotlinx.android.synthetic.main.activity_mpin.one
import kotlinx.android.synthetic.main.activity_mpin.seven
import kotlinx.android.synthetic.main.activity_mpin.six
import kotlinx.android.synthetic.main.activity_mpin.three
import kotlinx.android.synthetic.main.activity_mpin.tvLogout
import kotlinx.android.synthetic.main.activity_mpin.two
import kotlinx.android.synthetic.main.activity_mpin.txt_policy1
import kotlinx.android.synthetic.main.activity_mpin.zero

import kotlinx.android.synthetic.main.activity_mpin.layout_auth_toggle
import kotlinx.android.synthetic.main.activity_mpin.layout_mpin_input
import kotlinx.android.synthetic.main.activity_mpin.layout_fingerprint_mode
import kotlinx.android.synthetic.main.activity_mpin.tv_mpin_toggle
import kotlinx.android.synthetic.main.activity_mpin.tv_fingerprint_toggle
import kotlinx.android.synthetic.main.activity_mpin.tv_auth_title
import kotlinx.android.synthetic.main.activity_mpin.img_fingerprint


import kotlinx.android.synthetic.main.activity_setmpin.clear
import kotlinx.android.synthetic.main.activity_setmpin.imgShowPin
import kotlinx.android.synthetic.main.activity_setmpin.showPin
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

class MpinActivity : AppCompatActivity(), View.OnClickListener {

    var show : Boolean = false
    private var progressDialog: ProgressDialog? = null
    private var cancellationSignal: CancellationSignal? = null
    private var biometricPrompt: BiometricPrompt? = null
    private var promptInfo: PromptInfo? = null
    lateinit var dbHelper: DBHandler

    private var isFingerprintMode = false

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_mpin)
        applyColorTheme()
        setRegViews()

        initializeFingerprintAuth()
        checkAndConfigureAuthModes()
    }

    private fun initializeFingerprintAuth() {
        //img_fingerprint = findViewById<ImageView?>(R.id.img_fingerprint)

        // Create executor for biometric operations
        val executor = ContextCompat.getMainExecutor(this)

        // Create biometric prompt callback
        biometricPrompt = BiometricPrompt(
            this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Only show error if it's not a user cancellation
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                    ) {
                        AlertClass().alertMessage1(
                            "Authentication Error",
                            errString.toString(), 0, this@MpinActivity, this@MpinActivity
                        )
                    }
                    // If user cancels, do nothing - just close the dialog
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    MpinVerification("", true)

                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // Authentication failed
                    AlertClass().alertMessage1(
                        "Authentication Failed",
                        "Fingerprint not recognized. Please try again.",
                        0, this@MpinActivity, this@MpinActivity
                    )
                }
            })

        // Build the biometric prompt info - ONLY BIOMETRIC, NO PATTERN/PIN
        promptInfo = PromptInfo.Builder()
            .setTitle("Fingerprint Authentication")
            .setSubtitle("Place your finger on the sensor to login")
            .setNegativeButtonText("Cancel") // This adds a cancel button
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        // Set click listener on fingerprint icon
        img_fingerprint.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                // Check if biometric authentication is available
                val biometricManager =
                    BiometricManager.from(this@MpinActivity)

                when (biometricManager.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG
                )) {
                    BiometricManager.BIOMETRIC_SUCCESS ->                         // Biometric authentication is available, show prompt
                        biometricPrompt!!.authenticate(promptInfo!!)

                    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> AlertClass().alertMessage1(
                        "Fingerprint Not Available",
                        "This device does not support fingerprint authentication.",
                        0, this@MpinActivity, this@MpinActivity
                    )

                    BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> AlertClass().alertMessage1(
                        "Fingerprint Unavailable",
                        "Fingerprint sensor is currently unavailable.",
                        0, this@MpinActivity, this@MpinActivity
                    )

                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> AlertClass().alertMessage1(
                        "No Fingerprint Enrolled",
                        "Please enroll at least one fingerprint in device settings.",
                        0, this@MpinActivity, this@MpinActivity
                    )
                }
            }
        })

    }



    private fun applyColorTheme() {
        val tm = com.perfect.scoreconnect.Helper.ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density

        val keypadText   = if (c.isDark) "#FFFFFF" else "#1B3060"
        val circleFill   = if (c.isDark) "#1E2D42" else "#F5F2EC"
        val circleBorder = if (c.isDark) "#444444" else "#CCC7BE"
        val dotFill      = if (c.isDark) "#1E2D42" else "#DDD9D2"
        val dotBorder    = if (c.isDark) "#555555" else "#B8B4AC"

        // Root background
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(tm.parseColor(c.bgColor))

        // Title
        (findViewById<android.view.View?>(R.id.tv_auth_title) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textPrimary))

        // PIN dot circles
        listOf(R.id.et_1, R.id.et_2, R.id.et_3, R.id.et_4, R.id.et_5, R.id.et_6).forEach { id ->
            val et = findViewById<android.widget.EditText>(id)
            et.setTextColor(tm.parseColor(c.inputTextColor))
            val shape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(android.graphics.Color.parseColor(dotFill))
                setStroke((1.5f * dp).toInt(), android.graphics.Color.parseColor(dotBorder))
            }
            et.background = shape
        }

        // Digit keypad buttons
        listOf(R.id.one, R.id.two, R.id.three, R.id.four, R.id.five,
               R.id.six, R.id.seven, R.id.eight, R.id.nine, R.id.zero).forEach { id ->
            val btn = findViewById<android.widget.Button>(id)
            btn.setTextColor(android.graphics.Color.parseColor(keypadText))
            val shape = android.graphics.drawable.GradientDrawable().apply {
                this.shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(android.graphics.Color.parseColor(circleFill))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(circleBorder))
            }
            btn.background = shape
        }

        // Action circle buttons (eye, backspace)
        listOf(R.id.showPin, R.id.clear).forEach { id ->
            val view = findViewById<android.view.View>(id)
            val shape = android.graphics.drawable.GradientDrawable().apply {
                this.shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(android.graphics.Color.parseColor(circleFill))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(circleBorder))
            }
            view?.background = shape
        }

        // Logout + Privacy Policy
        (findViewById<android.view.View?>(R.id.tvLogout) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))
        (findViewById<android.view.View?>(R.id.txt_policy1) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))
    }

    private fun setRegViews() {


        tv_mpin_toggle.setOnClickListener { switchToMpin() }
        tv_fingerprint_toggle.setOnClickListener { switchToFingerprint() }
        findViewById<android.view.View>(R.id.tab_mpin).setOnClickListener { switchToMpin() }
        findViewById<android.view.View>(R.id.tab_fingerprint).setOnClickListener { switchToFingerprint() }
        img_fingerprint.setOnClickListener { triggerFingerprintAuth() }

        //img_fingerprint.setOnClickListener(this)
        tvLogout.setOnClickListener(this)
        one.setOnClickListener(this)
        two.setOnClickListener(this)
        three.setOnClickListener(this)
        four.setOnClickListener(this)
        five.setOnClickListener(this)
        six.setOnClickListener(this)
        seven.setOnClickListener(this)
        eight.setOnClickListener(this)
        nine.setOnClickListener(this)
        zero.setOnClickListener(this)
        clear.setOnClickListener(this)
        showPin.setOnClickListener(this)
        txt_policy1.setOnClickListener(this)
        et_1.isEnabled = false
        et_2.isEnabled = false
        et_3.isEnabled = false
        et_4.isEnabled = false
        et_5.isEnabled = false
        et_6.isEnabled = false
    }

    private fun notifyUser(message: String) {
        Toast.makeText(this,
            message,
            Toast.LENGTH_LONG).show()
    }


    private fun getCancellationSignal(): CancellationSignal {

        cancellationSignal = CancellationSignal()
        cancellationSignal?.setOnCancelListener {
            notifyUser("Cancelled via signal")
        }
        return cancellationSignal as CancellationSignal
    }



    @RequiresApi(Build.VERSION_CODES.P)
    override fun onClick(v: View) {
        when(v.id){

        /*    R.id.img_fingerprint->{
                try {



                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }*/
            R.id.tvLogout->{
                try {
                    doLogout()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            R.id.txt_policy1->{
                val intent = Intent(Intent.ACTION_VIEW)
                intent.setData(Uri.parse(Config.PRIVACY_POLICY_URL))
                val chooser = Intent.createChooser(intent, "Open with")
                startActivity(chooser)
            }
            R.id.one -> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("1")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)
                                }
                                else {
                                    et_5.setText("1")
                                }
                            }
                            else {
                                et_4.setText("1")
                            }
                        }
                        else {
                            et_3.setText("1")
                        }
                    }
                    else {
                        et_2.setText("1")
                    }
                }
                else {
                    et_1.setText("1")
                }
            }

            R.id.two-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("2")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)

                                }
                                else {
                                    et_5.setText("2")
                                }
                            }
                            else {
                                et_4.setText("2")
                            }
                        }
                        else {
                            et_3.setText("2")
                        }
                    }
                    else {
                        et_2.setText("2")
                    }
                }
                else {
                    et_1.setText("2");
                }
            }
            R.id.three-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("3")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)

                                }
                                else {
                                    et_5.setText("3")
                                }
                            }
                            else {
                                et_4.setText("3")
                            }
                        }
                        else {
                            et_3.setText("3")
                        }
                    }
                    else {
                        et_2.setText("3")
                    }
                }
                else {
                    et_1.setText("3")
                }
            }
            R.id.four-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("4")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)
                                }
                                else {
                                    et_5.setText("4")
                                }
                            }
                            else {
                                et_4.setText("4")
                            }
                        }
                        else {
                            et_3.setText("4")
                        }
                    }
                    else {
                        et_2.setText("4")
                    }
                }
                else {
                    et_1.setText("4")
                }
            }
            R.id.five-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("5")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)

                                }
                                else {
                                    et_5.setText("5")
                                }
                            }
                            else {
                                et_4.setText("5")
                            }
                        }
                        else {
                            et_3.setText("5")
                        }
                    }
                    else {
                        et_2.setText("5")
                    }
                }
                else {
                    et_1.setText("5")
                }
            }
            R.id.six-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("6")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)


                                }
                                else {
                                    et_5.setText("6")
                                }
                            }
                            else {
                                et_4.setText("6")
                            }
                        }
                        else {
                            et_3.setText("6")
                        }
                    }
                    else {
                        et_2.setText("6")
                    }
                }
                else {
                    et_1.setText("6")
                }
            }
            R.id.seven-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("7")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)


                                }
                                else {
                                    et_5.setText("7")
                                }
                            }
                            else {
                                et_4.setText("7")
                            }
                        }
                        else {
                            et_3.setText("7")
                        }
                    }
                    else {
                        et_2.setText("7")
                    }
                }
                else {
                    et_1.setText("7")
                }
            }
            R.id.eight-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("8")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)


                                }
                                else {
                                    et_5.setText("8")
                                }
                            }
                            else {
                                et_4.setText("8")
                            }
                        }
                        else {
                            et_3.setText("8")
                        }
                    }
                    else {
                        et_2.setText("8")
                    }
                }
                else {
                    et_1.setText("8")
                }
            }
            R.id.nine-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("9")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)


                                }
                                else {
                                    et_5.setText("9")
                                }
                            }
                            else {
                                et_4.setText("9")
                            }
                        }
                        else {
                            et_3.setText("9")
                        }
                    }
                    else {
                        et_2.setText("9")
                    }
                }
                else {
                    et_1.setText("9")
                }
            }
            R.id.zero-> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("0")
                                    MpinVerification(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                            et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString(), false)
                                }
                                else {
                                    et_5.setText("0")
                                }
                            }
                            else {
                                et_4.setText("0")
                            }
                        }
                        else {
                            et_3.setText("0")
                        }
                    }
                    else {
                        et_2.setText("0")
                    }
                }
                else {
                    et_1.setText("0")
                }
            }
            R.id.showPin-> {
                if (show == false){
                    et_1.transformationMethod = null
                    et_2.transformationMethod = null
                    et_3.transformationMethod = null
                    et_4.transformationMethod = null
                    et_5.transformationMethod = null
                    et_6.transformationMethod = null
                    show = true
                    imgShowPin.setBackgroundResource(R.drawable.ic_visibility)
                }
                else{
                    et_1.transformationMethod = PasswordTransformationMethod()
                    et_2.transformationMethod = PasswordTransformationMethod()
                    et_3.transformationMethod = PasswordTransformationMethod()
                    et_4.transformationMethod = PasswordTransformationMethod()
                    et_5.transformationMethod = PasswordTransformationMethod()
                    et_6.transformationMethod = PasswordTransformationMethod()
                    show = false
                    imgShowPin.setBackgroundResource(R.drawable.ic_visibility_off)
                }
            }
            R.id.clear->{
                if(et_6.length()==1) {
                    et_6.setText("")
                }
                else{
                    if(et_5.length()==1) {
                        et_5.setText("")
                    }
                    else{
                        if(et_4.length()==1) {
                            et_4.setText("")
                        }
                        else{
                            if(et_3.length()==1) {
                                et_3.setText("")
                            }
                            else{
                                if(et_2.length()==1) {
                                    et_2.setText("")
                                }
                                else{
                                    if(et_1.length()==1) {
                                        et_1.setText("")
                                    }
                                    else{
                                        et_1.text.clear()
                                        et_2.text.clear()
                                        et_3.text.clear()
                                        et_4.text.clear()
                                        et_5.text.clear()
                                        et_6.text.clear()
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    private fun doLogout() {
        try {
            val dialog1 = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            dialog1.setContentView(R.layout.logout_popup)
            dialog1.setCancelable(false)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyQuitLogout(
                dialog1.findViewById<android.view.View>(R.id.rl_main)!!,
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this),
                dialog1.window
            )
            val btn_Yes = dialog1.findViewById<Button>(R.id.btnYes)!!
            val btn_No  = dialog1.findViewById<Button>(R.id.btnNo)!!
            btn_No.setOnClickListener { dialog1.dismiss() }
            btn_Yes.setOnClickListener {
                dialog1.dismiss()
                Config.dologoutchanges(this@MpinActivity)
                startActivity(Intent(this@MpinActivity, SplashActivity::class.java))
                finish()
            }
            dialog1.show()
        } catch (e: Exception) {
            e.printStackTrace()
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

    private fun MpinVerification(Mpin:String, EnableBiometric: Boolean) {
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@MpinActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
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
                    var token1: String = ""
                    try {

                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val FK_Customer = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "4")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("FK_Customer", FK_Customer.getString("FK_Customer", null))
                        requestObject1.put("MPIN", Mpin)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("EnableBiometric", EnableBiometric)

                        Log.e("TAG","requestObject1  650   "+requestObject1)
                    }
                    catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getVerifyMPIN("perfect_url", token1, body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("RESPONSE  ",""+response.toString())
                                if (jObject.getString("StatusCode") == "0") {
                                    intent = Intent(applicationContext, HomeActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                   /* val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                                    if (Userpref.getString("UserType",null) != null &&
                                        !Userpref.getString( "UserType",null )!!.isEmpty() &&
                                        Userpref.getString("UserType", null) == "1" ) {
                                        intent = Intent(applicationContext, AdminHomeActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }
                                    else if (Userpref.getString("UserType",null) != null &&
                                        !Userpref.getString( "UserType",null )!!.isEmpty() &&
                                        Userpref.getString("UserType", null) == "2" ) {
                                        intent = Intent(applicationContext, AdminHomeActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }else {
                                        intent = Intent(applicationContext, HomeActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }*/
                                }
                                else if(jObject.getString("StatusCode") == "-8") {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@MpinActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Please Update License.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("MPINInfodet")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@MpinActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@MpinActivity)
                                            startActivity(Intent(this@MpinActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()

                                    val jobjt = jObject.getJSONObject("MPINInfodet")
                                    et_1.text.clear()
                                    et_2.text.clear()
                                    et_3.text.clear()
                                    et_4.text.clear()
                                    et_5.text.clear()
                                    et_6.text.clear()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@MpinActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> invalidPin(dialog)
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            Log.e("TAG",""+t)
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
            false ->
            {
                val mpin = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
                if (mpin.getString("Mpin", null) == Mpin) {

                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@MpinActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("No internet connection, you can proceed your work in offline mode.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                            val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
                            val fromEditer = fromSP.edit()
                            fromEditer.putString("From", "MPIN")
                            fromEditer.commit()
                            intent = Intent(applicationContext, OfflineModeActivity::class.java)
                            startActivity(intent)
                            finish()
                        })
                        .setNegativeButton("Cancel", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                    val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                    nbutton.setTextColor(Color.RED)
                }
                else{

                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@MpinActivity, R.style.MyDialogTheme)
//                    dialogBuilder.setMessage("Invalid MPIN.")
                    dialogBuilder.setMessage("No internet connection, you can't proceed with offline mode due to Invalid Mpin.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                            et_1.text.clear()
                            et_2.text.clear()
                            et_3.text.clear()
                            et_4.text.clear()
                            et_5.text.clear()
                            et_6.text.clear()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                }
            }
        }

    }


    private fun invalidPin(dialog: DialogInterface) {
        progressDialog!!.dismiss()
        dialog.dismiss()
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

/*    override fun onBackPressed() {
       // super.onBackPressed()
        finishAffinity()
    }*/



    private fun applyTabState(mpinActive: Boolean) {
        val dp = resources.displayMetrics.density
        val tabMpin = findViewById<android.view.View>(R.id.tab_mpin)
        val tabFp   = findViewById<android.view.View>(R.id.tab_fingerprint)
        val iconMpin = findViewById<android.widget.ImageView>(R.id.img_tab_mpin_icon)
        val iconFp   = findViewById<android.widget.ImageView>(R.id.img_tab_fp_icon)

        val activePill = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.WHITE)
            cornerRadius = 21f * dp
        }

        if (mpinActive) {
            tabMpin.background = activePill
            tabMpin.elevation = 3f * dp
            tv_mpin_toggle.setTextColor(android.graphics.Color.parseColor("#1B3060"))
            tv_mpin_toggle.alpha = 1f
            iconMpin?.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1B3060"))
            iconMpin?.alpha = 1f

            tabFp.background = null
            tabFp.elevation = 0f
            tv_fingerprint_toggle.setTextColor(android.graphics.Color.WHITE)
            tv_fingerprint_toggle.alpha = 0.6f
            iconFp?.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            iconFp?.alpha = 0.6f
        } else {
            tabFp.background = activePill
            tabFp.elevation = 3f * dp
            tv_fingerprint_toggle.setTextColor(android.graphics.Color.parseColor("#1B3060"))
            tv_fingerprint_toggle.alpha = 1f
            iconFp?.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1B3060"))
            iconFp?.alpha = 1f

            tabMpin.background = null
            tabMpin.elevation = 0f
            tv_mpin_toggle.setTextColor(android.graphics.Color.WHITE)
            tv_mpin_toggle.alpha = 0.6f
            iconMpin?.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            iconMpin?.alpha = 0.6f
        }
    }

    private fun switchToMpin() {
        if (isFingerprintMode) {
            isFingerprintMode = false
            applyTabState(mpinActive = true)

            tv_auth_title.visibility = View.VISIBLE
            layout_mpin_input.visibility = View.VISIBLE
            layout_fingerprint_mode.visibility = View.GONE
        }
    }

    private fun switchToFingerprint() {
        if (!isFingerprintMode) {
            isFingerprintMode = true
            applyTabState(mpinActive = false)

            tv_auth_title.visibility = View.GONE
            layout_mpin_input.visibility = View.GONE
            layout_fingerprint_mode.visibility = View.VISIBLE

            val biometricManager =
                BiometricManager.from(this@MpinActivity)

            when (biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )) {
                BiometricManager.BIOMETRIC_SUCCESS ->
                    biometricPrompt!!.authenticate(promptInfo!!)

                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> AlertClass().alertMessage1(
                    "Fingerprint Not Available",
                    "This device does not support fingerprint authentication.",
                    0, this@MpinActivity, this@MpinActivity
                )

                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> AlertClass().alertMessage1(
                    "Fingerprint Unavailable",
                    "Fingerprint sensor is currently unavailable.",
                    0, this@MpinActivity, this@MpinActivity
                )

                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> AlertClass().alertMessage1(
                    "No Fingerprint Enrolled",
                    "Please enroll at least one fingerprint in device settings.",
                    0, this@MpinActivity, this@MpinActivity
                )
            }
        }
    }

    private fun checkAndConfigureAuthModes() {
        val biometricManager = BiometricManager.from(this)
        val canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS

        val hasStoredMpin = getSharedPreferences(Config.SHARED_PREF13, 0)
            .getString("Mpin", null)?.isNotEmpty() == true

        if (canAuthenticate && hasStoredMpin) {
            layout_auth_toggle.visibility = View.VISIBLE
            switchToMpin()
        } else {
            layout_auth_toggle.visibility = View.GONE
            layout_fingerprint_mode.visibility = View.GONE
            layout_mpin_input.visibility = View.VISIBLE
            tv_auth_title.visibility = View.VISIBLE
        }
    }

    private fun triggerFingerprintAuth() {
        biometricPrompt?.authenticate(promptInfo!!)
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
