package com.perfect.scoreconnect.Activity

import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_setmpin.clear
import kotlinx.android.synthetic.main.activity_setmpin.eight
import kotlinx.android.synthetic.main.activity_setmpin.et_1
import kotlinx.android.synthetic.main.activity_setmpin.et_2
import kotlinx.android.synthetic.main.activity_setmpin.et_3
import kotlinx.android.synthetic.main.activity_setmpin.et_4
import kotlinx.android.synthetic.main.activity_setmpin.et_5
import kotlinx.android.synthetic.main.activity_setmpin.et_6
import kotlinx.android.synthetic.main.activity_setmpin.five
import kotlinx.android.synthetic.main.activity_setmpin.four
import kotlinx.android.synthetic.main.activity_setmpin.imgShowPin
import kotlinx.android.synthetic.main.activity_setmpin.nine
import kotlinx.android.synthetic.main.activity_setmpin.one
import kotlinx.android.synthetic.main.activity_setmpin.seven
import kotlinx.android.synthetic.main.activity_setmpin.showPin
import kotlinx.android.synthetic.main.activity_setmpin.six
import kotlinx.android.synthetic.main.activity_setmpin.three
import kotlinx.android.synthetic.main.activity_setmpin.tvLogout
import kotlinx.android.synthetic.main.activity_setmpin.two
import kotlinx.android.synthetic.main.activity_setmpin.zero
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


class SetMpinActivity : AppCompatActivity() , View.OnClickListener {

