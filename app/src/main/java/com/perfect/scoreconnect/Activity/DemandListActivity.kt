package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.DemandListAdapter
import com.perfect.scoreconnect.Adapter.ModuleListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.DemandListModel
import com.perfect.scoreconnect.Model.ModuleModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_demandlist.imFilter
import kotlinx.android.synthetic.main.activity_demandlist.imSort
import kotlinx.android.synthetic.main.activity_demandlist.imgSearch
import kotlinx.android.synthetic.main.activity_demandlist.tvTitle
import kotlinx.android.synthetic.main.activity_demandlist.tv_demandmodules
import kotlinx.android.synthetic.main.activity_filter.edt_txt_module
import kotlinx.android.synthetic.main.activity_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_loan_listing.imback
import kotlinx.android.synthetic.main.activity_loan_listing.rvOverduelist
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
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
import java.util.Calendar
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class DemandListActivity: BaseActivity(), View.OnClickListener {

    private var branchCode:String?=""
    val TAG : String ="DemandListActivity";
    private var progressDialog: ProgressDialog? = null
    private var progressDialogm: ProgressDialog? = null
    private var transDate: String? = null
    private var DemandArrayList: ArrayList<DemandListModel> = ArrayList()
    var adapter: DemandListAdapter? = null

    private var modulejarray: JSONArray? = null
    private var strModule:String?=""
    private var strSubModule:String?=""
    private var strMobNo:String?=""

    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var strDemandDate:String?=""
    private var strMinAmnt:String?=""
    private var strMaxAmnt:String?=""

    private var list_view: ListView?=null
    private var etxtsearch:EditText? =null

    private var array_sort2 =ArrayList<ModuleModel>()
    private var searchNamesArrayList2 = ArrayList<ModuleModel>()
    private var sadapter2: ModuleListAdapter? = null

    private var strCriteria:String?="1"
    private var strMode:String?=""
    private var strCustName:String?=""



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_demandlist)
        applyColorTheme()
        setRegViews()
        getModuleList()
        getDemandList(strMobNo!!,strSubModule,strDemandDate)
    }

    private fun applyColorTheme() {
        val tm = com.perfect.scoreconnect.Helper.ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density

        val isDark = c.isDark
        val screenBg     = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg    = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr   = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg        = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr       = if (isDark) "#2A4060" else "#DDE4EE"
        val cardBg       = if (isDark) "#142233" else "#FFFFFF"
        val filterPanelBg = if (isDark) "#1A2E45" else "#EBF0F7"
        val inputBg      = if (isDark) "#1A2E45" else "#EBF0F7"
        val inputText    = if (isDark) "#FFFFFF" else "#1F2933"
        val inputHint    = if (isDark) "#6B84A0" else "#7B8794"
        val searchBtnBg  = if (isDark) "#1B4070" else "#145C8A"
        val badgeBg      = if (isDark) "#1B4070" else "#145C8A"

        // Root background
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(android.graphics.Color.parseColor(screenBg))

        // Toolbar
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        (findViewById<android.view.View?>(R.id.header) as? android.widget.LinearLayout)
            ?.background = toolbarShape

        // Toolbar icon buttons — background + tint
        val iconTint = if (isDark) android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null
        listOf(R.id.imback, R.id.imSort, R.id.imFilter, R.id.imHome).forEach { id ->
            val v = findViewById<android.view.View?>(id)
            val btnShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(android.graphics.Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
            }
            v?.background = btnShape
            (v as? android.widget.ImageView)?.imageTintList = iconTint
        }

        // Toolbar title
        (findViewById<android.view.View?>(R.id.tvScreenTitle) as? android.widget.TextView)
            ?.setTextColor(android.graphics.Color.parseColor(inputText))

        // Count badge
        val badgeShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(android.graphics.Color.parseColor(badgeBg))
        }
        (findViewById<android.view.View?>(R.id.tvTitle) as? android.widget.TextView)?.apply {
            background = badgeShape
            setTextColor(android.graphics.Color.WHITE)
        }

        // Module selector card background
        val moduleCard = (findViewById<android.view.View?>(R.id.tv_demandmodules))?.parent?.parent
        if (moduleCard is androidx.cardview.widget.CardView) {
            moduleCard.setCardBackgroundColor(android.graphics.Color.parseColor(cardBg))
        }

        // Module dropdown input
        (findViewById<android.view.View?>(R.id.tv_demandmodules) as? android.widget.EditText)?.apply {
            val inputShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(android.graphics.Color.parseColor(inputBg))
            }
            background = inputShape
            setTextColor(android.graphics.Color.parseColor(inputText))
            setHintTextColor(android.graphics.Color.parseColor(inputHint))
        }

        // Search button
        (findViewById<android.view.View?>(R.id.imgSearch))?.apply {
            val searchShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 6f * dp
                setColor(android.graphics.Color.parseColor(searchBtnBg))
            }
            background = searchShape
        }
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imFilter.setOnClickListener(this)
        imSort.setOnClickListener(this)
        tv_demandmodules.setOnClickListener(this)
        tv_demandmodules.keyListener=null
        imgSearch.setOnClickListener(this)
        tvTitle!!.text= "0"
        val CustBranchCode = applicationContext.getSharedPreferences(Config.SHARED_PREF17, 0)
        branchCode = CustBranchCode.getString("BranchCode", null)
    }

    private fun getDemandList(strMobiles : String, strSubModules: String?, strDemandDates: String?) {
        rvOverduelist!!.setAdapter(null);
        DemandArrayList.clear()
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
                progressDialog = ProgressDialog(this@DemandListActivity, R.style.Progress)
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


                       // requestObject1.put("Reqmode", "1")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("TransDate",transDate)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Mobile",  strMobiles)
                        requestObject1.put("SubModule",  strSubModules)
//                        requestObject1.put("MinAmount",  strMinAmnts)
//                        requestObject1.put("MaxAmount",  strMaxAmnts)
//                        requestObject1.put("DemandDate",  strDemandDates)
                        requestObject1.put("Mode",  strMode)
                        requestObject1.put("criteria",  strCriteria)
                        requestObject1.put("CustomerName",  strCustName)


                        Log.e(TAG,"requestObject123   156    "+requestObject1)

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    Log.e(TAG,"requestObject callstatus   "+requestObject1)

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDemandList("perfect_url",token1,body)
                    Log.e(TAG,""+body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("SuspiciousIndentation")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            Log.e(TAG,"requestObject1   "+response.body())
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                ///jObject

                                Log.e(TAG,"requestObject111111   "+response.body())
                                if (jObject.getString("StatusCode") == "0") {

                                    var jobj = jObject.getJSONObject("DemandListDetails")
                                    var jsonArray = jobj.getJSONArray("DemandList")
                                    tvTitle!!.text= "0"
//                                    tvTitle!!.text= ""+jsonArray.length().toString()+""

                                    if (jsonArray.length() != 0) {
                                        tvTitle!!.text= "0"
                                        tvTitle!!.text= ""+jsonArray.length().toString()+""
                                        for (i in 0 until jsonArray.length()) {
                                            val jsonObject = jsonArray.getJSONObject(i)
                                           Log.e(TAG,"PendingInstalments  "+i+"   "+ jsonObject.getString("PendingInstalments"))
                                            DemandArrayList.add(
                                                DemandListModel(
                                                    jsonObject.getString("SubModule"),
                                                    jsonObject.getString("Fk_AccountNo"),
                                                    jsonObject.getString("ID_Customer"),
                                                    jsonObject.getString("AccountNo"),
                                                    jsonObject.getString("Custname"),
                                                    jsonObject.getString("TotalDueAmount"),
                                                    jsonObject.getString("Status"),
                                                    jsonObject.getString("CallStatus"),
                                                    jsonObject.getString("LastCallDays"),
                                                    jsonObject.getString("LastSiteVisitDate"),
                                                    jsonObject.getString("PendingInstalments"),
                                                    jsonObject.getString("SiteVisitRequest"),
                                                    jsonObject.getString("DemandDate"),
                                                    jsonObject.getString("DemandAmount"),
                                                    jsonObject.getString("MemberNumber")
                                                ) )
                                        }
                                    adapter = DemandListAdapter(this@DemandListActivity, DemandArrayList, com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@DemandListActivity))
                                        rvOverduelist!!.setHasFixedSize(true)
                                        // rvOverduelist!!.addItemDecoration(DividerItemDecoration(this@LoanApplicationActivity))

                                        rvOverduelist!!.setLayoutManager(LinearLayoutManager(this@DemandListActivity))
                                        rvOverduelist!!.setAdapter(adapter);





                                    } else {
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity)
                                        //set title for alert dialog
                                        //set message for alert dialog
                                        builder.setMessage("Some Error has occured ")
                                        builder.setIcon(android.R.drawable.ic_dialog_alert)

                                        //performing positive action
                                        builder.setPositiveButton("Ok") { dialogInterface, which ->
                                            //   Toast.makeText(applicationContext,"clicked yes",Toast.LENGTH_LONG).show()
                                        }
                                        val alertDialog: AlertDialog = builder.create()
                                        // Set other dialog properties
                                        alertDialog.setCancelable(false)
                                        alertDialog.show()
                                    }
                                }

                                else if(jObject.getString("StatusCode") == "1") {
                                    /*  progressDialog!!.dismiss()


                                      val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanApplicationActivity, R.style.MyDialogTheme)
                                      dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                          .setCancelable(false)
                                          .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                  dialog, id -> dialog.dismiss()
                                              dologoutchanges()
                                              startActivity(Intent(this@LoanApplicationActivity, LoginActivity::class.java))

                                          })
                                      val alert = dialogBuilder.create()
                                      alert.show()
                                      val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                      pbutton.setTextColor(Color.RED)*/
                                }
                                else if(jObject.getString("StatusCode") == "-3") {
                                    tvTitle!!.text= "0"
                                      progressDialog!!.dismiss()
                                    var jobject = jObject.getJSONObject("DemandListDetails")
                                     val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity, R.style.MyDialogTheme)
                                     dialogBuilder.setMessage(""+jobject.get("ResponseMessage"))
                                         .setCancelable(false)
                                         .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                 dialog, id -> dialog.dismiss()
                                         })
                                     val alert = dialogBuilder.create()
                                     alert.show()
                                     val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                     pbutton.setTextColor(Color.RED)
