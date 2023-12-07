package com.perfect.scoreconnect.Activity

import android.Manifest
import android.app.Dialog
import android.app.KeyguardManager
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.biometrics.BiometricPrompt
import android.hardware.fingerprint.FingerprintManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.annotation.RequiresApi
import com.google.android.material.snackbar.Snackbar
import androidx.core.app.ActivityCompat
import androidx.appcompat.app.AppCompatActivity
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.biometric.BiometricManager
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_commoncode.*
import kotlinx.android.synthetic.main.activity_mpin.*
import kotlinx.android.synthetic.main.activity_mpin.eight
import kotlinx.android.synthetic.main.activity_mpin.et_1
import kotlinx.android.synthetic.main.activity_mpin.et_2
import kotlinx.android.synthetic.main.activity_mpin.et_3
import kotlinx.android.synthetic.main.activity_mpin.et_4
import kotlinx.android.synthetic.main.activity_mpin.et_5
import kotlinx.android.synthetic.main.activity_mpin.et_6
import kotlinx.android.synthetic.main.activity_mpin.five
import kotlinx.android.synthetic.main.activity_mpin.four
import kotlinx.android.synthetic.main.activity_mpin.nine
import kotlinx.android.synthetic.main.activity_mpin.one
import kotlinx.android.synthetic.main.activity_mpin.seven
import kotlinx.android.synthetic.main.activity_mpin.six
import kotlinx.android.synthetic.main.activity_mpin.three
import kotlinx.android.synthetic.main.activity_mpin.tvLogout
import kotlinx.android.synthetic.main.activity_mpin.two
import kotlinx.android.synthetic.main.activity_mpin.zero
import kotlinx.android.synthetic.main.activity_setmpin.*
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
import javax.net.ssl.*


class MpinActivity : AppCompatActivity(), View.OnClickListener {

    var show: Boolean = false
    private var progressDialog: ProgressDialog? = null
    lateinit var dbHelper: DBHandler
    private var cancellationSignal: CancellationSignal? = null

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_mpin)

        setRegViews()
        if(checkBiometricFeatureAvailability(this@MpinActivity))
        {
            finger_print.visibility=View.VISIBLE
            authenticateUser()
        }
        else
        {
            finger_print.visibility=View.GONE
        }
    }

