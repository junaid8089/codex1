package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputLayout
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.session.BaseActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.UserListViewAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Fragment.HigherAuthFragment
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.UserDetailsListItem
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_notification.btnSubmit
import kotlinx.android.synthetic.main.activity_notification.imHome
import kotlinx.android.synthetic.main.activity_notification.imback
import kotlinx.android.synthetic.main.activity_notification.tab_layout
import kotlinx.android.synthetic.main.activity_notification.tvNotificationlist
import kotlinx.android.synthetic.main.activity_notification.tvSendNotification
import kotlinx.android.synthetic.main.activity_notification.tv_agentnote
import kotlinx.android.synthetic.main.activity_notification.viewpager
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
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
import java.util.Calendar
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class NotificationActivity : BaseActivity() ,View.OnClickListener {

    val TAG : String ="NotificationActivity"
    private var isDark = false
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var progressDialog: ProgressDialog? = null
    lateinit var dbHelper : DBHandler
    private var strUserName:String?=""
    private var strUserId:String?=""
    private var list_view: ListView?=null
    var jsonObject1 = JSONObject()
    var jsonObj = JsonObject()
    var jsArray = JSONArray()
    val jsonArray2= JsonArray()
    private var array_sort1 = java.util.ArrayList<UserDetailsListItem>()
    private var dataList = java.util.ArrayList<String>()
    private var userList = java.util.ArrayList<String>()
    var Useradapter:UserListViewAdapter?=null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        this.window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_notification)

        Log.e(TAG,"Start    82");
        isDark = ThemeManager.isDarkMode(this)
        setRegView()
        applyColorTheme()
        getTabData()
    }

    private fun applyColorTheme() {
        val dp = resources.displayMetrics.density
        val rlMain = findViewById<View>(R.id.rl_main)
        val header = findViewById<LinearLayout>(R.id.header)
        val tabLayout = tab_layout
        val lnrNote = findViewById<LinearLayout>(R.id.lnrNote)
        val lnrBottomBtn = findViewById<LinearLayout>(R.id.lnrBottomBtn)
        val tvReset = tvSendNotification
        val tvSubmitBtn = tvNotificationlist

        if (isDark) {
            rlMain?.setBackgroundColor(Color.parseColor("#0D1B2E"))
            header?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor("#0A1623"))
                setStroke((1f * dp).toInt(), Color.parseColor("#1A2D42"))
            }
            header?.findViewById<TextView>(R.id.txtHeader)?.setTextColor(Color.parseColor("#E8EDF5"))
            header?.findViewById<ImageView>(R.id.imback)?.setColorFilter(Color.parseColor("#D0DBE6"))
            header?.findViewById<ImageView>(R.id.imHome)?.setColorFilter(Color.parseColor("#D0DBE6"))

            tabLayout.setBackgroundColor(Color.parseColor("#0A1623"))
            tabLayout.setTabTextColors(
                Color.parseColor("#4A5E6D"),
                Color.parseColor("#7BB3F0")
            )
            tabLayout.setSelectedTabIndicatorColor(Color.parseColor("#1976D2"))

            lnrNote?.setBackgroundColor(Color.parseColor("#0D1B2E"))
            tv_agentnote?.setTextColor(Color.parseColor("#C8D5E8"))
            tv_agentnote?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(Color.parseColor("#142233"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2A4060"))
            }
            // Disable TIL hint management so EditText can own the hint color
            val til = findViewById<TextInputLayout>(R.id.tilAgentNote)
            til?.isHintEnabled = false
            tv_agentnote?.hint = "Agent Note *"
            tv_agentnote?.setHintTextColor(Color.parseColor("#6B84A0"))

            lnrBottomBtn?.setBackgroundColor(Color.parseColor("#0A1623"))
            tvReset?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.TRANSPARENT)
                setStroke((1.5f * dp).toInt(), Color.parseColor("#1E3A5A"))
            }
            tvReset?.setTextColor(Color.parseColor("#5B8DB8"))
            tvSubmitBtn?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.parseColor("#1565C0"))
            }
        } else {
            rlMain?.setBackgroundColor(Color.parseColor("#F5F7FA"))
            // header keeps defaulter_toolbar_bg from XML
            header?.findViewById<TextView>(R.id.txtHeader)?.setTextColor(Color.parseColor("#1F2933"))
            header?.findViewById<ImageView>(R.id.imback)?.setColorFilter(Color.parseColor("#1F2933"))
            header?.findViewById<ImageView>(R.id.imHome)?.setColorFilter(Color.parseColor("#1F2933"))

            tabLayout.setBackgroundColor(Color.WHITE)
            tabLayout.setTabTextColors(
                Color.parseColor("#6B7280"),
                Color.parseColor("#1976D2")
            )
            tabLayout.setSelectedTabIndicatorColor(Color.parseColor("#1976D2"))

            lnrNote?.setBackgroundColor(Color.WHITE)

            lnrBottomBtn?.setBackgroundColor(Color.WHITE)
            // tvReset and tvSubmitBtn keep XML drawables in light mode
        }
    }

    private fun getTabData() {
        val userListData = this.getSharedPreferences(Config.SHARED_PREF22, 0)
        userListData.edit().clear().apply()
        val pagerAdapter = PageAdapter(supportFragmentManager,this@NotificationActivity)
        viewpager.adapter=pagerAdapter
        tab_layout.setupWithViewPager(viewpager)
        // Iterate over all tabs and set the custom view

        // Iterate over all tabs and set the custom view
        for (i in 0 until tab_layout.getTabCount()) {
            val tab = tab_layout.getTabAt(i)
            tab!!.setCustomView(pagerAdapter.getTabView(i, isDark))
        }


    }


    private fun setRegView() {
        btnSubmit.setOnClickListener(this)
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tvSendNotification.setOnClickListener(this)
        tvNotificationlist.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
    }

    private fun CheckValidation() {
        val jsUserList  = this.getSharedPreferences(Config.SHARED_PREF22,0)
        val jsData = jsUserList.getString("jsData",null)

        Log.e(TAG,"jsData  112200  "+jsData)
        if(tv_agentnote.text.toString().isEmpty()){
            tv_agentnote.setError("Please Enter notification note")
        }else if(jsData==null){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please select recipient.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id -> dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }else{
            getNotificationResult(jsData)
        }
    }

   /* private fun CheckValidation() {
        val jsUserList  = applicationContext.getSharedPreferences(Config.SHARED_PREF21,0)
        val jsData = jsUserList.getString("jsData",null)
        if(tv_agentnote.text.toString().isEmpty()){
            tv_agentnote.setError("Please Enter noticifation note")
        }else if(jsData==null){
            Toast.makeText(this,"Not select recipient",Toast.LENGTH_LONG).show()
        }else{
            getNotificationResult(jsData)
        }
    }*/

    private fun getNotificationResult(jsData: String?) {

        when(ConnectivityUtils.isConnected(this@NotificationActivity)) {
            true -> {
                try {
                    val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    progressDialog = ProgressDialog(this@NotificationActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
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
                        jsArray = JSONArray()
                        val TokenSP     = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        val strDate = Calendar.getInstance().time
                        val df = SimpleDateFormat("yyyy-MM-dd")
                        val formattedDate = df.format(strDate)
                        jsArray = JSONArray(jsData)
                        /* val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                         val DtDate = sdf1.parse(strDate)
                         val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                         strDate = sdf2.format(DtDate)*/

                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("TransDate", formattedDate )
                        requestObject1.put("List",jsArray)
                        requestObject1.put("NotificationMessage", tv_agentnote.text.toString())
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"jsArray   193   "+jsArray);
                        Log.e(TAG,"jsArray   1935555   "+requestObject1);

                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getNotificationData("perfect_url",token1,body)
                    call.enqueue(object:retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jsonObj = jObject.getJSONObject("notificationDetailsUpdateInfo")
                                    showSuccessSheet(jsonObj.getString("Message"))


                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@NotificationActivity)
                                            startActivity(Intent(this@NotificationActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }

                            }catch (e:java.lang.Exception){
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                            TODO("Not yet implemented")
                        }

                    })

                }catch (e:Exception){
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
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

    override fun onClick(v: View?) {
        when(v?.id){

            R.id.btnSubmit ->{
                CheckValidation()
            }
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.tvNotificationlist -> {
//                intent = Intent(applicationContext, NotificationStatusActivity::class.java)
//                startActivity(intent)

                CheckValidation()
            }
            R.id.tvSendNotification -> {

                resetData()


            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.tv_date ->{
                Config.Utils.hideSoftKeyBoard(this@NotificationActivity,v)
                //dateSelector2()
            }


        }
    }

    private fun resetData() {

        when(ConnectivityUtils.isConnected(this@NotificationActivity)) {
            true -> {
                tv_agentnote.setText("")
                getTabData()
                val userListData = this.getSharedPreferences(Config.SHARED_PREF22, 0)
                userListData.edit().clear().apply()
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
            }
        }

    }

    private fun showSuccessSheet(message: String) {
        val dialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_success_notification, null)
        dialog.setContentView(view)
        dialog.setCancelable(false)

        val dp = resources.displayMetrics.density
        val llRoot = view.findViewById<LinearLayout>(R.id.llSuccessRoot)
        val tvTitle = view.findViewById<TextView>(R.id.tvSuccessTitle)
        val tvMsg = view.findViewById<TextView>(R.id.tvSuccessMessage)
        val divider = view.findViewById<View>(R.id.viewSuccessDivider)
        val dragHandle = view.findViewById<View>(R.id.viewDragHandle)
        val btnOk = view.findViewById<TextView>(R.id.btnSuccessOk)

        tvMsg.text = message

        // Apply dark / light theme
        if (isDark) {
            view.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadii = floatArrayOf(20f * dp, 20f * dp, 20f * dp, 20f * dp, 0f, 0f, 0f, 0f)
                setColor(Color.parseColor("#1A2535"))
            }
            dragHandle?.setBackgroundColor(Color.parseColor("#2A3650"))
            tvTitle?.setTextColor(Color.parseColor("#E8EDF5"))
            tvMsg?.setTextColor(Color.parseColor("#6B84A0"))
            divider?.setBackgroundColor(Color.parseColor("#2A3650"))
        } else {
            // bg_bottom_sheet from XML handles light mode background
            dragHandle?.setBackgroundColor(Color.parseColor("#D0D7E0"))
            tvTitle?.setTextColor(Color.parseColor("#1F2933"))
            tvMsg?.setTextColor(Color.parseColor("#6B7280"))
            divider?.setBackgroundColor(Color.parseColor("#E8ECF0"))
        }

        btnOk.setOnClickListener {
            dialog.dismiss()
            onBackPressed()
        }

        dialog.show()
    }

    class PageAdapter(fm: FragmentManager?, var context: Context) : FragmentPagerAdapter(fm!!) {
        var tabTitles = arrayOf(/*"UserList", */"Higher Authority")

        override fun getCount(): Int {
            return tabTitles.size
        }

        override fun getItem(position: Int): Fragment {
            when (position) {
             //   0 -> return UserListFragment()
            //    1 -> return HigherAuthFragment()
                0 -> return HigherAuthFragment()
            }
            return null!!
        }

        override fun getPageTitle(position: Int): CharSequence? {
            // Generate title based on item position
            return tabTitles[position]
        }

        fun getTabView(position: Int, isDark: Boolean = false): View {
            val tab = LayoutInflater.from(context).inflate(R.layout.custom_tab, null)
            val tv = tab.findViewById<View>(R.id.custom_text) as TextView
            tv.text = tabTitles[position]
            tv.setTextColor(
                if (isDark) Color.parseColor("#7BB3F0")
                else Color.parseColor("#1976D2")
            )
            return tab
        }

    }


}














