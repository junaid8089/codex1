package com.perfect.scoreconnect.Activity

import DateFilterBottomSheet
import DateUtils
import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.MessageReadStatusAdpater
import com.perfect.scoreconnect.Adapter.NotificationInfoAdapter
import com.perfect.scoreconnect.Adapter.NotificationPostInboxAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Helper.onItemClickListener
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_notification_post_inbox.rcyNotif
import kotlinx.android.synthetic.main.activity_notification_post_inbox.tv_from_date
import kotlinx.android.synthetic.main.activity_notification_status.imHome
import kotlinx.android.synthetic.main.activity_notification_status.imback
import kotlinx.android.synthetic.main.activity_notification_status.rcyListNotif
import okhttp3.OkHttpClient
import okhttp3.RequestBody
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

class NotificationStatusActivity : BaseActivity(),View.OnClickListener {
    var TAG : String = "NotificationStatusActivity"
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var progressDialog1: ProgressDialog? = null

    private var fabMain : FloatingActionButton? = null
    private var fabPostNotification : FloatingActionButton ? = null
    private var fabSentNotifications : FloatingActionButton ? = null

    private var btn_inbox : TextView ? = null
    private var btn_sent : TextView ? = null
    private var txt_inbox : TextView ? = null
    private var txt_sent : TextView ? = null
    private var txt_date_range : TextView ? = null
    private var ll_inbox : LinearLayout ? = null
    private var ll_sent : LinearLayout ? = null
    private var ll_sub_inbox : LinearLayout ? = null
    private var ll_sub_sent : LinearLayout ? = null
    private var llTabBar : LinearLayout ? = null

    private var isDark = false

    val isFabExpanded: BooleanArray = booleanArrayOf(false)
    private var Mode: String?= "0"
    private var strFromdate: String?= "0"
    private var strTodate: String?= "0"
    private var selectMode: Int?= 0
    private lateinit var adapterSent: NotificationPostInboxAdapter
    private lateinit var adapterInbox: NotificationInfoAdapter