//    private fun checkBiometricSupport2(): Boolean {
//
//        val biometricManager = BiometricManager.from(this)
//        when (biometricManager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)) {
//            BiometricManager.BIOMETRIC_SUCCESS ->
//            {
//                return true
//                //Log.d("MY_APP_TAG", "App can authenticate using biometrics.")
//            }
//            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
//            {
//                return false
//                 //Log.e("MY_APP_TAG", "No biometric features available on this device.")
//            }
//
//            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
//                {
//                    return false
//                    //Log.e("MY_APP_TAG", "Biometric features are currently unavailable."
//                }
//
//            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
//                notifyUser("No biometric data enrolled")
//                // Prompts the user to create credentials that your app accepts.
//                return false
//
//            }
//        }
//        return false
//    }

    fun checkBiometricFeatureAvailability(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)

        when (biometricManager.canAuthenticate()) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                return true
                Log.v("Biometric Status ","success")
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                // No biometric features available on this device
                Log.v("Biometric Status ","No biometric features available on this device")
                return false
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                // Biometric features are currently unavailable
                Log.v("Biometric Status ","Biometric features are currently unavailable")
                return false
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                // No biometric features enrolled on this device
                Log.v("Biometric Status ","No biometric features enrolled on this device")
                notifyUser("No biometric features enrolled on this device")
                return false
            }
        }
        return false
    }

    private fun checkBiometricSupport(): Boolean {

        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE)
                as KeyguardManager

        if (!keyguardManager.isKeyguardSecure) {

            notifyUser("Lock screen security not enabled in Settings")
            return false
        }

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.USE_BIOMETRIC) !=
            PackageManager.PERMISSION_GRANTED) {

            notifyUser("Fingerprint authentication permission not enabled")
            return false
        }

        return if (packageManager.hasSystemFeature(
                PackageManager.FEATURE_FINGERPRINT)) {
            true
        } else false
    }

    private fun setRegViews() {

        finger_print.setOnClickListener(this)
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

    private val authenticationCallback: BiometricPrompt.AuthenticationCallback
        get() = @RequiresApi(Build.VERSION_CODES.P)
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int,
                                               errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
//                notifyUser("Authentication error: $errString")
            }

            override fun onAuthenticationHelp(helpCode: Int,
                                              helpString: CharSequence) {
                super.onAuthenticationHelp(helpCode, helpString)
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
//                notifyUser("Authentication Failed")
            }

            override fun onAuthenticationSucceeded(result:
                                                   BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                val mpinSP     = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
                val MPIN=mpinSP.getString("Mpin", null)
                Log.v("sfsdfdsddd","mpin "+MPIN)
                MpinVerification(MPIN!!)
//                notifyUser("Authentication Succeeded")

            }
        }
    private fun getCancellationSignal(): CancellationSignal {

        cancellationSignal = CancellationSignal()
        cancellationSignal?.setOnCancelListener {
            notifyUser("Cancelled via signal")
        }
        return cancellationSignal as CancellationSignal
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun authenticateUser() {
        val biometricPrompt = BiometricPrompt.Builder(this)
            .setTitle("Unlock Score Connect")
            .setSubtitle("Unlock using fingerprint or MPIN")
            .setNegativeButton("Use MPIN", this.mainExecutor, DialogInterface.OnClickListener { dialog, which ->
//                notifyUser("Cancellerd")
            }).build()

        biometricPrompt.authenticate(getCancellationSignal(), mainExecutor,
            authenticationCallback)
    }


    @RequiresApi(Build.VERSION_CODES.P)
    override fun onClick(v: View) {
        when (v.id) {
            R.id.finger_print->{
                authenticateUser()
            }
            R.id.tvLogout -> {
                try {
                    doLogout()
                    /*        val dialog1 = Dialog(this)
                            dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
                            dialog1 .setCancelable(false)
                            dialog1 .setContentView(R.layout.logout_popup)
                            val btn_Yes = dialog1 .findViewById(R.id.btnYes) as Button
                            val btn_No = dialog1 .findViewById(R.id.btnNo) as Button

                            btn_No.setOnClickListener {
                                dialog1 .dismiss()
                            }

                            btn_Yes.setOnClickListener {
                                dialog1.dismiss()

                            }

                            dialog1.show()*/
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            R.id.one -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("1")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )
                                } else {
                                    et_5.setText("1")
                                }
                            } else {
                                et_4.setText("1")
                            }
                        } else {
                            et_3.setText("1")
                        }
                    } else {
                        et_2.setText("1")
                    }
                } else {
                    et_1.setText("1")
                }
            }

            R.id.two -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("2")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )

                                } else {
                                    et_5.setText("2")
                                }
                            } else {
                                et_4.setText("2")
                            }
                        } else {
                            et_3.setText("2")
                        }
                    } else {
                        et_2.setText("2")
                    }
                } else {
                    et_1.setText("2");
                }
            }
            R.id.three -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("3")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )

                                } else {
                                    et_5.setText("3")
                                }
                            } else {
                                et_4.setText("3")
                            }
                        } else {
                            et_3.setText("3")
                        }
                    } else {
                        et_2.setText("3")
                    }
                } else {
                    et_1.setText("3")
                }
            }
            R.id.four -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("4")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )
                                } else {
                                    et_5.setText("4")
                                }
                            } else {
                                et_4.setText("4")
                            }
                        } else {
                            et_3.setText("4")
                        }
                    } else {
                        et_2.setText("4")
                    }
                } else {
                    et_1.setText("4")
                }
            }
            R.id.five -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("5")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )

                                } else {
                                    et_5.setText("5")
                                }
                            } else {
                                et_4.setText("5")
                            }
                        } else {
                            et_3.setText("5")
                        }
                    } else {
                        et_2.setText("5")
                    }
                } else {
                    et_1.setText("5")
                }
            }
            R.id.six -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("6")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )


                                } else {
                                    et_5.setText("6")
                                }
                            } else {
                                et_4.setText("6")
                            }
                        } else {
                            et_3.setText("6")
                        }
                    } else {
                        et_2.setText("6")
                    }
                } else {
                    et_1.setText("6")
                }
            }
            R.id.seven -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("7")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )


                                } else {
                                    et_5.setText("7")
                                }
                            } else {
                                et_4.setText("7")
                            }
                        } else {
                            et_3.setText("7")
                        }
                    } else {
                        et_2.setText("7")
                    }
                } else {
                    et_1.setText("7")
                }
            }
            R.id.eight -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("8")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )


                                } else {
                                    et_5.setText("8")
                                }
                            } else {
                                et_4.setText("8")
                            }
                        } else {
                            et_3.setText("8")
                        }
                    } else {
                        et_2.setText("8")
                    }
                } else {
                    et_1.setText("8")
                }
            }
            R.id.nine -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("9")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )


                                } else {
                                    et_5.setText("9")
                                }
                            } else {
                                et_4.setText("9")
                            }
                        } else {
                            et_3.setText("9")
                        }
                    } else {
                        et_2.setText("9")
                    }
                } else {
                    et_1.setText("9")
                }
            }
            R.id.zero -> {
                if (et_1.length() == 1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("0")
                                    MpinVerification(
                                        et_1.getText().toString() + et_2.getText()
                                            .toString() + et_3.getText().toString() +
                                                et_4.getText().toString() + et_5.getText()
                                            .toString() + et_6.getText().toString()
                                    )
                                } else {
                                    et_5.setText("0")
                                }
                            } else {
                                et_4.setText("0")
                            }
                        } else {
                            et_3.setText("0")
                        }
                    } else {
                        et_2.setText("0")
                    }
                } else {
                    et_1.setText("0")
                }
            }
            R.id.showPin -> {
                if (show == false) {
                    et_1.transformationMethod = null
                    et_2.transformationMethod = null
                    et_3.transformationMethod = null
                    et_4.transformationMethod = null
                    et_5.transformationMethod = null
                    et_6.transformationMethod = null
                    show = true
                    imgShowPin.setBackgroundResource(R.drawable.ic_visibility)
                } else {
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
            R.id.clear -> {
                if (et_6.length() == 1) {
                    et_6.setText("")
                } else {
                    if (et_5.length() == 1) {
                        et_5.setText("")
                    } else {
                        if (et_4.length() == 1) {
                            et_4.setText("")
                        } else {
                            if (et_3.length() == 1) {
                                et_3.setText("")
                            } else {
                                if (et_2.length() == 1) {
                                    et_2.setText("")
                                } else {
                                    if (et_1.length() == 1) {
                                        et_1.setText("")
                                    } else {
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
            val dialog1 = Dialog(this)
            dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog1.setCancelable(false)
            dialog1.setContentView(R.layout.logout_popup)
            val btn_Yes = dialog1.findViewById(R.id.btnYes) as Button
            val btn_No = dialog1.findViewById(R.id.btnNo) as Button

            btn_No.setOnClickListener {
                dialog1.dismiss()
            }
            btn_Yes.setOnClickListener {
                dialog1.dismiss()
                dologoutchanges()
                startActivity(Intent(this@MpinActivity, SplashActivity::class.java))
            }

            dialog1.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun dologoutchanges() {


        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5, 0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7, 0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    private fun MpinVerification(Mpin: String) {
        when (ConnectivityUtils.isConnected(this)) {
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
                try {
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

                        val FK_OdMonUsers =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val FK_Customer =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "4")
                        requestObject1.put(
                            "FK_OdMonUsers",
                            FK_OdMonUsers.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put(
                            "FK_Customer",
                            FK_Customer.getString("FK_Customer", null)
                        )
                        requestObject1.put("MPIN", Mpin)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("TAG", "requestObject1  mpin   " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.",
                            Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getVerifyMPIN("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("RESPONSE  ", "" + response.toString())
                                val jobjt = jObject.getJSONObject("MPINInfodet")
                                if (jObject.getString("StatusCode") == "0") {

                                    Log.e(
                                        "LASTUPDATE MPIN  ",
                                        "" + jobjt.getString("LastPerformanceupdatedate")
                                    )
                                    val lastupateSP = applicationContext.getSharedPreferences(
                                        Config.SHARED_PREF34,
                                        0
                                    )
                                    val lastupateEditer = lastupateSP.edit()
                                    lastupateEditer.putString(
                                        "lastupdatedatempin",
                                        jobjt.getString("LastPerformanceupdatedate")
                                    )
                                    lastupateEditer.commit()


                                    loadCommonApiDetailsFetch(commonCode!!)


                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@MpinActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@MpinActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    et_1.text.clear()
                                    et_2.text.clear()
                                    et_3.text.clear()
                                    et_4.text.clear()
                                    et_5.text.clear()
                                    et_6.text.clear()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@MpinActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                invalidPin(dialog)
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Log.e("TAG", "" + t)
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mpin = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
                if (mpin.getString("Mpin", null) == Mpin) {

                    val dialogBuilder =
                        android.app.AlertDialog.Builder(this@MpinActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("No internet connection, you can proceed your work in offline mode.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                            dialog.dismiss()
                            val fromSP =
                                applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
                            val fromEditer = fromSP.edit()
                            fromEditer.putString("From", "MPIN")
                            fromEditer.commit()
                            intent = Intent(applicationContext, OfflineModeActivity::class.java)
                            startActivity(intent)
                            finish()
                        })
                        .setNegativeButton("Cancel", DialogInterface.OnClickListener { dialog, id ->
                            dialog.dismiss()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                    val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                    nbutton.setTextColor(Color.RED)
                } else {

                    val dialogBuilder =
                        android.app.AlertDialog.Builder(this@MpinActivity, R.style.MyDialogTheme)
//                    dialogBuilder.setMessage("Invalid MPIN.")
                    dialogBuilder.setMessage("No internet connection, you can't proceed with offline mode due to Invalid Mpin.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                            dialog.dismiss()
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

    private fun loadCommonApiDetailsFetch(appcode: String) {
        try {
            when (ConnectivityUtils.isConnected(this)) {
                true -> {
                    progressDialog = ProgressDialog(this@MpinActivity, R.style.Progress)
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

                            requestObject1.put("BankKey", appcode)
                            requestObject1.put("CommonCode", appcode)
                            Log.v("dfsdasdasdss", "req  " + requestObject1)

                        } catch (e: Exception) {
                            progressDialog!!.dismiss()
                            e.printStackTrace()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }

                        val body = RequestBody.create(
                            okhttp3.MediaType.parse("application/json; charset=utf-8"),
                            requestObject1.toString()
                        )
                        val call = apiService.getCommoncode("perfect_url", "", body)
                        call.enqueue(object : retrofit2.Callback<String> {
                            override fun onResponse(
                                call: retrofit2.Call<String>, response:
                                Response<String>
                            ) {
                                try {
                                    progressDialog!!.dismiss()
                                    val jObject = JSONObject(response.body())
                                    if (jObject.getString("StatusCode") == "0") {

                                        val commonapiurl = jObject.getString("CommonAPIURL")
                                        val commonapiurlSP =
                                            applicationContext.getSharedPreferences(
                                                Config.SHARED_PREF33,
                                                0
                                            )
                                        val commonapiurlSPEditer = commonapiurlSP.edit()
                                        commonapiurlSPEditer.putString("CommonAPIURL", commonapiurl)
                                        commonapiurlSPEditer.commit()

                                        val commonapi = jObject.getString("CommonAPI")
                                        val commonapiSP = applicationContext.getSharedPreferences(
                                            Config.SHARED_PREF32,
                                            0
                                        )
                                        val commonapiSPEditer = commonapiSP.edit()
                                        commonapiSPEditer.putString("CommonAPI", commonapi)
                                        commonapiSPEditer.commit()

                                        intent =
                                            Intent(applicationContext, HomeActivity::class.java)
                                        startActivity(intent)
                                        finish()

                                    } else if (jObject.getString("StatusCode") == "1") {

                                        //val jobjt = jObject.getJSONObject("EXMessage")
                                        val dialogBuilder = android.app.AlertDialog.Builder(
                                            this@MpinActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                    etxt_appcode.setText("")

                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    } else {
                                        val mySnackbar = Snackbar.make(
                                            findViewById(R.id.rl_main),
                                            jObject.getString("EXMessage"), Snackbar.LENGTH_SHORT
                                        )
                                        mySnackbar.show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("sdfsfsdfdf", "3341     " + e.toString())
                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(
                                        findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()
                                    e.printStackTrace()
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                                progressDialog!!.dismiss()
                                Log.e("sdfsfsdfdf", "3342     " + t.message)
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                            }
                        })

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        Log.e("sdfsfsdfdf", "3343    " + e.toString())
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                }
                false -> {
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        "No Internet Connection!!",
                        Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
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

    override fun onBackPressed() {
        // super.onBackPressed()
        finishAffinity()
    }
}


