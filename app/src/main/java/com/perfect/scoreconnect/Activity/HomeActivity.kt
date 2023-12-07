package com.perfect.scoreconnect.Activity

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.CalendarContract
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import android.text.method.PasswordTransformationMethod
import android.util.Base64
import android.util.Log
import android.view.*
import android.view.View.*
import android.widget.*
import com.bumptech.glide.Glide
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BannerAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.*
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.content_main.*
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import javax.net.ssl.*


class HomeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    View.OnClickListener {

    val TAG: String = "HomeActivity"
    var show: Boolean = false
    private var confirm = ""
    private var oldpin = ""
    private var newpin = ""
    private var progressDialog: ProgressDialog? = null
    private val MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE = 1
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    lateinit var dbHelper: DBHandler
    private var tvHeaderdata: TextView? = null
    private var imgv_bnkicon: ImageView? = null

    private var profile_image: CircleImageView? = null
    private val PERMISSION_REQUEST_CODE = 200

    private var result: Boolean? = null
    var jsnarray = JSONArray()

    internal var tvnotificationcount: TextView? = null
    internal var etdate: TextView? = null
    internal var ettime: TextView? = null
    internal var txtv_bnkname: TextView? = null
    internal var yr: Int = 0
    internal var month: Int = 0
    internal var day: Int = 0
    internal var hr: Int = 0
    internal var min: Int = 0
    private var mYear: Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var mHour: Int = 0
    private var mMinute: Int = 0
    internal var tvdefaulterslistcount: TextView? = null
    internal var tvtodolistcount: TextView? = null
    internal var tvdemandncount: TextView? = null
    internal var tvsiteverificationcount: TextView? = null
    internal var tvreportcount: TextView? = null
    internal var tvaccountsearch: TextView? = null
    internal var imaccountsearch: ImageView? = null
    internal var profile_counts = ""
    val helper: DatabaseHelper = DatabaseHelper(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        this.window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_main)

        nav_view.setNavigationItemSelectedListener(this)

        tvdefaulterslistcount = findViewById<TextView>(R.id.tvdefaulterslistcount)
        tvtodolistcount = findViewById<TextView>(R.id.tvtodolistcount)
        tvdemandncount = findViewById<TextView>(R.id.tvdemandncount)
        tvsiteverificationcount = findViewById<TextView>(R.id.tvsiteverificationcount)
        tvreportcount = findViewById<TextView>(R.id.tvreportcount)

        tvHeaderdata = findViewById<TextView>(R.id.tvHeaderdata)
        tvnotificationcount = findViewById<TextView>(R.id.tvnotificationcount)
        profile_image = findViewById<CircleImageView>(R.id.profile_image)
        setRegViews()


        if (checkcalenderpermission()) {

        } else {
            calenderpermission()
        }

        if (checkCamera()) {
        } else {
            requestPermission()
        }
        checkLocationPermission()
        getVersionDetails()
        headerData()
        offlineActions()
        getPerformerList()
        profile_counts = helper.profilesCount.toString()


        val lastupdateddate: SharedPreferences = getSharedPreferences(Config.SHARED_PREF31, 0)
        var lastdate = lastupdateddate.getString("lastupdatedate", null)


        Log.i("PROFILECOUNT", profile_counts.toString())
        Log.i("LASTUPDATE", lastdate.toString())


