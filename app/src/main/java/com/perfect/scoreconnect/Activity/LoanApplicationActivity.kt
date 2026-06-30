package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.LoanAppAdapter
import com.perfect.scoreconnect.Helper.Config
import android.graphics.drawable.GradientDrawable
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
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
import java.text.SimpleDateFormat
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoanApplicationActivity: BaseActivity(),View.OnClickListener{
    private var progressDialog: ProgressDialog? = null
    private lateinit var tvTitle: TextView
    private lateinit var rvOverduelist: RecyclerView
    private var transDate: String? = null
    var adapter: LoanAppAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_loan_application)
        setRegViews()
        applyColorTheme()
        getLoanAppist()
    }

    override fun onResume() {
        super.onResume()
        applyColorTheme()
    }

    private fun setRegViews() {
        tvTitle       = findViewById(R.id.tvTitle)
        rvOverduelist = findViewById(R.id.rvOverduelist)
        findViewById<ImageView>(R.id.imback).setOnClickListener(this)
        findViewById<ImageView>(R.id.imHome).setOnClickListener(this)
    }

    private fun getLoanAppist() {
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
                progressDialog = ProgressDialog(this@LoanApplicationActivity, R.style.Progress)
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
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        val sdf = SimpleDateFormat("yyyy-MM-dd")
                        transDate = sdf.format(Date())
                        System.out.println(" C DATE is  "+transDate)
                        requestObject1.put("Reqmode", "1")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("TransDate",transDate)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("checkClientTrusted"," requestObject1 is "+requestObject1.toString())

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getloanapplist("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("SuspiciousIndentation")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    var jobj = jObject.getJSONObject("LoanApplicationList")
                                    var jsonArray = jobj.getJSONArray("LoanApplicationListDetails")
                                    tvTitle!!.text = jsonArray.length().toString()
                                    tvTitle!!.visibility = android.view.View.VISIBLE

                                    if (jsonArray.length() != 0) {
                                        adapter = LoanAppAdapter(this@LoanApplicationActivity, jsonArray, ThemeManager.isDarkMode(this@LoanApplicationActivity))
                                        rvOverduelist!!.setHasFixedSize(true)
                                        rvOverduelist!!.setLayoutManager(LinearLayoutManager(this@LoanApplicationActivity))
                                        rvOverduelist!!.setAdapter(adapter);
                                    }
                                    else {
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanApplicationActivity)
                                        builder.setMessage("Some Error has occured ")
                                        builder.setIcon(android.R.drawable.ic_dialog_alert)
                                        builder.setPositiveButton("Ok") { dialogInterface, which ->
                                        }
                                        val alertDialog: AlertDialog = builder.create()
                                        alertDialog.setCancelable(false)
                                        alertDialog.show()
                                    }
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                  }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanApplicationActivity, R.style.MyDialogTheme)
                                    var jobj = jObject.getJSONObject("LoanApplicationList")
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                          .setCancelable(false)
                                          .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                  dialog, id -> dialog.dismiss()
                                              finish()
                                          })
                                    val alert = dialogBuilder.create()
                                        alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                }
                            }
                            catch (e: Exception) {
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

    private fun applyColorTheme() {
        val tm = ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density
        val isDark = c.isDark

        val screenBg  = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr= if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg     = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr    = if (isDark) "#2A4060" else "#DDE4EE"

        // Root background
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(Color.parseColor(screenBg))

        // Toolbar
        val toolbarShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), Color.parseColor(toolbarBdr))
        }
        findViewById<android.view.View>(R.id.header)?.background = toolbarShape

        // Toolbar title
        findViewById<android.widget.TextView>(R.id.tvScreenTitle)
            ?.setTextColor(Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933"))

        // Icon buttons
        val btnShape = {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), Color.parseColor(btnBdr))
            }
        }
        listOf(R.id.imback, R.id.imHome).forEach {
            findViewById<android.view.View>(it)?.background = btnShape()
        }

        // Tint back/home icons for dark mode
        val iconTint = Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
        findViewById<android.widget.ImageView>(R.id.imback)?.setColorFilter(iconTint)
        findViewById<android.widget.ImageView>(R.id.imHome)?.setColorFilter(iconTint)

        // Refresh adapter with current theme
        adapter?.isDark = isDark
        adapter?.notifyDataSetChanged()
    }

    override fun onClick(v: View) {
        when(v.id){
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }
}
