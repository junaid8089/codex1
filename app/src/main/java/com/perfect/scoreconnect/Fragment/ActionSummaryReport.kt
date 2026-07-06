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
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.UserListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Model.AreaModel
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.UserModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.fragment_action_report.edt_txt_module
import kotlinx.android.synthetic.main.fragment_action_report.edt_txt_reporttype
import kotlinx.android.synthetic.main.fragment_action_report.tv_fromdate
import kotlinx.android.synthetic.main.fragment_action_report.tv_todate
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
import java.util.Calendar
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class ActionSummaryReport : Fragment(), View.OnClickListener {

    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var strModule:String?=""
    private var strSubModule:String?=""
    private var strType:String?=""
    private var strSubType:String?=""
    private var strtodate:String?=""
    private var strfromdate:String?=""
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var edt_txt_branch:EditText? =null
    private var edt_txt_assignedto:EditText? =null
    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""
    private var textlength = 0
    private var etxtsearch:EditText? =null
    private var strUserId:String?=""
    private var list_view: ListView?=null
    private var array_sort1 =ArrayList<BranchtypeModel>()
    private var sadapter1: BranchtypeListAdapter? = null
    private var llsearchs:LinearLayout? =null
    private var list_view4: ListView?=null
    private var array_sort4 = java.util.ArrayList<UserModel>()
    private var searchNamesArrayList4 = java.util.ArrayList<UserModel>()
    private var sadapter4: UserListAdapter? = null
    private var strUserName:String?=""
    private var searchNamesArrayList1 = ArrayList<BranchtypeModel>()
    private var searchNamesArrayList = ArrayList<AreaModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_action_report, container, false)
        setRegViews(rootView)
        hideAssigne()
        return rootView
    }

    private fun hideAssigne() {

        val strUserIds =context!!.getSharedPreferences(Config.SHARED_PREF19, 0)
        strUserId = strUserIds.getString("strUserId", null)

        val CustomerNameSP = context!!.getSharedPreferences(Config.SHARED_PREF4,0)

        Log.e("TAG","Userpref   ")
        val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e("TAG","Userpref   "+Userpref.getString("UserType",null))
        if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "1" ) {
            edt_txt_assignedto!!.visibility=View.VISIBLE

            val CustBranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10, 0)
            edt_txt_branch!!.setText(CustBranchSP.getString("Branch", null))
            strBranchtype=CustBranchSP.getString("Branch", null)
            val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
            strBranchTypecode = CustBranchCode.getString("BranchCode", null)
            edt_txt_assignedto!!.setText(""+CustomerNameSP.getString("CustomerName",""))
           // strUserId = ""


        }
        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "2" ) {
            edt_txt_assignedto!!.visibility=View.VISIBLE

            edt_txt_branch!!.isEnabled = false
            val CustBranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10, 0)
            edt_txt_branch!!.setText(CustBranchSP.getString("Branch", null))
            strBranchtype=CustBranchSP.getString("Branch", null)
            val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
            strBranchTypecode = CustBranchCode.getString("BranchCode", null)
            edt_txt_assignedto!!.setText(""+CustomerNameSP.getString("CustomerName",""))
           // strUserId = ""


        }
        else {
//            edt_txt_assignedto!!.visibility=View.GONE
            edt_txt_assignedto!!.visibility=View.VISIBLE
            edt_txt_branch!!.isEnabled = false
            val CustBranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10, 0)
            edt_txt_branch!!.setText(CustBranchSP.getString("Branch", null))
            strBranchtype=CustBranchSP.getString("Branch", null)
            val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
            strBranchTypecode = CustBranchCode.getString("BranchCode", null)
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
            val listItem = resources.getStringArray(R.array.modulereport1)
            val adapter = ArrayAdapter(context!!,R.layout.spinner_item, android.R.id.text1, listItem )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_module.setText(value)
                if (position == 0) {
                    strModule = "Member Loan"
                    strSubModule = "TLML"
                }
                if (position == 1) {
                    strModule = "Cash Credit Loan"
                    strSubModule = "TLOD"
                }
                if (position == 2) {
                    strModule = "Group Deposit Scheme"
                    strSubModule = "ODGD"
                }
                if (position == 3) {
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

    private fun getReportType() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            val inflater1 = context!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.report_type_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
            var listItem: Array<out String>? =null
            if (Userpref.getString("UserType", null) != null &&
                !Userpref.getString("UserType", null)!!.isEmpty() &&
                Userpref.getString("UserType", null) == "1" ) {
                listItem = resources.getStringArray(R.array.reportAdmin)
            }
            else{
                listItem = resources.getStringArray(R.array.report)
            }
            Log.e("TAG","listItem   2081   "+listItem)
            val adapter = ArrayAdapter(context!!,R.layout.spinner_item, android.R.id.text1, listItem )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_reporttype.setText(value)
                if (position == 0) {
                    strType = "Call Report"
                    strSubType = "1"
                }
                if (position == 1) {
                    strType = "Site Visit Report"
                    strSubType = "2"
                }
                if (position == 2) {
                    strType = "Text Message Send Report"
                    strSubType = "3"
                }
                if (position == 3) {
                    strType = "Email Send Report"
                    strSubType = "4"
                }
                if (position == 4) {
                    strType = "Site Verification Report"
                    strSubType = "6"
                }
                if (position == 5) {
                    strType = "Monitoring Report"
                    strSubType = "7"
                }
//                if (position == 5) {
//                    strType = "Social Media Send Report"
//                    strSubType = "5"
//                }

                Log.e("TAG","listItem   2082   "+strType+"  :   "+strSubType)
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
        val edt_txt_reporttype = rootView.findViewById(R.id.edt_txt_reporttype) as EditText
        val tv_todate = rootView.findViewById(R.id.tv_todate) as EditText
        val tv_fromdate = rootView.findViewById(R.id.tv_fromdate) as EditText
        val btnReset = rootView.findViewById(R.id.btnReset) as Button
        val btnSubmit = rootView.findViewById(R.id.btnSubmit) as Button
        edt_txt_assignedto=rootView.findViewById<EditText>(R.id.edt_txt_assignedto)as EditText
        edt_txt_module.setOnClickListener(this)
        edt_txt_module.keyListener=null
        edt_txt_branch!!.setOnClickListener(this)
        edt_txt_branch!!.keyListener=null
        tv_todate.setOnClickListener(this)
        tv_todate.keyListener=null
        tv_fromdate.setOnClickListener(this)
        tv_fromdate.keyListener=null
        edt_txt_reporttype.setOnClickListener(this)
        edt_txt_reporttype.keyListener=null
        btnReset.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)

        edt_txt_assignedto!!.setOnClickListener(this)
        edt_txt_assignedto!!.keyListener=null

        val sdf = SimpleDateFormat("dd-M-yyyy")
        val currentDate = sdf.format(Date())
        tv_fromdate.setText(""+currentDate)
        tv_todate.setText(""+currentDate)
    }

    private fun getConsolatedList() {
        when(activity?.let { ConnectivityUtils.isConnected(it) }) {
            true -> {
                val CommonAPIpref: SharedPreferences = activity!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = activity!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = activity!!.getApplicationContext()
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


                        if(tv_fromdate.text.toString().isEmpty()){
                            strfromdate=""
                        }else {
                            val parser = SimpleDateFormat("dd-MM-yyyy")
                            val formatter = SimpleDateFormat("yyyy-MM-dd")
                            strfromdate=formatter.format(parser.parse(tv_fromdate.text.toString()))
                        }
                        if(tv_todate.text.toString().isEmpty()){
                            strtodate=""
                        }else {
                            val parser = SimpleDateFormat("dd-MM-yyyy")
                            val formatter = SimpleDateFormat("yyyy-MM-dd")
                            strtodate= formatter.format(parser.parse(tv_todate.text.toString()))
                        }

                        val FK_OdMonUsers = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

//                        val strUserIds =context!!.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        val strUserId = strUserIds.getString("strUserId", null)

                        requestObject1.put("Reqmode","3")
                        requestObject1.put("Submode",strSubType)
                        requestObject1.put("SubModule",strSubModule)
                        requestObject1.put("BranchCode",strBranchTypecode)
                        requestObject1.put("FromDate",strfromdate)
                        requestObject1.put("Todate",strtodate)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("User_ID", strUserId)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("requestObject1","requestObject1  252   "+requestObject1)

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
                    val call = apiService.getUserWiseActionDetailsRpt("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("UserWiseActionDetailsRpt")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jarray = jobjt.getJSONArray("UserWiseActionDetailsList")
                                    if(jarray.length()>0) {
                               /*         val lLayout = GridLayoutManager(activity, 1)
                                        rvActionSummarylist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                        rvActionSummarylist!!.setHasFixedSize(true)
                                        // val adapter = activity?.let { ToDueListAdapter(it, jarray) }
                                        val adapter = activity?.let { ActionSummaryReportAdapter(it, jarray) }
                                        rvActionSummarylist!!.adapter = adapter*/
                                        val i = Intent(context, ActionSummaryReportActivity::class.java)
                                        i.putExtra("jarray",jarray.toString() )
                                        i.putExtra("reporttype",strType )
                                        startActivity(i)
                                    }else{
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("No Data Found.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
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
        val caInput = requireActivity().applicationContext.assets.open(Config.CERT_NAME)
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
                Config.Utils.hideSoftKeyBoard(requireContext(),v)
                strModule = ""
                strSubModule = ""
                getModule()
            }
            R.id.edt_txt_branch->{
                Config.Utils.hideSoftKeyBoard(requireContext(),v)
                Log.e("TAG","edt_txt_branch   596     ")
              //  Config.disableClick(v)
                strBranchTypecode=""
                strBranchtype=""
                getBranchType()
            }
            R.id.edt_txt_reporttype->{
                Config.Utils.hideSoftKeyBoard(requireContext(),v)
                strType = ""
                strSubType = ""
                getReportType()
            }
            R.id.tv_fromdate->{
                dateSelector1()
            }
            R.id.tv_todate->{
                dateSelector2()
            }
            R.id.btnReset->{
                resetAll()
            }
            R.id.btnSubmit->{
//                Log.e("TAG","btnSubmit   596     ")
//                v.disableClickTemporarily()
                validation()
            }
            R.id.edt_txt_assignedto->{
                Config.Utils.hideSoftKeyBoard(requireContext(),v)
                if (strBranchTypecode!!.isEmpty()){
                    Toast.makeText(activity,"Select Branch ",Toast.LENGTH_LONG).show()
                }else{
                    Log.e("TAG","edt_txt_assignedto   596     ")
                  //  Config.disableClick(v)
                    getUser()
                }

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
         else if(strType!!.isEmpty()){
             val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context,R.style.MyDialogTheme)
             dialogBuilder.setMessage("Please Select Report Type.")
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
                getConsolatedList()
            }
     }

    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            context!!,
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
        val datePickerDialog = DatePickerDialog(
            context!!,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_todate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                strtodate= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }

    private fun resetAll(){

        strModule=""
        strSubModule=""
        strType=""
        strSubType=""
        strtodate=""
        strfromdate=""

        strUserId = ""
        strBranchTypecode=""
        strBranchtype=""
        edt_txt_branch!!.text=null
        edt_txt_assignedto!!.text = null
        edt_txt_module.text=null
        edt_txt_reporttype.text=null
        tv_fromdate.text=null
        tv_todate.text=null

        hideAssigne()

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
                                            strBranchtype=array_sort1[position].BranchName
                                            strBranchTypecode=array_sort1[position].BranchCode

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

//                                            edt_txt_assignedto!!.setText("")
//                                            strUserName=""
//                                            strUserId=""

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
                progressDialog!!.setCanceledOnTouchOutside(false)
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

                                       //     llconsolatedlist.visibility = View.GONE
                                            Config.Utils.hideSoftKeyBoard(context!!,view)
                                            array_sort4.get(position).UserName
                                            edt_txt_assignedto!!.setText(array_sort4[position].UserName)
                                            strUserName=array_sort4[position].UserName
                                            strUserId=array_sort4[position].User_ID

                                            Log.e("TAG","strUserIdstrUserName   "+strUserName+"  "+strUserId);


                                            dialog.dismiss()


                                        })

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


}