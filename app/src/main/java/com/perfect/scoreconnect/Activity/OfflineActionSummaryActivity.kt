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
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.OfflineSiteVisitAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ThemeManager
import android.graphics.drawable.GradientDrawable
import android.widget.LinearLayout
import android.widget.TextView
import android.content.res.ColorStateList
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_offlineactionsummary.imHome
import kotlinx.android.synthetic.main.activity_offlineactionsummary.imback
import kotlinx.android.synthetic.main.activity_offlineactionsummary.llSyncData
import kotlinx.android.synthetic.main.activity_offlineactionsummary.sitevisit_data_list
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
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
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class OfflineActionSummaryActivity : BaseActivity(), View.OnClickListener {

    val TAG: String? = "OfflineActionSummaryActivity"
    lateinit var dbHelper: DBHandler
    internal var sitevisitlist = ArrayList<SiteVisitModel>()
    private var result: Boolean? = null
    var jsnarray = JSONArray()
    private var progressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_offlineactionsummary)

        dbHelper = DBHandler(this)
        //  dbHelper.deleteSiteVisitData()
        sitevisitlist = ArrayList(dbHelper.readAllData())

        sitevisit_data_list.visibility = View.VISIBLE
        val gson = Gson()
        val listString =
            gson.toJson(sitevisitlist, object : TypeToken<ArrayList<SiteVisitModel>>() {}.type)
        jsnarray = JSONArray(listString)
        val lLayout = GridLayoutManager(this@OfflineActionSummaryActivity, 1)
        sitevisit_data_list!!.layoutManager = lLayout as RecyclerView.LayoutManager?
        sitevisit_data_list!!.setHasFixedSize(true)
        val isDark = ThemeManager.isDarkMode(this)
        val adapter = OfflineSiteVisitAdapter(this@OfflineActionSummaryActivity, jsnarray, isDark)
        sitevisit_data_list!!.adapter = adapter
        applyColorTheme(isDark)
        setRegViews()
    }

    private fun applyColorTheme(isDark: Boolean) {
        val dp = resources.displayMetrics.density

        val screenBg    = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg   = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr  = if (isDark) "#1A2E45" else "#E5E9EE"
        val textMain    = if (isDark) "#FFFFFF" else "#1F2933"
        val textMuted   = if (isDark) "#6B84A0" else "#7B8794"
        val stripBg     = if (isDark) "#142233" else "#FFFFFF"
        val stripBdr    = if (isDark) "#1E3450" else "#DDE4EE"
        val countBg     = if (isDark) "#1B4070" else "#145C8A"
        val syncBarBg   = if (isDark) "#0A1623" else "#145C8A"

        // Root screen background
        findViewById<View>(R.id.rl_main)
            .setBackgroundColor(Color.parseColor(screenBg))

        // Toolbar
        (findViewById<View>(R.id.header) as? LinearLayout)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor(toolbarBg))
                setStroke((1f * dp).toInt(), Color.parseColor(toolbarBdr))
            }

        // Toolbar title
        (findViewById<View>(R.id.tvScreenTitle) as? TextView)
            ?.setTextColor(Color.parseColor(textMain))

        // Toolbar icon tint
        val iconTint = if (isDark)
            ColorStateList.valueOf(Color.WHITE) else null
        listOf(R.id.imback, R.id.imHome).forEach { id ->
            (findViewById<View>(id) as? android.widget.ImageView)
                ?.imageTintList = iconTint
        }

        // Count strip card
        (findViewById<View>(R.id.llCountStrip) as? LinearLayout)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor(stripBg))
                setStroke((1f * dp).toInt(), Color.parseColor(stripBdr))
            }
        (findViewById<View>(R.id.tvPendingLabel) as? TextView)
            ?.setTextColor(Color.parseColor(textMuted))
        (findViewById<View>(R.id.tvCount) as? TextView)?.apply {
            text = jsnarray.length().toString()
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(countBg))
            }
        }

        // Sync bar
        (findViewById<View>(R.id.llArchSync) as? LinearLayout)
            ?.setBackgroundColor(Color.parseColor(syncBarBg))
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        llSyncData.setOnClickListener(this)
    }

    @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }

            R.id.llSyncData -> {
                syncData()
            }
        }
    }

    @SuppressLint("Range")
    private fun syncData() {
        when (ConnectivityUtils.isConnected(this!!)) {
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
                try {
                    progressDialog =
                        ProgressDialog(this@OfflineActionSummaryActivity, R.style.Progress)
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

                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sharedPref.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        val jsonArray = JSONArray()
                        val db = DBHandler(this!!)

                        val cursor = db.select("sitevisittable")
                        var i = 0
                        if (cursor.moveToFirst()) {
                            do {
                                val jsonObject1 = JSONObject()
                                try {

                                    var strDate =
                                        cursor.getString(cursor.getColumnIndex("transdate"))
                                    val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                                    val DtDate = sdf1.parse(strDate)
                                    val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                                    strDate = sdf2.format(DtDate)

                                    var strTime =
                                        cursor.getString(cursor.getColumnIndex("actiontime"))
                                    val sdf3 = SimpleDateFormat("hh:mm a")
                                    val TmTime = sdf3.parse(strTime)
                                    val sdf4 = SimpleDateFormat("HH:mm:ss")
                                    strTime = sdf4.format(TmTime)

                                    var strNextDate =
                                        cursor.getString(cursor.getColumnIndex("nextactiondate"))
                                    if (!strNextDate.equals("")) {
                                        val DtNextDate = sdf1.parse(strNextDate)
                                        strNextDate = sdf2.format(DtNextDate)
                                    }

                                    jsonObject1.put(
                                        "FK_OdMonUsers",
                                        cursor.getString(cursor.getColumnIndex("fkodmonusers"))
                                    )
                                    jsonObject1.put("TransDate", strDate)
                                    jsonObject1.put(
                                        "SubModule",
                                        cursor.getString(cursor.getColumnIndex("submodule"))
                                    )
                                    jsonObject1.put(
                                        "FK_AccountCode",
                                        cursor.getString(cursor.getColumnIndex("fkaccount"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRemarksByParty",
                                        cursor.getString(cursor.getColumnIndex("remarksbyparty"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRemarksByUser",
                                        cursor.getString(cursor.getColumnIndex("remarksbyuser"))
                                    )
                                    jsonObject1.put("OdmdtlNextActDate", strNextDate)
                                    jsonObject1.put(
                                        "OdmdtlActionMode",
                                        cursor.getString(cursor.getColumnIndex("actionmode"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlActionReqNotice",
                                        cursor.getString(cursor.getColumnIndex("actionreqnotice"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlActionReqSitevisit",
                                        cursor.getString(cursor.getColumnIndex("actionreqsitevisit"))
                                    )
                                    jsonObject1.put("OdmdtlActTime", strTime)
                                    jsonObject1.put(
                                        "OdmdtlActDur",
                                        cursor.getString(cursor.getColumnIndex("actionduration"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlCallStatus",
                                        cursor.getInt(cursor.getColumnIndex("callstatus"))
                                    )
                                    jsonObject1.put(
                                        "OdMonactdtlLandMark",
                                        cursor.getString(cursor.getColumnIndex("landmarkimg"))
                                    )
                                    jsonObject1.put(
                                        "OdMonactdtlVoice",
                                        cursor.getString(cursor.getColumnIndex("voicenote"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRiskType",
                                        cursor.getInt(cursor.getColumnIndex("accountrisktype"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlCollectionAmount",
                                        cursor.getInt(cursor.getColumnIndex("collectionamount"))
                                    )
                                    jsonObject1.put(
                                        "CuslocLongitude",
                                        cursor.getString(cursor.getColumnIndex("cusloclongitude"))
                                    )
                                    jsonObject1.put(
                                        "CuslocLatitude",
                                        cursor.getString(cursor.getColumnIndex("cusloclatitude"))
                                    )
                                    jsonObject1.put(
                                        "CuslocLocName",
                                        cursor.getString(cursor.getColumnIndex("cuslocname"))
                                    )
                                    jsonObject1.put(
                                        "CuslocLandMark1",
                                        cursor.getString(cursor.getColumnIndex("cusloclandmark1"))
                                    )
                                    jsonObject1.put(
                                        "CuslocLandMark2",
                                        cursor.getString(cursor.getColumnIndex("cusloclandmark2"))
                                    )
                                    jsonObject1.put(
                                        "OdmdtlAckMenthod",
                                        cursor.getInt(cursor.getColumnIndex("sendackno"))
                                    )
                                    jsonObject1.put(
                                        "SaveNoteUser",
                                        cursor.getString(cursor.getColumnIndex("savenoteparty"))
                                    )
                                    jsonObject1.put(
                                        "RemarksTypeUser",
                                        cursor.getString(cursor.getColumnIndex("remarktypeparty"))
                                    )
                                    jsonObject1.put(
                                        "RemarksTypeParty",
                                        cursor.getString(cursor.getColumnIndex("remarktypeuser"))
                                    )
                                    jsonObject1.put(
                                        "RemarksMode",
                                        cursor.getString(cursor.getColumnIndex("remarkmode"))
                                    )
                                    jsonObject1.put(
                                        "SaveNoteParty",
                                        cursor.getString(cursor.getColumnIndex("savenoteuser"))
                                    )


                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }

                                try {
                                    jsonArray.put(i, jsonObject1)
                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                i++
                            } while (cursor.moveToNext())
                        }
                        cursor.close()

                        requestObject1.put("OffLineData", jsonArray)

                        Log.e("TAG", "requestObject1   1921    " + requestObject1)
                        Log.e("TAG", "requestObject1   1921    " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getUpdateOffLineDataInfo("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                Log.e("TAG", "response   1922    " + response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    var i = 0
                                    var size: Int = jsnarray.length()
                                    for (i in 0..size - 1) {
                                        val jsonObject = jsnarray.getJSONObject(i)
                                        result = dbHelper.insertArchCusSiteVisit(
                                            SiteVisitModel(
                                                cusname = jsonObject.getString("cusname"),
                                                loannumber = jsonObject.getString("loannumber"),
                                                fkodmonusers = jsonObject.getString("fkodmonusers"),
                                                transdate = jsonObject.getString("transdate"),
                                                submodule = jsonObject.getString("submodule"),
                                                fkaccount = jsonObject.getString("fkaccount"),
                                                remarksbyparty = jsonObject.getString("remarksbyparty"),
                                                remarksbyuser = jsonObject.getString("remarksbyuser"),
                                                nextactiondate = jsonObject.getString("nextactiondate"),
                                                actionmode = jsonObject.getString("actionmode"),
                                                actionreqnotice = jsonObject.getString("actionreqnotice"),
                                                actionreqsitevisit = jsonObject.getString("actionreqsitevisit"),
                                                actiontime = jsonObject.getString("actiontime"),
                                                actionduration = jsonObject.getString("actionduration"),
                                                callstatus = jsonObject.getString("callstatus"),
                                                landmarkimg = jsonObject.getString("landmarkimg"),
                                                voicenote = jsonObject.getString("voicenote"),
                                                accountrisktype = jsonObject.getString("accountrisktype"),
                                                collectionamount = jsonObject.getString("collectionamount"),
                                                cusloclongitude = jsonObject.getString("cusloclongitude"),
                                                cusloclatitude = jsonObject.getString("cusloclatitude"),
                                                cuslocname = jsonObject.getString("cuslocname"),
                                                cusloclandmark1 = jsonObject.getString("cusloclandmark1"),
                                                cusloclandmark2 = jsonObject.getString("cusloclandmark2"),
                                                sendackno = jsonObject.getString("sendackno"),
                                                customermessage = jsonObject.getString("customermessage"),
                                                savenoteparty = jsonObject.getString("savenoteparty"),
                                                savenoteuser = jsonObject.getString("savenoteuser"),
                                                remarktypeparty = jsonObject.getString("remarktypeparty"),
                                                remarktypeuser = jsonObject.getString("remarktypeuser"),
                                                remarkmode = jsonObject.getString("remarkmode")
                                            )
                                        )
                                    }
                                    dbHelper.deleteSiteVisitData()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineActionSummaryActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data Synced Successffully.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                finish()
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineActionSummaryActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@OfflineActionSummaryActivity)
                                                startActivity(
                                                    Intent(
                                                        this@OfflineActionSummaryActivity,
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

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineActionSummaryActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                progressDialog!!.dismiss()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                        }
                    })
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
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
}