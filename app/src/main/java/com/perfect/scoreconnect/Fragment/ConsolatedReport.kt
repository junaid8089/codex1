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
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.ConsolidateReportAdapter
import com.perfect.scoreconnect.Adapter.UserListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Helper.ItemClickListener
import com.perfect.scoreconnect.Model.AreaModel
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.UserModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_filter.edt_txt_accType
import kotlinx.android.synthetic.main.activity_filter.edt_txt_area
import kotlinx.android.synthetic.main.fragment_consolated_report.edt_txt_module
import kotlinx.android.synthetic.main.fragment_consolated_report.llconsolatedlist
import kotlinx.android.synthetic.main.fragment_consolated_report.tvUserName
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_DuringPendingCount
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_FutureActionPendingCount
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_NoActionPendingCount
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_OpeningPendingCount
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_TotalCompletedCount
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_fromdate
import kotlinx.android.synthetic.main.fragment_consolated_report.tv_todate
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


class ConsolatedReport : Fragment(), View.OnClickListener, ItemClickListener {

    val TAG :  String = "ConsolatedReport"
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var strModule:String?=""
    private var strSubModule:String?=""
    private var strtodate:String?=""
    private var strfromdate:String?=""
    private var modulejarray: JSONArray? = null
    private var accountjarray: JSONArray? = null
    private var areajarray: JSONArray? = null
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var strArea:String?=""
    private var strAreaName:String?=""
    private var mDay: Int = 0
    private var strAccounttype:String?=""
    private var strUserId:String?=""
    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""
    private var textlength = 0
    private var etxtsearch:EditText? =null
    private var edt_txt_branch:EditText? =null
    private var edt_txt_cheked:TextView? =null
    private var tv_name:TextView? =null
    private var tv_assignee:TextView? =null
    private var admin_info_detail: CardView? =null
    private var edt_txt_branch0:EditText? =null
    private var edt_txt_assignedto:EditText? =null
    private var list_view: ListView?=null
    private var edt_txt_name: EditText?=null
    private var array_sort1 =ArrayList<BranchtypeModel>()
    private var searchNamesArrayList1 = ArrayList<BranchtypeModel>()
    private var sadapter1: BranchtypeListAdapter? = null
    private var strAdminMode:String?=""
    private var strTypecode:String?=""
    private var llsearchs:LinearLayout? =null
    private var list_view4: ListView?=null
    private var searchNamesArrayList4 = java.util.ArrayList<UserModel>()
    private var array_sort4 = java.util.ArrayList<UserModel>()
    private var sadapter4: UserListAdapter? = null
    private var strUserName:String?=""
    private var adminBranch:String?=""
    private var searchNamesArrayList = ArrayList<AreaModel>()