    var show : Boolean = false
    var FK_OdMonUsers : String = ""
    var FK_Customer : String = ""
    var Token : String = ""
    lateinit var dbHelper:DBHandler
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_setmpin)
        applyColorTheme()
        setRegViews()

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

        // Heading
        (findViewById<android.view.View?>(R.id.tvText) as? android.widget.TextView)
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

        // Logout
        (findViewById<android.view.View?>(R.id.tvLogout) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))
    }

    private fun setRegViews() {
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


    private fun doLogout() {
        try {
            val dialog1 = SessionDialog(this)
            dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog1.setCancelable(false)
            dialog1.setContentView(R.layout.logout_popup)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyQuitLogout(
                dialog1.findViewById(R.id.rl_main),
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this),
                dialog1.window
            )
            val btn_Yes = dialog1.findViewById(R.id.btnYes) as Button
            val btn_No = dialog1.findViewById(R.id.btnNo) as Button
            btn_No.setOnClickListener {
                dialog1.dismiss()
            }
            btn_Yes.setOnClickListener {
                dialog1.dismiss()
                Config.dologoutchanges(this@SetMpinActivity)
                startActivity(Intent(this@SetMpinActivity, SplashActivity::class.java))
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

    override fun onClick(v: View) {
        when(v.id){
            R.id.tvLogout->{
                try {
                    doLogout()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            R.id.one -> {
                if(et_1.length()==1) {
                    if (et_2.length() == 1) {
                        if (et_3.length() == 1) {
                            if (et_4.length() == 1) {
                                if (et_5.length() == 1) {
                                    et_6.setText("1")
                                    validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                                        et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())
                                }
                                else {
                                    et_5.setText("1");
                                }
                            }
                            else {
                                et_4.setText("1");
                            }
                        }
                        else {
                            et_3.setText("1");
                        }
                    }
                    else {
                        et_2.setText("1");
                    }
                }
                else {
                    et_1.setText("1");
                }
            }
            R.id.two-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("2")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("2");
                                 }
                             }
                             else {
                                 et_4.setText("2");
                             }
                         }
                         else {
                             et_3.setText("2");
                         }
                     }
                     else {
                         et_2.setText("2");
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
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("3");
                                 }
                             }
                             else {
                                 et_4.setText("3");
                             }
                         }
                         else {
                             et_3.setText("3");
                         }
                     }
                     else {
                         et_2.setText("3");
                     }
                 }
                 else {
                     et_1.setText("3");
                 }
             }
            R.id.four-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("4")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("4");
                                 }
                             }
                             else {
                                 et_4.setText("4");
                             }
                         }
                         else {
                             et_3.setText("4");
                         }
                     }
                     else {
                         et_2.setText("4");
                     }
                 }
                 else {
                     et_1.setText("4");
                 }
             }
            R.id.five-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("5")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("5");
                                 }
                             }
                             else {
                                 et_4.setText("5");
                             }
                         }
                         else {
                             et_3.setText("5");
                         }
                     }
                     else {
                         et_2.setText("5");
                     }
                 }
                 else {
                     et_1.setText("5");
                 }
             }
            R.id.six-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("6")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("6");
                                 }
                             }
                             else {
                                 et_4.setText("6");
                             }
                         }
                         else {
                             et_3.setText("6");
                         }
                     }
                     else {
                         et_2.setText("6");
                     }
                 }
                 else {
                     et_1.setText("6");
                 }
             }
            R.id.seven-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("7")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("7");
                                 }
                             }
                             else {
                                 et_4.setText("7");
                             }
                         }
                         else {
                             et_3.setText("7");
                         }
                     }
                     else {
                         et_2.setText("7");
                     }
                 }
                 else {
                     et_1.setText("7");
                 }
             }
            R.id.eight-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("8")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("8");
                                 }
                             }
                             else {
                                 et_4.setText("8");
                             }
                         }
                         else {
                             et_3.setText("8");
                         }
                     }
                     else {
                         et_2.setText("8");
                     }
                 }
                 else {
                     et_1.setText("8");
                 }
             }
            R.id.nine-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("9")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("9");
                                 }
                             }
                             else {
                                 et_4.setText("9");
                             }
                         }
                         else {
                             et_3.setText("9");
                         }
                     }
                     else {
                         et_2.setText("9");
                     }
                 }
                 else {
                     et_1.setText("9");
                 }
             }
            R.id.zero-> {
                 if(et_1.length()==1) {
                     if (et_2.length() == 1) {
                         if (et_3.length() == 1) {
                             if (et_4.length() == 1) {
                                 if (et_5.length() == 1) {
                                     et_6.setText("0")
                                     validateMpin(et_1.getText().toString()+et_2.getText().toString()+et_3.getText().toString() +
                                             et_4.getText().toString()+et_5.getText().toString()+et_6.getText().toString())

                                 }
                                 else {
                                     et_5.setText("0");
                                 }
                             }
                             else {
                                 et_4.setText("0");
                             }
                         }
                         else {
                             et_3.setText("0");
                         }
                     }
                     else {
                         et_2.setText("0");
                     }
                 }
                 else {
                     et_1.setText("0");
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
            R.id.clear-> {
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

    private fun validateMpin(mPin: String) {
        try {
            et_1.text.clear()
            et_2.text.clear()
            et_3.text.clear()
            et_4.text.clear()
            et_5.text.clear()
            et_6.text.clear()

            val isDark = ThemeManager.isDarkMode(this)
            val sheet = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_mpin_confirm, null)
            sheet.setContentView(sheetView)
            sheet.setCancelable(false)
            PopupThemeHelper.applyMpinConfirm(sheetView, isDark)

            sheetView.findViewById<Button>(R.id.btn_No).setOnClickListener {
                sheet.dismiss()
            }
            sheetView.findViewById<Button>(R.id.btn_Yes).setOnClickListener {
                sheet.dismiss()
                setMpin(mPin)
            }

            sheet.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun setMpin(Mpin:String) {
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
                progressDialog = ProgressDialog(this@SetMpinActivity, R.style.Progress)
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
                    var token1:String=""
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val FK_Customer = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "3")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("FK_Customer", FK_Customer.getString("FK_Customer", null))
                        requestObject1.put("MPIN", Mpin)
                        requestObject1.put("BankKey",  commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getSetMPIN("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("MPINInfodet")


                                if (jObject.getString("StatusCode") == "0") {

                                    val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
                                    val loginEditer = loginSP.edit()
                                    loginEditer.putString("loginsession", "Yes")
                                    loginEditer.commit()
                                    val mpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13,0)
                                    val mpinEditer = mpinSP.edit()
                                    mpinEditer.putString("Mpin", jobjt.getString("MPIN"))
                                    mpinEditer.commit()

                                  /*  val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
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
                                    }
*/

                                    intent = Intent(applicationContext, HomeActivity::class.java)
                                    startActivity(intent)
                                    finish()

                                }
                              else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SetMpinActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@SetMpinActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SetMpinActivity, R.style.MyDialogTheme)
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