        if (profile_counts.equals("0")) {
            getList(lastdate)
        } else if (!profile_counts.equals("0")) {


            val lastupdateddate1: SharedPreferences = getSharedPreferences(Config.SHARED_PREF34, 0)
            var lastdate1 = lastupdateddate1.getString("lastupdatedatempin", null)
            Log.i("LASTUPDATE2", lastdate1.toString())


            if (lastdate1.equals("")) {


            } else {
                var datefromdatabase: String = helper.getDataBydate(lastdate1)
                //  var datefromdatabase1="22-08-2023 09:26:01"
                Log.e("DATABASE DATE   ", datefromdatabase)
                if (lastdate1.equals(datefromdatabase)) {
                    // Toast.makeText(this@HomeActivity?.applicationContext, datefromdatabase, Toast.LENGTH_LONG).show()

                } else if (!lastdate1.equals(datefromdatabase)) {
                    if (!datefromdatabase.equals("")) {
                        getList(lastdate1)
                        val lastupateSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF31, 0)
                        val lastupateEditer = lastupateSP.edit()
                        lastupateEditer.putString("lastupdatedate", lastdate1)
                        lastupateEditer.commit()
                    }


                    /* if(!lastdate1.equals("")||!lastdate1.equals("null"))
                     {

                     }*/

                }
            }


        }

        getBankdetails()
        // todo akn notification badge
        getNotifListcount()
        val navMenus: Menu = nav_view.getMenu()
        val AccountSearchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF27, 0)
        Log.e(TAG, "AccountSearch    154    " + AccountSearchSP.getString("AccountSearch", null))
        if (AccountSearchSP.getString("AccountSearch", null).equals("true")) {
            navMenus.findItem(R.id.nav_accountsearch).isVisible = true
            imaccountsearch!!.setImageResource(R.drawable.acsearch)
            tvaccountsearch!!.text = "Account Search"
        } else {
            navMenus.findItem(R.id.nav_accountsearch).isVisible = false
            imaccountsearch!!.setImageResource(R.drawable.grid_reminder)
            tvaccountsearch!!.text = "Reminder"
        }

        validateAdminMode()

    }


    private fun validateAdminMode() {
        Log.e(TAG, "Userpref   ")
        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e(TAG, "Userpref   " + Userpref.getString("UserType", null))
//        if (Userpref.getString("UserType", null) != null &&
//            !Userpref.getString("UserType", null)!!.isEmpty() &&
//            Userpref.getString("UserType", null) == "1" ) {
//
//            imsiteapproval!!.setImageResource(R.drawable.grid_approval)
//            tvsiteapproval!!.text="Approval"
//        }
//        else if (Userpref.getString("UserType", null) != null &&
//            !Userpref.getString("UserType", null)!!.isEmpty() &&
//            Userpref.getString("UserType", null) == "2" ) {
//
//            imsiteapproval!!.setImageResource(R.drawable.grid_approval)
//            tvsiteapproval!!.text="Approvals"
//        }
//        else {
//
//            imsiteapproval!!.setImageResource(R.drawable.grid_offline)
//            tvsiteapproval!!.text="Offline"
//        }

    }

    private fun getVersionDetails() {
        val manager: PackageManager = this.getPackageManager()
        val info: PackageInfo = manager.getPackageInfo(this.getPackageName(), 0)
        val version: String = info.versionName
        tv_version.setText("Version : " + version)
    }

    fun offlineActions() {
        dbHelper = DBHandler(this)
        Log.e(TAG, "readAllData  441    " + dbHelper.readAllData().size)
        if (ArrayList(dbHelper.readAllData()).size != 0) {
            syncData()
        }
    }

    private fun getPerformerList() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@HomeActivity, R.style.Progress)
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
                    val sharedPref1: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    val sharedPref2: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF2, 0)
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    var customer = sharedPref2.getString("FK_Customer", null)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val CommonAPIpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "16")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("TransDate", getCurrentDate())
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "Star_perfomer  182  " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                        Log.e(TAG, "Some technical issues.   194   " + e.toString())
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getBannerPerformanceList("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                Log.e(TAG, "Star_perfomer 20011   " + response.body())
                                progressDialog!!.dismiss()
                                val objData1 = JSONObject()
                                val objData2 = JSONObject()
                                val objData3 = JSONObject()
                                val objData4 = JSONObject()
                                val objData5 = JSONObject()
                                val jObject = JSONObject(response.body())
                                /* if(jobjt.length()==0) {
                                    rcyData.visibility = View.GONE
                                    imgBanner.visibility = View.VISIBLE
                                }
                                else */
                                Log.e(TAG, "BANNERSS   111   " + jObject.getString("StatusCode"))
                                if (jObject.getString("StatusCode") == "0") {
                                    Log.e(TAG, "BANNERSS" + jObject)
//                                    val jobjt = jObject.getJSONObject("PerformanceList")
//                                    val jArray= jobjt.getJSONArray("PerformanceListdetails")
                                    val jobjt = jObject.getJSONObject("BannerPerformanceList")
                                    val jArray = jobjt.getJSONArray("BannerPerformanceListdetails")
                                    rcyData.visibility = View.VISIBLE
                                    imgBanner.visibility = View.GONE
                                    Log.e(TAG, "BANNERSS   221")
                                    for (i in 0 until jArray.length()) {
                                        val jsObject = jArray.getJSONObject(i)

                                        if (jsObject.getString("Point").equals("1")) {
                                            Log.e(TAG, "BANNERSS  226   ")
                                            objData1.put("id", "1")
                                            objData1.put(
                                                "PerformanceName",
                                                jsObject.getString("PerformanceName")
                                            )
                                            objData1.put("Image", jsObject.getString("Image"))
                                            objData1.put("Address", jsObject.getString("Address"))
                                            objData1.put("Branch", jsObject.getString("Branch"))
                                            objData1.put(
                                                "Designation",
                                                jsObject.getString("Designation")
                                            )
                                            objData1.put(
                                                "PreviousMonthPoint",
                                                jsObject.getString("PreviousMonthPoint")
                                            )
                                        } else if (jsObject.getString("Point").equals("2")) {


                                            objData2.put("id", "2")
                                            objData2.put(
                                                "PerformanceName",
                                                jsObject.getString("PerformanceName")
                                            )
                                            objData2.put("Image", jsObject.getString("Image"))
                                            objData2.put("Address", jsObject.getString("Address"))
                                            objData2.put("Branch", jsObject.getString("Branch"))
                                            objData2.put(
                                                "Designation",
                                                jsObject.getString("Designation")
                                            )
                                            objData2.put(
                                                "PreviousMonthPoint",
                                                jsObject.getString("PreviousMonthPoint")
                                            )

                                        } else if (jsObject.getString("Point").equals("3")) {
                                            objData3.put("id", "3")
                                            objData3.put(
                                                "PerformanceName",
                                                jsObject.getString("PerformanceName")
                                            )
                                            objData3.put("Image", jsObject.getString("Image"))
                                            objData3.put("Address", jsObject.getString("Address"))
                                            objData3.put("Branch", jsObject.getString("Branch"))
                                            objData3.put(
                                                "Designation",
                                                jsObject.getString("Designation")
                                            )
                                            objData3.put(
                                                "PreviousMonthPoint",
                                                jsObject.getString("PreviousMonthPoint")
                                            )

                                        } else if (jsObject.getString("Point").equals("4")) {
                                            objData4.put("id", "4")
                                            objData4.put(
                                                "PerformanceName",
                                                jsObject.getString("PerformanceName")
                                            )
                                            objData4.put("Image", jsObject.getString("Image"))
                                            objData4.put("Address", jsObject.getString("Address"))
                                            objData4.put("Branch", jsObject.getString("Branch"))
                                            objData4.put(
                                                "Designation",
                                                jsObject.getString("Designation")
                                            )
                                            objData4.put(
                                                "PreviousMonthPoint",
                                                jsObject.getString("PreviousMonthPoint")
                                            )

                                        } else if (jsObject.getString("Point").equals("5")) {
                                            objData5.put("id", "5")
                                            objData5.put(
                                                "PerformanceName",
                                                jsObject.getString("PerformanceName")
                                            )
                                            objData5.put("Image", jsObject.getString("Image"))
                                            objData5.put("Address", jsObject.getString("Address"))
                                            objData5.put("Branch", jsObject.getString("Branch"))
                                            objData5.put(
                                                "Designation",
                                                jsObject.getString("Designation")
                                            )
                                            objData5.put(
                                                "PreviousMonthPoint",
                                                jsObject.getString("PreviousMonthPoint")
                                            )
                                        } else {
                                            //  imgBanner.visibility = View.VISIBLE
                                            // file_maps[jsObject.getString("PerformanceName")]= R.drawable.banner_fourth
                                        }

                                    }
                                    val JsDataItems = JSONArray()


                                    if (objData5.length() != 0) {
                                        JsDataItems.put(objData5)
                                    }
                                    if (objData4.length() != 0) {
                                        JsDataItems.put(objData4)
                                    }
                                    if (objData3.length() != 0) {
                                        JsDataItems.put(objData3)
                                    }
                                    if (objData2.length() != 0) {
                                        JsDataItems.put(objData2)
                                    }

                                    if (objData1.length() != 0) {
                                        JsDataItems.put(objData1)
                                    }


//                                    if(objData1.length()!=0){
//                                        JsDataItems.put(objData1)
//                                    }
//                                    if(objData2.length()!=0){
//                                        JsDataItems.put(objData2)
//                                    }
//                                    if(objData3.length()!=0){
//                                        JsDataItems.put(objData3)
//                                    }
//                                    if(objData4.length()!=0){
//                                        JsDataItems.put(objData4)
//                                    }
//                                    if(objData5.length()!=0){
//                                        JsDataItems.put(objData5)
//                                    }
//                                    JsDataItems.put(objData1)
//                                    JsDataItems.put(objData2)
//                                    JsDataItems.put(objData3)
//                                    JsDataItems.put(objData4)
                                    Log.e(TAG, "JSONDATA  " + JsDataItems)
                                    val adapter = BannerAdapter(
                                        this@HomeActivity,
                                        JsDataItems,
                                        object : RcyPerformClick {
                                            override fun onClick() {
                                                //   getStarperformerList(jArray)
                                                // Log.e(TAG,"CLICK_EVENT   "+jArray)
                                            }

                                        })
                                    rcyData.adapter = adapter
                                    val manager =
                                        LinearLayoutManager(
                                            applicationContext,
                                            LinearLayoutManager.HORIZONTAL,
                                            false
                                        )
                                    rcyData.layoutManager = manager
                                    val radius = 10
                                    val dotsHeight = 20
                                    val color = ContextCompat.getColor(
                                        applicationContext,
                                        R.color.mtrl_textinput_default_box_stroke_color
                                    )
                                    rcyData.addItemDecoration(
                                        DotsIndicatorDecoration(
                                            radius,
                                            radius * 4,
                                            dotsHeight,
                                            color,
                                            color
                                        )
                                    )
                                    val linearHelper =
                                        LinearSnapHelper()
                                    linearHelper.attachToRecyclerView(rcyData)
                                    val timer = Timer()
                                    timer.schedule(object : TimerTask() {
                                        override fun run() {
                                            if (manager.findLastCompletelyVisibleItemPosition() < (adapter.itemCount - 1)) {
                                                manager.smoothScrollToPosition(
                                                    rcyData,
                                                    RecyclerView.State(),
                                                    manager.findLastCompletelyVisibleItemPosition() + 1
                                                )
                                            } else if (manager.findLastCompletelyVisibleItemPosition() == (adapter.itemCount - 1)) {
                                                manager.smoothScrollToPosition(
                                                    rcyData,
                                                    RecyclerView.State(),
                                                    0
                                                )
                                            }
                                        }
                                    }, 0, 4000)
                                } else if (jObject.getString("StatusCode") != "-3") {

                                    rcyData.visibility = View.GONE
                                    imgBanner.visibility = View.VISIBLE
                                } else {
                                    rcyData.visibility = View.GONE
                                    imgBanner.visibility = View.VISIBLE
                                    /* val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@HomeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton =
                                        alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)*/
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                            Log.e(TAG, "Some technical issues.   382   " + t.message)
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
                    Log.e(TAG, "Some technical issues.   399   " + e.toString())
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
    }

    private fun syncData() {
        when (ConnectivityUtils.isConnected(this!!)) {
            true -> {
                try {
                    val CommonAPIpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences =
                        applicationContext.getApplicationContext()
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
                    var token1: String = ""
                    try {

                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sharedPref.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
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

                        Log.e(TAG, "requestObject1 SYNC  5181     " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getUpdateOffLineDataInfo("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                Log.e(TAG, "response SYNC  5182     " + response.body())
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

            }
        }
    }

    private fun headerData() {
        val CustomerName = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Branch = applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0)
        val Designation = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val CustImage = applicationContext.getSharedPreferences(Config.SHARED_PREF12, 0)
        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Branch.getString(
            "Branch",
            null
        ) + ", \n" + Designation.getString("Designation", null)
        tvHeaderdata!!.text = strdata


        val CusImage = CustImage.getString("CusImage", null)
        if (!CusImage!!.isEmpty()) {
            try {
                val decodedString = Base64.decode(CusImage, Base64.DEFAULT)
                ByteArrayToBitmap(decodedString)
                val decodedByte =
                    BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                val stream = ByteArrayOutputStream()
                decodedByte.compress(Bitmap.CompressFormat.PNG, 100, stream)
                Glide.with(this@HomeActivity).load(stream.toByteArray())
                    .placeholder(R.drawable.person).error(R.drawable.person).into(profile_image!!)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
    }

    private fun setRegViews() {

        txtv_bnkname = findViewById(R.id.txtv_bnkname)
        imgv_bnkicon = findViewById(R.id.imgv_bnkicon)
        tvaccountsearch = findViewById(R.id.tvaccountsearch)
        imaccountsearch = findViewById(R.id.imaccountsearch)

        btn_menu.setOnClickListener(this)
        lltodolist.setOnClickListener(this)
        lldefaulters.setOnClickListener(this)
        llsearch.setOnClickListener(this)
        llreport.setOnClickListener(this)
        lloffline.setOnClickListener(this)
        llnotification.setOnClickListener(this)
        llnotification.setOnClickListener(this)
        llreminder.setOnClickListener(this)
        llDemandlist.setOnClickListener(this)
        llLoanapplication.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btn_menu -> {
                if (drawer_layout.isDrawerOpen(GravityCompat.START)) {
                    drawer_layout.closeDrawer(GravityCompat.START)
                } else {
                    drawer_layout.openDrawer(GravityCompat.START)
                }
            }
            R.id.llreport -> {
                val intent = Intent(this, ReportActivity::class.java)
                startActivity(intent)
            }
            R.id.llnotification -> {
                val intent = Intent(this, NotificationActivity::class.java)
                startActivity(intent)
            }
            R.id.lltodolist -> {
                val intent = Intent(this, TodoListActivity::class.java)
                startActivity(intent)
            }
            R.id.lldefaulters -> {
                val intent = Intent(this, FilterActivity::class.java)
                startActivity(intent)
            }
            R.id.llsearch -> {
//                val intent= Intent(this, AccountSearchActivity::class.java)
//                startActivity(intent)
                val intent = Intent(this, DashBoardActivity::class.java)
                startActivity(intent)
            }
            R.id.llDemandlist -> {
                val intent = Intent(this, DemandListActivity::class.java)
                startActivity(intent)
            }
            R.id.llLoanapplication -> {
                val intent = Intent(this, LoanApplicationActivity::class.java)
                startActivity(intent)
            }
            R.id.lloffline -> {

                Log.e(TAG, "Userpref   ")
                val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                Log.e(TAG, "Userpref   " + Userpref.getString("UserType", null))
//                if (Userpref.getString("UserType", null) != null &&
//                    !Userpref.getString("UserType", null)!!.isEmpty() &&
//                    Userpref.getString("UserType", null) == "1" ) {
//
//                    val intent = Intent(this, SitevisitApprovalsActivity::class.java)
//                    startActivity(intent)
//                }
//                else if (Userpref.getString("UserType", null) != null &&
//                    !Userpref.getString("UserType", null)!!.isEmpty() &&
//                    Userpref.getString("UserType", null) == "2" ) {
//
//                    val intent = Intent(this, SitevisitApprovalsActivity::class.java)
//                    startActivity(intent)
//                }
//                else {
//
//                    val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
//                    val fromEditer = fromSP.edit()
//                    fromEditer.putString("From", "HOME")
//                    fromEditer.commit()
//                    val intent = Intent(this, OfflineModeActivity::class.java)
//                    startActivity(intent)
//                }


                val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
                val fromEditer = fromSP.edit()
                fromEditer.putString("From", "HOME")
                fromEditer.commit()
                val intent = Intent(this, OfflineModeActivity::class.java)
                startActivity(intent)

            }
            R.id.llreminder -> {
                val AccountSearchSP =
                    applicationContext.getSharedPreferences(Config.SHARED_PREF27, 0)
                if (AccountSearchSP.getString("AccountSearch", null).equals("true")) {
                    val intent = Intent(this, AccountSearchActivity::class.java)
                    startActivity(intent)
                } else {
                    setReminder()
                }
            }
        }
    }

    override fun onBackPressed() {
        if (drawer_layout.isDrawerOpen(GravityCompat.START)) {
            drawer_layout.closeDrawer(GravityCompat.START)
        } else {
            quit()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_more -> {
                val intent = Intent(this, MoreActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_changempin -> {
                showDialog()

            }
            R.id.nav_reminder -> {
                setReminder()
            }
            R.id.nav_starperformer -> {

                val intent = Intent(applicationContext, StarPerformerListingActivity::class.java)
                startActivity(intent)
                /*val intent = Intent(this, StarPerformerListingActivity::class.java)
                startActivity(intent)*/
            }
            R.id.nav_admin -> {
                val intent = Intent(this, AdminHomeActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_datasync -> {
                val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
                val fromEditer = fromSP.edit()
                fromEditer.putString("From", "HOME")
                fromEditer.commit()
                val intent = Intent(this, OfflineModeActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_accountsearch -> {
                val intent = Intent(this, AccountSearchActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_share -> {
                val shareIntent = Intent()
                shareIntent.action = Intent.ACTION_SEND
                shareIntent.type = "text/plain"
//                shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.app_name) + "\t" + "Invite You  \n\n For Android Users \n\n http://play.google.com/store/apps/details?id=" + getPackageName() + "\n")
                shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.about_us))
                startActivity(Intent.createChooser(shareIntent, "Invite this App to your friends"))
            }
            R.id.nav_logout -> {
                doLogout()
            }
            R.id.nav_quit -> {
                quit()
            }
        }
        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun quit() {
        try {
            val dialog1 = Dialog(this)
            dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog1.setCancelable(false)
            dialog1.setContentView(R.layout.quit_popup)
            val btn_Yes = dialog1.findViewById(R.id.btn_Yes) as Button
            val btn_No = dialog1.findViewById(R.id.btn_No) as Button
            btn_No.setOnClickListener {
                dialog1.dismiss()
            }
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
                startActivity(Intent(this@HomeActivity, SplashActivity::class.java))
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
        helper.delete()
        helper.delete1()

    }

    private fun showDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.activity_changempin)
        val chngempinBtn = dialog.findViewById(R.id.btnChangempin) as Button
        val etxt_OldPin = dialog.findViewById(R.id.etxt_OldPin) as EditText
        val etxt_ConfirmPin = dialog.findViewById(R.id.etxt_ConfirmPin) as EditText
        val etxt_NewPin = dialog.findViewById(R.id.etxt_NewPin) as EditText
        etxt_OldPin.transformationMethod = PasswordTransformationMethod()
        etxt_NewPin.transformationMethod = PasswordTransformationMethod()
        etxt_ConfirmPin.transformationMethod = PasswordTransformationMethod()
        val imgv_pin1 = dialog.findViewById(R.id.imgv_pin1) as ImageView
        val imgv_pin2 = dialog.findViewById(R.id.imgv_pin2) as ImageView
        val imgv_pin3 = dialog.findViewById(R.id.imgv_pin3) as ImageView
        imgv_pin1.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin2.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin3.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin1.setOnClickListener(View.OnClickListener {
            if (show == false) {
                etxt_OldPin.transformationMethod = null
                show = true
                imgv_pin1.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_OldPin.transformationMethod = PasswordTransformationMethod()
                show = false
                imgv_pin1.setBackgroundResource(R.drawable.ic_visibility_off)
            }
        })
        imgv_pin2.setOnClickListener(View.OnClickListener {
            if (show == false) {
                etxt_NewPin.transformationMethod = null
                show = true
                imgv_pin2.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_NewPin.transformationMethod = PasswordTransformationMethod()
                show = false
                imgv_pin2.setBackgroundResource(R.drawable.ic_visibility_off)
            }
        })
        imgv_pin3.setOnClickListener(View.OnClickListener {
            if (show == false) {
                etxt_ConfirmPin.transformationMethod = null
                show = true
                imgv_pin3.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_ConfirmPin.transformationMethod = PasswordTransformationMethod()
                show = false
                imgv_pin3.setBackgroundResource(R.drawable.ic_visibility_off)
            }
        })
        chngempinBtn.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@HomeActivity, it)
            oldpin = etxt_OldPin.text.toString()
            newpin = etxt_NewPin.text.toString()
            confirm = etxt_ConfirmPin.text.toString()

            if (oldpin!!.trim().length != 6) {

                Toast.makeText(
                    applicationContext,
                    "Please enter 6 digit Old PIN",
                    Toast.LENGTH_LONG
                ).show()
            } else if (newpin.trim().length != 6) {
                Toast.makeText(
                    applicationContext,
                    "Please enter minimum 6 digit New PIN",
                    Toast.LENGTH_LONG
                ).show()
            } else if (confirm.trim().length < 1) {
                Toast.makeText(
                    applicationContext,
                    "Please enter Confirm New PIN",
                    Toast.LENGTH_LONG
                ).show()
            } else if (!newpin.equals(confirm)) {

                Toast.makeText(applicationContext, "Pin mismatch", Toast.LENGTH_LONG).show()
            } else {
                changeMPIN(newpin!!, confirm!!, oldpin!!, dialog)
            }


        }
        dialog.show()
    }


    private fun changeMPIN(
        newpin: String,
        confirm: String,
        oldpin: String,
        dialog: Dialog
    ) {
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

                progressDialog = ProgressDialog(this@HomeActivity, R.style.Progress)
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
                    val sharedPref1: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    val sharedPref2: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF2, 0)
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    var customer = sharedPref2.getString("FK_Customer", null)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "5")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("OldMPIN", oldpin)
                        requestObject1.put("MPIN", confirm)
                        requestObject1.put("FK_customer", customer)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1   1154    " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                        Log.e(TAG, "Some technical issues.   1004   " + e.toString())
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getChangeMPIN("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                jObject
                                val jobjt = jObject.getJSONObject("MPINInfodet")
                                if (jObject.getString("StatusCode") == "0") {
                                    val mpinSP = applicationContext.getSharedPreferences(
                                        Config.SHARED_PREF13,
                                        0
                                    )
                                    val mpinEditer = mpinSP.edit()
                                    mpinEditer.putString("Mpin", jobjt.getString("MPIN"))
                                    mpinEditer.commit()

                                    dialog.dismiss()

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@HomeActivity,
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
                                                        this@HomeActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                if (jObject.getString("StatusCode") == "-4") {
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@HomeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton =
                                        alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@HomeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton =
                                        alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                                Log.e(TAG, "Some technical issues.   1089   " + e.toString())
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                            Log.e(TAG, "Some technical issues.   1100   " + t.message)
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
                    Log.e(TAG, "Some technical issues.   1111   " + e.toString())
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

    private fun setReminder() {
        try {
            val builder = android.app.AlertDialog.Builder(this)
            val inflater1 = this.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.reminder_setter, null)
            val ll_ok = layout.findViewById(R.id.ll_ok) as LinearLayout
            val ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
            etdate = layout.findViewById(R.id.etdate) as TextView
            ettime = layout.findViewById(R.id.ettime) as TextView
            val etdis = layout.findViewById(R.id.etdis) as EditText

            etdate!!.setKeyListener(null)
            ettime!!.setKeyListener(null)


            builder.setView(layout)
            val alertDialog = builder.create()
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val sdf1 = SimpleDateFormat("hh:mm a")
            val sdf2 = SimpleDateFormat("hh:mm")

            yr = c.get(Calendar.YEAR)
            month = c.get(Calendar.MONTH)
            day = c.get(Calendar.DAY_OF_MONTH)
            etdate!!.setText(sdf.format(c.time))
            ettime!!.setText(sdf1.format(c.time))

            val s = sdf2.format(c.time)
            val split = s.split((":").toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            val strhr = split[0]
            val strmin = split[1]
            hr = Integer.parseInt(strhr)
            min = Integer.parseInt(strmin)

            ettime!!.setOnClickListener(View.OnClickListener { timeSelector() })
            etdate!!.setOnClickListener(View.OnClickListener { dateSelector() })

            ll_cancel.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                alertDialog.dismiss()
            }
            ll_ok.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), " Reminder")
                alertDialog.dismiss()
            }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun addEvent(
        iyr: Int,
        imnth: Int,
        iday: Int,
        ihour: Int,
        imin: Int,
        descriptn: String,
        Title: String
    ) {
        /*   if (ActivityCompat.checkSelfPermission(
                           applicationContext,
                           Manifest.permission.WRITE_CALENDAR
                   ) != PackageManager.PERMISSION_GRANTED
           ) {
               ActivityCompat.requestPermissions(
                       this,
                       arrayOf(Manifest.permission.WRITE_CALENDAR),
                       1
               )
           }*/
        val cr = contentResolver
        val beginTime = Calendar.getInstance()
        beginTime.set(2019, 11 - 1, 28, 9, 30)
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues()
        values.put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
        values.put(CalendarContract.Events.DTEND, endTime.timeInMillis)
        values.put(CalendarContract.Events.TITLE, Title)
        values.put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")
        values.put(CalendarContract.Events.CALENDAR_ID, 1)
        val tz = TimeZone.getDefault()
        values.put(CalendarContract.Events.EVENT_TIMEZONE, tz.id)
        values.put(CalendarContract.Events.EVENT_LOCATION, "India")

        try {
            val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
            val reminders = ContentValues()
            reminders.put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
            reminders.put(
                CalendarContract.Reminders.METHOD,
                CalendarContract.Reminders.METHOD_ALERT
            )
            reminders.put(CalendarContract.Reminders.MINUTES, 10)
            cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val builder = AlertDialog.Builder(this)
        builder.setMessage("Reminder set successfully.")
            .setCancelable(false)
            .setPositiveButton(
                "OK"
            ) { dialog, id ->
                dialog.dismiss()
            }
        val alert = builder.create()
        alert.show()

    }

    fun timeSelector() {
        val c = Calendar.getInstance()
        mHour = c.get(Calendar.HOUR_OF_DAY)
        mMinute = c.get(Calendar.MINUTE)
        // Launch Time Picker Dialog
        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { view, hourOfDay, minute ->
                val strDate = String.format(
                    "%02d:%02d %s", if (hourOfDay == 0) 12 else hourOfDay,
                    minute, if (hourOfDay < 12) "am" else "pm"
                )
                ettime!!.setText(strDate)
                hr = hourOfDay
                min = minute
            }, mHour, mMinute, false
        )
        timePickerDialog.show()
    }

    fun dateSelector() {
        try {
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val c = Calendar.getInstance()
            mYear = c.get(Calendar.YEAR)
            mMonth = c.get(Calendar.MONTH)
            mDay = c.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(
                this,
                DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                    yr = year
                    month = monthOfYear
                    day = dayOfMonth
                    etdate!!.setText(dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year)
                }, mYear, mMonth, mDay
            )
            datePickerDialog.datePicker.minDate = c.timeInMillis
            datePickerDialog.show()

        } catch (e: ParseException) {
            e.printStackTrace()
        }

    }

    fun getCurrentDate(): String {
        val date = Calendar.getInstance().time
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val strDate = df.format(date)
        return strDate
    }


    private fun getNotifListcount() {
        when (this@HomeActivity.let { ConnectivityUtils.isConnected(it) }) {
            true -> {

                val CommonAPIpref: SharedPreferences = applicationContext!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences =
                    applicationContext!!.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
//                progressDialog = ProgressDialog(  this@HomeActivity, R.style.Progress)
//                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
//                progressDialog!!.setCancelable(false)
//                progressDialog!!.setIndeterminate(true)
//                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
//                progressDialog!!.show()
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
                            applicationContext.applicationContext.getSharedPreferences(
                                Config.SHARED_PREF1,
                                0
                            )
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode", "11")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers",
                            FK_OdMonUsers.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1   1366 " + requestObject1)

                    } catch (e: Exception) {
                        // progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            this@HomeActivity.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                        Log.e(TAG, "Some technical issues.   1391    " + e.toString())
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getNotificationList("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //  progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e(TAG, "onResponse   1384   " + response.body());
                                val jobjt = jObject.getJSONObject("NotificationDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    tvnotificationcount!!.visibility = View.VISIBLE

                                    ////////////todo akn ////////////
                                    val count: String = jobjt.getString("count")
                                    val parsedInt = count.toInt()
                                    val s: Int = 1
                                    val newcount = parsedInt + s
                                    if (count.equals(0)) {
                                        tvnotificationcount!!.visibility = GONE
                                    } else {
                                        tvnotificationcount!!.visibility = VISIBLE
                                        tvnotificationcount!!.setText(count)
                                    }
                                    //  tvnotificationcount!!.setText(count)
                                    ///////////////////////////////////
//                                    val jsArray = jobjt.getJSONArray("NotificationInfo")
//                                    if(jsArray.length()>0) {
//                                        tvnotificationcount!!.setText(""+jsArray.length())
//                                    }else{
//                                        tvnotificationcount!!.setText("0")
//                                    }
                                } else {
                                    tvnotificationcount!!.visibility = View.VISIBLE
                                    tvnotificationcount!!.setText("0")
                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()
                                e.printStackTrace()
                                tvnotificationcount!!.visibility = View.GONE
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            //  progressDialog!!.dismiss()
                            tvnotificationcount!!.visibility = View.GONE
                        }
                    })

                } catch (e: Exception) {
                    // progressDialog!!.dismiss()
                    e.printStackTrace()
                    tvnotificationcount!!.visibility = View.GONE
                }
            }
            false -> {
                tvnotificationcount!!.visibility = View.GONE
            }
        }
    }

    private fun checkCamera(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted
            return false;
        }
        return true;

    }

    override fun onRestart() {
        super.onRestart()
        finish()
        startActivity(intent)
    }

    private fun requestPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf<String>(Manifest.permission.CAMERA),
            PERMISSION_REQUEST_CODE
        )

        if (checkWrite()) {
        } else {
            requestwritePermission()
        }
    }

    private fun checkLocationPermission(): Boolean {


        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED
        ) {

            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            ) {


                val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
                dialog.setTitle("Allow application to access permissions")
                    .setMessage("This app wants to change your app permissions.")
                    .setPositiveButton("Permissions") { paramDialogInterface, paramInt ->
                        //  val myIntent = Intent(Settings.Intent.ACTION_CALL)
                        // val callIntent =  Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        //startActivity(callIntent)
                        startActivity(
                            Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:com.perfect.scoreconnect")
                            )
                        );
                    }
                    .setNegativeButton("Deny") { paramDialogInterface, paramInt ->

                        val intent = Intent(applicationContext, HomeActivity::class.java)
                        startActivity(intent)
                    }
                dialog.show()

            } else {
                // No explanation needed, we can request the permission.
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf<String>(Manifest.permission.ACCESS_FINE_LOCATION),
                    MY_PERMISSIONS_REQUEST_LOCATION
                )
            }
            return false
        } else {
            return true
        }
    }

    private fun getBankdetails() {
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
                /*  progressDialog = ProgressDialog(this@HomeActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()*/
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
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1, 0
                        )
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode", "7")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers",
                            FK_OdMonUsers.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "requestObject1  Bankdetail  " + requestObject1)

                    } catch (e: Exception) {
                        // progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                        Log.e(TAG, "Some technical issues.   1569   " + e.toString())
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getBankDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
//                            try {
                            // progressDialog!!.dismiss()
                            Log.e(TAG, "Responsebank   1580  " + response.body())
                            val jObject = JSONObject(response.body())
                            val jobjt = jObject.getJSONObject("BankDetails")
                            if (jObject.getString("StatusCode") == "0") {
                                txtv_bnkname!!.text = jobjt.getString("BraBankTitle")

                                if (jobjt.getString("DefaultersListCount").length > 0) {
                                    tvdefaulterslistcount!!.visibility = VISIBLE
                                    tvdefaulterslistcount!!.setText(jobjt.getString("DefaultersListCount"))
                                } else {
                                    tvdefaulterslistcount!!.visibility = INVISIBLE
                                }
                                if (jobjt.getString("DemandListCount").length > 0) {
                                    tvdemandncount!!.visibility = VISIBLE
                                    tvdemandncount!!.setText(jobjt.getString("DemandListCount"))
                                } else {
                                    tvdemandncount!!.visibility = INVISIBLE
                                }
                                if (jobjt.getString("TodoListCount").length > 0) {
                                    tvtodolistcount!!.visibility = VISIBLE
                                    tvtodolistcount!!.setText(jobjt.getString("TodoListCount"))
                                } else {
                                    tvtodolistcount!!.visibility = INVISIBLE
                                }
                                if (jobjt.getString("SiteVisitCout").length > 0) {
                                    tvsiteverificationcount!!.visibility = VISIBLE
                                    tvsiteverificationcount!!.setText(jobjt.getString("SiteVisitCout"))
                                } else {
                                    tvsiteverificationcount!!.visibility = INVISIBLE
                                }
                                var img = jobjt.getString("BankLogo")
                                var imgpath = ""
                                if (CommonAPI.equals("true")) {
                                    imgpath = CommonAPIURL + "/" + img
                                } else {
                                    imgpath = Config.IMAGE_URL + "/" + img
                                }
                                Log.v("dfsdfdsddd", "imgpath  " + imgpath)
                                try {
                                    PicassoTrustAll.getInstance(this@HomeActivity)!!.load(imgpath)
                                        .error(android.R.color.transparent).into(imgv_bnkicon!!)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            } else if (jObject.getString("StatusCode") == "1") {
                                //  progressDialog!!.dismiss()
                                val dialogBuilder = android.app.AlertDialog.Builder(
                                    this@HomeActivity,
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
                                                    this@HomeActivity,
                                                    SplashActivity::class.java
                                                )
                                            )


                                        })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            } else {
                                val dialogBuilder = android.app.AlertDialog.Builder(
                                    this@HomeActivity,
                                    R.style.MyDialogTheme
                                )
                                dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                    .setCancelable(false)
                                    .setPositiveButton(
                                        "OK",
                                        DialogInterface.OnClickListener { dialog, id ->
                                            dialog.dismiss()
                                        })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.MAGENTA)
                            }
