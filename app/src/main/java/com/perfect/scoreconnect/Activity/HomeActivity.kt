package com.perfect.scoreconnect.Activity

import FirebaseUtils.getApiKey
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.text.method.PasswordTransformationMethod
import android.util.Base64
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import com.perfect.scoreconnect.session.SessionPopupWindow as PopupWindow
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.GsonBuilder
import com.google.zxing.integration.android.IntentIntegrator
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.HomeStarPerformanceAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.CryptoHelper
import com.perfect.scoreconnect.Helper.CustomAlertDialog
import com.perfect.scoreconnect.Helper.DialogType
import com.perfect.scoreconnect.Helper.FireBaseConfig
import com.perfect.scoreconnect.Helper.CategoryBarChartView
import com.perfect.scoreconnect.Helper.PicassoTrustAll
import com.perfect.scoreconnect.Helper.RangeBarView
import com.perfect.scoreconnect.Helper.PreferenceHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.MyFirebaseMessagingService
import com.perfect.scoreconnect.utils.AppMessages
import com.perfect.scoreconnect.utils.ValidationUtils
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.activity_main.drawer_layout
import kotlinx.android.synthetic.main.activity_main.nav_view
import kotlinx.android.synthetic.main.activity_main.tv_version
import kotlinx.android.synthetic.main.content_main.btn_scan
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
import java.text.DecimalFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class HomeActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener,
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
    internal var tvfooterdefaulterscount: TextView? = null
    internal var tvfooterdemandcount: TextView? = null
    internal var tvfooterloancount: TextView? = null
    internal var tvHomeDashDefaulters: TextView? = null
    internal var tvHomeDashDemand: TextView? = null
    internal var tvHomeDashTodo: TextView? = null
    internal var tvHomeDashSiteVisit: TextView? = null
    internal var tvJobTotalCount: TextView? = null
    internal var tvJobCompleteCount: TextView? = null
    internal var tvJobCompleteLabel: TextView? = null
    internal var tvJobPendingCount: TextView? = null
    internal var tvJobPendingLabel: TextView? = null
    internal var chartCompleteVsPending: CategoryBarChartView? = null
    internal var tvChartDebug: TextView? = null
    internal var btnChartToggleCount: TextView? = null
    internal var btnChartTogglePercent: TextView? = null
    private var isChartPercentageMode: Boolean = false
    internal var llTodoProgressCompleted: LinearLayout? = null
    internal var llTodoProgressPending: LinearLayout? = null
    internal var tvTodoProgressCompletedPercent: TextView? = null
    internal var tvTodoCompletedLegend: TextView? = null
    internal var tvTodoPendingLegend: TextView? = null
    internal var llTodoTabPrevious: LinearLayout? = null
    internal var llTodoTabCurrent: LinearLayout? = null
    internal var llTodoTabFuture: LinearLayout? = null
    internal var tvTodoPreviousCount: TextView? = null
    internal var tvTodoCurrentCount: TextView? = null
    internal var tvTodoFutureCount: TextView? = null
    private var callSummaryDetails: List<DashboardDetail> = emptyList()
    private var taskSummaryDetails: List<DashboardDetail> = emptyList()
    private var siteVisitDetails: List<DashboardDetail> = emptyList()
    private var verificationDetails: List<DashboardDetail> = emptyList()
    private var callSummaryCountDetails: List<DashboardDetail> = emptyList()
    private var taskSummaryCountDetails: List<DashboardDetail> = emptyList()
    private var siteVisitCountDetails: List<DashboardDetail> = emptyList()
    private var verificationCountDetails: List<DashboardDetail> = emptyList()

    // Real Completed/Pending counts for the "Complete Vs Pending" widget, sourced
    // from the SAME per-category "details" endpoints already used (and proven
    // working) by CallAttendedFragment / SiteVisitingFragment / LoanApplicationFragment
    // - NOT the generic dashboard summary endpoints above, which don't carry this
    // per-category breakdown.
    private var callCategoryCounts: TaskSummaryCounts = TaskSummaryCounts(0.0, 0.0)
    private var siteVisitCategoryCounts: TaskSummaryCounts = TaskSummaryCounts(0.0, 0.0)
    private var verificationCategoryCounts: TaskSummaryCounts = TaskSummaryCounts(0.0, 0.0)
    private val REQUEST_READ_PHONE_STATE = 123
    private val QR_SCAN_REQUEST_CODE = 101
    private var qrDialog: AlertDialog? = null




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        this.window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_main)
        applyColorTheme()
        drawer_layout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        nav_view.setNavigationItemSelectedListener(this)

        tvdefaulterslistcount = findViewById<TextView>(R.id.tvdefaulterslistcount)
        tvtodolistcount = findViewById<TextView>(R.id.tvtodolistcount)
        tvdemandncount = findViewById<TextView>(R.id.tvdemandncount)
        tvsiteverificationcount = findViewById<TextView>(R.id.tvsiteverificationcount)
        tvreportcount = findViewById<TextView>(R.id.tvreportcount)
        tvfooterdefaulterscount = findViewById<TextView>(R.id.tvfooterdefaulterscount)
        tvfooterdemandcount = findViewById<TextView>(R.id.tvfooterdemandcount)
        tvfooterloancount = findViewById<TextView>(R.id.tvfooterloancount)
        tvHomeDashDefaulters = findViewById<TextView>(R.id.tvHomeDashDefaulters)
        tvHomeDashDemand = findViewById<TextView>(R.id.tvHomeDashDemand)
        tvHomeDashTodo = findViewById<TextView>(R.id.tvHomeDashTodo)
        tvHomeDashSiteVisit = findViewById<TextView>(R.id.tvHomeDashSiteVisit)
        tvJobTotalCount = findViewById<TextView>(R.id.tv_job_total_count)
        tvJobCompleteCount = findViewById<TextView>(R.id.tv_job_complete_count)
        tvJobCompleteLabel = findViewById<TextView>(R.id.tv_job_complete_label)
        tvJobPendingCount = findViewById<TextView>(R.id.tv_job_pending_count)
        tvJobPendingLabel = findViewById<TextView>(R.id.tv_job_pending_label)
        chartCompleteVsPending = findViewById<CategoryBarChartView>(R.id.chartCompleteVsPending)
        tvChartDebug = findViewById<TextView>(R.id.tv_chart_debug)
        btnChartToggleCount = findViewById<TextView>(R.id.btn_chart_toggle_count)
        btnChartTogglePercent = findViewById<TextView>(R.id.btn_chart_toggle_percent)
        llTodoProgressCompleted = findViewById<LinearLayout>(R.id.llTodoProgressCompleted)
        llTodoProgressPending = findViewById<LinearLayout>(R.id.llTodoProgressPending)
        tvTodoProgressCompletedPercent = findViewById<TextView>(R.id.tvTodoProgressCompletedPercent)
        tvTodoCompletedLegend = findViewById<TextView>(R.id.tvTodoCompletedLegend)
        tvTodoPendingLegend = findViewById<TextView>(R.id.tvTodoPendingLegend)
        llTodoTabPrevious = findViewById<LinearLayout>(R.id.llTodoTabPrevious)
        llTodoTabCurrent = findViewById<LinearLayout>(R.id.llTodoTabCurrent)
        llTodoTabFuture = findViewById<LinearLayout>(R.id.llTodoTabFuture)
        tvTodoPreviousCount = findViewById<TextView>(R.id.tvTodoPreviousCount)
        tvTodoCurrentCount = findViewById<TextView>(R.id.tvTodoCurrentCount)
        tvTodoFutureCount = findViewById<TextView>(R.id.tvTodoFutureCount)

        tvHeaderdata = findViewById<TextView>(R.id.tvHeaderdata)
        tvnotificationcount = findViewById<TextView>(R.id.tvnotificationcount)
        profile_image = findViewById<CircleImageView>(R.id.profile_image)
        setRegViews()