//                                    progressDialog!!.dismiss()
//                                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
//                                        "No data Found ", Snackbar.LENGTH_SHORT
//                                    )
//                                    mySnackbar.show()
                                }
                                else {
                                    tvTitle!!.text= "0"
                                    var jobj = jObject.getJSONObject("DemandListDetails")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("ResponseMessage"))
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

    private fun getModuleList(){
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
                progressDialogm = ProgressDialog(this@DemandListActivity, R.style.Progress)
                progressDialogm!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogm!!.setCancelable(false)
                progressDialogm!!.setIndeterminate(true)
                progressDialogm!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogm!!.show()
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

                    val sharedPref: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "9")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        val strUserId =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("BranchCode", branchCode)
                        requestObject1.put("IsDemandCount", "1")


                        Log.e(TAG,"requestObject1 Module list == ="+requestObject1)


                    } catch (e: Exception) {
                        progressDialogm!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getModuleDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            Log.e(TAG,"MODULE  "+response.body())
                            try {
                                progressDialogm!!.dismiss()
                                val jObject = JSONObject(response.body())

                                val jobj = jObject.getJSONObject("ModuleDetails")

                                if (jObject.getInt("StatusCode").equals(0)){
                                    if (jobj.getString("ModuleDetailsList") == "null") {
                                        edt_txt_module.setOnClickListener(this@DemandListActivity)
                                    }
                                    else {
                                        modulejarray = jobj.getJSONArray("ModuleDetailsList")
                                        if(modulejarray!!.length()==1) {
                                            for (k in 0 until modulejarray!!.length()) {
                                                val jsonObject = modulejarray!!.getJSONObject(k)
                                              //  edt_txt_module.setText(jsonObject.getString("Name"))
//                                                strModule = jsonObject.getString("Name")
//                                                strSubModule = jsonObject.getString("SubModule")
                                               // setData( jsonObject.getString("SubModule"))

                                            }
                                        }else{
                                            edt_txt_module.setOnClickListener(this@DemandListActivity)
                                        }


                                    }

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialogm!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
//                                            dologoutchanges()
                                            startActivity(Intent(this@DemandListActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    /*val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)*/
                                    edt_txt_module.setOnClickListener(this@DemandListActivity)
                                }


                            } catch (e: Exception) {
                                progressDialogm!!.dismiss()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialogm!!.dismiss()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialogm!!.dismiss()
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

    override fun onClick(v: View) {
        when(v.id){

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
            R.id.imFilter->{
               //Popup
                FilterData()
            }
            R.id.imSort->{
                SortData()
            }
            R.id.tv_demandmodules->{
                FilterModule()
            }
            R.id.imgSearch->{
                getDemandList(strMobNo!!,strSubModule!!,strDemandDate)
            }
        }
    }

    private fun FilterModule() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity)
            val inflater1 =
                this@DemandListActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.searchmodule_popup, null)
            list_view = layout.findViewById(R.id.list_view)

            /*  val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
              tv_popuptitle.setText("Choose Area")*/
            builder.setView(layout)
            val alertDialog1 = builder.create()
            //   getMdulesList(alertDialog,modulejarray)

            array_sort2 = java.util.ArrayList<ModuleModel>()
            array_sort2 = ArrayList<ModuleModel>()
            searchNamesArrayList2 = ArrayList<ModuleModel>()
            for (k in 0 until modulejarray!!.length()) {
                val jsonObject = modulejarray!!.getJSONObject(k)

                searchNamesArrayList2.add(
                    ModuleModel(
                        jsonObject.getString("SubModule"),
                        jsonObject.getString("Name"),
                        jsonObject.getString("ModuleWiseItemCount")
                    )
                )
                array_sort2.add(
                    ModuleModel(
                        jsonObject.getString("SubModule"),
                        jsonObject.getString("Name"),
                        jsonObject.getString("ModuleWiseItemCount")
                    )
                )
            }
            val isDarkModule = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@DemandListActivity)
            sadapter2 = ModuleListAdapter(this@DemandListActivity, array_sort2, isDarkModule)
            list_view!!.setAdapter(sadapter2)
            list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                Log.e(TAG,"ADAPTER   1")
                Config.Utils.hideSoftKeyBoard(this@DemandListActivity,view)
                Log.e(TAG,"ADAPTER  2 ")
                array_sort2.get(position).Name
                Log.e(TAG,"ADAPTER   3")
                tv_demandmodules.setText(array_sort2[position].Name)
                Log.e(TAG,"ADAPTER   4")
                strModule=array_sort2[position].Name
                Log.e(TAG,"ADAPTER   5")
                strSubModule=array_sort2[position].SubModule
                Log.e(TAG,"ADAPTER   6  "+strSubModule)

                alertDialog1.dismiss()

            })

            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog1.dismiss() }
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkModule)
            alertDialog1.show()
            alertDialog1.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun SortData() {
        strDemandDate=""
        strMinAmnt =""
        strMaxAmnt = ""

        try {
            val builder1 = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout1 = inflater1.inflate(R.layout.demand_sort_popup, null)

            val tv_sortDemanddate  = layout1.findViewById<EditText>(R.id.tv_sortDemanddate)
            val tv_sortAmountMin  = layout1.findViewById<EditText>(R.id.tv_sortAmountMin)
            val tv_sortAmountMax  = layout1.findViewById<EditText>(R.id.tv_sortAmountMax)
            val btnSort  = layout1.findViewById<Button>(R.id.btnSort)

            val checkbox_asc = layout1.findViewById<CheckBox>(R.id.checkbox_asc)
            val checkbox_dsc = layout1.findViewById<CheckBox>(R.id.checkbox_dsc)

            val checkbox_demDate = layout1.findViewById<CheckBox>(R.id.checkbox_demDate)
            val checkbox_demAmnt = layout1.findViewById<CheckBox>(R.id.checkbox_demAmnt)
            val checkbox_module = layout1.findViewById<CheckBox>(R.id.checkbox_module)
            val checkbox_dueAmnt = layout1.findViewById<CheckBox>(R.id.checkbox_dueAmnt)
            val checkbox_pendInst = layout1.findViewById<CheckBox>(R.id.checkbox_pendInst)
            val checkbox_custname = layout1.findViewById<CheckBox>(R.id.checkbox_custname)


            if (strCriteria=="1"){
                checkbox_asc.isChecked=true
                checkbox_dsc.isChecked=false
            }else{
                checkbox_asc.isChecked=false
                checkbox_dsc.isChecked=true
            }

            if (strMode=="1"){
                checkbox_demDate.isChecked=true
            }
            else if (strMode=="2"){
                checkbox_demAmnt.isChecked=true
            }
            else if (strMode=="3"){
                checkbox_module.isChecked=true
            }
            else if (strMode=="4"){
                checkbox_dueAmnt.isChecked=true
            }
            else if (strMode=="5"){
                checkbox_pendInst.isChecked=true
            }
            else if (strMode=="6"){
                checkbox_custname.isChecked=true
            }



            val c = Calendar.getInstance()
            tv_sortDemanddate.setText(
                c.get(Calendar.DAY_OF_MONTH).toString()+ "-" + (c.get(Calendar.MONTH) + 1) + "-" + c.get(Calendar.YEAR)
            )

            tv_sortDemanddate.keyListener=null
            tv_sortDemanddate.setOnClickListener(View.OnClickListener {
                val c = Calendar.getInstance()
                mYear = c.get(Calendar.YEAR)
                mMonth = c.get(Calendar.MONTH)
                mDay = c.get(Calendar.DAY_OF_MONTH)
                val datePickerDialog = DatePickerDialog(this@DemandListActivity,
                    DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        tv_sortDemanddate.setText(
                            dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                        )
                    }, mYear, mMonth, mDay
                )
              //  datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
                c.add(Calendar.YEAR,-2)
                datePickerDialog.datePicker.minDate = c.timeInMillis
                val maxDate = Calendar.getInstance()
                maxDate.set(Calendar.DAY_OF_MONTH, mDay)
                maxDate.set(Calendar.MONTH, mMonth)
                maxDate.set(Calendar.YEAR, mYear)
                datePickerDialog.show()
            })


            checkbox_asc.setOnClickListener(View.OnClickListener {
                checkbox_asc.isChecked=true
                checkbox_dsc.isChecked=false
                strCriteria="1"
            })


            checkbox_dsc.setOnClickListener(View.OnClickListener {
                checkbox_asc.isChecked=false
                checkbox_dsc.isChecked=true
                strCriteria="2"
            })

            checkbox_demDate.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=true
                checkbox_demAmnt.isChecked=false
                checkbox_dueAmnt.isChecked=false
                checkbox_pendInst.isChecked=false
                checkbox_module.isChecked=false
                checkbox_custname.isChecked=false
                strMode = "1"

            })

            checkbox_demAmnt.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=false
                checkbox_demAmnt.isChecked=true
                checkbox_dueAmnt.isChecked=false
                checkbox_pendInst.isChecked=false
                checkbox_module.isChecked=false
                checkbox_custname.isChecked=false
                strMode = "2"

            })
            checkbox_module.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=false
                checkbox_demAmnt.isChecked=false
                checkbox_dueAmnt.isChecked=false
                checkbox_pendInst.isChecked=false
                checkbox_module.isChecked=true
                checkbox_custname.isChecked=false
                strMode = "3"

            })

            checkbox_dueAmnt.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=false
                checkbox_demAmnt.isChecked=false
                checkbox_dueAmnt.isChecked=true
                checkbox_pendInst.isChecked=false
                checkbox_module.isChecked=false
                checkbox_custname.isChecked=false
                strMode = "4"

            })

            checkbox_pendInst.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=false
                checkbox_demAmnt.isChecked=false
                checkbox_dueAmnt.isChecked=false
                checkbox_pendInst.isChecked=true
                checkbox_module.isChecked=false
                checkbox_custname.isChecked=false
                strMode = "5"

            })
            checkbox_custname.setOnClickListener(View.OnClickListener {
                checkbox_demDate.isChecked=false
                checkbox_demAmnt.isChecked=false
                checkbox_dueAmnt.isChecked=false
                checkbox_pendInst.isChecked=false
                checkbox_module.isChecked=false
                checkbox_custname.isChecked=true
                strMode = "6"

            })


            builder1.setView(layout1)
            val alertDialogSort = builder1.create()

            btnSort.setOnClickListener(View.OnClickListener {
                val parser = SimpleDateFormat("dd-MM-yyyy")
                val formatter = SimpleDateFormat("yyyy-MM-dd")
//                if(tv_sortDemanddate.text.toString().isEmpty()){
//                    strDemandDate  = ""
//                }else{
//                    strDemandDate  = formatter.format(parser.parse(tv_sortDemanddate!!.text.toString()))
//                }
//                strMinAmnt = tv_sortAmountMin.text.toString()
//                strMaxAmnt = tv_sortAmountMax.text.toString();

                if (strMode!!.isEmpty()){
                    Toast.makeText(applicationContext,"Select Sorting Value",Toast.LENGTH_SHORT).show()
                }else{
                    demandFilter(strMobNo!!,strSubModule!!,strDemandDate)
                    alertDialogSort.dismiss()
                }

                Log.e("SORT_DATA   ","SORT_DATA    "+strDemandDate+"  "+strMode+"  "+strCriteria)

            })
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySortPopup(layout1, com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this))
            layout1.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialogSort.dismiss() }
            alertDialogSort.show()
            alertDialogSort.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))

        }catch (e: Exception){

        }
    }


    private fun FilterData() {
        strSubModule = ""
        strMobNo = ""
        strCustName=""
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.demand_filter_popup, null)
            val tv_demandCustName  = layout.findViewById<EditText>(R.id.tv_demandCustName)
            val tv_demandphone  = layout.findViewById<EditText>(R.id.tv_demandphone)
            val tv_demandmodule  = layout.findViewById<EditText>(R.id.tv_demandmodule)
            val btn_Ok  = layout.findViewById<Button>(R.id.btnOk)
            builder.setView(layout)
            val alertDialog = builder.create()
            tv_demandmodule.keyListener=null
            tv_demandmodule.setOnClickListener(View.OnClickListener {
//                sortData1()
                try {
                    val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DemandListActivity)
                    val inflater1 =
                        this@DemandListActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                    val layout = inflater1.inflate(R.layout.searchmodule_popup, null)
                    list_view = layout.findViewById(R.id.list_view)

                    /*  val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
                      tv_popuptitle.setText("Choose Area")*/
                    builder.setView(layout)
                    val alertDialog1 = builder.create()
                 //   getMdulesList(alertDialog,modulejarray)

                    array_sort2 = java.util.ArrayList<ModuleModel>()
                    array_sort2 = ArrayList<ModuleModel>()
                    searchNamesArrayList2 = ArrayList<ModuleModel>()
                    for (k in 0 until modulejarray!!.length()) {
                        val jsonObject = modulejarray!!.getJSONObject(k)

                        searchNamesArrayList2.add(
                            ModuleModel(
                                jsonObject.getString("SubModule"),
                                jsonObject.getString("Name"),
                                jsonObject.getString("ModuleWiseItemCount")
                            )
                        )
                        array_sort2.add(
                            ModuleModel(
                                jsonObject.getString("SubModule"),
                                jsonObject.getString("Name"),
                                jsonObject.getString("ModuleWiseItemCount")
                            )
                        )
                    }
                    val isDarkModule2 = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@DemandListActivity)
                    sadapter2 = ModuleListAdapter(this@DemandListActivity, array_sort2, isDarkModule2)
                    list_view!!.setAdapter(sadapter2)
                    list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                        Log.e(TAG,"ADAPTER   1")
                        Config.Utils.hideSoftKeyBoard(this@DemandListActivity,view)
                        Log.e(TAG,"ADAPTER  2 ")
                        array_sort2.get(position).Name
                        Log.e(TAG,"ADAPTER   3")
                        tv_demandmodule.setText(array_sort2[position].Name)
                        Log.e(TAG,"ADAPTER   4")
                        strModule=array_sort2[position].Name
                        Log.e(TAG,"ADAPTER   5")
                        strSubModule=array_sort2[position].SubModule
                        Log.e(TAG,"ADAPTER   6  "+strSubModule)

                        alertDialog1.dismiss()
                    })

                    layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog1.dismiss() }
                    com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkModule2)
                    alertDialog1.show()
                    alertDialog1.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            })

            btn_Ok.setOnClickListener(View.OnClickListener {

                strCustName = tv_demandCustName.text.toString();
                strMobNo = tv_demandphone.text.toString();
               // Log.e(TAG,"btn_Ok   "+tv_demandphone.text.toString())
//                if (tv_demandphone.text.toString().isNotEmpty()){
//                   // Log.e(TAG,"tv_demandphone  if 578   "+tv_demandphone.text.toString())
//                    if (tv_demandphone.text.toString().length !=10){
//                       // Log.e(TAG,"tv_demandphone  if  if  580  "+tv_demandphone.text.toString())
//                        Toast.makeText(applicationContext,"Enter Valid Mobile Number",Toast.LENGTH_LONG).show()
//                    }else{
//                       // Log.e(TAG,"tv_demandphone  if  else 582  "+tv_demandphone.text.toString())
//                        if (strSubModule!!.isNotEmpty()){
//                            demandFilter(tv_demandphone.text.toString(),strSubModule!!)
//                           // Log.e(TAG,"tv_demandphone  if  else if  584  "+tv_demandphone.text.toString()+"  "+strSubModule)
//                        }else{
//                            demandFilter(tv_demandphone.text.toString(),strSubModule!!)
//                           // Log.e(TAG,"tv_demandphone  if  else else 586   "+tv_demandphone.text.toString()+"   "+strSubModule)
//                        }
//                        alertDialog.dismiss()
//                    }
//                }else{
//                   // Log.e(TAG,"tv_demandphone  else 591   "+tv_demandphone.text.toString())
//                    if (strSubModule!!.isNotEmpty()){
//                        demandFilter(tv_demandphone.text.toString(),strSubModule!!)
//                        alertDialog.dismiss()
//                       // Log.e(TAG,"tv_demandphone  if  else if  584  "+tv_demandphone.text.toString()+"  "+strSubModule)
//                    }else{
//                        Toast.makeText(applicationContext,"Mobile Number & Module Empty ",Toast.LENGTH_LONG).show()
//                        //Log.e(TAG,"tv_demandphone  if  else else 586   "+tv_demandphone.text.toString()+"   "+strSubModule)
//                    }
//                }
                demandFilter(strMobNo!!,strSubModule!!,strDemandDate)
                alertDialog.dismiss()

            })

            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyFilterPopup(layout, com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this))
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun demandFilter(strMobile: String, strSubModule: String, strDemandDate: String?) {
        Log.e(TAG,"demandFilter615   "+strMobile+"   "+strSubModule)
        getDemandList(strMobile,strSubModule,strDemandDate)

    }


}