//                            } catch (e: Exception) {
//                                Log.v("dfsdfdsddd","e  "+e)
//                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            //  progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                            Log.e(TAG, "Some technical issues.   1656   " + t.message)
                        }
                    })

                } catch (e: Exception) {
                    // progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                    Log.e(TAG, "Some technical issues.   1668   " + e.toString())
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
    }

    private fun checkcalenderpermission(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted
            return false;
        }
        return true;

    }

    private fun calenderpermission() {

        ActivityCompat.requestPermissions(
            this!!,
            arrayOf(Manifest.permission.READ_CALENDAR),
            1
        )
    }

    private fun checkWrite(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted
            return false;
        }
        return true;
    }

    private fun requestwritePermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf<String>(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            PERMISSION_REQUEST_CODE
        )

    }

    private fun getList(lastdate: String?) {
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
                /*  progressDialog = ProgressDialog(this@HomeActivity, R.style.Progress)
                  progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                  progressDialog!!.setCancelable(false)
                  progressDialog!!.setIndeterminate(true)
                  progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                  progressDialog!!.show()*/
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
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Reqmode", "15")
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers",
                            FK_OdMonUsers.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("TransDate", getCurrentDate())
                        requestObject1.put("BankKey", commonCode)

                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e("TAG", "requestObject starperformer   " + requestObject1)

                    } catch (e: Exception) {

                        // progressDialog!!.dismiss()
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
                    val call = apiService.getPerformanceList("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                // progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("PR  ", "StarPerfomers   " + response.body())
                                val jobjt = jObject.getJSONObject("PerformanceList")


                                if (jObject.getString("StatusCode") == "0") {


                                    val jarray = jobjt.getJSONArray("PerformanceListdetails")
                                    // imagelist = java.util.ArrayList<StarperformerModel>()

                                    for (k in 0 until jarray.length()) {
                                        val jsonObject = jarray.getJSONObject(k)
                                        /*   imagelist.add(
                                               StarperformerModel(
                                                   jsonObject.getString("ID_OdMonPerformance"),
                                                   jsonObject.getString("FK_OdMonUsers"),
                                                   jsonObject.getString("Point"),
                                                   jsonObject.getString("PerformanceName"),
                                                   jsonObject.getString("Image"),
                                                   jsonObject.getString("Address"),
                                                   jsonObject.getString("Branch"),
                                                   jsonObject.getString("Designation"),
                                                   jsonObject.getString("PreviousMonthPoint")


                                               )
                                           )*/

                                        val secondString = Base64.decode(
                                            jsonObject.getString("Image"),
                                            Base64.DEFAULT
                                        )
                                        ByteArrayToBitmap(secondString)
                                        val decodedsecondByte = BitmapFactory.decodeByteArray(
                                            secondString,
                                            0,
                                            secondString.size
                                        )
                                        val secondStream = ByteArrayOutputStream()
                                        decodedsecondByte.compress(
                                            Bitmap.CompressFormat.PNG,
                                            100,
                                            secondStream
                                        )
                                        val imgBytes: ByteArray = secondStream.toByteArray()




                                        Log.i("PROFILECOUNT2", profile_counts.toString())

                                        helper.insert(
                                            jsonObject.getString("ID_OdMonPerformance"),
                                            jsonObject.getString("FK_OdMonUsers"),
                                            jsonObject.getString("Point"),
                                            jsonObject.getString("PerformanceName"),
                                            imgBytes,
                                            jsonObject.getString("Address"),
                                            jsonObject.getString("Branch"),
                                            jsonObject.getString("Designation"),
                                            jsonObject.getString("PreviousMonthPoint")

                                        )
                                    }


                                    Log.e("Array  ", "Star   " + jarray.toString())


                                } else if (jObject.getString("StatusCode") == "1") {
                                    //progressDialog!!.dismiss()

/*
                                    val dialogBuilder = android.app.AlertDialog.Builder(this@HomeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@HomeActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)*/
                                } else {
                                    /*  val dialogBuilder = android.app.AlertDialog.Builder(this@HomeActivity, R.style.MyDialogTheme)
                                      dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                          .setCancelable(false)
                                          .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                  dialog, id -> dialog.dismiss()
                                              finish()
                                          })
                                      val alert = dialogBuilder.create()
                                      alert.show()
                                      val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                      pbutton.setTextColor(Color.RED)*/
                                }
                            } catch (e: Exception) {
                                // progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            //     progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    //  progressDialog!!.dismiss()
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

    }
}
