package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_contact_us.btnOk
import kotlinx.android.synthetic.main.activity_contact_us.imback
import kotlinx.android.synthetic.main.activity_contact_us.et_from
import kotlinx.android.synthetic.main.activity_contact_us.et_msg
import kotlinx.android.synthetic.main.activity_contact_us.et_subject
import kotlinx.android.synthetic.main.activity_contact_us.tvPhone
import kotlinx.android.synthetic.main.activity_contact_us.tvWrkinghrs
import kotlinx.android.synthetic.main.activity_contact_us.tvaddress
import kotlinx.android.synthetic.main.activity_contact_us.tvemail
import kotlinx.android.synthetic.main.activity_contact_us.tvheader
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

class ContactUsActivity : BaseActivity(),View.OnClickListener {

    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_contact_us)
        setRegViews()
        getConsolatedList()
        applyTheme()
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        val c       = ThemeManager.resolve(this)
        val isDark  = c.isDark
        val bgPage    = ThemeManager.parseColor(if (isDark) "#0D1B2E" else "#F4F6FA")
        val cardBg    = ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain  = ThemeManager.parseColor(if (isDark) "#FFFFFF" else "#17213A")
        val textMuted = ThemeManager.parseColor(if (isDark) "#7A9AB8" else "#6D7584")
        val fieldBg   = ThemeManager.parseColor(if (isDark) "#1E3248" else "#FFFFFF")
        val fieldBorder = ThemeManager.parseColor(if (isDark) "#2E4460" else "#D8DEE8")
        val iconBg    = ThemeManager.parseColor(if (isDark) "#162233" else "#EEF3FF")
        val divider   = ThemeManager.parseColor(if (isDark) "#1E3248" else "#E6EAF0")

        // Root background
        findViewById<android.view.View>(R.id.rl_main)?.setBackgroundColor(bgPage)

        // Top bar — styled shape matching other screens
        val dp         = resources.displayMetrics.density
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        findViewById<android.widget.LinearLayout>(R.id.topBar)?.background = toolbarShape

        // Back button — same styled shape + tint as other screens
        val btnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(android.graphics.Color.parseColor(btnBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
        }
        imback.background = btnShape
        imback.imageTintList = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null

        // Card
        findViewById<CardView>(R.id.contactCard)?.setCardBackgroundColor(cardBg)

        // Header text
        findViewById<android.widget.TextView>(R.id.tvContactTitle)?.setTextColor(textMain)
        findViewById<android.widget.TextView>(R.id.tvContactSubtitle)?.setTextColor(textMuted)

        // Info text rows
        listOf(R.id.tvheader, R.id.tvaddress, R.id.tvPhone, R.id.tvemail, R.id.tvWrkinghrs).forEach {
            findViewById<android.widget.TextView>(it)?.setTextColor(textMain)
        }

        // Divider
        findViewById<android.view.View>(R.id.contactDivider)?.setBackgroundColor(divider)

        // EditText colours
        listOf(R.id.et_from, R.id.et_subject, R.id.et_msg).forEach {
            val et = findViewById<android.widget.EditText>(it)
            et?.setTextColor(textMain)
            et?.setHintTextColor(textMuted)
        }

        // Field row backgrounds (border + fill)
        val fieldShape = { v: android.view.View ->
            val d = android.graphics.drawable.GradientDrawable()
            d.setColor(fieldBg)
            d.setStroke(2, fieldBorder)
            d.cornerRadius = 5 * resources.displayMetrics.density
            v.background = d
        }
        listOf(R.id.fieldFrom, R.id.fieldSubject, R.id.fieldMsg).forEach {
            findViewById<android.view.View>(it)?.let { v -> fieldShape(v) }
        }

        // Field icon backgrounds
        val iconShape = { v: android.view.View ->
            val d = android.graphics.drawable.GradientDrawable()
            d.setColor(iconBg)
            d.cornerRadii = floatArrayOf(5f, 5f, 0f, 0f, 0f, 0f, 5f, 5f)
                .map { it * resources.displayMetrics.density }.toFloatArray()
            v.background = d
        }
        listOf(R.id.iconFrom, R.id.iconSubject, R.id.iconMsg).forEach {
            findViewById<android.view.View>(it)?.let { v -> iconShape(v) }
        }
    }
    private fun setRegViews() {
        btnOk.setOnClickListener(this)
        imback.setOnClickListener {
            val intent = Intent(this, MoreActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    override fun onClick(v: View?) {
        when(v?.id) {
            R.id.btnOk -> {
                Config.Utils.hideSoftKeyBoard(this@ContactUsActivity,v)
                if (et_from.text.toString().equals("")){
                    et_from.setError("Please enter your name")
                }
                else{
                    if (et_subject.text.toString().equals("")){
                        et_subject.setError("Please enter subject")
                    }
                    else{
                        if (et_msg.text.toString().equals("")){
                            et_msg.setError("Please enter message")
                        }
                        else{
                            sendMail(et_subject.text.toString(),"From  -"+et_from.text.toString()+"\n\n"+ et_msg.text.toString()+"\n\nmessage from "+getString(R.string.app_name) )
                        }
                    }
                }
            }
        }
    }

    private fun sendMail(subject: String, message: String)
    {
        val to = "pssappfeedback@gmail.com"

        val intent = Intent(Intent.ACTION_SEND)
        val addressees = arrayOf(to)
        intent.putExtra(Intent.EXTRA_EMAIL, addressees)
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        intent.putExtra(Intent.EXTRA_TEXT, message)
        intent.setType("message/rfc822")
        startActivity(Intent.createChooser(intent, "Send Email using:"))
    }

    private fun getConsolatedList() {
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
                progressDialog = ProgressDialog(this@ContactUsActivity, R.style.Progress)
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
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","7")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getBankDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("BankDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    tvheader.text = jobjt.getString("BraBankTitle")
                                    tvaddress.text =jobjt.getString("Address")
                                    tvemail.text = jobjt.getString("Emailid")
                                    tvPhone.text = jobjt.getString("LandPhone") +", "+jobjt.getString("BraMobile")
                                    tvWrkinghrs.text = "Working Hours : "+jobjt.getString("StartTime")+"-"+jobjt.getString("EndTime")

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@ContactUsActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@ContactUsActivity)
                                            startActivity(Intent(this@ContactUsActivity, SplashActivity::class.java))


                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@ContactUsActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.MAGENTA)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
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


        val CusImageSP =applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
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

}