    var rvConsolidate : RecyclerView? = null
    var llUserReport : LinearLayout? = null
    lateinit var userWiseConsolidatedArrayList : JSONArray
    var strFromDate :  String = ""
    var strToDate :  String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_consolated_report, container, false)
        setRegViews(rootView)

        hideAdminMode()


        return rootView
    }

    private fun hideAdminMode() {
        Log.e("TAG","Userpref   ")
        val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e("TAG","Userpref   "+Userpref.getString("UserType",null))
        if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "1" ) {
            admin_info_detail!!.visibility=View.VISIBLE
            strAdminMode ="ADMIN"
            edt_txt_cheked!!.setText(""+strAdminMode)
            headerData()
        }
        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "2" ) {
            admin_info_detail!!.visibility=View.VISIBLE
            strAdminMode ="MANAGER"
            edt_txt_cheked!!.setText(""+strAdminMode)
            headerData()
        }
        else  if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "5" ) {
            admin_info_detail!!.visibility=View.VISIBLE
            strAdminMode ="DIRECTOR BOARD"
            edt_txt_cheked!!.setText(""+strAdminMode)
            headerData()
        }
        else {
            admin_info_detail!!.visibility=View.GONE

            val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17,0)
            strBranchTypecode = CustBranchCode.getString("BranchCode",null)

            val strUserIds =context!!.getSharedPreferences(Config.SHARED_PREF19, 0)
            strUserId = strUserIds.getString("strUserId", null)

            Log.e("TAG","Branch  "+strBranchTypecode+"  User   "+strUserId)

            headerData()
            //  getModuleList()
        }

    }
    private fun getModule() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            val inflater1 = context!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.module_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.modulereport)
            val adapter = ArrayAdapter(context!!,R.layout.spinner_item, android.R.id.text1, listItem )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_module.setText(value)
                if (position == 0) {
                    strModule = "ALL"
                    strSubModule = "ALL"
                }
                if (position == 1) {
                    strModule = "Member Loan"
                    strSubModule = "TLML"
                }
                if (position == 2) {
                    strModule = "Cash Credit Loan"
                    strSubModule = "TLOD"
                }
                if (position == 3) {
                    strModule = "Group Deposit Scheme"
                    strSubModule = "ODGD"
                }
                if (position == 4) {
                    strModule = "Jewel Loan"
                    strSubModule = "SLJL"
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun setRegViews(rootView: View) {
        val edt_txt_module = rootView.findViewById(R.id.edt_txt_module) as EditText
        edt_txt_branch = rootView.findViewById(R.id.edt_txt_branch) as EditText
        val tv_todate = rootView.findViewById(R.id.tv_todate) as EditText
        val tv_fromdate = rootView.findViewById(R.id.tv_fromdate) as EditText

        val btnReset = rootView.findViewById(R.id.btnReset) as Button
        val btnSubmit = rootView.findViewById(R.id.btnSubmit) as Button

        rvConsolidate = rootView.findViewById(R.id.rvConsolidate) as RecyclerView
        llUserReport = rootView.findViewById(R.id.llUserReport) as LinearLayout

        edt_txt_cheked=rootView.findViewById<TextView>(R.id.edt_txt_cheked)
        tv_name=rootView.findViewById<TextView>(R.id.tv_name)
        tv_assignee=rootView.findViewById<TextView>(R.id.tv_assignee)
        admin_info_detail=rootView.findViewById<CardView>(R.id.admin_info_detail)
        edt_txt_branch0=rootView.findViewById<EditText>(R.id.edt_txt_branch0)as EditText
        edt_txt_assignedto=rootView.findViewById<EditText>(R.id.edt_txt_assignedto)as EditText
        edt_txt_name=rootView.findViewById<TextInputEditText>(R.id.edt_txt_name)as TextInputEditText


        edt_txt_branch0!!.setOnClickListener(this)
        edt_txt_branch0!!.keyListener=null
        edt_txt_assignedto!!.setOnClickListener(this)
        edt_txt_assignedto!!.keyListener=null
        edt_txt_cheked!!.setOnClickListener(this)

        val llOpening = rootView.findViewById(R.id.llOpening) as LinearLayout
        val llNoAction = rootView.findViewById(R.id.llNoAction) as LinearLayout
        val llDuring = rootView.findViewById(R.id.llDuring) as LinearLayout
        val llFutureAction = rootView.findViewById(R.id.llFutureAction) as LinearLayout
        val llTotal = rootView.findViewById(R.id.llTotal) as LinearLayout
        edt_txt_module.setOnClickListener(this)
        edt_txt_module.keyListener=null
        edt_txt_branch!!.setOnClickListener(this)
        edt_txt_branch!!.keyListener=null
        tv_todate.setOnClickListener(this)
        tv_todate.keyListener=null
        tv_fromdate.setOnClickListener(this)
        tv_fromdate.keyListener=null
        btnReset.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)

        llOpening.setOnClickListener(this)
        llNoAction.setOnClickListener(this)
        llDuring.setOnClickListener(this)
        llFutureAction.setOnClickListener(this)
        llTotal.setOnClickListener(this)

        val sdf = SimpleDateFormat("dd-M-yyyy")
        val currentDate = sdf.format(Date())
        tv_fromdate.setText(""+currentDate)
        tv_todate.setText(""+currentDate)


        /*        val SubModule = context!!.getSharedPreferences(Config.SHARED_PREF9, 0)
                strSubModule= SubModule.getString("SubModule", null)
                if(!strSubModule.equals("null")) {
                    if (strSubModule.equals("TLML")) {

                        strModule = "Member Loan"
                        strSubModule = "TLML"
                        edt_txt_module.setText(""+strModule)
                    }
                    if (strSubModule.equals("TLOD")) {

                        strModule = "Cash Credit Loan"
                        strSubModule = "TLOD"
                        edt_txt_module.setText(strModule)
                    }
                    if (strSubModule.equals("ODGD")) {
                        strModule = "Group Deposit Scheme"
                        strSubModule = "ODGD"
                        edt_txt_module.setText(strModule)
                    }
                    if (strSubModule.equals("SLJL")) {
                        strModule = "Jewel Loan"
                        strSubModule = "SLJL"
                        edt_txt_module.setText(""+strModule)
                    }
                }*/

    }

    private fun getConsolatedList() {

        llconsolatedlist.visibility = View.GONE
        when(activity?.let { ConnectivityUtils.isConnected(it) }) {
            true -> {
                val CommonAPIpref: SharedPreferences = activity!!.applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = activity!!.applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = activity!!.applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(activity, R.style.Progress)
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
                        val FK_OdMonUsers = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","2")
                        requestObject1.put("Submode","0")
                        requestObject1.put("SubModule",strSubModule)
                        requestObject1.put("BranchCode",strBranchTypecode)
                        requestObject1.put("FromDate",tv_fromdate.text.toString())
                        requestObject1.put("Todate",tv_todate.text.toString())
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("User_ID", strUserId)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)


                        Log.e("TAG  3121000   ", "requestObject1   " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            activity!!.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getFromTodateConsolidatedRpt("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("Response 3122  ",response.body())
                                val jobjt = jObject.getJSONObject("FromTodateConsolidatedRpt")
                                if (jObject.getString("StatusCode") == "0") {
                                    llconsolatedlist.visibility=View.VISIBLE
                                    tvUserName.text = (jobjt.getString("UserName"))
                                    tv_OpeningPendingCount.text = "Opening Pending : "+(jobjt.getString("OpeningPendingCount"))
                                    tv_NoActionPendingCount.text = "No Action Pending : "+(jobjt.getString("NoActionPendingCount"))
                                    tv_DuringPendingCount.text = "During Pending : "+(jobjt.getString("DuringPendingCount"))
                                    tv_FutureActionPendingCount.text = "Future Action Pending : "+(jobjt.getString("FutureActionPendingCount"))
                                    tv_TotalCompletedCount.text = "Total Completed : "+(jobjt.getString("TotalCompletedCount"))

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    llconsolatedlist.visibility=View.GONE
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(activity, SplashActivity::class.java))


                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {
                                    llconsolatedlist.visibility=View.GONE
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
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
                                    activity!!.findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun getConsolatedUserList() {
        llUserReport!!.visibility = View.GONE
        when(activity?.let { ConnectivityUtils.isConnected(it) }) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(activity, R.style.Progress)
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


//                        val inputPattern = "dd-MMM-yyyy"
//                        val outputPattern = "yyyy-MM-dd"
//                        val inputFormat = SimpleDateFormat(inputPattern)
//                        val outputFormat = SimpleDateFormat(outputPattern)
//                        var frmdate: Date? = null
//                        var todate: Date? = null
//
////                         frmdate = inputFormat.parse(tv_fromdate.text.toString())
////                         todate = inputFormat.parse(tv_todate.text.toString())
////                        val strFrmDate = outputFormat.format(frmdate);
////                        val strToDate = outputFormat.format(todate);
////
////                        Log.e("TAG","strFrmDate    464   "+strFrmDate+"   "+strToDate)

                        val sdf = SimpleDateFormat("dd-MM-yyyy")
                        val output = SimpleDateFormat("yyyy-MM-dd")

                        val FromDate = sdf.parse(tv_fromdate.text.toString())
                        val ToDate = sdf.parse(tv_todate.text.toString())
                        strFromDate = output.format(FromDate)
                        strToDate = output.format(ToDate)



                        val FK_OdMonUsers = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","4")
                        requestObject1.put("Submode","0")
                        requestObject1.put("SubModule",strSubModule)
                        requestObject1.put("BranchCode",strBranchTypecode)
//                        requestObject1.put("FromDate",tv_fromdate.text.toString())
//                        requestObject1.put("Todate",tv_todate.text.toString())
                        requestObject1.put("FromDate",strFromDate)
                        requestObject1.put("Todate",strToDate)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("User_ID", strUserId)
//                        requestObject1.put("User_ID", "0")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)


                        Log.e("TAG  31210000   ", "requestObject12121   " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            activity!!.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getUserWiseConsolidatedRpt("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("Response 476  ",response.body())
                                if (jObject.getString("StatusCode") == "0") {

                                    val jobjt = jObject.getJSONObject("UserWiseConsolidatedRpt")
                                    userWiseConsolidatedArrayList = jobjt.getJSONArray("UserWiseConsolidatedRptDtlsList")

                                    if (userWiseConsolidatedArrayList.length()>0){
                                        llUserReport!!.visibility = View.VISIBLE
                                        tv_name!!.text = "MODULE"
                                        var jsonObject = userWiseConsolidatedArrayList.getJSONObject(0)
                                        tv_assignee!!.text = jsonObject.getString("Name")
                                        val lLayout = GridLayoutManager(context, 1)
                                        rvConsolidate!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                        //            recyCustomer!!.setHasFixedSize(true)
                                        //            val adapter = CountryDetailAdapter(this@LeadGenerationActivity, countryArrayList)
                                        val adapter = ConsolidateReportAdapter(context!!, userWiseConsolidatedArrayList)
                                        rvConsolidate!!.adapter = adapter
                                        adapter.setClickListener(this@ConsolatedReport)
                                    }



                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(activity, SplashActivity::class.java))


                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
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
                                    activity!!.findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun dologoutchanges() {


        val loginSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP =activity!!. applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        dbHelper = DBHandler(activity!!)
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
        val caInput = activity!!.applicationContext.assets.open(Config.CERT_NAME)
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
            R.id.edt_txt_module->{
                Config.Utils.hideSoftKeyBoard(context!!,v)
                strModule = ""
                strSubModule = ""
                getModule()
            }
            R.id.tv_fromdate->{
                dateSelector1()
            }
            R.id.tv_todate->{
                dateSelector2()
            }
            R.id.edt_txt_branch->{
                Config.Utils.hideSoftKeyBoard(context!!,v)
                strBranchTypecode=""
                strBranchtype=""
                adminBranch = "1"
                getBranchType()
            }
            R.id.edt_txt_branch0->{
                Config.Utils.hideSoftKeyBoard(context!!,v)
                adminBranch = "0"
                strBranchTypecode=""
                strBranchtype=""
                getBranchType()
            }

            R.id.edt_txt_assignedto->{
                Config.Utils.hideSoftKeyBoard(context!!,v)
                if (strBranchTypecode!!.isEmpty()){
                    Toast.makeText(activity,"Select Branch ",Toast.LENGTH_LONG).show()
                }else{
                    getUser()
                }

            }


            R.id.btnSubmit->{
                validation()
            }
            R.id.btnReset->{
                resetAll()
            }
            R.id.llOpening->{
                val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
                i.putExtra("strsubmode","1" )
                i.putExtra("strSubModule",strSubModule )
                i.putExtra("strBranchcode",strBranchTypecode )
                i.putExtra("strfromdate",tv_fromdate.text.toString())
                i.putExtra("strtodate",tv_todate.text.toString())
                i.putExtra("struserid",strUserId)
                startActivity(i)
            }
            R.id.llNoAction->{
                val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
                i.putExtra("strsubmode","2" )
                i.putExtra("strSubModule",strSubModule )
                i.putExtra("strBranchcode",strBranchTypecode )
                i.putExtra("strfromdate",tv_fromdate.text.toString())
                i.putExtra("strtodate",tv_todate.text.toString())
                i.putExtra("struserid",strUserId)
                startActivity(i)
            }
            R.id.llDuring->{
                val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
                i.putExtra("strsubmode","3" )
                i.putExtra("strSubModule",strSubModule )
                i.putExtra("strBranchcode",strBranchTypecode )
                i.putExtra("strfromdate",tv_fromdate.text.toString())
                i.putExtra("strtodate",tv_todate.text.toString())
                i.putExtra("struserid",strUserId)
                startActivity(i)
            }
            R.id.llFutureAction->{
                val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
                i.putExtra("strsubmode","4" )
                i.putExtra("strSubModule",strSubModule )
                i.putExtra("strBranchcode",strBranchTypecode )
                i.putExtra("strfromdate",tv_fromdate.text.toString())
                i.putExtra("strtodate",tv_todate.text.toString())
                i.putExtra("struserid",strUserId)
                startActivity(i)
            }
            R.id.llTotal->{
                val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
                i.putExtra("strsubmode","5" )
                i.putExtra("strSubModule",strSubModule )
                i.putExtra("strBranchcode",strBranchTypecode )
                i.putExtra("strfromdate",tv_fromdate.text.toString())
                i.putExtra("strtodate",tv_todate.text.toString())
                i.putExtra("struserid",strUserId)
                startActivity(i)
            }
        }
    }

    private fun validation() {
        if(strModule!!.isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select Module.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }
        else if(strBranchTypecode!!.isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select Branch.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }
        else if(strUserId!!.isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select Assignee.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }
        else if(tv_fromdate.text.toString().isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select From Date.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }
        else if(tv_todate.text.toString().isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select To Date.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }else{
            //getConsolatedList()
            getConsolatedUserList()
        }
    }



    private fun resetAll(){

        strModule=""
        strSubModule=""
        strtodate=""
        strfromdate=""
        strBranchTypecode=""
        strBranchtype=""

        edt_txt_module.text=null
        edt_txt_branch!!.text=null
        tv_fromdate.text=null
        tv_todate.text=null

        val sdf = SimpleDateFormat("dd-M-yyyy")
        val currentDate = sdf.format(Date())
        tv_fromdate.setText(""+currentDate)
        tv_todate.setText(""+currentDate)
        llconsolatedlist.visibility = View.GONE
        hideAdminMode()

        rvConsolidate!!.adapter = null
        llUserReport!!.visibility = View.GONE


    }

    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(context!!,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_fromdate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                strfromdate= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }

    private fun dateSelector2() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(context!!,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_todate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                strtodate= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }

    private fun getBranchType() {
        try {
            val layout = layoutInflater.inflate(R.layout.branchtype_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Choose Branch Type")
            val alertDialog = BottomSheetDialog(requireContext(), R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            val isDarkBranch = ThemeManager.isDarkMode(requireContext())
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkBranch)
            getBranchList(alertDialog, isDarkBranch)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getBranchList(dialog: BottomSheetDialog, isDark: Boolean = false) {

        when(ConnectivityUtils.isConnected(context!!)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context, R.style.Progress)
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
                        val TokenSP = context!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "8")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getBranchDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobj = jObject.getJSONObject("BranchDetails")
                                if (jObject.getInt("StatusCode").equals(0)){
                                    if (jobj.getString("BranchDetailsLists") == "null") {
                                    } else {
                                        val jarray = jobj.getJSONArray("BranchDetailsLists")
                                        array_sort1 = java.util.ArrayList<BranchtypeModel>()
                                        searchNamesArrayList1 = ArrayList<BranchtypeModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            searchNamesArrayList1.add(
                                                BranchtypeModel(
                                                    jsonObject.getString("BranchCode"),
                                                    jsonObject.getString("BranchName")
                                                )
                                            )
                                            array_sort1.add(
                                                BranchtypeModel(
                                                    jsonObject.getString("BranchCode"),
                                                    jsonObject.getString("BranchName")
                                                )
                                            )
                                        }
                                        sadapter1 = BranchtypeListAdapter(context!!, array_sort1, isDark)
                                        list_view!!.setAdapter(sadapter1)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            Config.Utils.hideSoftKeyBoard(context!!,view)
                                            array_sort1.get(position).BranchName
                                            edt_txt_branch!!.setText(array_sort1[position].BranchName)
                                            edt_txt_branch0!!.setText(array_sort1[position].BranchName)
//                                            if (adminBranch.equals("0")){
//                                                edt_txt_branch0!!.setText(array_sort1[position].BranchName)
//                                            }
                                            strBranchtype=array_sort1[position].BranchName
                                            strBranchTypecode=array_sort1[position].BranchCode
                                            //  getUser()
//                                            edt_txt_assignedto!!.setText("")
//                                            strUserName=""
//                                            strUserId=""

                                            val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
                                            Log.e("TAG","Userpref   "+Userpref.getString("UserType",null))
                                            if (Userpref.getString("UserType",null) != null &&
                                                !Userpref.getString( "UserType",null )!!.isEmpty() &&
                                                Userpref.getString("UserType", null) == "1" ) {
                                                edt_txt_assignedto!!.setText("")
                                                strUserName=""
                                                strUserId=""

                                            }
                                            else if (Userpref.getString("UserType",null) != null &&
                                                !Userpref.getString( "UserType",null )!!.isEmpty() &&
                                                Userpref.getString("UserType", null) == "2" ) {
                                                edt_txt_assignedto!!.setText("")
                                                strUserName=""
                                                strUserId=""

                                            }
                                            else  if (Userpref.getString("UserType",null) != null &&
                                                !Userpref.getString( "UserType",null )!!.isEmpty() &&
                                                Userpref.getString("UserType", null) == "5" ) {
                                                edt_txt_assignedto!!.setText("")
                                                strUserName=""
                                                strUserId=""

                                            }

                                            dialog.dismiss()
                                        })
                                    }
                                    etxtsearch!!.addTextChangedListener(object : TextWatcher {
                                        override fun afterTextChanged(p0: Editable?) {
                                        }

                                        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                                        }

                                        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                                            list_view!!.setVisibility(View.VISIBLE)
                                            textlength = etxtsearch!!.text.length
                                            array_sort1.clear()
                                            for (i in searchNamesArrayList1.indices) {
                                                if (textlength <= searchNamesArrayList1[i].BranchName!!.length) {
                                                    if (searchNamesArrayList1[i].BranchName!!.toLowerCase().trim().contains(
                                                            etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
                                                    ) {
                                                        array_sort1.add(searchNamesArrayList1[i])
                                                    }
                                                }
                                            }
                                            sadapter1 = BranchtypeListAdapter(context!!, array_sort1, isDark)
                                            list_view!!.adapter = sadapter1
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(context, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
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
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }
    private fun headerData() {
        val CustomerName = context!!.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Designation = context!!.getSharedPreferences(Config.SHARED_PREF11, 0)
        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Designation.getString("Designation", null)
        edt_txt_name!!.setText(""+strdata)

        val CustBranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10,0)
        edt_txt_branch0!!.setText(""+CustBranchSP.getString("Branch",null))
        edt_txt_branch!!.setText(""+CustBranchSP.getString("Branch",null))
        strBranchtype=CustBranchSP.getString("Branch", null)

        val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17,0)
        strBranchTypecode = CustBranchCode.getString("BranchCode",null)


        val strUserIds =context!!.getSharedPreferences(Config.SHARED_PREF19, 0)
        strUserId = strUserIds.getString("strUserId", null)
        //  edt_txt_assignedto!!.setText(""+strdata)

        Log.e("TAG","Branch  "+strBranchTypecode+"  User   "+strUserId)

        val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e("TAG","Userpref   "+Userpref.getString("UserType",null))
        if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "1" ) {

            // strUserId = ""
            edt_txt_assignedto!!.setText(""+CustomerName.getString("CustomerName",""))


        }

        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "2" ) {

            edt_txt_branch0!!.isEnabled = false
            edt_txt_branch!!.isEnabled = false
            //strUserId = ""
            edt_txt_assignedto!!.setText(""+CustomerName.getString("CustomerName",""))


        }
        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "5" ) {

            // strUserId = ""
            edt_txt_assignedto!!.setText(""+CustomerName.getString("CustomerName",""))


        }

        else{
            edt_txt_branch0!!.isEnabled = false
            edt_txt_branch!!.isEnabled = false
        }
        getModuleList()

    }

    private fun getModuleList() {

        when(ConnectivityUtils.isConnected(context!!)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context, R.style.Progress)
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

                    val sharedPref: SharedPreferences = activity!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = activity!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "9")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
//                        val strUserId =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserId)
                        requestObject1.put("IsDemandCount", "0")


                        Log.e("TAG","requestObject1  594     "+requestObject1.toString())

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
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
                            try {
                                Log.e("TAG","BODY   616  "+response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                val jobj = jObject.getJSONObject("ModuleDetails")

                                if (jObject.getInt("StatusCode").equals(0)){
                                    if (jobj.getString("ModuleDetailsList") == "null") {
                                        // edt_txt_module.setOnClickListener(context)
                                    }
                                    else {
                                        modulejarray = jobj.getJSONArray("ModuleDetailsList")
                                        Log.e("TAG","modulejarray   628  "+modulejarray!!.length())
                                        if(modulejarray!!.length()==1) {
                                            for (k in 0 until modulejarray!!.length()) {
                                                val jsonObject = modulejarray!!.getJSONObject(k)
                                                edt_txt_module.setText(jsonObject.getString("Name"))
                                                strModule = jsonObject.getString("Name")
                                                strSubModule = jsonObject.getString("SubModule")
                                                setData( jsonObject.getString("SubModule"))

                                            }
                                        }else{
                                            // edt_txt_module.setOnClickListener(t)
                                        }


                                    }

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(context, SplashActivity::class.java))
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
                                    //  edt_txt_module.setOnClickListener(context)
                                }


                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }
    private fun setData(subModule: String) {

        when(ConnectivityUtils.isConnected(context!!)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context, R.style.Progress)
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

                    val sharedPref: SharedPreferences =
                        context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", subModule)
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getModuleTypeAreaAndPendingInst("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                Log.e("TAG","onResponse  454  "+response.body())
                                val jobj = jObject.getJSONObject("ModuleTypeAreaAndPendingInst")

                                if (jObject.getInt("StatusCode").equals(0)){

                                    if (jobj.getString("ModuleTypeDetailsLists") == "null") {
                                        // edt_txt_accType.setOnClickListener(context!!)
                                    }
                                    else {
                                        accountjarray = jobj.getJSONArray("ModuleTypeDetailsLists")
                                        if(accountjarray!!.length()==1) {
                                            for (k in 0 until accountjarray!!.length()) {
                                                val jsonObject = accountjarray!!.getJSONObject(k)
                                                edt_txt_accType.setText(jsonObject.getString("TypeName"))
                                                strAccounttype = jsonObject.getString("TypeName")
                                                strTypecode = jsonObject.getString("TypeCode")
                                            }
                                        }else{
                                            //  edt_txt_accType.setOnClickListener(context!!)
                                        }
                                    }

                                    if (jobj.getString("AreaDetailsList") == "null") {
                                        //   edt_txt_area.setOnClickListener(context!!)
                                    }
                                    else {
                                        areajarray = jobj.getJSONArray("AreaDetailsList")
                                        if(areajarray!!.length()==1) {
                                            for (k in 0 until areajarray!!.length()) {
                                                val jsonObject = areajarray!!.getJSONObject(k)
                                                edt_txt_area.setText(jsonObject.getString("AreaName"))
                                                strAreaName = jsonObject.getString("AreaName")
                                                strArea = jsonObject.getString("ID_Area")
                                            }
                                        }else{

                                            //  edt_txt_area.setOnClickListener(context!!)
                                        }
                                    }

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(context, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    /* val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                     dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                         .setCancelable(false)
                                         .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                 dialog, id -> dialog.dismiss()
                                         })
                                     val alert = dialogBuilder.create()
                                     alert.show()
                                     val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                     pbutton.setTextColor(Color.RED)*/
                                    // edt_txt_accType.setOnClickListener(this@FilterActivity)
                                    // edt_txt_area.setOnClickListener(this@FilterActivity)
                                }

                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun getUser() {
        try {
            val layout = layoutInflater.inflate(R.layout.searchuser_popup, null)
            list_view4 = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            llsearchs  = layout.findViewById(R.id.llsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Select Assignee")
            llsearchs!!.visibility=View.GONE
            val alertDialog = BottomSheetDialog(requireContext(), R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            val isDarkUser = ThemeManager.isDarkMode(requireContext())
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkUser)
            getUserList(alertDialog, isDarkUser)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getUserList(dialog: BottomSheetDialog, isDark: Boolean = false) {

        when(ConnectivityUtils.isConnected(context!!)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context!!, R.style.Progress)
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

                    val sharedPref: SharedPreferences =
                        activity!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val usertypesp: SharedPreferences =  activity!!.getSharedPreferences(Config.SHARED_PREF16, 0)
                    val BranchCodesp: SharedPreferences =  activity!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = activity!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Reqmode", "10")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", strBranchTypecode) // Add
//                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null)) // Hide

                        Log.e("TAG","BRANCH_CODE  "+BranchCodesp.getString("BranchCode", null))
                        Log.e("TAG","USER   "+requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getUserDetailst("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("TAG","onResponse  1872 "+response.body())

                                val jobj = jObject.getJSONObject("UserDetailsInfo")

                                if (jObject.getInt("StatusCode").equals(0)){
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    }
                                    else {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        //  array_sort = java.util.ArrayList<AreaModel>()
                                        array_sort4 = ArrayList<UserModel>()
                                        searchNamesArrayList4 = ArrayList<UserModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            searchNamesArrayList4.add(
                                                UserModel(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                            array_sort4.add(
                                                UserModel(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                        }
                                        sadapter4 = UserListAdapter(context!!, array_sort4)
                                        list_view4!!.setAdapter(sadapter4)
                                        list_view4!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                                            llconsolatedlist.visibility = View.GONE
                                            Config.Utils.hideSoftKeyBoard(context!!,view)
                                            array_sort4.get(position).UserName
                                            edt_txt_assignedto!!.setText(array_sort4[position].UserName)
                                            strUserName=array_sort4[position].UserName
                                            strUserId=array_sort4[position].User_ID

                                            Log.e("TAG","strUserIdstrUserName   "+strUserName+"  "+strUserId);


//                                            val AssigneduserSP = context!!.getSharedPreferences(Config.SHARED_PREF18,0)
//                                           val AssigneduserEditer = AssigneduserSP.edit()
//                                            AssigneduserEditer.putString("strUserName", strUserName)
//                                            AssigneduserEditer.commit()
//
//                                            val AssigneduseridSP = context!!.getSharedPreferences(Config.SHARED_PREF19,0)
//                                            val AssigneduseridEditer = AssigneduseridSP.edit()
//                                            AssigneduseridEditer.putString("strUserId", strUserId)
//                                            AssigneduseridEditer.commit()


//
//                                            val FK_OdMonAssignmentUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF21,0)
//                                            val FK_OdMonAssignmentUsersEditer = FK_OdMonAssignmentUsersSP.edit()
//                                            FK_OdMonAssignmentUsersEditer.putString("FK_OdMonAssignmentUsers", )
//                                            FK_OdMonAssignmentUsersEditer.commit()
                                            // strUserId
                                            dialog.dismiss()

                                            getModuleList()
                                        })

                                    }
                                    etxtsearch!!.addTextChangedListener(object : TextWatcher {
                                        override fun afterTextChanged(p0: Editable?) {
                                        }

                                        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                                        }

                                        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                                            list_view4!!.setVisibility(View.VISIBLE)
                                            textlength = etxtsearch!!.text.length
                                            array_sort4.clear()
                                            for (i in searchNamesArrayList.indices) {
                                                if (textlength <= searchNamesArrayList4[i].UserName!!.length) {
                                                    if (searchNamesArrayList4[i].UserName!!.toLowerCase().trim().contains(
                                                            etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
                                                    ) {
                                                        array_sort4.add(searchNamesArrayList4[i])
                                                    }
                                                }
                                            }
                                            sadapter4 = UserListAdapter(context!!, array_sort4)
                                            list_view4!!.adapter = sadapter4
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {

                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                        ""+jobj.getString("ResponseMessage"), Snackbar.LENGTH_SHORT
                                    )
//                                    progressDialog!!.dismiss()
//                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
//                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
//                                        .setCancelable(false)
//                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
//                                                dialog, id -> dialog.dismiss()
//                                            dologoutchanges()
//                                            startActivity(Intent(this@FilterActivity, LoginActivity::class.java))
//                                        })
//                                    val alert = dialogBuilder.create()
//                                    alert.show()
//                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                    pbutton.setTextColor(Color.RED)
                                }
                                else {

                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                        ""+jobj.getString("ResponseMessage"), Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()
//                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
//                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
//                                        .setCancelable(false)
//                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
//                                                dialog, id -> dialog.dismiss()
//                                        })
//                                    val alert = dialogBuilder.create()
//                                    alert.show()
//                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                    pbutton.setTextColor(Color.RED)
                                }

                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }

    }

    override fun onClick(position: Int, data: String) {
        if (data.equals("ConsolidateReport")){
            val jsonObject = userWiseConsolidatedArrayList.getJSONObject(position)
//            Log.e(TAG,"  1738    "+jsonObject.getString("Name"))
            val ID_OdMonUsers = jsonObject.getString("ID_OdMonUsers")
            val strSubModule1 = jsonObject.getString("SubModule")


            val i = Intent(context, ConsolidateReportUserActivity::class.java)
            i.putExtra("strSubModule",strSubModule1 )
            i.putExtra("strBranchcode",strBranchTypecode )
            i.putExtra("strfromdate",strFromDate)
            i.putExtra("strtodate",strToDate)
            i.putExtra("struserid",ID_OdMonUsers)
            i.putExtra("jsonObject",jsonObject.toString())
            startActivity(i)

//            val i = Intent(context, DetailedConsolidatedReportActivity::class.java)
//            i.putExtra("strsubmode","1" )
//            i.putExtra("strSubModule",strSubModule )
//            i.putExtra("strBranchcode",strBranchTypecode )
//            i.putExtra("strfromdate",tv_fromdate.text.toString())
//            i.putExtra("strtodate",tv_todate.text.toString())
//            i.putExtra("struserid",strUserId)
//            startActivity(i)


        }
    }
}