//        ServiceStart(this)
//        requestFCMToken()
        if (checkcalenderpermission()) {

        } else {
            calenderpermission()
        }

        if (checkCamera()) {
        } else {
            requestPermission()
        }
        checkLocationPermission()
        checkPhoneStatePermission()


        getVersionDetails()
        headerData()
        offlineActions()
        getPerformerList()
        getBankdetails()
        getHomeTaskSummaryDashboardData()
        getTodoTabCounts()
        FireBaseConfig.ServiceStart(this)
        FireBaseConfig.getToken(this)
        // todo akn notification badge
        getNotifListcount()
        val navMenus: Menu = nav_view.getMenu()
        val AccountSearchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF27, 0)
        Log.e(TAG, "AccountSearch    154    " + AccountSearchSP.getString("AccountSearch", null))
        if (AccountSearchSP.getString("AccountSearch", null).equals("true")) {
            navMenus.findItem(R.id.nav_accountsearch).isVisible = true
            findViewById<View>(R.id.btn_header_search).visibility = VISIBLE
        } else {
            navMenus.findItem(R.id.nav_accountsearch).isVisible = false
            findViewById<View>(R.id.btn_header_search).visibility = GONE
        }
        val apiKey = getApiKey(this)
        Log.e(TAG,"002211  :  "+apiKey)
        validateAdminMode()
    }

    fun ServiceStart(context: Context) {
        val isMyServiceRunning = isServiceRunning(context, MyFirebaseMessagingService::class.java)
        if (!isMyServiceRunning){
            context.startService(Intent(context, MyFirebaseMessagingService::class.java))
        }

    }
    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        for (serviceInfo in activityManager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == serviceInfo.service.className) {
                // Service is running
                return true
            }
        }
        // Service is not running
        return false
    }
    private fun requestFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.e(TAG,"123456  token  :   "+token)
            } else {
                // Handle error
                Log.e(TAG,"123456  exception  :   "+task.exception?.message)
                println("Failed to fetch FCM token: ${task.exception?.message}")
            }
        }
    }

    private fun checkPhoneStatePermission() {

// Check for permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted, request it
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_PHONE_STATE),
                REQUEST_READ_PHONE_STATE
            )
        } else {
            // Permission is already granted
            // Proceed with your logic for listening to phone call states
        }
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
        val info: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }
        val version: String? = info.versionName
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
                                Log.e(TAG, "BANNERSS   111   " + jObject.getString("StatusCode"))
                                if (jObject.getString("StatusCode") == "0") {
                                    Log.e(TAG, "BANNERSS")
//                                    val jobjt = jObject.getJSONObject("PerformanceList")
//                                    val jArray= jobjt.getJSONArray("PerformanceListdetails")
                                    val jobjt = jObject.getJSONObject("BannerPerformanceList")
                                    val jArray = jobjt.getJSONArray("BannerPerformanceListdetails")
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
                                    val rcyStarPerformance = findViewById<RecyclerView>(R.id.rcyStarPerformance)
                                    val tvStarPerformanceEmpty = findViewById<TextView>(R.id.tvStarPerformanceEmpty)
                                    rcyStarPerformance.layoutManager = LinearLayoutManager(this@HomeActivity)
                                    rcyStarPerformance.adapter = HomeStarPerformanceAdapter(this@HomeActivity, JsDataItems)
                                    rcyStarPerformance.visibility = if (JsDataItems.length() > 0) View.VISIBLE else View.GONE
                                    tvStarPerformanceEmpty.visibility = if (JsDataItems.length() > 0) View.GONE else View.VISIBLE
                                } else if (jObject.getString("StatusCode") != "-3") {
                                    findViewById<RecyclerView>(R.id.rcyStarPerformance).visibility = View.GONE
                                    findViewById<TextView>(R.id.tvStarPerformanceEmpty).visibility = View.VISIBLE
                                } else {
                                    findViewById<RecyclerView>(R.id.rcyStarPerformance).visibility = View.GONE
                                    findViewById<TextView>(R.id.tvStarPerformanceEmpty).visibility = View.VISIBLE
                                    // val dialogBuilder = android.app.AlertDialog.Builder(
                                    // rcyData.visibility = View.GONE
                                    // imgBanner.visibility = View.VISIBLE
                                    /* val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_READ_PHONE_STATE) {
            // If request is cancelled, the result arrays are empty.
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted
                // Proceed with your logic for listening to phone call states
            } else {
                // Permission denied
                // Handle accordingly, maybe show a message to the user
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

    private fun applyColorTheme() {
        val c      = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark = c.isDark

        // ── Color palette ────────────────────────────────────────────────
        val screenBg   = if (isDark) "#1A2B3E" else "#F5F7FA"
        val cardBg     = if (isDark) "#243648" else "#FFFFFF"
        val cardBdr    = if (isDark) "#2E4460" else "#EDF1F6"
        val chipBg     = if (isDark) "#2A3E55" else "#F6F8FB"
        val textMain   = if (isDark) "#FFFFFF" else "#17212B"
        val textMuted  = if (isDark) "#7A9AB8" else "#687483"
        val footerBdr  = if (isDark) "#2E4460" else "#DDE4EE"
        val iconBtnBg  = if (isDark) "#2A3E55" else "#F0F4FA"
        val iconBtnBdr = if (isDark) "#3A5070" else "#DDE4EE"

        fun makeShape(color: String, radius: Float = 14f, borderColor: String? = null): android.graphics.drawable.GradientDrawable {
            val dp = resources.displayMetrics.density
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.parseColor(color))
                cornerRadius = radius * dp
                if (borderColor != null) setStroke((1 * dp).toInt(), android.graphics.Color.parseColor(borderColor))
            }
        }

        // ── Root background ──────────────────────────────────────────────
        findViewById<android.view.View?>(R.id.rl_main)
            ?.setBackgroundColor(android.graphics.Color.parseColor(screenBg))

        // ── Header icon buttons ──────────────────────────────────────────
        val iconTint = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        else
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#333333"))

        listOf(R.id.btn_header_search, R.id.btn_scan).forEach { id ->
            val v = findViewById<android.view.View?>(id)
            v?.background = makeShape(iconBtnBg, 14f, iconBtnBdr)
            (v as? android.widget.ImageView)?.imageTintList = iconTint
        }
        // Notification button (FrameLayout) — set bg, tint inner ImageView
        val notifFrame = findViewById<android.view.View?>(R.id.btn_header_notification)
        notifFrame?.background = makeShape(iconBtnBg, 14f, iconBtnBdr)
        (notifFrame as? android.view.ViewGroup)?.let { vg ->
            for (i in 0 until vg.childCount) {
                val child = vg.getChildAt(i)
                if (child is android.widget.ImageView) child.imageTintList = iconTint
            }
        }

        // ── Bank name text ───────────────────────────────────────────────
        findViewById<android.widget.TextView?>(R.id.txtv_bnkname)
            ?.setTextColor(android.graphics.Color.parseColor(textMain))

        // ── Footer nav bar ───────────────────────────────────────────────
        val footerNav = findViewById<android.view.View?>(R.id.home_footer_nav)
        if (footerNav != null) {
            val footerShape = android.graphics.drawable.GradientDrawable().apply {
                val dp = resources.displayMetrics.density
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.TRANSPARENT)   // no fill — oval outline only
                cornerRadius = 38f * dp
                setStroke((1 * dp).toInt(), android.graphics.Color.parseColor(footerBdr))
            }
            footerNav.background = footerShape
        }

        // Footer label text — direct IDs, no traversal needed
        val footerLabelColor = if (isDark) "#A8BECC" else "#6E737A"
        listOf(
            R.id.tv_footer_label_defaults,
            R.id.tv_footer_label_demand,
            R.id.tv_footer_label_loan,
            R.id.tv_footer_label_more
        ).forEach { id ->
            findViewById<android.widget.TextView?>(id)
                ?.setTextColor(android.graphics.Color.parseColor(footerLabelColor))
        }

        // Footer icon tints — direct IDs
        val footerIconTint = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#7A9AB8"))
        else null
        listOf(
            R.id.img_footer_defaults,
            R.id.img_footer_demand,
            R.id.img_footer_loan,
            R.id.img_footer_more
        ).forEach { id ->
            findViewById<android.widget.ImageView?>(id)?.imageTintList = footerIconTint
        }

        // ── content_main card tiles ──────────────────────────────────────
        // Helper: set CardView bg + its inner panel bg in one call
        fun themeCard(cardId: Int, panelId: Int? = null, titleId: Int? = null) {
            (findViewById<android.view.View?>(cardId) as? androidx.cardview.widget.CardView)
                ?.setCardBackgroundColor(android.graphics.Color.parseColor(cardBg))
            panelId?.let {
                findViewById<android.view.View?>(it)
                    ?.background = makeShape(cardBg, 16f, cardBdr)
            }
            titleId?.let {
                findViewById<android.widget.TextView?>(it)
                    ?.setTextColor(android.graphics.Color.parseColor(textMain))
            }
        }

        // Todo summary — gradient bg, keep card transparent so gradient shows
        (findViewById<android.view.View?>(R.id.card_home_todo_summary) as? androidx.cardview.widget.CardView)
            ?.setCardBackgroundColor(android.graphics.Color.TRANSPARENT)

        // Star performance
        themeCard(R.id.card_home_star_performance, R.id.panel_home_star_performance, R.id.tv_star_performance_title)
        findViewById<android.widget.TextView?>(R.id.tvStarPerformanceEmpty)
            ?.setTextColor(android.graphics.Color.parseColor(textMuted))

        // Job Status — card panel + title theme like the other cards; the 3 stat
        // tiles inside (Total Jobs / Complete / Pending) keep their own solid
        // colored backgrounds + white text regardless of theme (matches the
        // reference image, and both sides of that pairing are static so there's
        // no light/dark contrast risk).
        themeCard(R.id.card_home_job_status, R.id.panel_home_job_status, R.id.tv_job_status_title)

        // Complete Vs Pending — combined chart card
        themeCard(R.id.card_home_complete_vs_pending, R.id.panel_home_complete_vs_pending, R.id.tv_complete_vs_pending_title)
        findViewById<android.view.View?>(R.id.ll_chart_toggle_track)
            ?.background = makeShape(if (isDark) "#1E3450" else "#EEF2F7", 18f)
        listOf(R.id.tv_chart_legend_complete, R.id.tv_chart_legend_pending).forEach { id ->
            findViewById<android.widget.TextView?>(id)
                ?.setTextColor(android.graphics.Color.parseColor(textMuted))
        }
        chartCompleteVsPending?.setDarkMode(isDark)
        setChartToggleMode(isChartPercentageMode)

        // Dashboard values card
        themeCard(R.id.card_home_dashboard_values)
        // Dashboard values inner panel (first child of CardView)
        (findViewById<android.view.ViewGroup?>(R.id.card_home_dashboard_values))?.let { card ->
            (card.getChildAt(0) as? android.view.ViewGroup)
                ?.background = makeShape(cardBg, 16f, cardBdr)
        }

        // ── Text colors for dashboard value tile labels ───────────────────
        listOf(R.id.tvHomeDashDefaulters, R.id.tvHomeDashDemand, R.id.tvHomeDashTodo, R.id.tvHomeDashSiteVisit).forEach { id ->
            findViewById<android.widget.TextView?>(id)
                ?.setTextColor(android.graphics.Color.parseColor(textMuted))
        }

        // ── content_main theming ─────────────────────────────────────────
        // Root scroll container background (rl_main already set above, but also set on content)
        // Header section (logo + icon buttons row)
        findViewById<android.view.View?>(R.id.home_header_section)
            ?.setBackgroundColor(android.graphics.Color.parseColor(screenBg))

        // Bank name text
        findViewById<android.widget.TextView?>(R.id.txtv_bnkname)
            ?.setTextColor(android.graphics.Color.parseColor(textMain))

        // Scroll container inner wrapper — no ID, but set via root
        // Already covered by rl_main setBackgroundColor above

        // ── Navigation Drawer (app_bar_main / activity_main) ─────────────
        val navBg      = if (isDark) "#172537" else "#FFFFFF"
        val navHdrBg   = if (isDark) "#0F1E2E" else "#1B3060"
        val navItemTxt = if (isDark) "#D0DCE8" else "#1F2933"
        val navIconTnt = if (isDark) "#7A9AB8" else "#4A6080"

        // NavigationView background
        val navView = findViewById<com.google.android.material.navigation.NavigationView?>(R.id.nav_view)
        navView?.setBackgroundColor(android.graphics.Color.parseColor(navBg))

        // Nav menu item text + icon tint
        val itemTextColors = android.content.res.ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1B3060"),
                android.graphics.Color.parseColor(navItemTxt)
            )
        )
        navView?.itemTextColor = itemTextColors
        navView?.itemIconTintList = android.content.res.ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1B3060"),
                android.graphics.Color.parseColor(navIconTnt)
            )
        )

        // Nav header background (the LinearLayout inside NavigationView with navheader.jpg)
        // It's the first child of navView that is a ViewGroup (above the menu scroll)
        if (navView != null) {
            for (i in 0 until navView.childCount) {
                val child = navView.getChildAt(i)
                if (child is android.view.ViewGroup) {
                    child.setBackgroundColor(android.graphics.Color.parseColor(navHdrBg))
                    // Theme texts inside header
                    fun themeNavHeader(vg: android.view.ViewGroup) {
                        for (j in 0 until vg.childCount) {
                            when (val v = vg.getChildAt(j)) {
                                is android.widget.TextView ->
                                    v.setTextColor(android.graphics.Color.parseColor(
                                        if (isDark) "#FFFFFF" else "#FFFFFF"
                                    ))
                                is android.view.ViewGroup -> themeNavHeader(v)
                            }
                        }
                    }
                    themeNavHeader(child)
                    break
                }
            }
        }

        // Also theme tvHeaderdata and tv_version which are inside the nav header
        listOf(R.id.tvHeaderdata, R.id.tv_version).forEach { id ->
            findViewById<android.widget.TextView?>(id)
                ?.setTextColor(android.graphics.Color.WHITE)
        }

        // DrawerLayout background
        findViewById<android.view.View?>(R.id.drawer_layout)
            ?.setBackgroundColor(android.graphics.Color.parseColor(screenBg))
    }

    private fun setRegViews() {

        txtv_bnkname = findViewById(R.id.txtv_bnkname)
        imgv_bnkicon = findViewById(R.id.imgv_bnkicon)

        btn_scan.setOnClickListener(this)
        findViewById<View>(R.id.btn_header_search).setOnClickListener(this)
        findViewById<View>(R.id.btn_header_notification).setOnClickListener(this)
        findViewById<View>(R.id.lltodolist).setOnClickListener(this)
        findViewById<View>(R.id.btn_show_job_status)?.setOnClickListener(this)
        llTodoTabPrevious?.setOnClickListener(this)
        llTodoTabCurrent?.setOnClickListener(this)
        llTodoTabFuture?.setOnClickListener(this)
        findViewById<View?>(R.id.lldefaulters)?.setOnClickListener(this)
        findViewById<View?>(R.id.llDemandlist)?.setOnClickListener(this)
        findViewById<View?>(R.id.llLoanapplication)?.setOnClickListener(this)
        findViewById<View?>(R.id.lldashboard)?.setOnClickListener(this)
        findViewById<View?>(R.id.card_home_dashboard_values)?.setOnClickListener(this)
        btnChartToggleCount?.setOnClickListener(this)
        btnChartTogglePercent?.setOnClickListener(this)
        findViewById<View?>(R.id.llreport)?.setOnClickListener(this)
        findViewById<View>(R.id.llfooter_defaulters).setOnClickListener(this)
        findViewById<View>(R.id.llfooter_demand).setOnClickListener(this)
        findViewById<View>(R.id.llfooter_loan_application).setOnClickListener(this)
        findViewById<View>(R.id.llfooter_more).setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.llfooter_more -> {
                val intent = Intent(this, MoreActivity::class.java)
                startActivity(intent)
            }

            R.id.btn_scan -> {
                startQRScanner()

            }

            R.id.llreport -> {
                val intent = Intent(this, ReportActivity::class.java)
                startActivity(intent)
            }

            R.id.btn_header_notification -> {
//                val intent = Intent(this, NotificationActivity::class.java)
//                startActivity(intent)
                val intent = Intent(this, NotificationStatusActivity::class.java)
                startActivity(intent)
            }

            R.id.lltodolist, R.id.btn_show_job_status -> {
                showJobStatusPopup()
            }

            R.id.llTodoTabPrevious -> {
                val intent = Intent(this, TodoListActivity::class.java)
                intent.putExtra("tabIndex", 0)
                startActivity(intent)
            }

            R.id.llTodoTabCurrent -> {
                val intent = Intent(this, TodoListActivity::class.java)
                intent.putExtra("tabIndex", 1)
                startActivity(intent)
            }

            R.id.llTodoTabFuture -> {
                val intent = Intent(this, TodoListActivity::class.java)
                intent.putExtra("tabIndex", 2)
                startActivity(intent)
            }

            R.id.lldefaulters, R.id.llfooter_defaulters -> {
                val intent = Intent(this, FilterActivity::class.java)
                intent.putExtra("source", "defaulters")
                startActivity(intent)
            }

            R.id.btn_header_search -> {
                val intent = Intent(this, AccountSearchActivity::class.java)
                startActivity(intent)
            }

            R.id.lldashboard, R.id.card_home_dashboard_values -> {
                val intent = Intent(this, DashBoardActivity::class.java)
                startActivity(intent)
            }

            R.id.btn_chart_toggle_count -> {
                setChartToggleMode(isPercentage = false)
            }

            R.id.btn_chart_toggle_percent -> {
                setChartToggleMode(isPercentage = true)
            }

            R.id.llDemandlist, R.id.llfooter_demand -> {
                val intent = Intent(this, DemandListActivity::class.java)
                startActivity(intent)
            }

            R.id.llLoanapplication, R.id.llfooter_loan_application -> {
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

    private fun startQRScanner() {
        val intent = Intent(this, QRScannerActivity::class.java)
        startActivityForResult(intent, QR_SCAN_REQUEST_CODE)

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == QR_SCAN_REQUEST_CODE) {
            when (resultCode) {
                Activity.RESULT_OK -> {

                    try {
                        Log.d(TAG,"0002220000010     "+PreferenceHelper.getString(Config.SHARED_PREF37))
                        val result = IntentIntegrator.parseActivityResult(resultCode, data)
                        Log.d(TAG,"000222000009     "+PreferenceHelper.getString(Config.SHARED_PREF37))
                        result?.contents?.let {
                            Log.d(TAG,"000222000008     "+PreferenceHelper.getString(Config.SHARED_PREF37))
                            PreferenceHelper.putString(Config.SHARED_PREF37, it)
//                            pendingReference = it
                            Log.d(TAG,"000222000007     "+PreferenceHelper.getString(Config.SHARED_PREF37))
                        }
                    }catch (e : Exception){

                    }

                }
                Activity.RESULT_CANCELED -> {
                    Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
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
                val intent = Intent(this, StarPerformerListingActivity::class.java)
                startActivity(intent)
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




    private fun showQRCodeDialog(value: String) {

        if (isFinishing || isDestroyed) return

        runOnUiThread {

            if (!isFinishing && !isDestroyed) {
                try {

                    val crypto = CryptoHelper(this)
                    val decrypted = crypto.decrypt(value)
                    Log.d(TAG,"00022200000311  "+decrypted)


                    val isValid = ValidationUtils.checkThreePartFormat(decrypted) // custom expected count
                    Log.d(TAG,"00022200000311 isValid "+isValid)
                    if (isValid){
                        val date = decrypted.split("|")[1]
                        val number = decrypted.split("|")[2]
                        val dateOnly = DateUtils.extractDateFromDateTime(date)
                        val todayDate = DateUtils.getCurrentDate(DateUtils.Companion.DateFormatMode.FORMAT_2)
                        val result = DateUtils.isSameDate(dateOnly,todayDate)

                        if (result){
                            Log.d(TAG,"00022200000311  "+number)
                            CustomAlertDialog.show(
                                context = this,
                                type = DialogType.NORMAL,
                                title = number,
                                message = AppMessages.DUAL_AUTH_VERIFICATION
                            )
                        }else{
                            CustomAlertDialog.show(
                                context = this,
                                type = DialogType.WARNING,
                                iconRes = R.drawable.icon_warning,
                                message = AppMessages.INVALID_DATE
                            )
                        }



                    }else{
                        CustomAlertDialog.show(
                            context = this,
                            type = DialogType.WARNING,
                            iconRes = R.drawable.icon_warning,
                            message = AppMessages.INVALID_FORMAT
                        )
                    }


                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e(TAG,"0002220000021   Exception  : "+e)
                    CustomAlertDialog.show(
                        context = this,
                        type = DialogType.WARNING,
                        iconRes = R.drawable.icon_warning,
                        message = AppMessages.INVALID_USERCODE+" / "+AppMessages.INVALID_DATE
                    )
                }
            }
        }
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
                Config.dologoutchanges(this@HomeActivity)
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

        val fireBaseTokenSP = getSharedPreferences(Config.SHARED_PREF35, 0)
        val fireBaseTokenEditer = fireBaseTokenSP.edit()
        fireBaseTokenEditer.putString("fireBaseToken", "")
        fireBaseTokenEditer.commit()

        val deviceIDSP = getSharedPreferences(Config.SHARED_PREF36, 0)
        val deviceIDEditer = deviceIDSP.edit()
        deviceIDEditer.putString("deviceID", "")
        deviceIDEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    private fun showDialog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.activity_changempin)
        val chngempinBtn = dialog.findViewById<Button>(R.id.btnChangempin)!!
        val etxt_OldPin = dialog.findViewById<EditText>(R.id.etxt_OldPin)!!
        val etxt_ConfirmPin = dialog.findViewById<EditText>(R.id.etxt_ConfirmPin)!!
        val etxt_NewPin = dialog.findViewById<EditText>(R.id.etxt_NewPin)!!
        val btnClose = dialog.findViewById<View>(R.id.btn_close)

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        etxt_OldPin.transformationMethod = PasswordTransformationMethod()
        etxt_NewPin.transformationMethod = PasswordTransformationMethod()
        etxt_ConfirmPin.transformationMethod = PasswordTransformationMethod()
        val imgv_pin1 = dialog.findViewById<ImageView>(R.id.imgv_pin1)!!
        val imgv_pin2 = dialog.findViewById<ImageView>(R.id.imgv_pin2)!!
        val imgv_pin3 = dialog.findViewById<ImageView>(R.id.imgv_pin3)!!
        imgv_pin1.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin2.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin3.setBackgroundResource(R.drawable.ic_visibility_off)
        imgv_pin1.setOnClickListener(View.OnClickListener {
            if (etxt_OldPin.transformationMethod is PasswordTransformationMethod) {
                etxt_OldPin.transformationMethod = null
                imgv_pin1.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_OldPin.transformationMethod = PasswordTransformationMethod()
                imgv_pin1.setBackgroundResource(R.drawable.ic_visibility_off)
            }
            etxt_OldPin.setSelection(etxt_OldPin.text.length)
        })
        imgv_pin2.setOnClickListener(View.OnClickListener {
            if (etxt_NewPin.transformationMethod is PasswordTransformationMethod) {
                etxt_NewPin.transformationMethod = null
                imgv_pin2.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_NewPin.transformationMethod = PasswordTransformationMethod()
                imgv_pin2.setBackgroundResource(R.drawable.ic_visibility_off)
            }
            etxt_NewPin.setSelection(etxt_NewPin.text.length)
        })
        imgv_pin3.setOnClickListener(View.OnClickListener {
            if (etxt_ConfirmPin.transformationMethod is PasswordTransformationMethod) {
                etxt_ConfirmPin.transformationMethod = null
                imgv_pin3.setBackgroundResource(R.drawable.ic_visibility)
            } else {
                etxt_ConfirmPin.transformationMethod = PasswordTransformationMethod()
                imgv_pin3.setBackgroundResource(R.drawable.ic_visibility_off)
            }
            etxt_ConfirmPin.setSelection(etxt_ConfirmPin.text.length)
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
                                    Toast.makeText(applicationContext, jobjt.getString("ResponseMessage"), Toast.LENGTH_LONG).show()

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@HomeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@HomeActivity)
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
                                else if (jObject.getString("StatusCode") == "-4") {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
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
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyReminderSetter(
                layout,
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            )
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

        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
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
//                progressDialog = ProgressDialog(  this@HomeActivity, R.style.Progress)
//                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
//                progressDialog!!.setCancelable(false)
//                progressDialog!!.setIndeterminate(true)
//                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
//                progressDialog!!.show()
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
                                    val jsArray = jobjt.getJSONArray("NotificationInfo")
                                    var unreadCount = 0
                                    for (i in 0 until jsArray.length()) {
                                        val item = jsArray.getJSONObject(i)
                                        if (item.optString("isRead") == "0") unreadCount++
                                    }
                                    if (unreadCount == 0) {
                                        tvnotificationcount?.visibility = GONE
                                        com.example.utils.BadgeHelper(this@HomeActivity).setBadgeCount(0)
                                    } else {
                                        tvnotificationcount?.visibility = VISIBLE
                                        tvnotificationcount?.text = unreadCount.toString()
                                        com.example.utils.BadgeHelper(this@HomeActivity).setBadgeCount(unreadCount)
                                    }
                                } else {
                                    tvnotificationcount?.visibility = View.GONE
                                    tvnotificationcount?.setText("0")
                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()
                                e.printStackTrace()
                                tvnotificationcount?.visibility = View.GONE
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            //  progressDialog!!.dismiss()
                            tvnotificationcount?.visibility = View.GONE
                        }
                    })

                } catch (e: Exception) {
                    // progressDialog!!.dismiss()
                    e.printStackTrace()
                    tvnotificationcount?.visibility = View.GONE
                }
            }

            false -> {
                tvnotificationcount?.visibility = View.GONE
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


                val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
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

    private data class TaskSummaryCounts(val pending: Double, val completed: Double)
    private data class DashboardDetail(val key: String, val value: Double)

    private fun getHomeTaskSummaryDashboardData() {
        // Job Status cards + the To Do List progress bar keep using the overall
        // Job/Task summary endpoints (Reqmode 17/18, Submode "1") - unaffected by
        // this fix.
        requestDashboardDetails("1") { details ->
            taskSummaryDetails = details
            val counts = splitDashboardDetails(details)
            val total = counts.pending + counts.completed
            val pendingPercent = if (total > 0) (counts.pending * 100) / total else 0.0
            val completedPercent = if (total > 0) (counts.completed * 100) / total else 0.0
            updateTodoProgressBar(pendingPercent, completedPercent)
        }
        requestDashboardCountDetails("1") { details ->
            taskSummaryCountDetails = details
            updateJobStatusCards(splitDashboardDetails(details))
        }

        // Count mode: same endpoint/submodes DashBoardDetailsSingleActivity uses
        // and already shows real counts correctly with (Reqmode 17 /
        // getDashBoardCountDetailsView, Submode "2"=Call, "3"=Site Visit,
        // "4"=Site Verification), split via Total-minus-Pending.
        requestDashboardCountDetails("2") { details ->
            callSummaryCountDetails = details
            callCategoryCounts = splitTotalPending(details)
            updateCombinedChartCount()
        }
        requestDashboardCountDetails("3") { details ->
            siteVisitCountDetails = details
            siteVisitCategoryCounts = splitTotalPending(details)
            updateCombinedChartCount()
        }
        requestDashboardCountDetails("4") { details ->
            verificationCountDetails = details
            verificationCategoryCounts = splitTotalPending(details)
            updateCombinedChartCount()
        }

        // Percentage mode: DashBoardMainData API (Reqmode 18 / requestDashboardDetails,
        // getDashboard) - the same endpoint that already powers the To Do List
        // header progress bar (Submode "1") - split via the same
        // splitDashboardDetails() classifier used there, just for Submodes
        // "2"/"3"/"4" (Call/Site Visit/Site Verification).
        requestDashboardDetails("2") { details ->
            callSummaryDetails = details
            updateCombinedChartPercentage()
        }
        requestDashboardDetails("3") { details ->
            siteVisitDetails = details
            updateCombinedChartPercentage()
        }
        requestDashboardDetails("4") { details ->
            verificationDetails = details
            updateCombinedChartPercentage()
        }
    }

    // DashBoardDetailsSingleActivity plots every Key/Value pair in the "Details"
    // array as its own bar with no Completed/Pending split at all - it just shows
    // the raw counts. For our combined 2-series chart we need the split, and the
    // most reliable way (regardless of how many other named breakdown entries
    // exist, e.g. Call's CallAttended/CallNotConnected/CallNotAttended) is: find
    // the "Total" entry and the "Pending" entry by exact key name, and derive
    // Completed = Total - Pending. Both keys are consistently present across all
    // 3 categories per CallAttendedFragment / SiteVisitingFragment /
    // LoanApplicationFragment's own parsing of this same data shape.
    private fun splitTotalPending(details: List<DashboardDetail>): TaskSummaryCounts {
        if (details.isEmpty()) {
            return TaskSummaryCounts(0.0, 0.0)
        }
        val total = details.firstOrNull { it.key.equals("Total", ignoreCase = true) }?.value
            ?: details.sumOf { it.value }
        val pending = details.firstOrNull { it.key.equals("Pending", ignoreCase = true) }?.value ?: 0.0
        val completed = (total - pending).coerceAtLeast(0.0)
        return TaskSummaryCounts(pending, completed)
    }

    private fun updateJobStatusCards(counts: TaskSummaryCounts) {
        val total = counts.pending + counts.completed
        val completedPercent = if (total > 0) (counts.completed * 100) / total else 0.0
        val pendingPercent = if (total > 0) (counts.pending * 100) / total else 0.0
        tvJobTotalCount?.text = total.toInt().toString()
        tvJobCompleteCount?.text = counts.completed.toInt().toString()
        tvJobCompleteLabel?.text = "Complete (${completedPercent.toInt()}%)"
        tvJobPendingCount?.text = counts.pending.toInt().toString()
        tvJobPendingLabel?.text = "Pending (${pendingPercent.toInt()}%)"
    }

    private fun showJobStatusPopup() {
        val dialog = android.app.Dialog(this)
        val dialogView = layoutInflater.inflate(R.layout.home_job_status, null)
        dialog.setContentView(dialogView)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCanceledOnTouchOutside(true)

        // Populate values
        val counts = splitDashboardDetails(taskSummaryCountDetails)
        val total = counts.pending + counts.completed
        val completedPercent = if (total > 0) (counts.completed * 100) / total else 0.0
        val pendingPercent = if (total > 0) (counts.pending * 100) / total else 0.0

        dialogView.findViewById<android.widget.TextView>(R.id.tv_job_total_count)?.text = total.toInt().toString()
        dialogView.findViewById<android.widget.TextView>(R.id.tv_job_complete_count)?.text = counts.completed.toInt().toString()
        dialogView.findViewById<android.widget.TextView>(R.id.tv_job_complete_label)?.text = "Complete (${completedPercent.toInt()}%)"
        dialogView.findViewById<android.widget.TextView>(R.id.tv_job_pending_count)?.text = counts.pending.toInt().toString()
        dialogView.findViewById<android.widget.TextView>(R.id.tv_job_pending_label)?.text = "Pending (${pendingPercent.toInt()}%)"

        // Theme the card inside the dialog
        val c = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark = c.isDark
        val cardBg = if (isDark) "#243648" else "#FFFFFF"
        val cardBdr = if (isDark) "#2E4460" else "#EDF1F6"
        val textMain = if (isDark) "#FFFFFF" else "#17212B"

        val cardView = dialogView.findViewById<androidx.cardview.widget.CardView>(R.id.card_home_job_status)
        val panelView = dialogView.findViewById<android.view.View>(R.id.panel_home_job_status)
        val titleView = dialogView.findViewById<android.widget.TextView>(R.id.tv_job_status_title)

        cardView?.setCardBackgroundColor(android.graphics.Color.parseColor(cardBg))
        val dp = resources.displayMetrics.density
        panelView?.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(cardBg))
            cornerRadius = 16f * dp
            setStroke((1 * dp).toInt(), android.graphics.Color.parseColor(cardBdr))
        }
        titleView?.setTextColor(android.graphics.Color.parseColor(textMain))

        dialog.show()
    }

    // Feeds the Count mode (stacked bar) of the "Complete Vs Pending" chart with
    // all 3 categories (Call, Site verification, Site Visit), using the real
    // counts fetched via requestDashboardCountDetails (Reqmode 17, Submode
    // "2"/"3"/"4") - the same endpoint DashBoardDetailsSingleActivity already
    // shows correct counts with - split via splitTotalPending().
    private fun updateCombinedChartCount() {
        val debugLine =
            "COUNT raw: call=$callSummaryCountDetails | siteVisit=$siteVisitCountDetails | verification=$verificationCountDetails\n" +
                "COUNT parsed: call(p=${callCategoryCounts.pending},c=${callCategoryCounts.completed}) " +
                "siteVisit(p=${siteVisitCategoryCounts.pending},c=${siteVisitCategoryCounts.completed}) " +
                "verification(p=${verificationCategoryCounts.pending},c=${verificationCategoryCounts.completed})"
        Log.e(TAG, "CompleteVsPending $debugLine")
        if (!isChartPercentageMode) {
            tvChartDebug?.text = debugLine
        }
        chartCompleteVsPending?.setCountCategories(
            listOf(
                CategoryBarChartView.CategoryData("Call", callCategoryCounts.completed, callCategoryCounts.pending),
                CategoryBarChartView.CategoryData("Site verification", verificationCategoryCounts.completed, verificationCategoryCounts.pending),
                CategoryBarChartView.CategoryData("Site Visit", siteVisitCategoryCounts.completed, siteVisitCategoryCounts.pending)
            )
        )
    }

    // Feeds the Percentage mode (horizontal bar) of the "Complete Vs Pending"
    // chart from the DashBoardMainData API (Reqmode 18 / requestDashboardDetails)
    // - the same endpoint and same splitDashboardDetails() classifier already
    // used for the To Do List header's Complete/Pending split (Submode "1"),
    // just applied here to Submodes "2"/"3"/"4".
    private fun updateCombinedChartPercentage() {
        val call = splitDashboardDetails(callSummaryDetails)
        val verification = splitDashboardDetails(verificationDetails)
        val siteVisit = splitDashboardDetails(siteVisitDetails)
        val debugLine =
            "PERCENT raw: call=$callSummaryDetails | siteVisit=$siteVisitDetails | verification=$verificationDetails\n" +
                "PERCENT parsed: call(p=${call.pending},c=${call.completed}) " +
                "siteVisit(p=${siteVisit.pending},c=${siteVisit.completed}) " +
                "verification(p=${verification.pending},c=${verification.completed})"
        Log.e(TAG, "CompleteVsPending $debugLine")
        if (isChartPercentageMode) {
            tvChartDebug?.text = debugLine
        }
        chartCompleteVsPending?.setPercentCategories(
            listOf(
                CategoryBarChartView.CategoryData("Call", call.completed, call.pending),
                CategoryBarChartView.CategoryData("Site verification", verification.completed, verification.pending),
                CategoryBarChartView.CategoryData("Site Visit", siteVisit.completed, siteVisit.pending)
            )
        )
    }

    // Toggles the combined chart between its Count (stacked bar) and Percentage
    // (horizontal bar) views, restyling the pill toggle to show which is active.
    private fun setChartToggleMode(isPercentage: Boolean) {
        isChartPercentageMode = isPercentage
        chartCompleteVsPending?.setMode(isPercentage)
        // Refresh the debug line for whichever mode is now active, from
        // whatever data has already arrived (no new network call needed).
        if (isPercentage) updateCombinedChartPercentage() else updateCombinedChartCount()

        val activeTextColor = Color.parseColor("#FFFFFF")
        val inactiveTextColor = Color.parseColor(
            if (ThemeManager.isDarkMode(this)) "#8FA3BB" else "#7B8794"
        )

        btnChartToggleCount?.setBackgroundResource(if (isPercentage) 0 else R.drawable.bg_tab_pill_active)
        btnChartToggleCount?.setTextColor(if (isPercentage) inactiveTextColor else activeTextColor)

        btnChartTogglePercent?.setBackgroundResource(if (isPercentage) R.drawable.bg_tab_pill_active else 0)
        btnChartTogglePercent?.setTextColor(if (isPercentage) activeTextColor else inactiveTextColor)
    }

    // Drives the single consolidated Completed/Pending bar in the redesigned
    // "To Do List" header card (replaces the old two separate RangeBarViews).
    private fun updateTodoProgressBar(pendingPercent: Double, completedPercent: Double) {
        val completedWeight = completedPercent.toFloat().coerceAtLeast(0.01f)
        val pendingWeight = pendingPercent.toFloat().coerceAtLeast(0.01f)

        (llTodoProgressCompleted?.layoutParams as? LinearLayout.LayoutParams)?.let {
            it.weight = completedWeight
            llTodoProgressCompleted?.layoutParams = it
        }
        (llTodoProgressPending?.layoutParams as? LinearLayout.LayoutParams)?.let {
            it.weight = pendingWeight
            llTodoProgressPending?.layoutParams = it
        }

        tvTodoProgressCompletedPercent?.text = "${completedPercent.toInt()}%"
        tvTodoCompletedLegend?.text = "Completed (${completedPercent.toInt()}%)"
        tvTodoPendingLegend?.text = "Pending (${pendingPercent.toInt()}%)"
    }

    // Fetches the Previous/Current/Future To Do List counts shown on the three
    // pill mini-cards in the header card. Reuses the same "getTodueList" endpoint
    // (Reqmode=1) that TodoListFragment/TodoListCurrent/TodoListNext each call for
    // their own tab, but reads all three arrays out of a single response here.
    private fun getTodoTabCounts() {
        if (!ConnectivityUtils.isConnected(this)) {
            return
        }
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
            val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
            val token1 = TokenSP.getString("Token", null) ?: return
            val strUserIdPref = applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
            val strUserId = strUserIdPref.getString("strUserId", null)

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

            val requestObject1 = JSONObject()
            requestObject1.put("Reqmode", "1")
            requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            requestObject1.put("TransDate", sdf.format(Calendar.getInstance().time))
            requestObject1.put("Token", TokenSP.getString("Token", null))
            requestObject1.put("BankKey", commonCode)
            requestObject1.put("CommonAPIURL", CommonAPIURL)
            requestObject1.put("CommonAPI", CommonAPI)
            requestObject1.put("User_ID", strUserId)
            requestObject1.put("BranchCode", "")

            val apiService = retrofit.create(ApiInterface::class.java!!)
            val body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                requestObject1.toString()
            )
            apiService.getTodueList("perfect_url", token1, body)
                .enqueue(object : retrofit2.Callback<String> {
                    override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                        try {
                            val jObject = JSONObject(response.body())
                            if (jObject.getString("StatusCode") == "0") {
                                val jobjt = jObject.getJSONObject("TodueListDetails")
                                tvTodoPreviousCount?.text =
                                    jobjt.optJSONArray("TodueListPreviousData")?.length()?.toString() ?: "0"
                                tvTodoCurrentCount?.text =
                                    jobjt.optJSONArray("TodueListCurrentAndPendingData")?.length()?.toString() ?: "0"
                                tvTodoFutureCount?.text =
                                    jobjt.optJSONArray("TodueListFutureData")?.length()?.toString() ?: "0"
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "getTodoTabCounts parse error ${e.message}")
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        Log.e(TAG, "getTodoTabCounts failed ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e(TAG, "getTodoTabCounts error ${e.message}")
        }
    }

    private fun requestDashboardSummary(submode: String, onResult: (TaskSummaryCounts) -> Unit) {
        if (!ConnectivityUtils.isConnected(this)) {
            return
        }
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
            val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
            val token1 = TokenSP.getString("Token", null) ?: return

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

            val requestObject1 = JSONObject()
            requestObject1.put("Reqmode", "18")
            requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
            requestObject1.put("Token", TokenSP.getString("Token", null))
            requestObject1.put("BankKey", commonCode)
            requestObject1.put("CommonAPIURL", CommonAPIURL)
            requestObject1.put("CommonAPI", CommonAPI)
            requestObject1.put("Submode", submode)
            Log.e(TAG, "requestDashboardSummary  $submode  $requestObject1")

            val apiService = retrofit.create(ApiInterface::class.java!!)
            val body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                requestObject1.toString()
            )
            apiService.getDashboard("perfect_url", token1, body)
                .enqueue(object : retrofit2.Callback<String> {
                    override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                        onResult(parseTaskSummaryCounts(response.body()))
                    }

                    override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        Log.e(TAG, "requestDashboardSummary failed $submode ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e(TAG, "requestDashboardSummary error $submode ${e.message}")
        }
    }

    private fun requestDashboardDetails(submode: String, onResult: (List<DashboardDetail>) -> Unit) {
        if (!ConnectivityUtils.isConnected(this)) {
            return
        }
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
            val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
            val token1 = TokenSP.getString("Token", null) ?: return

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

            val requestObject1 = JSONObject()
            requestObject1.put("Reqmode", "18")
            requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
            requestObject1.put("Token", TokenSP.getString("Token", null))
            requestObject1.put("BankKey", commonCode)
            requestObject1.put("CommonAPIURL", CommonAPIURL)
            requestObject1.put("CommonAPI", CommonAPI)
            requestObject1.put("Submode", submode)
            Log.e(TAG, "requestDashboardDetails  $submode  $requestObject1")

            val apiService = retrofit.create(ApiInterface::class.java!!)
            val body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                requestObject1.toString()
            )
            apiService.getDashboard("perfect_url", token1, body)
                .enqueue(object : retrofit2.Callback<String> {
                    override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                        Log.e(TAG, "requestDashboardDetails RESPONSE submode=$submode body=${response.body()}")
                        onResult(parseDashboardDetails(response.body()))
                    }

                    override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        Log.e(TAG, "requestDashboardDetails failed $submode ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e(TAG, "requestDashboardDetails error $submode ${e.message}")
        }
    }

    private fun requestDashboardCountDetails(submode: String, onResult: (List<DashboardDetail>) -> Unit) {
        if (!ConnectivityUtils.isConnected(this)) {
            return
        }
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
            val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
            val token1 = TokenSP.getString("Token", null) ?: return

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

            val requestObject1 = JSONObject()
            requestObject1.put("Reqmode", "17")
            requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
            requestObject1.put("Submode", submode)
            requestObject1.put("Token", TokenSP.getString("Token", null))
            requestObject1.put("BankKey", commonCode)
            requestObject1.put("CommonAPIURL", CommonAPIURL)
            requestObject1.put("CommonAPI", CommonAPI)
            Log.e(TAG, "requestDashboardCountDetails  $submode  $requestObject1")

            val apiService = retrofit.create(ApiInterface::class.java!!)
            val body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                requestObject1.toString()
            )
            apiService.getDashBoardCountDetailsView("perfect_url", token1, body)
                .enqueue(object : retrofit2.Callback<String> {
                    override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                        Log.e(TAG, "requestDashboardCountDetails RESPONSE submode=$submode body=${response.body()}")
                        onResult(parseDashboardCountDetails(response.body()))
                    }

                    override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        Log.e(TAG, "requestDashboardCountDetails failed $submode ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e(TAG, "requestDashboardCountDetails error $submode ${e.message}")
        }
    }

    private fun parseTaskSummaryCounts(responseBody: String?): TaskSummaryCounts {
        return try {
            splitDashboardDetails(parseDashboardDetails(responseBody))
        } catch (e: Exception) {
            Log.e(TAG, "parseTaskSummaryCounts error ${e.message}")
            TaskSummaryCounts(0.0, 0.0)
        }
    }

    private fun parseDashboardDetails(responseBody: String?): List<DashboardDetail> {
        val result = ArrayList<DashboardDetail>()
        try {
            val jObject = JSONObject(responseBody ?: "")
            if (jObject.optString("StatusCode") != "0") {
                return result
            }
            val jobjt = jObject.getJSONObject("DashBoardMainData")
            val data = jobjt.getJSONArray("DashBoardPercData")
            if (data.length() == 0) {
                return result
            }
            val detailsValue = data.getJSONObject(0).opt("Details")
            val details = when (detailsValue) {
                is JSONArray -> detailsValue
                is String -> JSONArray(detailsValue)
                else -> JSONArray()
            }
            for (x in 0 until details.length()) {
                val item = details.getJSONObject(x)
                result.add(
                    DashboardDetail(
                        item.optString("Key", "Call"),
                        item.optDouble("Value", 0.0)
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "parseDashboardDetails error ${e.message}")
        }
        return result
    }

    private fun parseDashboardCountDetails(responseBody: String?): List<DashboardDetail> {
        val result = ArrayList<DashboardDetail>()
        try {
            val jObject = JSONObject(responseBody ?: "")
            if (jObject.optString("StatusCode") != "0") {
                return result
            }
            val jobjt = jObject.getJSONObject("DashBoardDetailsView")
            val data = jobjt.getJSONArray("DashBoardCountData")
            if (data.length() == 0) {
                return result
            }
            val detailsValue = data.getJSONObject(0).opt("Details")
            val details = when (detailsValue) {
                is JSONArray -> detailsValue
                is String -> JSONArray(detailsValue)
                else -> JSONArray()
            }
            for (x in 0 until details.length()) {
                val item = details.getJSONObject(x)
                result.add(
                    DashboardDetail(
                        item.optString("Key", "Details"),
                        item.optDouble("Value", 0.0)
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "parseDashboardCountDetails error ${e.message}")
        }
        return result
    }

    private fun showHomeGraphDetailsPopup(
        title: String,
        mode: String,
        details: List<DashboardDetail>,
        shouldFetch: Boolean = true
    ) {
        if (details.isEmpty() && shouldFetch && ConnectivityUtils.isConnected(this)) {
            requestDashboardCountDetails(mode) { freshDetails ->
                setCachedDashboardCountDetails(mode, freshDetails)
                showHomeGraphDetailsPopup(title, mode, freshDetails, false)
            }
            return
        }

        val isDark = ThemeManager.isDarkMode(this)

        // ── Theme palette ──────────────────────────────────────────────────
        val cardBg       = if (isDark) "#142233" else "#FFFFFF"
        val textMain     = if (isDark) "#FFFFFF" else "#000000"
        val textMuted    = if (isDark) "#6B84A0" else "#7B8794"
        val closeBtnBg   = if (isDark) "#1E3450" else "#ECECF0"
        val dividerClr   = if (isDark) "#1E3450" else "#E3E4EA"

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val rows = details.ifEmpty {
            listOf(DashboardDetail("No data", 0.0))
        }
        val total = getDashboardDetailsTotal(rows).coerceAtLeast(0.0)
        val counts = splitDashboardDetails(rows)
        val completed = counts.completed.coerceAtLeast(0.0)
        val pending = (total - completed).coerceAtLeast(counts.pending.coerceAtLeast(0.0))
        val completedPercent = if (total > 0) completed / total else 0.0
        val pendingPercent = if (total > 0) pending / total else 0.0

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(22), dp(22), dp(20), dp(22))
        root.background = createRoundedDrawable(Color.parseColor(cardBg), dp(12).toFloat())

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL

        val titleView = TextView(this)
        titleView.text = title
        titleView.setTextColor(Color.parseColor(textMain))
        titleView.textSize = 20f
        titleView.setTypeface(null, Typeface.BOLD)
        header.addView(
            titleView,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        val closeButton = TextView(this)
        closeButton.text = "×"
        closeButton.gravity = Gravity.CENTER
        closeButton.background = createRoundedDrawable(Color.parseColor(closeBtnBg), dp(14).toFloat())
        closeButton.setTextColor(Color.parseColor(textMain))
        closeButton.textSize = 14f
        closeButton.setTypeface(null, Typeface.BOLD)
        closeButton.setOnClickListener { dialog.dismiss() }
        header.addView(closeButton, LinearLayout.LayoutParams(dp(28), dp(28)))
        root.addView(header)

        val totalLabel = TextView(this)
        totalLabel.text = "Total"
        totalLabel.setTextColor(Color.parseColor(textMuted))
        totalLabel.textSize = 14f
        totalLabel.setTypeface(null, Typeface.BOLD)
        val totalLabelParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        totalLabelParams.topMargin = dp(8)
        root.addView(totalLabel, totalLabelParams)

        val totalValue = TextView(this)
        totalValue.text = formatGraphDetailValue(total)
        totalValue.setTextColor(Color.parseColor(textMain))
        totalValue.textSize = 34f
        totalValue.setTypeface(null, Typeface.BOLD)
        root.addView(totalValue)

        val summaryRow = LinearLayout(this)
        summaryRow.orientation = LinearLayout.HORIZONTAL
        summaryRow.gravity = Gravity.CENTER_VERTICAL
        val summaryParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        summaryParams.topMargin = dp(18)

        summaryRow.addView(
            createGraphSummaryColumn(
                "Completed",
                completed,
                completedPercent,
                Color.parseColor("#19C765"),
                "C",
                isDark
            ),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        val divider = View(this)
        divider.setBackgroundColor(Color.parseColor(dividerClr))
        val dividerParams = LinearLayout.LayoutParams(dp(1), dp(86))
        dividerParams.leftMargin = dp(18)
        dividerParams.rightMargin = dp(18)
        summaryRow.addView(divider, dividerParams)

        summaryRow.addView(
            createGraphSummaryColumn(
                "Pending",
                pending,
                pendingPercent,
                Color.parseColor("#FF9F00"),
                "!",
                isDark
            ),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        root.addView(summaryRow, summaryParams)

        dialog.setContentView(root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun createGraphSummaryColumn(
        label: String,
        value: Double,
        progress: Double,
        accentColor: Int,
        iconText: String,
        isDark: Boolean = false
    ): View {
        val textMain  = if (isDark) "#FFFFFF" else "#000000"
        val textMuted = if (isDark) "#6B84A0" else "#7B8794"

        val column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL

        val labelRow = LinearLayout(this)
        labelRow.orientation = LinearLayout.HORIZONTAL
        labelRow.gravity = Gravity.CENTER_VERTICAL

        val icon = TextView(this)
        icon.text = iconText
        icon.gravity = Gravity.CENTER
        icon.background = createRoundedDrawable(accentColor, dp(10).toFloat())
        icon.setTextColor(Color.WHITE)
        icon.textSize = 12f
        icon.setTypeface(null, Typeface.BOLD)
        val iconParams = LinearLayout.LayoutParams(dp(20), dp(20))
        labelRow.addView(icon, iconParams)

        val labelView = TextView(this)
        labelView.text = label
        labelView.setTextColor(Color.parseColor(textMuted))
        labelView.textSize = 14f
        labelView.setTypeface(null, Typeface.BOLD)
        val labelParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        labelParams.leftMargin = dp(6)
        labelRow.addView(labelView, labelParams)
        column.addView(labelRow)

        val valueView = TextView(this)
        valueView.text = formatGraphDetailValue(value)
        valueView.setTextColor(Color.parseColor(textMain))
        valueView.textSize = 30f
        valueView.setTypeface(null, Typeface.BOLD)
        val valueParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        valueParams.topMargin = dp(4)
        column.addView(valueView, valueParams)

        val progressTrack = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progressTrack.max = 100
        progressTrack.progress = (progress * 100).toInt().coerceIn(0, 100)
        progressTrack.progressDrawable = createProgressDrawable(accentColor, isDark)
        val progressParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(8)
        )
        progressParams.topMargin = dp(4)
        column.addView(progressTrack, progressParams)

        return column
    }

    private fun createRoundedDrawable(color: Int, radius: Float): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.setColor(color)
        drawable.cornerRadius = radius
        return drawable
    }

    private fun createProgressDrawable(progressColor: Int, isDark: Boolean = false): android.graphics.drawable.Drawable {
        val trackColor = if (isDark) "#1E3450" else "#E2E3EA"
        val background = createRoundedDrawable(Color.parseColor(trackColor), dp(4).toFloat())
        val progress = createRoundedDrawable(progressColor, dp(4).toFloat())
        val clippedProgress = android.graphics.drawable.ClipDrawable(
            progress,
            Gravity.LEFT,
            android.graphics.drawable.ClipDrawable.HORIZONTAL
        )
        val layers = arrayOf<android.graphics.drawable.Drawable>(background, clippedProgress)
        val layerDrawable = android.graphics.drawable.LayerDrawable(layers)
        layerDrawable.setId(0, android.R.id.background)
        layerDrawable.setId(1, android.R.id.progress)
        return layerDrawable
    }

    private fun getDashboardDetailsTotal(details: List<DashboardDetail>): Double {
        var total = 0.0
        details.forEach { item ->
            total += item.value
        }
        return total
    }

    private fun createGraphDetailRow(label: String, value: String, isDark: Boolean = false): View {
        val textMain  = if (isDark) Color.parseColor("#FFFFFF") else ContextCompat.getColor(this, R.color.home_text)
        val textMuted = if (isDark) Color.parseColor("#6B84A0") else ContextCompat.getColor(this, R.color.home_text_muted)

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(10), 0, dp(10))

        val labelView = TextView(this)
        labelView.text = label.ifEmpty { "Details" }
        labelView.setTextColor(textMuted)
        labelView.textSize = 14f
        row.addView(
            labelView,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        val valueView = TextView(this)
        valueView.text = value
        valueView.gravity = Gravity.RIGHT
        valueView.setTextColor(textMain)
        valueView.textSize = 18f
        valueView.setTypeface(null, android.graphics.Typeface.BOLD)
        row.addView(valueView, LinearLayout.LayoutParams(dp(86), ViewGroup.LayoutParams.WRAP_CONTENT))
        return row
    }

    private fun setCachedDashboardCountDetails(mode: String, details: List<DashboardDetail>) {
        when (mode) {
            "1" -> taskSummaryCountDetails = details
            "2" -> callSummaryCountDetails = details
            "3" -> siteVisitCountDetails = details
            "4" -> verificationCountDetails = details
        }
    }

    private fun formatGraphDetailValue(value: Double): String {
        return DecimalFormat("########.##").format(value)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun splitDashboardDetails(details: List<DashboardDetail>): TaskSummaryCounts {
        if (details.isEmpty()) {
            return TaskSummaryCounts(0.0, 0.0)
        }
        var pending = 0.0
        var completed = 0.0
        val unclassified = ArrayList<DashboardDetail>()

        for (item in details) {
            when {
                isPendingDashboardKey(item.key) -> pending += item.value
                isCompletedDashboardKey(item.key) -> completed += item.value
                else -> unclassified.add(item)
            }
        }

        if (pending == 0.0 && completed == 0.0 && details.size >= 2) {
            return TaskSummaryCounts(details[0].value, details[1].value)
        }
        for (item in unclassified) {
            pending += item.value
        }
        return TaskSummaryCounts(pending.coerceAtLeast(0.0), completed.coerceAtLeast(0.0))
    }

    private fun isPendingDashboardKey(value: String): Boolean {
        val key = value.toLowerCase(Locale.getDefault())
        return key.contains("pending") ||
            key.contains("to do") ||
            key.contains("todo") ||
            key.contains("not ") ||
            key.contains("no ") ||
            key.contains("remaining") ||
            key.contains("balance") ||
            key.contains("assigned")
    }

    private fun isCompletedDashboardKey(value: String): Boolean {
        val key = value.toLowerCase(Locale.getDefault())
        return key.contains("completed") ||
            key.contains("complete") ||
            key.contains("done") ||
            key.contains("closed") ||
            key.contains("attended") ||
            key.contains("called") ||
            key.contains("contacted") ||
            key.contains("connected") ||
            key.contains("visited") ||
            key.contains("verified")
    }

    private fun getCompletionLabel(assigned: Int, completed: Int, suffix: String): String {
        return "${getCompletionPercentage(assigned, completed)}% $suffix"
    }

    private fun getCompletionPercentage(assigned: Int, completed: Int): Int {
        return if (assigned > 0) {
            ((completed.toDouble() * 100) / assigned.toDouble()).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }

    private fun getCompletionPercentageDecimal(assigned: Double, completed: Double): Double {
        return if (assigned > 0) {
            ((completed * 100) / assigned).coerceIn(0.0, 100.0)
        } else {
            0.0
        }
    }

    private fun formatTwoDigitValue(value: Number): String {
        return String.format(Locale.US, "%.2f", value.toDouble())
    }

    private fun formatPercentValue(value: Number): String {
        return "${formatTwoDigitValue(value)}%"
    }

    private fun isZeroFormattedValue(value: String?): Boolean {
        return value?.replace("%", "")?.trim()?.toDoubleOrNull() == 0.0
    }

    private fun getCountValue(value: String?): Int {
        return value?.trim()?.toDoubleOrNull()?.toInt() ?: 0
    }

    private fun getBankdetails() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                /*  progressDialog = ProgressDialog(this@HomeActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()*/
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
                            try {
                                // progressDialog!!.dismiss()
                                Log.e(TAG, "Responsebank   1580  " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("BankDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    Log.v("sdfsdfsdfds", "in1")
                                    txtv_bnkname!!.text = jobjt.getString("BraBankTitle")
                                    var summaryDefaulters = 0
                                    var summaryDemand = 0
                                    var summaryTodo = 0
                                    var summarySiteVisit = 0

                                    if (jobjt.getString("DefaultersListCount").length > 0) {
                                        val defaultersCount = jobjt.getString("DefaultersListCount")
                                        summaryDefaulters = getCountValue(defaultersCount)
                                        tvdefaulterslistcount?.visibility = VISIBLE
                                        tvdefaulterslistcount?.text = defaultersCount
                                        tvfooterdefaulterscount?.visibility = VISIBLE
                                        tvfooterdefaulterscount?.text = defaultersCount
                                        tvHomeDashDefaulters?.text = defaultersCount
                                    } else {
                                        tvdefaulterslistcount?.visibility = INVISIBLE
                                        tvfooterdefaulterscount?.visibility = GONE
                                        tvHomeDashDefaulters?.text = "0"
                                    }
                                    Log.v("sdfsdfsdfds", "in2")
                                    if (jobjt.getString("DemandListCount").length > 0) {
                                        val demandCount = jobjt.getString("DemandListCount")
                                        summaryDemand = getCountValue(demandCount)
                                        tvdemandncount?.visibility = VISIBLE
                                        tvdemandncount?.text = demandCount
                                        tvfooterdemandcount?.visibility = VISIBLE
                                        tvfooterdemandcount?.text = demandCount
                                        tvHomeDashDemand?.text = demandCount
                                    } else {
                                        tvdemandncount?.visibility = INVISIBLE
                                        tvfooterdemandcount?.visibility = GONE
                                        tvHomeDashDemand?.text = "0"
                                    }
                                    Log.v("sdfsdfsdfds", "in3")
                                    if (jobjt.getString("TodoListCount").length > 0) {
                                        summaryTodo = getCountValue(jobjt.getString("TodoListCount"))
                                        tvtodolistcount!!.visibility = INVISIBLE
                                        tvtodolistcount!!.setText(jobjt.getString("TodoListCount"))
                                        tvHomeDashTodo?.text = jobjt.getString("TodoListCount")
                                    } else {
                                        tvtodolistcount!!.visibility = INVISIBLE
                                        tvHomeDashTodo?.text = "0"
                                    }
                                    Log.v("sdfsdfsdfds", "in4")
                                    if (jobjt.getString("SiteVisitCout").length > 0) {
                                        val siteVisitCount = jobjt.getString("SiteVisitCout")
                                        summarySiteVisit = getCountValue(siteVisitCount)
                                        tvsiteverificationcount?.visibility = VISIBLE
                                        tvsiteverificationcount?.text = siteVisitCount
                                        tvHomeDashSiteVisit?.text = siteVisitCount
                                        // Footer loan apply badge uses the same count as the Loan Application tile
                                        tvfooterloancount?.visibility = VISIBLE
                                        tvfooterloancount?.text = siteVisitCount
                                    } else {
                                        tvsiteverificationcount?.visibility = INVISIBLE
                                        tvHomeDashSiteVisit?.text = "0"
                                        tvfooterloancount?.visibility = GONE
                                    }
//                                    if(jobjt.getString("ReportCount").length>0){
//                                        tvreportcount!!.visibility = VISIBLE
//                                        tvreportcount!!.setText(jobjt.getString("ReportCount"))
//                                    }else{
//                                        tvreportcount!!.visibility = INVISIBLE
//                                    }

                                    var img = "/"+jobjt.getString("BankLogo")
//                                    var first = ""
//                                    var second = ""
//                                    try {
//
//                                        Log.v("sdfsdfsdfds", "img " + img)
//                                        val tokens = StringTokenizer(img, "\\")
//                                        Log.v("sdfsdfsdfds", "tokens " + tokens)
//                                        first = "/" + tokens.nextToken()
//                                        Log.v("sdfsdfsdfds", "first " + first)
//                                        second =  "/" + tokens.nextToken()
//                                        Log.v("sdfsdfsdfds", "second " + second)
//                                        Log.e(TAG, "image  1591   " + img)
//                                    } catch (e: Exception) {
//
//                                    }
                                    try {

                                        val CommonAPIpref: SharedPreferences =
                                            applicationContext.getApplicationContext()
                                                .getSharedPreferences(Config.SHARED_PREF32, 0)
                                        val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                                        Log.v("sdfsdfsdfds", "CommonAPI " + CommonAPI)
                                        if (CommonAPI.equals("true")) {
                                            val CommonAPIURLpref: SharedPreferences =
                                                applicationContext.getApplicationContext()
                                                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                                            val CommonAPIURL =
                                                CommonAPIURLpref.getString("CommonAPIURL", null)
                                            var imgpath =
                                                CommonAPIURL + img
                                            Log.v("sdfsdfsdfds", "imagepath " + imgpath)
                                            PicassoTrustAll.getInstance(this@HomeActivity)!!
                                                .load(imgpath).error(android.R.color.transparent)
                                                .into(imgv_bnkicon!!)
                                        } else {
                                            var imgpath =
                                                Config.IMAGE_URL + img
                                            Log.v("sdfsdfsdfds", "imagepath " + imgpath)
                                            PicassoTrustAll.getInstance(this@HomeActivity)!!
                                                .load(imgpath).error(android.R.color.transparent)
                                                .into(imgv_bnkicon!!)
                                            //  PicassoTrustAll.getInstance(this@HomeActivity)!!.load(imgpath).into(imgv_bnkicon!!)
                                            //  Picasso.with(this@HomeActivity).load(imgpath).into(imgv_bnkicon)
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }

                                    /* tvaddress.text =jobjt.getString("Address")
                                     tvemail.text = jobjt.getString("Emailid")
                                     tvPhone.text = jobjt.getString("LandPhone") +", "+jobjt.getString("BraMobile")
                                     tvWrkinghrs.text = "Working Hours : "+jobjt.getString("StartTime")+"-"+jobjt.getString("EndTime")*/

                                } else if (jObject.getString("StatusCode") == "1") {
                                    //  progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@HomeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@HomeActivity)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
                            } catch (e: Exception) {
                                Log.v("sdfsdfsdfds", "Exception e " + e)
                            }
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

    override fun onResume() {
        super.onResume()
        Log.d(TAG,"000222000003     "+PreferenceHelper.getString(Config.SHARED_PREF37))
        val pendingReference = PreferenceHelper.getString(Config.SHARED_PREF37)

        pendingReference?.let { value ->
            Log.d(TAG,"SHOWING DIALOG value = $value")
            Log.d(TAG,"000222000002     "+PreferenceHelper.getString(Config.SHARED_PREF37))
            showQRCodeDialog(value)
//            showReferenceNumber(value)
            Log.d(TAG,"000222000001     "+PreferenceHelper.getString(Config.SHARED_PREF37))
            PreferenceHelper.remove(Config.SHARED_PREF37)
        }
    }

    override fun onPause() {
        super.onPause()
        PreferenceHelper.remove(Config.SHARED_PREF37)
        qrDialog?.dismiss()
        Log.d(TAG, "Data cleared in onPause()")
    }

    override fun onStop() {
        super.onStop()
        PreferenceHelper.remove(Config.SHARED_PREF37)
        Log.d(TAG, "Data cleared in onStop()")
    }



}