    private var lastSelectedMode: Int? = null
    private var lastStartDate: String? = null
    private var lastEndDate: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        this.window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_notification_status)
        setRegValue()

    }

    private fun setRegValue() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        fabMain = findViewById(R.id.fabMain)
        fabPostNotification = findViewById(R.id.fabPostNotification)
        fabSentNotifications = findViewById(R.id.fabSentNotifications)

        btn_inbox = findViewById(R.id.btn_inbox)
        btn_sent = findViewById(R.id.btn_sent)
        txt_inbox = findViewById(R.id.txt_inbox)
        txt_sent = findViewById(R.id.txt_sent)
        txt_date_range = findViewById(R.id.txt_date_range)
        ll_inbox = findViewById(R.id.ll_inbox)
        ll_sent = findViewById(R.id.ll_sent)
        ll_sub_inbox = findViewById(R.id.ll_sub_inbox)
        ll_sub_sent = findViewById(R.id.ll_sub_sent)
        llTabBar = findViewById(R.id.llTabBar)

        isDark = ThemeManager.isDarkMode(this)
        applyColorTheme()

        fabMain!!.setOnClickListener(this)
        fabPostNotification!!.setOnClickListener(this)
        fabSentNotifications!!.setOnClickListener(this)

        btn_inbox!!.setOnClickListener(this)
        btn_sent!!.setOnClickListener(this)
        ll_inbox!!.setOnClickListener(this)
        ll_sent!!.setOnClickListener(this)
        txt_date_range!!.setOnClickListener(this)

        visibilityMode()
        Log.e("","1212545487871   ")
        getCurrentDates()
        getNotifList()
        getNotificationList()



    }

    private fun getCurrentDates() {
        val c = Calendar.getInstance().time
        val df = SimpleDateFormat("dd-MM-yyyy")
        val formattedDate = DateUtils.getCurrentDate(DateUtils.Companion.DateFormatMode.FORMAT_1)
        selectMode = 0
        strFromdate = formattedDate
        strTodate   = formattedDate
        txt_date_range!!.text = "Showing data as on ["+strFromdate+"]"
    }

    private fun setDate() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -3)
        val date = calendar.time
        val format = SimpleDateFormat("yyyy-MM-dd")
        val dateOutput = format.format(date)
        tv_from_date.setText(dateOutput)
    }

    private fun setActiveTab(isInbox: Boolean) {
        if (isDark) {
            val activeBg = Color.parseColor("#1A2535")
            val activeText = Color.parseColor("#E8EDF5")
            val inactiveText = Color.parseColor("#4A5E6D")
            if (isInbox) {
                ll_inbox!!.setBackgroundColor(activeBg)
                ll_sent!!.setBackgroundResource(0)
                btn_inbox!!.setTextColor(activeText)
                btn_sent!!.setTextColor(inactiveText)
            } else {
                ll_inbox!!.setBackgroundResource(0)
                ll_sent!!.setBackgroundColor(activeBg)
                btn_inbox!!.setTextColor(inactiveText)
                btn_sent!!.setTextColor(activeText)
            }
        } else {
            if (isInbox) {
                ll_inbox!!.setBackgroundResource(R.drawable.bg_tab_active)
                ll_sent!!.setBackgroundResource(0)
                btn_inbox!!.setTextColor(Color.parseColor("#1976D2"))
                btn_sent!!.setTextColor(Color.parseColor("#6B7280"))
            } else {
                ll_inbox!!.setBackgroundResource(0)
                ll_sent!!.setBackgroundResource(R.drawable.bg_tab_active)
                btn_inbox!!.setTextColor(Color.parseColor("#6B7280"))
                btn_sent!!.setTextColor(Color.parseColor("#1976D2"))
            }
        }
    }

    private fun applyColorTheme() {
        val dp = resources.displayMetrics.density

        if (isDark) {
            // Screen background
            findViewById<View>(R.id.rl_main)
                ?.setBackgroundColor(Color.parseColor("#0D1B2E"))

            // Toolbar
            val header = findViewById<LinearLayout>(R.id.header)
            header?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor("#0A1623"))
                setStroke((1f * dp).toInt(), Color.parseColor("#1A2D42"))
            }
            header?.findViewById<TextView>(R.id.txtTitle)
                ?.setTextColor(Color.parseColor("#E8EDF5"))
            header?.findViewById<ImageView>(R.id.imback)
                ?.setColorFilter(Color.parseColor("#D0DBE6"))
            header?.findViewById<ImageView>(R.id.imHome)
                ?.setColorFilter(Color.parseColor("#D0DBE6"))

            // Tab bar
            llTabBar?.setBackgroundColor(Color.parseColor("#0A1623"))

            // Date range label
            txt_date_range?.setTextColor(Color.parseColor("#6B84A0"))
            txt_date_range?.compoundDrawables?.forEach { d -> d?.setTint(Color.parseColor("#6B84A0")) }
        }

        // Set initial active tab state for both modes
        setActiveTab(isInbox = true)
    }

    private fun visibilityMode() {
        if (Mode.equals("0")){
            ll_sub_inbox!!.visibility = View.VISIBLE
            ll_sub_sent!!.visibility = View.GONE
        }else{
            ll_sub_inbox!!.visibility = View.GONE
            ll_sub_sent!!.visibility = View.VISIBLE
        }
    }

    @SuppressLint("LongLogTag")
    private fun getNotifList() {
        when(  this@NotificationStatusActivity.let { ConnectivityUtils.isConnected(it) }) {
            true -> {
                rcyListNotif.adapter = null
                txt_inbox!!.text = "0"
                progressDialog = ProgressDialog(  this@NotificationStatusActivity, R.style.Progress)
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
                    var token1:String=""
                    try {

                        val FK_OdMonUsers = applicationContext.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","11")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers",  FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"112211221   "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            this@NotificationStatusActivity.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getNotificationList("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("NotificationDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jsArray = jobjt.getJSONArray("NotificationInfo")
                                   // txtHeader!!.text= ""+jsArray.length().toString()+""
                                    var unreadInboxCount = 0
                                    for (i in 0 until jsArray.length()) {
                                        val notifItem = jsArray.getJSONObject(i)
                                        if (notifItem.optString("readStatus") == "0") unreadInboxCount++
                                    }
                                    txt_inbox!!.text = ""+unreadInboxCount.toString()+""
                                    if(jsArray.length()>0){

                                            for( i in 0 until  jsArray.length()){
                                                val lLayout = GridLayoutManager(this@NotificationStatusActivity, 1)
                                                rcyListNotif.layoutManager = lLayout as RecyclerView.LayoutManager?
                                                rcyListNotif.setHasFixedSize(true)
                                                adapterInbox = NotificationInfoAdapter(this@NotificationStatusActivity, jsArray, isDark, object : onItemClickListener {
                                                    override fun onItemClick(item: String?,position: Int) {
                                                      //
                                                        var jsonObject: JSONObject? = null
                                                        jsonObject = jsArray.getJSONObject(position)
                                                        var ss = jsonObject.getString("SenderName")
                                                        if (jsonObject.getString("readStatus").equals("1")){
                                                            detaislPopup(jsonObject)
                                                        }else{
                                                            getItemStatus(item,position,jsonObject)
                                                        }
                                                        Log.e(TAG,"22200222  "+item+"  :  "+ss)

                                                    }
                                                })
                                                rcyListNotif.adapter = adapterInbox
                                            }
                                        }else{

                                            if (Mode.equals("0")){

                                            }
                                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationStatusActivity, R.style.MyDialogTheme)
                                                dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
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
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    if (Mode.equals("0")){
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(  this@NotificationStatusActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                                Config.dologoutchanges(this@NotificationStatusActivity)
                                                startActivity(Intent(  this@NotificationStatusActivity, SplashActivity::class.java))


                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }

                                }else {
                                    if (Mode.equals("0")){
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(  this@NotificationStatusActivity, R.style.MyDialogTheme)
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

                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                if (Mode.equals("0")){
                                    val mySnackbar = Snackbar.make(
                                        this@NotificationStatusActivity.findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()
                                    e.printStackTrace()
                                }

                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            if (Mode.equals("0")){
                                val mySnackbar = Snackbar.make(
                                    this@NotificationStatusActivity.findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                            }

                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    if (Mode.equals("0")){
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            this@NotificationStatusActivity.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                }
            }
            false -> {
                if (Mode.equals("0")){
                    val mySnackbar = Snackbar.make(  this@NotificationStatusActivity.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                    mySnackbar.show()
                }

            }
        }
    }

    private fun getNotificationList() {
        when(ConnectivityUtils.isConnected(this@NotificationStatusActivity)) {
            true -> {
                rcyNotif.adapter = null
                txt_sent!!.text = "0"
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
                    progressDialog1 = ProgressDialog(this@NotificationStatusActivity, R.style.Progress)
                    progressDialog1!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog1!!.setCancelable(false)
                    progressDialog1!!.setIndeterminate(true)
                    progressDialog1!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog1!!.show()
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
                        val TokenSP     = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)

//                        val fromDate =  tv_from_date.text.toString()
//                        val Todate =  tv_to_date.text.toString()

                        val fromDate =  DateUtils.convertDateFormat(strFromdate.toString(), DateUtils.Companion.DateFormatMode.FORMAT_1)
                        val Todate =  DateUtils.convertDateFormat(strTodate.toString(), DateUtils.Companion.DateFormatMode.FORMAT_1)

                        requestObject1.put("Reqmode", "13")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FromDate", fromDate)
                        requestObject1.put("ToDate", Todate)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG,"112211222   "+requestObject1)
                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getNotificationInbox("perfect_url",token1,body)
                    call.enqueue(object :retrofit2.Callback<String>{
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog1!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                val jobj = jObject.getJSONObject("AdminSendNotificationList")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jsArray = jobj.getJSONArray("AdminSendNotificationListDetails")
                                    txt_sent!!.text = ""+jsArray.length().toString()+""
                                    if(jsArray.length()>0){

                                        val lLayout = GridLayoutManager(this@NotificationStatusActivity, 1)
                                        rcyNotif.layoutManager = lLayout as RecyclerView.LayoutManager?
                                        // rcyNotif.addItemDecoration(SimpleDividerDecoration(this@NotificationPostInboxActivity))
                                        rcyNotif.setHasFixedSize(true)

                                        adapterSent = NotificationPostInboxAdapter(this@NotificationStatusActivity, jsArray, isDark, object : onItemClickListener {
                                            override fun onItemClick(item: String?,position: Int) {
                                                //
                                                var jsonObject: JSONObject? = null
                                                jsonObject = jsArray.getJSONObject(position)
                                                var ss = jsonObject.getString("NotificationMessage")
//                                                if (jsonObject.getString("readStatus").equals("1")){
//                                                    detaislPopup(jsonObject)
//                                                }else{
//                                                    getItemStatus(item,position,jsonObject)
//                                                }
                                                Log.e(TAG,"22200222  "+item+"  :  "+ss)
                                                detaislOutboxPopup(jsonObject)

                                            }
                                        })
                                        rcyNotif.adapter = adapterSent

//                                        adapterSent = NotificationPostInboxAdapter(this@NotificationStatusActivity,jsArray)
//                                        rcyNotif.adapter = adapterSent



                                    }else{

                                        if (Mode.equals("1")){

                                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationStatusActivity, R.style.MyDialogTheme)
                                            dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                                .setCancelable(false)
                                                .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                        dialog, id -> dialog.dismiss()
                                                    Config.dologoutchanges(this@NotificationStatusActivity)
                                                    startActivity(Intent(this@NotificationStatusActivity, HomeActivity::class.java))
                                                })
                                            val alert = dialogBuilder.create()
                                            alert.show()
                                        }



                                    }


                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog1!!.dismiss()
                                    if (Mode.equals("1")){

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationStatusActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                                Config.dologoutchanges(this@NotificationStatusActivity)
                                                startActivity(Intent(this@NotificationStatusActivity, SplashActivity::class.java))
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }

                                }
                                else {
                                    progressDialog1!!.dismiss()
                                    if (Mode.equals("1")){

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationStatusActivity, R.style.MyDialogTheme)
                                        //   dialogBuilder.setMessage("Data Synchronization Failed.")
                                        dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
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

                                }

                            }catch (e:java.lang.Exception){
                                progressDialog1!!.dismiss()
                                e.printStackTrace()
                            }

                        }
                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog1!!.dismiss()
                        }

                    });

                } catch (e: Exception) {
                    progressDialog1!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                if (Mode.equals("1")){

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
    }

    private fun getItemStatus(item: String?, position: Int?,jsonObject : JSONObject) {


        when(  this@NotificationStatusActivity.let { ConnectivityUtils.isConnected(it) }) {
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
                progressDialog = ProgressDialog(  this@NotificationStatusActivity, R.style.Progress)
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

                        val FK_OdMonUsers = applicationContext.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","12")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers",  FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("ID_OdMonNotificationDetails", item)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"2200225555   "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        Log.e(TAG,"11212121212001   "+e.toString())
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            this@NotificationStatusActivity.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getNotificationStatus("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
//                                Log.e("data","123456"+jObject)
                                val jobjt = jObject.getJSONObject("NotificationDetails")
                                if (jObject.getString("StatusCode") == "0") {
//                                    val jsArray = jobjt.getJSONArray("NotificationInfo")
//                                    if(jsArray.length()>0){
//
//                                        for( i in 0 until  jsArray.length()){
//                                            val lLayout = GridLayoutManager(this@NotificationStatusActivity, 1)
//                                            rcyListNotif.layoutManager = lLayout as RecyclerView.LayoutManager?
//                                            rcyListNotif.setHasFixedSize(true)
//                                            val adapter = NotificationInfoAdapter(this@NotificationStatusActivity,jsArray,object :
//                                                onItemClickListener {
//                                                override fun onItemClick(item: String?) {
//                                                     getItemStatus(item)
//                                                }
//                                            })
//                                            rcyListNotif.adapter = adapter
//                                        }
//                                    }else{
//                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@NotificationStatusActivity, R.style.MyDialogTheme)
//                                        dialogBuilder.setMessage("No Data Found.")
//                                            .setCancelable(false)
//                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
//                                                    dialog, id -> dialog.dismiss()
//                                                finish()
//                                            })
//                                        val alert = dialogBuilder.create()
//                                        alert.show()
//                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                        pbutton.setTextColor(Color.RED)
//                                    }
                                    detaislPopup(jsonObject)
                                    getNotifList()


                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(  this@NotificationStatusActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@NotificationStatusActivity)
                                            startActivity(Intent(  this@NotificationStatusActivity, SplashActivity::class.java))


                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(  this@NotificationStatusActivity, R.style.MyDialogTheme)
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
                                Log.e(TAG,"11212121212002   "+e.toString())
                                val mySnackbar = Snackbar.make(
                                    this@NotificationStatusActivity.findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"11212121212003   "+t.toString())
                            val mySnackbar = Snackbar.make(
                                this@NotificationStatusActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    Log.e(TAG,"11212121212004   "+e.toString())
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@NotificationStatusActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(  this@NotificationStatusActivity.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }


    }

    private fun detaislPopup(jsonObject: JSONObject) {
        val dialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        val view = LayoutInflater.from(this).inflate(R.layout.message_details_bottom_sheet, null)

        val senderName = jsonObject.getString("SenderName")
        view.findViewById<TextView>(R.id.senderNameText).text = senderName
        view.findViewById<TextView>(R.id.dateText).text = jsonObject.getString("NoticeDate")
        view.findViewById<TextView>(R.id.messageText).text = jsonObject.getString("NotificationMessage")

        // Sender avatar initial + color
        val inboxAvatarColors = intArrayOf(
            Color.parseColor("#E53935"), Color.parseColor("#8E24AA"),
            Color.parseColor("#1E88E5"), Color.parseColor("#00897B"),
            Color.parseColor("#F4511E"), Color.parseColor("#43A047"),
            Color.parseColor("#FB8C00"), Color.parseColor("#6D4C41")
        )
        val initial = senderName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        val colorIdx = (senderName.firstOrNull()?.code ?: 0) % inboxAvatarColors.size
        val tvInitial = view.findViewById<TextView>(R.id.tvSenderInitial)
        tvInitial?.text = initial
        tvInitial?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(inboxAvatarColors[colorIdx])
        }

        applyDetailTheme(view, isDark)

        dialog.setContentView(view)
        dialog.show()
    }

    @SuppressLint("MissingInflatedId")
    private fun detaislOutboxPopup(jsonObject: JSONObject) {
        val dialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        val view = LayoutInflater.from(this).inflate(R.layout.message_details_outbox_bottom_sheet, null)

        dialog.setContentView(view)

        // Wrap content height — expand but don't force full screen
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.WRAP_CONTENT
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
            behavior.isFitToContents = true
        }

        view.findViewById<TextView>(R.id.dateOutText).text = jsonObject.getString("TransDate")
        view.findViewById<TextView>(R.id.messageOutText).text = jsonObject.getString("NotificationMessage")

        val rcyReceiver = view.findViewById<RecyclerView>(R.id.rcyReceiver)
        val jsArrayReceiver = jsonObject.getJSONArray("ReceiverList")
        rcyReceiver.layoutManager = GridLayoutManager(this, 1)
        rcyReceiver.setHasFixedSize(true)
        rcyReceiver.adapter = MessageReadStatusAdpater(this, jsArrayReceiver, isDark)

        applyDetailTheme(view, isDark)

        dialog.show()
    }

    private fun applyDetailTheme(view: View, isDark: Boolean) {
        val dp = resources.displayMetrics.density

        // Bottom sheet background — top-only rounded corners
        view.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadii = floatArrayOf(20f * dp, 20f * dp, 20f * dp, 20f * dp, 0f, 0f, 0f, 0f)
            setColor(if (isDark) Color.parseColor("#1A2535") else Color.WHITE)
        }

        // Drag handle
        view.findViewById<View>(R.id.viewDragHandle)
            ?.setBackgroundColor(Color.parseColor(if (isDark) "#2A3650" else "#D0D7E0"))

        // Main divider
        view.findViewById<View>(R.id.viewDetailDivider)
            ?.setBackgroundColor(Color.parseColor(if (isDark) "#2A3650" else "#E8ECF0"))

        // Sent & Seen section divider (outbox only)
        view.findViewById<View>(R.id.viewSentSeenDivider)
            ?.setBackgroundColor(Color.parseColor(if (isDark) "#2A3650" else "#E8ECF0"))

        // Title (outbox)
        view.findViewById<TextView>(R.id.titleText)
            ?.setTextColor(Color.parseColor(if (isDark) "#E8EDF5" else "#1F2933"))

        // Sender name (inbox)
        view.findViewById<TextView>(R.id.senderNameText)
            ?.setTextColor(Color.parseColor(if (isDark) "#E8EDF5" else "#1F2933"))

        // Dates
        view.findViewById<TextView>(R.id.dateText)
            ?.setTextColor(Color.parseColor(if (isDark) "#6B84A0" else "#9AA3AE"))
        view.findViewById<TextView>(R.id.dateOutText)
            ?.setTextColor(Color.parseColor(if (isDark) "#6B84A0" else "#9AA3AE"))

        // Message body
        view.findViewById<TextView>(R.id.messageText)
            ?.setTextColor(Color.parseColor(if (isDark) "#C8D5E8" else "#1F2933"))
        view.findViewById<TextView>(R.id.messageOutText)
            ?.setTextColor(Color.parseColor(if (isDark) "#C8D5E8" else "#1F2933"))

        // "Sent & Seen" header (outbox)
        view.findViewById<TextView>(R.id.tvSentSeenLabel)
            ?.setTextColor(Color.parseColor(if (isDark) "#E8EDF5" else "#1F2933"))

        // Receiver list background (outbox)
        view.findViewById<View>(R.id.rcyReceiver)
            ?.setBackgroundColor(Color.parseColor(if (isDark) "#1A2535" else "#FFFFFF"))
    }

    private fun dologoutchanges() {
        val loginSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()
        val FK_OdMonUsersSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()
        val FK_CustomerSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()
        val TokenSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()
        val CustomerNameSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()
        val ID_AreaSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()
        val AreaNameSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()
        val TypeCodeSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()
        val TypeNameSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()
        val SubModuleSP =  this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()
        val BranchSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()
        val DesignationEditerSP =   this@NotificationStatusActivity.applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()
        val CusImageSP =  this@NotificationStatusActivity. applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()
        dbHelper = DBHandler(  this@NotificationStatusActivity)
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
        val caInput =   this@NotificationStatusActivity.applicationContext.assets.open(Config.CERT_NAME)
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

    @SuppressLint("RestrictedApi")
    override fun onClick(v: View) {
        when(v.id){
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.fabMain -> {
//                if (!isFabExpanded[0]) {
//                    // Expand mini FABs
//                    fabPostNotification!!.show();
//                    fabSentNotifications!!.show();
//                    isFabExpanded[0] = true;
//                } else {
//                    // Collapse mini FABs
//                    fabPostNotification!!.hide();
//                    fabSentNotifications!!.hide();
//                    isFabExpanded[0] = false;
//                }

                val intent = Intent(this, NotificationActivity::class.java)
                startActivity(intent)
            }
            R.id.fabSentNotifications -> {
                Toast.makeText(this, "Sent Notifications clicked", Toast.LENGTH_SHORT).show();
            }
            R.id.fabPostNotification -> {
                Toast.makeText(this, "Post Notification clicked", Toast.LENGTH_SHORT).show();
            }
            R.id.ll_inbox -> {
                if (!Mode.equals("0")) getNotifList()
                Mode = "0"
                setActiveTab(isInbox = true)
                visibilityMode()
            }
            R.id.ll_sent -> {
                if (!Mode.equals("1")) getNotificationList()
                Mode = "1"
                setActiveTab(isInbox = false)
                visibilityMode()
            }
            R.id.btn_inbox -> {
                if (!Mode.equals("0")) getNotifList()
                Mode = "0"
                setActiveTab(isInbox = true)
                visibilityMode()
            }
            R.id.btn_sent -> {
                if (!Mode.equals("1")) getNotificationList()
                Mode = "1"
                setActiveTab(isInbox = false)
                visibilityMode()
            }
            R.id.txt_date_range -> {
                //
//                val bottomSheet = DateFilterBottomSheet { startDate, endDate, selectedMode ->
//                    // This block is called when the user hits "Submit"
//               //     Toast.makeText(this, "Selected: From $startDate to $endDate", Toast.LENGTH_SHORT).show()
//
//                    strFromdate = startDate
//                    strTodate   = endDate
//                    Log.e("TAG","121212121212   "+selectedMode)
//                    if (selectedMode == 0) {
//                        txt_date_range!!.text = "Showing data as on ["+strFromdate+"]"
//                    }
//                    else if (selectedMode == 1){
//                        txt_date_range!!.text = "Showing data for the current month \n[from "+strFromdate+" to "+strTodate+"]"
//                    }
//                    else if (selectedMode == 2){
//                        txt_date_range!!.text = "Showing data for the last month \n[from "+strFromdate+" to "+strTodate+"]"
//                    }
//                    else if (selectedMode == 3){
//                        txt_date_range!!.text = "Showing data between "+strFromdate+" and "+strTodate
//                    }
//
//                    getNotificationList()
//                    // You can use the dates for filtering your data here
//                }
//
//                bottomSheet.show(supportFragmentManager, "DateFilterBottomSheet")

                showDateBottomSheet()
            }


        }
    }

    private fun showDateBottomSheet() {
        val bottomSheet = DateFilterBottomSheet(
            onDatesSelected = { startDate, endDate, selectedMode ->
                strFromdate = startDate
                strTodate = endDate

                lastSelectedMode = selectedMode
                lastStartDate = startDate
                lastEndDate = endDate

                when (selectedMode) {
                    0 -> txt_date_range!!.text = "Showing data as on [$strFromdate]"
                    1 -> txt_date_range!!.text = "Showing data for the current month \n[from $strFromdate to $strTodate]"
                    2 -> txt_date_range!!.text = "Showing data for the last month \n[from $strFromdate to $strTodate]"
                    3 -> txt_date_range!!.text = "Showing data between $strFromdate and $strTodate"
                }

                getNotificationList()
            },
            initialMode = lastSelectedMode,
            initialStartDate = lastStartDate,
            initialEndDate = lastEndDate
        )

        bottomSheet.show(supportFragmentManager, "DateFilterBottomSheet")
    }

    override fun onResume() {
        super.onResume()

        Log.e("","121254548787   ")
        // This gets called when you return from child activity
    }
}
