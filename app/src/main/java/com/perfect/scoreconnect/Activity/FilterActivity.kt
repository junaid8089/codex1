package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnTouchListener
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.AccounttypeListAdapter
import com.perfect.scoreconnect.Adapter.AreaListAdapter
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.ModuleListAdapter
import com.perfect.scoreconnect.Adapter.FilterOptionAdapter
import com.perfect.scoreconnect.Adapter.UserAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.Config.disableClick
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AccounttypeModel
import com.perfect.scoreconnect.Model.AreaModel
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.FilterOptionModel
import com.perfect.scoreconnect.Model.ModuleModel
import com.perfect.scoreconnect.Model.UserlistModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_filter.admin_info_detail
import kotlinx.android.synthetic.main.activity_filter.edt_txt_accType
import kotlinx.android.synthetic.main.activity_filter.edt_txt_area
import kotlinx.android.synthetic.main.activity_filter.edt_txt_branch
import kotlinx.android.synthetic.main.activity_filter.edt_txt_callstatus
import kotlinx.android.synthetic.main.activity_filter.edt_txt_cheked
import kotlinx.android.synthetic.main.activity_filter.edt_txt_last_call
import kotlinx.android.synthetic.main.activity_filter.edt_txt_memberno
import kotlinx.android.synthetic.main.activity_filter.edt_txt_memberno_pop
import kotlinx.android.synthetic.main.activity_filter.edt_txt_mobile
import kotlinx.android.synthetic.main.activity_filter.edt_txt_module
import kotlinx.android.synthetic.main.activity_filter.edt_txt_name
import kotlinx.android.synthetic.main.activity_filter.edt_txt_pending
import kotlinx.android.synthetic.main.activity_filter.edt_txt_pendingInstallment
import kotlinx.android.synthetic.main.activity_filter.edt_txt_risktype
import kotlinx.android.synthetic.main.activity_filter.edt_txt_sitevisit
import kotlinx.android.synthetic.main.activity_filter.etxt_custname
import kotlinx.android.synthetic.main.activity_filter.etxt_duedate
import kotlinx.android.synthetic.main.activity_filter.imHome
import kotlinx.android.synthetic.main.activity_filter.imback
import kotlinx.android.synthetic.main.activity_filter.img_clear
import kotlinx.android.synthetic.main.activity_filter.img_exclamation
import kotlinx.android.synthetic.main.activity_filter.llOverdue
import kotlinx.android.synthetic.main.activity_filter.llProceed
import kotlinx.android.synthetic.main.activity_filter.llReset
import kotlinx.android.synthetic.main.activity_filter.llbranch
import kotlinx.android.synthetic.main.activity_filter.rb_branch
import kotlinx.android.synthetic.main.activity_filter.rb_staff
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
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class FilterActivity : BaseActivity() , View.OnClickListener {

    val TAG: String = "FilterActivity"
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var modulejarray: JSONArray? = JSONArray()
    private var accountjarray: JSONArray? = null
    private var areajarray: JSONArray? = null
    private var strSiteVisit:String?=""
    public var nomoduleData:String?="no"
    private var strSiteVisitname:String?=""
    private var strModule:String?=""
    private var strSubModule:String?=""
    private var strTypecode:String?=""
    private var strCallStatus:String?=""
    private var strCallStatusname:String?=""
    private var strAccounttype:String?=""
    private var strRisktype:String?=""
    private var strRiskname:String?=""
    private var strArea:String?=""
    private var strAreaName:String?=""
    private var strPendingInst:String?=""
    private var strPendingInstname:String?=""
    private var PendingInstcriteria:String?=">="
    private var strAssigniname:String?=">="
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var list_view: ListView?=null
    private var array_sort =ArrayList<AreaModel>()
    private var searchNamesArrayList = ArrayList<AreaModel>()
    private var sadapter: AreaListAdapter? = null
    var date:String=""
    private var array_sort1 =ArrayList<AccounttypeModel>()
    private var searchNamesArrayList1 = ArrayList<AccounttypeModel>()
    private var sadapter1: AccounttypeListAdapter? = null
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1

    private var array_sort2 =ArrayList<ModuleModel>()
    private var searchNamesArrayList2 = ArrayList<ModuleModel>()
    private var sadapter2: ModuleListAdapter? = null

    private var textlength = 0
    private var etxtsearch:EditText? =null


    private var llsearchs:LinearLayout? =null
    private var  spinner:Spinner? =null


    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""
    private var array_sort3 = java.util.ArrayList<BranchtypeModel>()
    private var searchNamesArrayList3 = java.util.ArrayList<BranchtypeModel>()
    private var sadapter3: BranchtypeListAdapter? = null

    private var list_view3: ListView?=null
    private var strUserName:String?=""
    private var strUserId:String?=""

    private var list_view4: ListView?=null
    private var array_sort4 = java.util.ArrayList<UserlistModel>()
    private var searchNamesArrayList4 = java.util.ArrayList<UserlistModel>()
    private var sadapter4: UserAdapter? = null
    private var assigneeListLoaded = false
    private var lvAssigneeInline: ListView? = null
    private var tvAssigneeSelected: android.widget.TextView? = null

    // Branch panel inline views
    private var lvBranchList: ListView? = null
    private var lvBranchAssigneeList: ListView? = null
    private var tvBranchAssigneeSelected: android.widget.TextView? = null
    private var adapterBranchList: FilterOptionAdapter? = null
    private var adapterBranchAssigneeInline: UserAdapter? = null
    private var searchBranchArrayFull = java.util.ArrayList<BranchtypeModel>()
    private var searchBranchAssigneeArrayFull = java.util.ArrayList<UserlistModel>()
    private var branchListLoaded = false
    private var branchAssigneeListLoaded = false
    private var selectedBranchCode: String = ""

    // Inline filter list views + adapters (Module, AccType, CallStatus, SiteVisit, RiskType, Area)
    private var lvModuleList: ListView? = null
    private var lvAcctypeList: ListView? = null
    private var lvCallstatusList: ListView? = null
    private var lvSitevisitList: ListView? = null
    private var lvRisktypeList: ListView? = null
    private var lvAreaList: ListView? = null
    private var lvMembertypeList: ListView? = null
    private var lvPendinginstList: ListView? = null
    private var adapterModule: FilterOptionAdapter? = null
    private var adapterAcctype: FilterOptionAdapter? = null
    private var adapterCallstatus: FilterOptionAdapter? = null
    private var adapterSitevisit: FilterOptionAdapter? = null
    private var adapterRisktype: FilterOptionAdapter? = null
    private var adapterArea: FilterOptionAdapter? = null
    private var adapterMembertype: FilterOptionAdapter? = null
    private var adapterPendinginst: FilterOptionAdapter? = null
    private var allModuleOptions = ArrayList<FilterOptionModel>()
    private var allAcctypeOptions = ArrayList<FilterOptionModel>()
    private var allAreaOptions = ArrayList<FilterOptionModel>()

    private var strAdminMode:String?=""

    private var strMemberNo:String?=""
    private var AdminFilterType:String?="1"
    private var DueDateMode:String?=""  // 0 = date , 1 = day
    private var selectedDateChipId: Int? = null  // tracks which quick-date chip is highlighted




//    private var admin_info_detail: CardView?=null
////    private var edt_txt_name: EditText? =null
////    private var edt_txt_branch: EditText? =null
    private var edt_txt_assignedto: EditText? =null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_filter)

        Log.e(TAG,"199999999")

        applyColorTheme()
        setupFilterPanel()
        applyColorTheme() // re-apply after inline panels are wired
        checkLocationPermission()
        try {
            setRegViews()
            hideAdminMode()
            etxt_duedate!!.setOnTouchListener(OnTouchListener { v, event ->
                false
            })

            Log.e("HHHHHH", "BASE_URL   " + Config.BASE_URL)
            val PendingInstalment = arrayListOf<String>()
            // Wire RadioGroup for pending criteria (replaces spinner)
            findViewById<android.widget.RadioGroup>(R.id.rg_pending_criteria)
                ?.setOnCheckedChangeListener { _, checkedId ->
                    PendingInstcriteria = when (checkedId) {
                        R.id.rb_gte -> ">="
                        R.id.rb_lte -> "<="
                        R.id.rb_eq  -> "="
                        R.id.rb_lt  -> "<"
                        R.id.rb_gt  -> ">"
                        else -> ">="
                    }
                }


            etxt_duedate.addTextChangedListener(object : TextWatcher {

                override fun afterTextChanged(s: Editable) {

                }

                override fun beforeTextChanged(
                    s: CharSequence, start: Int,
                    count: Int, after: Int
                ) {

                }

                override fun onTextChanged(
                    s: CharSequence, start: Int,
                    before: Int, count: Int
                ) {
                    val strduedate = etxt_duedate.text.toString()
                    if (strduedate.equals("")){
                        img_clear.visibility = View.GONE
                        img_exclamation.visibility = View.VISIBLE
                    }else{
                        img_clear.visibility = View.VISIBLE
                        img_exclamation.visibility = View.GONE
                    }
                }
            })


            val rb_staff = findViewById<RadioButton>(R.id.rb_staff)
            rb_staff.setOnClickListener {
                AdminFilterType = "2"
                llbranch.visibility = View.GONE
                // Hide branch list section for Staff Wise
                findViewById<android.view.View>(R.id.ll_branch_section)?.visibility = View.GONE
                // Clear branch selection
                selectedBranchCode = ""
                strBranchTypecode = ""
                strBranchtype = ""
                edt_txt_branch.setText("")
                adapterBranchList?.selectedId = null
                adapterBranchList?.notifyDataSetChanged()
                // Clear assignee selection
                edt_txt_assignedto?.setText("")
                tvBranchAssigneeSelected?.text = ""
                strUserId = ""
                strUserName = ""
                // Staff-wise: no branch needed, show assignee section immediately
                findViewById<android.view.View>(R.id.ll_branch_assignee_section)?.visibility = View.VISIBLE
                findViewById<android.view.View>(R.id.view_branch_divider)?.visibility = View.VISIBLE
                branchAssigneeListLoaded = false
                loadBranchAssigneeListInline()
            }
            val rb_branch = findViewById<RadioButton>(R.id.rb_branch)
            rb_branch.setOnClickListener {
                AdminFilterType = "1"
                llbranch.visibility = View.GONE
                // Show branch list section for Branch Wise
                findViewById<android.view.View>(R.id.ll_branch_section)?.visibility = View.VISIBLE
                // Hide assignee section until a branch is selected
                findViewById<android.view.View>(R.id.ll_branch_assignee_section)?.visibility = View.GONE
                findViewById<android.view.View>(R.id.view_branch_divider)?.visibility = View.GONE
                edt_txt_assignedto?.setText("")
                tvBranchAssigneeSelected?.text = ""
                strUserId = ""
                strUserName = ""
                hideAdminMode()
            }

        }catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun getPendingInstallment() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.pendinginst_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.pendinginst)
            val adapter = ArrayAdapter(
                    this,
                    R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_pendingInstallment.setText(value)
                if (position == 0) {
                    strPendingInst = "0"
                    strPendingInstname = "All"
                    llOverdue.visibility = View.GONE
                }
                if (position == 1) {
                    strPendingInst = "2"
                    strPendingInstname = "Full OD"
                    llOverdue.visibility = View.GONE
                }
                if (position == 2) {
                    strPendingInst = "1"
                    strPendingInstname = "Installment OD"
                    llOverdue.visibility = View.VISIBLE
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun getCallStatus() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.callstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            listView.emptyView = layout.findViewById(R.id.tv_no_data)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
            val isDarkCallStatus = ThemeManager.isDarkMode(this)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyAgentNotePopup(layout, isDarkCallStatus)
            val listItem = resources.getStringArray(R.array.callstatus)
            val adapter = object : ArrayAdapter<String>(
                this, R.layout.spinner_item, android.R.id.text1, listItem
            ) {
                override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                    val v = super.getView(position, convertView, parent)
                    val tv = v.findViewById<TextView>(android.R.id.text1)
                    val textColor = android.graphics.Color.parseColor(if (isDarkCallStatus) "#E8EDF5" else "#1F2933")
                    tv?.setTextColor(textColor)
                    tv?.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(textColor)
                    return v
                }
            }
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_callstatus.setText(value)
                when (listItem.indexOf(value)) {
                    0 -> {
                        strCallStatus = "0"
                        strCallStatusname = "All"
                    }
                    1 -> {
                        strCallStatus = "1"
                        strCallStatusname = "Attended"
                    }
                    2 -> {
                        strCallStatus = "2"
                        strCallStatusname = "Not connected"
                    }
                    3 -> {
                        strCallStatus = "3"
                        strCallStatusname = "Not Attended"
                    }
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyAgentNotePopup(layout, isDarkCallStatus, alertDialog.window)
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun getSitevisitStatus() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.sitevisitstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.sitevisitstatus)
            val adapter = ArrayAdapter(
                    this,
                    R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_sitevisit.setText(value)
                if (position == 0) {
                    strSiteVisit = "0"
                    strSiteVisitname = "All"
                }
                if (position == 1) {
                    strSiteVisit = "2"
                    strSiteVisitname = "Need Site Visit"
                }
                if (position == 2) {
                    strSiteVisit = "3"
                    strSiteVisitname = "Site Visited"
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun getRisk() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.riskstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            listView.emptyView = layout.findViewById(R.id.tv_no_data)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
            val isDarkRisk = ThemeManager.isDarkMode(this)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyAgentNotePopup(layout, isDarkRisk)
            val listItem = resources.getStringArray(R.array.risktype)
            val adapter = object : ArrayAdapter<String>(
                this, R.layout.spinner_item, android.R.id.text1, listItem
            ) {
                override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                    val v = super.getView(position, convertView, parent)
                    val tv = v.findViewById<TextView>(android.R.id.text1)
                    val textColor = android.graphics.Color.parseColor(if (isDarkRisk) "#E8EDF5" else "#1F2933")
                    tv?.setTextColor(textColor)
                    tv?.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(textColor)
                    return v
                }
            }
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_risktype.setText(value)
                when (listItem.indexOf(value)) {
                    0 -> {
                        strRisktype = "0"
                        strRiskname = "All"
                    }
                    1 -> {
                        strRisktype = "1"
                        strRiskname = "High"
                    }
                    2 -> {
                        strRisktype = "2"
                        strRiskname = "Medium"
                    }
                    3 -> {
                        strRisktype = "3"
                        strRiskname = "Low"
                    }
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyAgentNotePopup(layout, isDarkRisk, alertDialog.window)
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    /* private fun getModule() {
         try {
             val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
             val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
             val layout = inflater1.inflate(R.layout.module_popup, null)
             val listView  = layout.findViewById<ListView>(R.id.listView)
             builder.setView(layout)
             val alertDialog = builder.create()
             val listItem = resources.getStringArray(R.array.module)
             val adapter = ArrayAdapter(
                 this,
                 R.layout.spinner_item, android.R.id.text1, listItem
             )
             listView.setAdapter(adapter)
             listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                 // TODO Auto-generated method stub
                 val value = adapter.getItem(position)
                 edt_txt_module.setText(value)
                 if (position == 0) {
                     strModule = "Member Loan"
                     strSubModule = "TLML"
                     edt_txt_accType.text=null
                 }
                 if (position == 1) {
                     strModule = "Cash Credit Loan"
                     strSubModule = "TLOD"
                     edt_txt_accType.text=null
                 }
                 if (position == 2) {
                     strModule = "Group Deposit Scheme"
                     strSubModule = "ODGD"
                     edt_txt_accType.text=null
                 }
                 alertDialog.dismiss()
             })
             alertDialog.show()
         } catch (e: Exception) {
             e.printStackTrace()
         }
     }*/


    private fun setData(subModule: String) {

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
                progressDialog = ProgressDialog(this@FilterActivity, R.style.Progress)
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
                        requestObject1.put("SubModule", subModule)
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getModuleTypeAreaAndPendingInst("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                Log.e(TAG, "onResponse  454  " + response.body())
                                val jobj = jObject.getJSONObject("ModuleTypeAreaAndPendingInst")

                                if (jObject.getInt("StatusCode").equals(0)) {

                                    if (jobj.getString("ModuleTypeDetailsLists") != "null") {
                                        accountjarray = jobj.getJSONArray("ModuleTypeDetailsLists")
                                        // Build inline acctype list
                                        allAcctypeOptions.clear()
                                        for (k in 0 until accountjarray!!.length()) {
                                            val jo = accountjarray!!.getJSONObject(k)
                                            allAcctypeOptions.add(FilterOptionModel(jo.getString("TypeCode"), jo.getString("TypeName")))
                                        }
                                        val isDarkA = ThemeManager.isDarkMode(this@FilterActivity)
                                        adapterAcctype = FilterOptionAdapter(this@FilterActivity, ArrayList(allAcctypeOptions), isDarkA)
                                        lvAcctypeList?.adapter = adapterAcctype
                                        lvAcctypeList?.setOnItemClickListener { _, view, position, _ ->
                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            val item = allAcctypeOptions[position]
                                            edt_txt_accType.setText(item.label)
                                            strAccounttype = item.label
                                            strTypecode = item.id
                                            adapterAcctype?.selectedId = item.id
                                            adapterAcctype?.notifyDataSetChanged()
                                        }
                                        // Auto-select if only one
                                        if (accountjarray!!.length() == 1) {
                                            val jo = accountjarray!!.getJSONObject(0)
                                            edt_txt_accType.setText(jo.getString("TypeName"))
                                            strAccounttype = jo.getString("TypeName")
                                            strTypecode = jo.getString("TypeCode")
                                            adapterAcctype?.selectedId = jo.getString("TypeCode")
                                            adapterAcctype?.notifyDataSetChanged()
                                        }
                                    }

                                    if (jobj.getString("AreaDetailsList") != "null") {
                                        areajarray = jobj.getJSONArray("AreaDetailsList")
                                        allAreaOptions.clear()
                                        for (k in 0 until areajarray!!.length()) {
                                            val jo = areajarray!!.getJSONObject(k)
                                            allAreaOptions.add(FilterOptionModel(jo.getString("ID_Area"), jo.getString("AreaName")))
                                        }
                                        val isDarkAr = ThemeManager.isDarkMode(this@FilterActivity)
                                        adapterArea = FilterOptionAdapter(this@FilterActivity, ArrayList(allAreaOptions), isDarkAr)
                                        lvAreaList?.adapter = adapterArea
                                        lvAreaList?.setOnItemClickListener { _, view, position, _ ->
                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            val item = allAreaOptions[position]
                                            edt_txt_area.setText(item.label)
                                            strAreaName = item.label
                                            strArea = item.id
                                            adapterArea?.selectedId = item.id
                                            adapterArea?.notifyDataSetChanged()
                                        }
                                        // Auto-select if only one
                                        if (areajarray!!.length() == 1) {
                                            val jo = areajarray!!.getJSONObject(0)
                                            edt_txt_area.setText(jo.getString("AreaName"))
                                            strAreaName = jo.getString("AreaName")
                                            strArea = jo.getString("ID_Area")
                                            adapterArea?.selectedId = jo.getString("ID_Area")
                                            adapterArea?.notifyDataSetChanged()
                                        }
                                    }

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@FilterActivity)
                                                startActivity(Intent(this@FilterActivity, SplashActivity::class.java))
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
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
                                    edt_txt_accType.setOnClickListener(this@FilterActivity)
                                    edt_txt_area.setOnClickListener(this@FilterActivity)
                                }

                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun getModuleList() {
        modulejarray = JSONArray()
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
                progressDialog = ProgressDialog(this@FilterActivity, R.style.Progress)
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
//                        val strUserId =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserId)
                        requestObject1.put("BranchCode", strBranchTypecode)
                        requestObject1.put("IsDemandCount", "0")


                        Log.e(TAG, "requestObject1  594     " + requestObject1.toString())

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getModuleDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                Log.e(TAG, "BODY   616  " + response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                val jobj = jObject.getJSONObject("ModuleDetails")

                                if (jObject.getInt("StatusCode").equals(0)) {
                                    if (jobj.getString("ModuleDetailsList") == "null") {
                                        edt_txt_module.setOnClickListener(this@FilterActivity)
                                    } else {
                                        modulejarray = jobj.getJSONArray("ModuleDetailsList")
                                        Log.e(TAG, "modulejarray   628  " + modulejarray!!.length())

                                        // Build inline module list
                                        allModuleOptions.clear()
                                        for (k in 0 until modulejarray!!.length()) {
                                            val jo = modulejarray!!.getJSONObject(k)
                                            allModuleOptions.add(FilterOptionModel(jo.getString("SubModule"), jo.getString("Name")))
                                        }
                                        val isDarkM = ThemeManager.isDarkMode(this@FilterActivity)
                                        adapterModule = FilterOptionAdapter(this@FilterActivity, ArrayList(allModuleOptions), isDarkM)
                                        lvModuleList?.adapter = adapterModule
                                        lvModuleList?.setOnItemClickListener { _, view, position, _ ->
                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            val item = allModuleOptions[position]
                                            edt_txt_module.setText(item.label)
                                            strModule = item.label
                                            strSubModule = item.id
                                            edt_txt_accType.text = null
                                            edt_txt_area.text = null
                                            adapterModule?.selectedId = item.id
                                            adapterModule?.notifyDataSetChanged()
                                            adapterAcctype?.selectedId = null
                                            adapterAcctype?.notifyDataSetChanged()
                                            adapterArea?.selectedId = null
                                            adapterArea?.notifyDataSetChanged()
                                            setData(item.id)
                                        }
                                        // Auto-select if only one module
                                        if (modulejarray!!.length() == 1) {
                                            val jo = modulejarray!!.getJSONObject(0)
                                            edt_txt_module.setText(jo.getString("Name"))
                                            strModule = jo.getString("Name")
                                            strSubModule = jo.getString("SubModule")
                                            adapterModule?.selectedId = jo.getString("SubModule")
                                            adapterModule?.notifyDataSetChanged()
                                            setData(jo.getString("SubModule"))
                                        }


                                    }

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@FilterActivity)
                                                startActivity(Intent(this@FilterActivity, SplashActivity::class.java))
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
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
                                    edt_txt_module.setOnClickListener(this@FilterActivity)
                                }


                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun getModule() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity)
            val inflater1 =
                    this@FilterActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.searchmodule_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            /*  val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
              tv_popuptitle.setText("Choose Area")*/
            builder.setView(layout)
            val alertDialog = builder.create()
            getMdulesList(alertDialog, modulejarray)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getMdulesList(dialog: AlertDialog, jarray: JSONArray?) {
        array_sort2 = java.util.ArrayList<ModuleModel>()
        array_sort2 = ArrayList<ModuleModel>()
        searchNamesArrayList2 = ArrayList<ModuleModel>()
        for (k in 0 until jarray!!.length()) {
            val jsonObject = jarray!!.getJSONObject(k)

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
        sadapter2 = ModuleListAdapter(this@FilterActivity, array_sort2)
        list_view!!.setAdapter(sadapter2)
        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
            array_sort2.get(position).Name
            edt_txt_module.setText(array_sort2[position].Name)
            strModule = array_sort2[position].Name
            strSubModule = array_sort2[position].SubModule
            edt_txt_accType.text = null
            edt_txt_area.text = null
            dialog.dismiss()
        })
    }

//    private fun getArea() {
//        try {
//            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity)
//            val inflater1 =
//                    this@FilterActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            val layout = inflater1.inflate(R.layout.searcharea_popup, null)
//            list_view = layout.findViewById(R.id.list_view)
//            etxtsearch  = layout.findViewById(R.id.etsearch)
//            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
//            tv_popuptitle.setText("Choose Area")
//            builder.setView(layout)
//
//            val alertDialog = builder.create()
////            getAreaList(alertDialog)
//            alertDialog.show()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }

    private fun getAreaList() {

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
                progressDialog = ProgressDialog(this@FilterActivity, R.style.Progress)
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
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                       // requestObject1.put("User_ID", strUserId)
                        requestObject1.put("SubModule", strSubModule)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)


                        Log.e(TAG,"requestObject1   8801   "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getAreaDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e(TAG,"response   8802   "+response.body())
                                val jobj = jObject.getJSONObject("AreaDetails")

//                                if (jObject.getInt("StatusCode").equals(0)) {
//                                    if (jobj.getString("AreaDetailsList") == "null") {
//                                    } else {
//                                        val jarray = jobj.getJSONArray("AreaDetailsList")
//                                        //  array_sort = java.util.ArrayList<AreaModel>()
//                                        array_sort = ArrayList<AreaModel>()
//                                        searchNamesArrayList = ArrayList<AreaModel>()
//                                        for (k in 0 until jarray.length()) {
//                                            val jsonObject = jarray.getJSONObject(k)
//
//                                            searchNamesArrayList.add(
//                                                    AreaModel(
//                                                            jsonObject.getString("ID_Area"),
//                                                            jsonObject.getString("AreaName")
//                                                    )
//                                            )
//                                            array_sort.add(
//                                                    AreaModel(
//                                                            jsonObject.getString("ID_Area"),
//                                                            jsonObject.getString("AreaName")
//                                                    )
//                                            )
//                                        }
//                                        sadapter = AreaListAdapter(this@FilterActivity, array_sort)
//                                        list_view!!.setAdapter(sadapter)
//                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
//
//                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
//                                            array_sort.get(position).areaName
//                                            edt_txt_area.setText(array_sort[position].areaName)
//                                            strAreaName = array_sort[position].areaName
//                                            strArea = array_sort[position].iD_Area
////                                            dialog.dismiss()
//                                        })
//
//                                    }
//                                    etxtsearch!!.addTextChangedListener(object : TextWatcher {
//                                        override fun afterTextChanged(p0: Editable?) {
//                                        }
//
//                                        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
//                                        }
//
//                                        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
//
//                                            list_view!!.setVisibility(View.VISIBLE)
//                                            textlength = etxtsearch!!.text.length
//                                            array_sort.clear()
//                                            for (i in searchNamesArrayList.indices) {
//                                                if (textlength <= searchNamesArrayList[i].areaName!!.length) {
//                                                    if (searchNamesArrayList[i].areaName!!.toLowerCase().trim().contains(
//                                                                    etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
//                                                    ) {
//                                                        array_sort.add(searchNamesArrayList[i])
//                                                    }
//                                                }
//                                            }
//                                            sadapter = AreaListAdapter(this@FilterActivity, array_sort)
//                                            list_view!!.adapter = sadapter
//                                        }
//                                    })
//                                }
                                if (jObject.getInt("StatusCode") == 0) {
                                    if (jobj.getString("AreaDetailsList") != "null" || jobj.getString("AreaDetailsList") != "") {
                                        val jarray = jobj.getJSONArray("AreaDetailsList")
                                        array_sort = ArrayList()
                                        searchNamesArrayList = ArrayList()

                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)
                                            val areaModel = AreaModel(
                                                jsonObject.getString("ID_Area"),
                                                jsonObject.getString("AreaName")
                                            )
                                            array_sort.add(areaModel)
                                            searchNamesArrayList.add(areaModel)
                                        }

                                        // Populate area inline list
                                        allAreaOptions.clear()
                                        for (item in array_sort) {
                                            allAreaOptions.add(FilterOptionModel(item.iD_Area ?: "", item.areaName ?: ""))
                                        }
                                        val isDarkAr2 = ThemeManager.isDarkMode(this@FilterActivity)
                                        adapterArea = FilterOptionAdapter(this@FilterActivity, ArrayList(allAreaOptions), isDarkAr2)
                                        lvAreaList?.adapter = adapterArea
                                        lvAreaList?.setOnItemClickListener { _, view, position, _ ->
                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            val item = allAreaOptions[position]
                                            edt_txt_area.setText(item.label)
                                            strAreaName = item.label
                                            strArea = item.id
                                            adapterArea?.selectedId = item.id
                                            adapterArea?.notifyDataSetChanged()
                                        }
                                    }
                                }
                                else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@FilterActivity)
                                                startActivity(Intent(this@FilterActivity, SplashActivity::class.java))
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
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

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }

    private fun showAreaPopup() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity)
            val inflater = this@FilterActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater.inflate(R.layout.searcharea_popup, null)

            list_view = layout.findViewById(R.id.list_view)
            etxtsearch = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById<TextView>(R.id.tv_popuptitle)
            tv_popuptitle.text = "Choose Area"

            sadapter = AreaListAdapter(this@FilterActivity, array_sort)
            list_view!!.adapter = sadapter

            val alertDialog = builder.setView(layout).create()
            alertDialog.show()

            list_view!!.setOnItemClickListener { _, view, position, _ ->
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                edt_txt_area.setText(array_sort[position].areaName)
                strAreaName = array_sort[position].areaName
                strArea = array_sort[position].iD_Area
                alertDialog.dismiss()
            }

            etxtsearch!!.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {}

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = etxtsearch!!.text.toString().trim().lowercase()
                    array_sort.clear()
                    for (item in searchNamesArrayList) {
                        if (item.areaName!!.lowercase().contains(query)) {
                            array_sort.add(item)
                        }
                    }
                    sadapter = AreaListAdapter(this@FilterActivity, array_sort)
                    list_view!!.adapter = sadapter
                }
            })

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun getAccountType() {
        Log.e(TAG, "getAccountType  967")
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity)
            val inflater1 =
                    this@FilterActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.accounttype_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Choose Account Type")
            builder.setView(layout)
            val alertDialog = builder.create()
            getAccountList(alertDialog)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAccountList(dialog: AlertDialog) {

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
                progressDialog = ProgressDialog(this@FilterActivity, R.style.Progress)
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

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", strSubModule)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
//                        val strUserId =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserId)

                        Log.e(TAG, "requestObject1  1025  " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getAccountType("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            Log.e(TAG, "onResponse  1041  " + response.body())
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobj = jObject.getJSONObject("ModuleTypeDetails")
                                if (jObject.getInt("StatusCode").equals(0)) {
                                    if (jobj.getString("ModuleTypeDetailsList") == "null") {
                                    } else {

                                        searchNamesArrayList1.clear()
                                        array_sort1.clear()

                                        val jarray = jobj.getJSONArray("ModuleTypeDetailsList")
                                        array_sort1 = java.util.ArrayList<AccounttypeModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            searchNamesArrayList1.add(
                                                    AccounttypeModel(
                                                            jsonObject.getString("Id_account"),
                                                            jsonObject.getString("TypeName")
                                                    )
                                            )
                                            array_sort1.add(
                                                    AccounttypeModel(
                                                            jsonObject.getString("Id_account"),
                                                            jsonObject.getString("TypeName")
                                                    )
                                            )
                                        }
                                        sadapter1 = AccounttypeListAdapter(this@FilterActivity, array_sort1)
                                        list_view!!.setAdapter(sadapter1)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            array_sort1.get(position).TypeName
                                            edt_txt_accType.setText(array_sort1[position].TypeName)
                                            strAccounttype = array_sort1[position].TypeName
                                            strTypecode = array_sort1[position].TypeCode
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
                                            for (i in searchNamesArrayList1.indices) {
                                                if (textlength <= searchNamesArrayList1[i].TypeName!!.length) {
                                                    if (searchNamesArrayList1[i].TypeName!!.toLowerCase().trim().contains(
                                                                    etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
                                                    ) {
                                                        array_sort1.clear()
                                                        array_sort1.add(searchNamesArrayList1[i])
                                                    }
                                                }
                                            }
                                            sadapter1 = AccounttypeListAdapter(this@FilterActivity, array_sort1)
                                            list_view!!.adapter = sadapter1
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@FilterActivity)
                                                startActivity(Intent(this@FilterActivity, SplashActivity::class.java))
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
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

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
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

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        llProceed.setOnClickListener(this)
        llReset.setOnClickListener(this)
        edt_txt_callstatus.setOnClickListener(this)
        edt_txt_callstatus.keyListener=null
        edt_txt_sitevisit.setOnClickListener(this)
        edt_txt_sitevisit.keyListener=null
        edt_txt_risktype.setOnClickListener(this)
        edt_txt_risktype.keyListener=null
        edt_txt_module.keyListener=null
        if(nomoduleData.equals("no")){
            edt_txt_module.setOnClickListener(this)
        }
        edt_txt_area.setOnClickListener(this)
        edt_txt_area.keyListener=null
        edt_txt_accType.setOnClickListener(this)
        edt_txt_accType.keyListener=null
        admin_info_detail.findViewById<CardView>(R.id.admin_info_detail)
        // edt_txt_assignedto is a hidden field; selection shown via tvAssigneeSelected
        edt_txt_assignedto = findViewById<EditText>(R.id.edt_txt_assignedto)
        etxt_duedate!!.keyListener=null
        edt_txt_branch.setOnClickListener(this)
        edt_txt_branch.keyListener=null
        edt_txt_cheked.setOnClickListener(this)

        img_clear.setOnClickListener(this)
        img_exclamation.setOnClickListener(this)


      /*  etxt_duedate!!.setOnTouchListener(OnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN ->
                    dateSelector()
            }
            false
        })*/
    }

    private fun hideAdminMode() {
        Log.e(TAG, "Userpref   ")
        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e(TAG, "Userpref   " + Userpref.getString("UserType", null))
        if (Userpref.getString("UserType", null) != null &&
                !Userpref.getString("UserType", null)!!.isEmpty() &&
                Userpref.getString("UserType", null) == "1" ) {
            admin_info_detail.visibility=View.VISIBLE
            rb_staff!!.visibility=View.VISIBLE
            rb_branch!!.visibility=View.VISIBLE
            strAdminMode ="ADMIN"
            edt_txt_cheked.setText("" + strAdminMode)
            headerData()
            Log.i("CHECK 12312 ==",strAdminMode+"\n"+strUserId)
            // Branch-wise is default: hide assignee section until a branch is picked
            if (selectedBranchCode.isEmpty()) {
                findViewById<android.view.View>(R.id.ll_branch_assignee_section)?.visibility = View.GONE
                findViewById<android.view.View>(R.id.view_branch_divider)?.visibility = View.GONE
            }
            if (!branchListLoaded) loadBranchListInline()
//            edt_txt_assignedto!!.setText("ALL")
//            strUserName = "ALL"
//            strUserId = "0"
        }
        else if (Userpref.getString("UserType", null) != null &&
                !Userpref.getString("UserType", null)!!.isEmpty() &&
                Userpref.getString("UserType", null) == "2" ) {
            admin_info_detail.visibility=View.VISIBLE
            strAdminMode ="MANAGER"
            edt_txt_cheked.setText("" + strAdminMode)
            headerData()

            rb_staff!!.visibility=View.VISIBLE
            rb_branch!!.visibility=View.VISIBLE
            // Branch-wise is default: hide assignee section until a branch is picked
            if (selectedBranchCode.isEmpty()) {
                findViewById<android.view.View>(R.id.ll_branch_assignee_section)?.visibility = View.GONE
                findViewById<android.view.View>(R.id.view_branch_divider)?.visibility = View.GONE
            }
            if (!branchListLoaded) loadBranchListInline()

//            edt_txt_assignedto!!.setText("ALL")
//            strUserName = "ALL"
//            strUserId = "0"
        }
        else {
            val CustBranchCode = applicationContext.getSharedPreferences(Config.SHARED_PREF17, 0)
            strBranchTypecode = CustBranchCode.getString("BranchCode", null)

            val strUserIds =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
            strUserId = strUserIds.getString("strUserId", null)

            Log.e(TAG, "Branch  13561 " + strBranchTypecode + "  User   " + strUserId)
            getModuleList()
            rb_staff!!.visibility=View.GONE
            rb_branch!!.visibility=View.GONE
            // Non-admin: hide branch list section (branch is fixed), show only assignee
            findViewById<android.view.View>(R.id.ll_branch_section)?.visibility = View.GONE
            // Load assignee list for their fixed branch
            if (!branchAssigneeListLoaded) loadBranchAssigneeListInline()

        }

    }

    private fun headerData() {
        val CustomerName = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Designation = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Designation.getString("Designation", null)
        edt_txt_name.setText("" + strdata)

        val CustBranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0)
        edt_txt_branch.setText("" + CustBranchSP.getString("Branch", null))

        val CustBranchCode = applicationContext.getSharedPreferences(Config.SHARED_PREF17, 0)
        strBranchTypecode = CustBranchCode.getString("BranchCode", null)

        val strUserIds =applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
        strUserId = strUserIds.getString("strUserId", null)
     //   edt_txt_assignedto.setText("" + strdata)
        Log.i("CHECK 123123 ==",strAdminMode+"\n"+strUserId)
        edt_txt_assignedto!!.setText("ALL")
        tvAssigneeSelected?.text = "ALL"
        strUserName = "ALL"
        strUserId = "0"

        Log.e(TAG, "Branch  13562  " + strBranchTypecode + "  User   " + strUserId)
        getModuleList()

    }


    override fun onClick(v: View) {
        when(v.id){
            R.id.llProceed -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)

                if (edt_txt_memberno_pop.text.toString().isEmpty() && edt_txt_memberno.text.toString().isEmpty()) {
                    strMemberNo = ""
                } else {
                    strMemberNo = edt_txt_memberno_pop.text.toString() + "-" + edt_txt_memberno.text.toString()
                }

                Log.e(TAG, "MEMBER_NOS  " + strMemberNo)
                Log.e(TAG, "strModule 45654654 " + strModule)

                if (!strModule!!.isEmpty()) {
                    if (!edt_txt_mobile.text.toString().isEmpty()) {
                        if (edt_txt_mobile!!.text.toString().isEmpty()) {
                            edt_txt_mobile.setError("Please Enter Mobile Number")
                        } else if (edt_txt_mobile!!.text.toString().isNotEmpty() && edt_txt_mobile!!.text.toString().length != 10) {
                            edt_txt_mobile.setError("Please Enter Valid Mobile Number")
                        }
                        else {

                            intent = Intent(applicationContext, LoanListingActivity::class.java)
                            intent.putExtra("strUserId", strUserId)
                            intent.putExtra("strUserName", strUserName)
                            intent.putExtra("module", strModule)
                            intent.putExtra("strSubModule", strSubModule)
                            intent.putExtra("accountType", strAccounttype)
                            intent.putExtra("TypeCode", strTypecode)
                            intent.putExtra("area", strAreaName)
                            intent.putExtra("areacode", strArea)
                            intent.putExtra("mobile_number", edt_txt_mobile.text.toString())
                            intent.putExtra("pending_installment", edt_txt_pending.text.toString())
                            intent.putExtra("callstatus", strCallStatus)
                            intent.putExtra("last_call", edt_txt_last_call.text.toString())
                            intent.putExtra("AccountStatus", strPendingInst)
                            intent.putExtra("AccountRiskType", strRisktype)
                            intent.putExtra("sitevisit", strSiteVisit)
                            intent.putExtra("strSiteVisitname", strSiteVisitname)
                            intent.putExtra("strCallStatusname", strCallStatusname)
                            intent.putExtra("strRiskname", strRiskname)
                            intent.putExtra("strPendingInstname", strPendingInstname)
                            intent.putExtra("PendingInstcriteria", PendingInstcriteria)
                            intent.putExtra("MemberNumber", strMemberNo)
                            intent.putExtra("CustomerName", etxt_custname.text.toString())
                            intent.putExtra("DueDate", etxt_duedate!!.text.toString())
                            intent.putExtra("DueDateMode", DueDateMode)
                            intent.putExtra("strBranchTypecode", strBranchTypecode)
                           // intent.putExtra("DueDate", "09-03-2022")
                            startActivity(intent)
                            // resetAll()
                        }
                    }
                    else
                    {
                        intent = Intent(applicationContext, LoanListingActivity::class.java)
                        intent.putExtra("strUserId", strUserId)
                        intent.putExtra("strUserName", strUserName)
                        intent.putExtra("module", strModule)
                        intent.putExtra("strSubModule", strSubModule)
                        intent.putExtra("accountType", strAccounttype)
                        intent.putExtra("TypeCode", strTypecode)
                        intent.putExtra("area", strAreaName)
                        intent.putExtra("areacode", strArea)
                        intent.putExtra("mobile_number", edt_txt_mobile.text.toString())
                        intent.putExtra("pending_installment", edt_txt_pending.text.toString())
                        intent.putExtra("callstatus", strCallStatus)
                        intent.putExtra("last_call", edt_txt_last_call.text.toString())
                        intent.putExtra("AccountStatus", strPendingInst)
                        intent.putExtra("AccountRiskType", strRisktype)
                        intent.putExtra("sitevisit", strSiteVisit)
                        intent.putExtra("strSiteVisitname", strSiteVisitname)
                        intent.putExtra("strCallStatusname", strCallStatusname)
                        intent.putExtra("strRiskname", strRiskname)
                        intent.putExtra("strPendingInstname", strPendingInstname)
                        intent.putExtra("PendingInstcriteria", PendingInstcriteria)
                        intent.putExtra("MemberNumber", strMemberNo)
                       // intent.putExtra("MemberNumber", strMemberNo)
                        intent.putExtra("CustomerName", etxt_custname.text.toString())
                        intent.putExtra("DueDate", etxt_duedate!!.text.toString())
                        intent.putExtra("DueDateMode", DueDateMode)
                        intent.putExtra("strBranchTypecode", strBranchTypecode)
                      //  intent.putExtra("DueDate", "09-03-2022")
                        startActivity(intent)
                        // resetAll()
                    }
                } else {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                }
            }

            R.id.edt_txt_branch -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
//                strBranchTypecode = ""
//                strBranchtype = ""
//                strUserId = ""
//                strModule = ""
//                edt_txt_module.setText("")
                getBranchType()

            }
            // edt_txt_assignedto no longer clickable — assignee is selected from inline list
            R.id.edt_txt_cheked -> {
                //headerData()
//                finish();
//                overridePendingTransition(0, 0);
//                startActivity(getIntent());
//                overridePendingTransition(0, 0);
                finish()
                overridePendingTransition(0, 0);
                val refresh = Intent(this, FilterActivity::class.java)
                startActivity(refresh)
                overridePendingTransition(0, 0);

            }
            R.id.edt_txt_callstatus -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                getCallStatus()
            }
            R.id.edt_txt_sitevisit -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                getSitevisitStatus()
            }
            R.id.edt_txt_risktype -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                getRisk()
            }
            R.id.edt_txt_module -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                Config.disableClick(v)

                /*  if(applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0).getString("SubModule", null).equals("null")) {
                      getModule()
                  }*/
                if (strAdminMode!!.isEmpty()) {
                    getModule()
                } else {
                    if (strUserId!!.isEmpty()) {
                        Toast.makeText(applicationContext, "Select Assignee ", Toast.LENGTH_LONG).show()
                    } else {
                        getModule()
                    }
                }


            }
            R.id.edt_txt_area -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
//                if (applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0).getString("AreaName", null).equals("null")) {
//                    getArea()
                    if (!strModule!!.isEmpty()) {
                        getAreaList()
                        disableClick(v)
                    } else {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Please Select Module.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }
//                }
            }
            R.id.edt_txt_accType -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                Config.disableClick(v)
                /*if(applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0).getString("TypeName", null).equals("null")) {
                    if(!strModule!!.isEmpty()) {
                        getAccountType()
                    }
                    else{
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Please Select Module.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                    dialog, id -> dialog.dismiss()
                            })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }
                }*/
                Log.e(TAG, "edt_txt_accType  1490")
                if (!strModule!!.isEmpty()) {
                    getAccountType()
                } else {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                }

            }

            R.id.edt_txt_pendingInstallment -> {
                getPendingInstallment()
            }
            R.id.llReset -> {
                Config.Utils.hideSoftKeyBoard(this@FilterActivity, v)
                resetAll()
            }
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.edt_txt_memberno_pop -> {
                getMemberNoCode()
            }

            R.id.img_clear -> {
                etxt_duedate.setText("")
                img_clear.visibility = View.GONE
                DueDateMode = ""
            }
            R.id.img_exclamation -> {
                try {
                    val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity)
                    val inflater1 = this@FilterActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                    val layout = inflater1.inflate(R.layout.due_popup, null)
                    val btn_Ok = layout.findViewById<Button>(R.id.btnOk)
                    builder.setView(layout)
                    val alertDialog = builder.create()
                    btn_Ok.setOnClickListener { alertDialog.dismiss() }
                    alertDialog.show()
                } catch (e: Exception) { e.printStackTrace() }
            }


        }
    }

    /** Apply green-selected / normal-unselected style to the 4 quick date chips. */
    private fun applyDateChipStyle(chipId: Int?) {
        selectedDateChipId = chipId
        val isDark = ThemeManager.isDarkMode(this)
        val density = resources.displayMetrics.density
        val normalBg    = if (isDark) android.graphics.Color.parseColor("#1D3147") else android.graphics.Color.parseColor("#EDF0F5")
        val normalStroke = if (isDark) android.graphics.Color.parseColor("#1E3A52") else android.graphics.Color.parseColor("#D5DCE6")
        val normalText  = if (isDark) android.graphics.Color.parseColor("#B8D4E8") else android.graphics.Color.parseColor("#17212B")
        val selBg   = android.graphics.Color.parseColor("#0F7250")
        val selText = android.graphics.Color.WHITE
        listOf(R.id.txtv_txtv_date1, R.id.txtv_txtv_date2, R.id.txtv_txtv_date3, R.id.txtv_txtv_date4).forEach { id ->
            val tv = findViewById<android.widget.TextView>(id) ?: return@forEach
            val selected = id == chipId
            val bg = android.graphics.drawable.GradientDrawable()
            bg.shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            bg.cornerRadius = 8f * density
            bg.setColor(if (selected) selBg else normalBg)
            if (!selected) bg.setStroke((1f * density).toInt(), normalStroke)
            tv.background = bg
            tv.setTextColor(if (selected) selText else normalText)
        }
    }

    private fun setupInlineDueDatePanel() {
        try {
            val list_of_days = arrayOf(
                "01","02","03","04","05","06","07","08","09","10",
                "11","12","13","14","15","16","17","18","19","20",
                "21","22","23","24","25","26","27","28","29","30","31"
            )
            val daySpinner = findViewById<Spinner>(R.id.daySpinner)
            val txtv_date1 = findViewById<TextView>(R.id.txtv_txtv_date1)
            val txtv_date2 = findViewById<TextView>(R.id.txtv_txtv_date2)
            val txtv_date3 = findViewById<TextView>(R.id.txtv_txtv_date3)
            val txtv_date4 = findViewById<TextView>(R.id.txtv_txtv_date4)
            val datePicker = findViewById<DatePicker>(R.id.datePicker)
            val datePickerDark = findViewById<DatePicker>(R.id.datePicker_dark)
            val btn_ok = findViewById<Button>(R.id.btn_ok)
            val btn_day = findViewById<Button>(R.id.btn_day)

            if (daySpinner != null) {
                val isDarkSetup = ThemeManager.isDarkMode(this)
                val setupTextColor = android.graphics.Color.parseColor(if (isDarkSetup) "#D9EAF5" else "#17212B")
                val array_adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, list_of_days) {
                    override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                        val v = super.getView(position, convertView, parent)
                        (v as? TextView)?.setTextColor(setupTextColor)
                        return v
                    }
                    override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                        val v = super.getDropDownView(position, convertView, parent)
                        val ddItemBg = android.graphics.Color.parseColor(if (isDarkSetup) "#152130" else "#FFFFFF")
                        val ddText = android.graphics.Color.parseColor(if (isDarkSetup) "#D9EAF5" else "#17212B")
                        v.setBackgroundColor(ddItemBg)
                        (v as? TextView)?.setTextColor(ddText)
                        return v
                    }
                }
                array_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                daySpinner.adapter = array_adapter
                if (isDarkSetup) {
                    daySpinner.setPopupBackgroundResource(R.drawable.spinner_popup_bg_dark)
                } else {
                    daySpinner.setPopupBackgroundResource(android.R.color.white)
                }
            }

            val sDate = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault()).format(java.util.Date())
            val dateFormat = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault())
            val date = dateFormat.parse(sDate)
            val calendar = java.util.Calendar.getInstance()
            calendar.time = date
            calendar.add(java.util.Calendar.DATE, -1)
            val yesterday4 = dateFormat.format(calendar.time)
            calendar.add(java.util.Calendar.DATE, -1)
            val yesterday3 = dateFormat.format(calendar.time)
            calendar.add(java.util.Calendar.DATE, -1)
            val yesterday2 = dateFormat.format(calendar.time)
            calendar.add(java.util.Calendar.DATE, -1)
            val yesterday1 = dateFormat.format(calendar.time)

            txtv_date1?.text = yesterday1
            txtv_date2?.text = yesterday2
            txtv_date3?.text = yesterday3
            txtv_date4?.text = yesterday4

            txtv_date1?.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday1)
                applyDateChipStyle(R.id.txtv_txtv_date1)
            }
            txtv_date2?.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday2)
                applyDateChipStyle(R.id.txtv_txtv_date2)
            }
            txtv_date3?.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday3)
                applyDateChipStyle(R.id.txtv_txtv_date3)
            }
            txtv_date4?.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday4)
                applyDateChipStyle(R.id.txtv_txtv_date4)
            }

            // Hide OK button — date is applied immediately on calendar tap
            btn_ok?.visibility = android.view.View.GONE

            // Wire both pickers — selecting any date auto-fills the field and clears chip selection
            val todayCal = java.util.Calendar.getInstance()
            val onDatePicked = DatePicker.OnDateChangedListener { _, year, month, day ->
                val days = if (day < 10) "0$day" else "$day"
                val months = if (month + 1 < 10) "0${month + 1}" else "${month + 1}"
                DueDateMode = "0"
                etxt_duedate.setText("$days-$months-$year")
                applyDateChipStyle(null)
            }
            datePicker?.maxDate = todayCal.timeInMillis
            datePicker?.init(
                todayCal.get(java.util.Calendar.YEAR),
                todayCal.get(java.util.Calendar.MONTH),
                todayCal.get(java.util.Calendar.DAY_OF_MONTH),
                onDatePicked
            )
            datePickerDark?.maxDate = todayCal.timeInMillis
            datePickerDark?.init(
                todayCal.get(java.util.Calendar.YEAR),
                todayCal.get(java.util.Calendar.MONTH),
                todayCal.get(java.util.Calendar.DAY_OF_MONTH),
                onDatePicked
            )

            btn_day?.setOnClickListener {
                DueDateMode = "1"
                etxt_duedate.setText(daySpinner?.selectedItem.toString())
                applyDateChipStyle(null)  // clear chip highlight — spinner took over
            }
        } catch (e: Exception) {
            Log.e(TAG, "setupInlineDueDatePanel error: $e")
        }
    }

    // ── Inline branch panel setup ─────────────────────────────────────────────

    private fun setupInlineBranchPanel() {
        lvBranchList = findViewById(R.id.lv_branch_list)
        lvBranchAssigneeList = findViewById(R.id.lv_branch_assignee_list)
        tvBranchAssigneeSelected = null

        // Branch search watcher
        findViewById<EditText>(R.id.edt_search_branch)?.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun afterTextChanged(s: android.text.Editable?) {}
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = s?.toString()?.trim()?.lowercase() ?: ""
                    val filtered = searchBranchArrayFull.filter {
                        it.BranchName?.lowercase()?.contains(query) == true
                    }
                    val options = ArrayList(filtered.map { FilterOptionModel(it.BranchCode ?: "", it.BranchName ?: "") })
                    adapterBranchList = FilterOptionAdapter(this@FilterActivity, options, ThemeManager.isDarkMode(this@FilterActivity))
                    adapterBranchList?.selectedId = selectedBranchCode.takeIf { it.isNotEmpty() }
                    lvBranchList?.adapter = adapterBranchList
                }
            }
        )

        // Assignee search watcher (branch panel)
        findViewById<EditText>(R.id.edt_branch_assignee_search)?.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun afterTextChanged(s: android.text.Editable?) {}
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = s?.toString()?.trim()?.lowercase() ?: ""
                    val filtered = searchBranchAssigneeArrayFull.filter {
                        it.UserName?.lowercase()?.contains(query) == true
                    }
                    adapterBranchAssigneeInline = UserAdapter(this@FilterActivity, ArrayList(filtered), ThemeManager.isDarkMode(this@FilterActivity))
                    adapterBranchAssigneeInline?.selectedUserId = strUserId.takeIf { !it.isNullOrEmpty() }
                    lvBranchAssigneeList?.adapter = adapterBranchAssigneeInline
                }
            }
        )
    }

    private fun loadBranchListInline() {
        if (!ConnectivityUtils.isConnected(this)) {
            Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            return
        }
        val CommonAPI = applicationContext.getSharedPreferences(Config.SHARED_PREF32, 0).getString("CommonAPI", null)
        val CommonAPIURL = applicationContext.getSharedPreferences(Config.SHARED_PREF33, 0).getString("CommonAPIURL", null)
        val commonCode = applicationContext.getSharedPreferences(Config.SHARED_PREF30, 0).getString("commonappcode", null)
        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
        val token1 = TokenSP.getString("Token", null) ?: ""
        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
        val usertypesp = getSharedPreferences(Config.SHARED_PREF16, 0)
        val BranchCodesp = getSharedPreferences(Config.SHARED_PREF17, 0)

        // Use a local dialog so we don't clobber the shared progressDialog used by other API calls
        val localDialog = ProgressDialog(this, R.style.Progress)
        localDialog.setProgressStyle(android.R.style.Widget_ProgressBar)
        localDialog.setCancelable(false)
        localDialog.setIndeterminate(true)
        localDialog.setIndeterminateDrawable(resources.getDrawable(R.drawable.progress))
        localDialog.show()

        try {
            val client = OkHttpClient.Builder()
                .sslSocketFactory(getSSLSocketFactory())
                .hostnameVerifier(getHostnameVerifier())
                .build()
            val retrofit = Retrofit.Builder()
                .baseUrl(Config.BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(GsonBuilder().setLenient().create()))
                .client(client)
                .build()

            val requestObject1 = JSONObject().apply {
                put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                put("Token", token1)
                put("Reqmode", "8")
                put("BankKey", commonCode)
                put("CommonAPIURL", CommonAPIURL)
                put("CommonAPI", CommonAPI)
                put("UserType", usertypesp.getString("UserType", null))
                put("BranchCode", BranchCodesp.getString("BranchCode", null))
            }

            val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
            val call = retrofit.create(com.perfect.bizcorelite.Api.ApiInterface::class.java)
                .getBranchDetails("perfect_url", token1, body)

            call.enqueue(object : retrofit2.Callback<String> {
                @android.annotation.SuppressLint("NewApi")
                override fun onResponse(call: retrofit2.Call<String>, response: retrofit2.Response<String>) {
                    localDialog.dismiss()
                    try {
                        val jObject = JSONObject(response.body())
                        val jobj = jObject.getJSONObject("BranchDetails")

                        if (jObject.getInt("StatusCode") == 0) {
                            val jarray = if (jobj.getString("BranchDetailsLists") != "null")
                                jobj.getJSONArray("BranchDetailsLists") else null

                            array_sort3 = java.util.ArrayList()
                            searchBranchArrayFull = java.util.ArrayList()

                            jarray?.let {
                                for (k in 0 until it.length()) {
                                    val jo = it.getJSONObject(k)
                                    val item = BranchtypeModel(jo.getString("BranchCode"), jo.getString("BranchName"))
                                    array_sort3.add(item)
                                    searchBranchArrayFull.add(item)
                                }
                            }

                            branchListLoaded = true
                            val options = ArrayList(array_sort3.map { FilterOptionModel(it.BranchCode ?: "", it.BranchName ?: "") })
                            adapterBranchList = FilterOptionAdapter(this@FilterActivity, options, ThemeManager.isDarkMode(this@FilterActivity))
                            adapterBranchList?.selectedId = selectedBranchCode.takeIf { it.isNotEmpty() }
                            lvBranchList?.adapter = adapterBranchList

                            val emptyView = findViewById<android.view.View>(R.id.empty_branch_list)
                            if (array_sort3.isEmpty()) {
                                lvBranchList?.visibility = android.view.View.GONE
                                emptyView?.visibility = android.view.View.VISIBLE
                            } else {
                                lvBranchList?.visibility = android.view.View.VISIBLE
                                emptyView?.visibility = android.view.View.GONE
                            }

                            lvBranchList?.setOnItemClickListener { _, view, position, _ ->
                                Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                val branch = array_sort3[position]
                                selectedBranchCode = branch.BranchCode ?: ""
                                edt_txt_branch.setText(branch.BranchName)
                                strBranchtype = branch.BranchName
                                strBranchTypecode = branch.BranchCode
                                adapterBranchList?.selectedId = selectedBranchCode
                                adapterBranchList?.notifyDataSetChanged()
                                // Show assignee section now that a branch is selected
                                findViewById<android.view.View>(R.id.ll_branch_assignee_section)?.visibility = View.VISIBLE
                                findViewById<android.view.View>(R.id.view_branch_divider)?.visibility = View.VISIBLE
                                // Clear and reload assignee list for this branch
                                edt_txt_assignedto?.setText("")
                                tvBranchAssigneeSelected?.text = ""
                                strUserId = ""
                                strUserName = ""
                                branchAssigneeListLoaded = false
                                loadBranchAssigneeListInline()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                    localDialog.dismiss()
                    Snackbar.make(findViewById(R.id.rl_main), "Some technical issues.", Snackbar.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            localDialog.dismiss()
            e.printStackTrace()
        }
    }

    private fun loadBranchAssigneeListInline() {
        if (!ConnectivityUtils.isConnected(this)) {
            Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            return
        }
        val CommonAPI = applicationContext.getSharedPreferences(Config.SHARED_PREF32, 0).getString("CommonAPI", null)
        val CommonAPIURL = applicationContext.getSharedPreferences(Config.SHARED_PREF33, 0).getString("CommonAPIURL", null)
        val commonCode = applicationContext.getSharedPreferences(Config.SHARED_PREF30, 0).getString("commonappcode", null)
        val odmonuser = getSharedPreferences(Config.SHARED_PREF1, 0).getString("FK_OdMonUsers", null)
        val usertypesp = getSharedPreferences(Config.SHARED_PREF16, 0)

        val localDialog = ProgressDialog(this, R.style.Progress)
        localDialog.setProgressStyle(android.R.style.Widget_ProgressBar)
        localDialog.setCancelable(false)
        localDialog.setIndeterminate(true)
        localDialog.setIndeterminateDrawable(resources.getDrawable(R.drawable.progress))
        localDialog.show()

        try {
            val client = OkHttpClient.Builder()
                .sslSocketFactory(getSSLSocketFactory())
                .hostnameVerifier(getHostnameVerifier())
                .build()
            val retrofit = Retrofit.Builder()
                .baseUrl(Config.BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(GsonBuilder().setLenient().create()))
                .client(client)
                .build()

            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
            val token1 = TokenSP.getString("Token", null) ?: ""
            val requestObject1 = JSONObject().apply {
                put("Token", token1)
                put("FK_OdMonUsers", odmonuser)
                put("Reqmode", "10")
                put("BankKey", commonCode)
                put("CommonAPIURL", CommonAPIURL)
                put("CommonAPI", CommonAPI)
                put("UserType", usertypesp.getString("UserType", null))
                put("BranchCode", strBranchTypecode)
                put("AdminFilterType", AdminFilterType)
            }

            val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
            val call = retrofit.create(com.perfect.bizcorelite.Api.ApiInterface::class.java)
                .getUserDetailst("perfect_url", token1, body)

            call.enqueue(object : retrofit2.Callback<String> {
                @android.annotation.SuppressLint("NewApi")
                override fun onResponse(call: retrofit2.Call<String>, response: retrofit2.Response<String>) {
                    localDialog.dismiss()
                    try {
                        val jObject = JSONObject(response.body())
                        val jobj = jObject.getJSONObject("UserDetailsInfo")

                        if (jObject.getInt("StatusCode") == 0) {
                            val jarray = if (jobj.getString("UserDetailsList") != "null")
                                jobj.getJSONArray("UserDetailsList") else null

                            val assigneeArr = java.util.ArrayList<UserlistModel>()
                            searchBranchAssigneeArrayFull = java.util.ArrayList()

                            jarray?.let {
                                for (k in 0 until it.length()) {
                                    val jo = it.getJSONObject(k)
                                    val u = UserlistModel(
                                        jo.getString("User_ID"),
                                        jo.getString("BranchCode"),
                                        jo.getString("Branch"),
                                        jo.getString("UserName"),
                                        jo.getString("UsrPower")
                                    )
                                    assigneeArr.add(u)
                                    searchBranchAssigneeArrayFull.add(u)
                                }
                            }

                            adapterBranchAssigneeInline = UserAdapter(this@FilterActivity, assigneeArr, ThemeManager.isDarkMode(this@FilterActivity))
                            adapterBranchAssigneeInline?.selectedUserId = strUserId.takeIf { !it.isNullOrEmpty() }
                            lvBranchAssigneeList?.adapter = adapterBranchAssigneeInline
                            branchAssigneeListLoaded = true

                            lvBranchAssigneeList?.setOnItemClickListener { _, view, position, _ ->
                                Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                val user = assigneeArr[position]
                                edt_txt_assignedto?.setText(user.UserName)
                                tvBranchAssigneeSelected?.text = user.UserName
                                strUserName = user.UserName
                                strUserId = user.User_ID
                                if (AdminFilterType == "2") strBranchTypecode = user.BranchCode
                                adapterBranchAssigneeInline?.selectedUserId = user.User_ID
                                adapterBranchAssigneeInline?.notifyDataSetChanged()
                                getModuleList()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                    localDialog.dismiss()
                    Snackbar.make(findViewById(R.id.rl_main), "Some technical issues.", Snackbar.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            localDialog.dismiss()
            e.printStackTrace()
        }
    }

    private fun dateSelectorPopup() {
        try {

            var list_of_days = arrayOf("01", "02", "03", "04", "05", "06", "07", "08", "09", "10",  "11", "12", "13", "14", "15",
                "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31")
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.due_date_popup, null)
            builder.setCancelable(true)
            val daySpinner = layout.findViewById<Spinner>(R.id.daySpinner)
            val txtv_txtv_date1 = layout.findViewById<TextView>(R.id.txtv_txtv_date1)
            val txtv_txtv_date2 = layout.findViewById<TextView>(R.id.txtv_txtv_date2)
            val txtv_txtv_date3 = layout.findViewById<TextView>(R.id.txtv_txtv_date3)
            val txtv_txtv_date4 = layout.findViewById<TextView>(R.id.txtv_txtv_date4)
            var datePicker = layout.findViewById<DatePicker>(R.id.datePicker)
            var btn_ok = layout.findViewById<Button>(R.id.btn_ok)
            var btn_day = layout.findViewById<Button>(R.id.btn_day)


            Log.e(TAG,"days   16491   "+list_of_days)


            if (daySpinner != null) {
                Log.e(TAG,"days   16492   ")
                val array_adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, list_of_days)
                array_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                daySpinner.adapter = array_adapter
            }

//            val mydate = "31-01-2014"
//            val dateFormat: DateFormat = SimpleDateFormat("dd-MM-yyyy")
//            val cal = Calendar.getInstance()
//            cal.add(Calendar.DATE, -1)
//            dateFormat.format(cal.time)
//
////            val yestr = dateFormat.format(mydate)
////            Log.e(TAG,"yestr   1573   "+yestr)

            val sDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
         //   val sDate = "01/02/2014"
            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val date = dateFormat.parse(sDate)
            val calendar = Calendar.getInstance()

            datePicker.maxDate = calendar.timeInMillis

            calendar.time = date
            calendar.add(Calendar.DATE, -1)
            val yesterday4 = dateFormat.format(calendar.time)

            calendar.add(Calendar.DATE, -1)
            val yesterday3 = dateFormat.format(calendar.time)

            calendar.add(Calendar.DATE, -1)
            val yesterday2 = dateFormat.format(calendar.time)

            calendar.add(Calendar.DATE, -1)
            val yesterday1 = dateFormat.format(calendar.time)

            Log.e(TAG,"yesterday   1573   "+yesterday1+"   "+yesterday2)

            txtv_txtv_date1.text = yesterday1
            txtv_txtv_date2.text = yesterday2
            txtv_txtv_date3.text = yesterday3
            txtv_txtv_date4.text = yesterday4

            builder.setView(layout)

            val alertDialog = builder.create()
            alertDialog.setCanceledOnTouchOutside(true)
            txtv_txtv_date1.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday1)
                alertDialog.dismiss()
            }

            txtv_txtv_date2.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday2)
                alertDialog.dismiss()
            }

            txtv_txtv_date3.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday3)
                alertDialog.dismiss()
            }

            txtv_txtv_date4.setOnClickListener {
                DueDateMode = "0"
                etxt_duedate.setText(yesterday4)
                alertDialog.dismiss()
            }

            btn_ok.setOnClickListener {
                var day = datePicker.dayOfMonth
                var month = datePicker.month + 1
                val year = datePicker.year

                var  days = day.toString()
                var  months = month.toString()

                if (day.toString().length==1){
                    days = "0"+day
                }

                if (month.toString().length==1){
                    months = "0"+month
                }
                val strdate = ""+days+"-"+months+"-"+year
//                val sDates = SimpleDateFormat(strdate, Locale.getDefault()).format(Date())
//                val dates = dateFormat.parse(sDates)

                Log.e(TAG,"strdate  1683   "+strdate+"   "+strdate)
                DueDateMode = "0"
               // etxt_duedate.setText(""+day+"-"+month+"-"+year)
                etxt_duedate.setText(""+strdate)
                alertDialog.dismiss()
            }

            btn_day.setOnClickListener {
                DueDateMode = "1"
                etxt_duedate.setText(""+daySpinner.selectedItem.toString())
                alertDialog.dismiss()
            }


            alertDialog.show()


        }catch (e : Exception){

            Log.e(TAG,"Exception   1573   "+e.toString())
        }
    }

    private fun dateSelector() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@FilterActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                etxt_duedate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                date= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        //datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()-1 * 24 * 60 * 60 * 1000

        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }

  /*  private fun dateSelector() {

            val c = Calendar.getInstance()
            mYear = c.get(Calendar.YEAR)
            mMonth = c.get(Calendar.MONTH)
            mDay = c.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(
                    this@FilterActivity,
                    DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        date = dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                        etxt_duedate!!.setText(date)
                        // DueDetails(date)
                        *//*  tv_custdate.setText(
                                dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                        )*//*

                    }, mYear, mMonth, mDay
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            val maxDate = Calendar.getInstance()
            maxDate.set(Calendar.DAY_OF_MONTH, mDay)
            maxDate.set(Calendar.MONTH, mMonth)
            maxDate.set(Calendar.YEAR, mYear)
            datePickerDialog.show()

    }*/

    private fun getMemberNoCode() {

        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.pendinginst_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.memberNoCode)
            val adapter = ArrayAdapter(
                    this,
                    R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_memberno_pop.setText(value)
                if (position == 0) {
//                    strPendingInst = "0"
//                    strPendingInstname="All"
//                    llOverdue.visibility=View.GONE
//                    gdfhdf
                }
                if (position == 1) {
//                    strPendingInst = "2"
//                    strPendingInstname="Full OD"
//                    llOverdue.visibility=View.GON
                }
                if (position == 2) {
//                    strPendingInst = "1"
//                    strPendingInstname="Installment OD"
//                    llOverdue.visibility=View.VISIBLE
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun getBranchType() {
        try {
            val layout = layoutInflater.inflate(R.layout.branchtype_popup, null)
            list_view3 = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            llsearchs  = layout.findViewById(R.id.llsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Choose Branch Type")
            //  etxtsearch!!.visibility=View.GONE
            llsearchs!!.visibility=View.GONE
            val alertDialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            val isDarkBranch = ThemeManager.isDarkMode(this)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkBranch)
            getBranchList(alertDialog, isDarkBranch)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getBranchList(dialog: BottomSheetDialog, isDark: Boolean = false) {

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
                progressDialog = ProgressDialog(this, R.style.Progress)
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

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()

                    var token1:String=""
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                        val usertypesp: SharedPreferences = getSharedPreferences(Config.SHARED_PREF16, 0)
                        val BranchCodesp: SharedPreferences = getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "8")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))

                        Log.e(TAG, "BRANCH   " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getBranchDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            progressDialog!!.dismiss()
                            Log.e(TAG, "RESPONSE    " + response.body())
                            val jObject = JSONObject(response.body())
                            val jobj = jObject.getJSONObject("BranchDetails")

                            if (jObject.getInt("StatusCode").equals(0)) {
                                if (jobj.getString("BranchDetailsLists") == "null") {
                                } else {

                                    val jarray = jobj.getJSONArray("BranchDetailsLists")
                                    array_sort3 = java.util.ArrayList<BranchtypeModel>()
                                    searchNamesArrayList3 = java.util.ArrayList<BranchtypeModel>()
                                    for (k in 0 until jarray.length()) {

                                        val jsonObject = jarray.getJSONObject(k)

                                        searchNamesArrayList3.add(
                                                BranchtypeModel(
                                                        jsonObject.getString("BranchCode"),
                                                        jsonObject.getString("BranchName")
                                                )
                                        )
                                        array_sort3.add(
                                                BranchtypeModel(
                                                        jsonObject.getString("BranchCode"),
                                                        jsonObject.getString("BranchName")
                                                )
                                        )
                                    }

                                    Log.e(TAG, "array_sort3   " + array_sort3)
                                    sadapter3 = BranchtypeListAdapter(this@FilterActivity, array_sort3, isDark)
                                    list_view3!!.setAdapter(sadapter3)
                                    list_view3!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                        Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                        array_sort3.get(position).BranchName
                                        edt_txt_branch.setText(array_sort3[position].BranchName)
                                        strBranchtype = array_sort3[position].BranchName
                                        strBranchTypecode = array_sort3[position].BranchCode
                                        dialog.dismiss()
                                        edt_txt_assignedto!!.setText("")
                                        strUserId = ""
                                        strUserName = ""
                                        Log.e(TAG, "strBranchTypecode  13563   " + strBranchTypecode)

                                    })
                                }

                                etxtsearch!!.addTextChangedListener(object : TextWatcher {
                                    override fun afterTextChanged(p0: Editable?) {
                                    }

                                    override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                                    }

                                    override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                                        list_view3!!.setVisibility(View.VISIBLE)
                                        textlength = etxtsearch!!.text.length
                                        array_sort3.clear()
                                        for (i in searchNamesArrayList3.indices) {
                                            if (textlength <= searchNamesArrayList3[i].BranchName!!.length) {
                                                if (searchNamesArrayList3[i].BranchName!!.toLowerCase().trim().contains(
                                                                etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
                                                ) {
                                                    array_sort3.add(searchNamesArrayList3[i])
                                                }
                                            }
                                        }
                                        sadapter3 = BranchtypeListAdapter(this@FilterActivity, array_sort3, isDark)
                                        list_view3!!.adapter = sadapter3


                                    }
                                })

                            } else if (jObject.getString("StatusCode") == "1") {
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                            dialog.dismiss()
                                            Config.dologoutchanges(this@FilterActivity)
                                            startActivity(Intent(this@FilterActivity, SplashActivity::class.java))
                                        })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            } else {
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@FilterActivity, R.style.MyDialogTheme)
                                dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                            dialog.dismiss()
                                        })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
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
            val alertDialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            val isDarkUser = ThemeManager.isDarkMode(this)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkUser)
            getUserList(alertDialog, isDarkUser)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getUserList(dialog: BottomSheetDialog, isDark: Boolean = false) {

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
                progressDialog = ProgressDialog(this@FilterActivity, R.style.Progress)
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

                    val sharedPref: SharedPreferences =
                            getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val usertypesp: SharedPreferences = getSharedPreferences(Config.SHARED_PREF16, 0)
                    val BranchCodesp: SharedPreferences = getSharedPreferences(Config.SHARED_PREF17, 0)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Reqmode", "10")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", strBranchTypecode)
                        requestObject1.put("AdminFilterType", AdminFilterType)
//                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null)) // Hide

                        Log.e(TAG, "BRANCH_CODE  " + BranchCodesp.getString("BranchCode", null))
                        Log.e(TAG, "USER 4565754754675  = " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getUserDetailst("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e(TAG, "onResponse  1872 " + response.body())

                                val jobj = jObject.getJSONObject("UserDetailsInfo")

                                if (jObject.getInt("StatusCode").equals(0)) {
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    } else {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        //  array_sort = java.util.ArrayList<AreaModel>()
                                        array_sort4 = ArrayList<UserlistModel>()
                                        searchNamesArrayList4 = ArrayList<UserlistModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            searchNamesArrayList4.add(
                                                    UserlistModel(
                                                            jsonObject.getString("User_ID"),
                                                            jsonObject.getString("BranchCode"),
                                                            jsonObject.getString("Branch"),
                                                            jsonObject.getString("UserName"),
                                                            jsonObject.getString("UsrPower")
                                                    )
                                            )
                                            array_sort4.add(
                                                    UserlistModel(
                                                            jsonObject.getString("User_ID"),
                                                            jsonObject.getString("BranchCode"),
                                                            jsonObject.getString("Branch"),
                                                            jsonObject.getString("UserName"),
                                                            jsonObject.getString("UsrPower")
                                                    )
                                            )
                                        }
                                        sadapter4 = UserAdapter(this@FilterActivity, array_sort4, isDark)
                                        list_view4!!.setAdapter(sadapter4)
                                        list_view4!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                                            Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                            array_sort4.get(position).UserName
                                            edt_txt_assignedto!!.setText(array_sort4[position].UserName)
                                            strUserName = array_sort4[position].UserName
                                            strUserId = array_sort4[position].User_ID
                                            if (AdminFilterType.equals("2")){
                                                strBranchTypecode = array_sort4[position].BranchCode
                                            }
                                            Log.e(TAG, "strUserIdstrUserName   " + strUserName + "  " + strUserId);
                                            Log.e(TAG, "strUserIdstrUserName   135642    " + strBranchTypecode + "  " + AdminFilterType);


                                            val AssigneduserSP = applicationContext.getSharedPreferences(Config.SHARED_PREF18, 0)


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
                                            sadapter4 = UserAdapter(this@FilterActivity, array_sort4, isDark)
                                            list_view4!!.adapter = sadapter4
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {

                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                            "" + jobj.getString("ResponseMessage"), Snackbar.LENGTH_SHORT
                                    )

                                } else {

                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                            "" + jobj.getString("ResponseMessage"), Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()

                                }

                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }

    }



    private fun resetAll() {
        edt_txt_callstatus.text=null
        edt_txt_sitevisit.text=null
        edt_txt_risktype.text=null
        edt_txt_pendingInstallment.text=null
        // Clear inline adapter selections
        adapterCallstatus?.selectedId = null; adapterCallstatus?.notifyDataSetChanged()
        adapterSitevisit?.selectedId = null;  adapterSitevisit?.notifyDataSetChanged()
        adapterRisktype?.selectedId = null;   adapterRisktype?.notifyDataSetChanged()
        adapterModule?.selectedId = null;     adapterModule?.notifyDataSetChanged()
        adapterAcctype?.selectedId = null;    adapterAcctype?.notifyDataSetChanged()
        adapterArea?.selectedId = null;       adapterArea?.notifyDataSetChanged()
        adapterMembertype?.selectedId = null;    adapterMembertype?.notifyDataSetChanged()
        adapterPendinginst?.selectedId = null;   adapterPendinginst?.notifyDataSetChanged()
        edt_txt_memberno_pop.text=null
        edt_txt_pending.text=null
        edt_txt_mobile.text=null
        edt_txt_memberno.text=null
        edt_txt_last_call.text=null
        llOverdue.visibility=View.GONE
        findViewById<android.widget.RadioGroup>(R.id.rg_pending_criteria)?.clearCheck()
        strSiteVisit=""
        strCallStatus=""
        strRisktype=""
        strPendingInst=""
        PendingInstcriteria=">="
        spinner?.setSelection(0)
        DueDateMode = ""
        etxt_duedate.setText("")
        img_clear.visibility = android.view.View.GONE
        img_exclamation.visibility = android.view.View.VISIBLE
        applyDateChipStyle(null)  // clear date chip selection
        // Clear branch panel selection
        selectedBranchCode = ""
        strBranchtype = ""
        strBranchTypecode = ""
        edt_txt_branch.setText("")
        adapterBranchList?.selectedId = null; adapterBranchList?.notifyDataSetChanged()
        tvBranchAssigneeSelected?.text = ""
        adapterBranchAssigneeInline?.selectedUserId = null; adapterBranchAssigneeInline?.notifyDataSetChanged()
        branchAssigneeListLoaded = false

        /*if(applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0).getString("SubModule", null).equals("null")) {
            edt_txt_module.text=null
            strModule=""
            strSubModule=""
            strSubModule=""
        }
        if(applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0).getString("AreaName", null).equals("null")) {
            edt_txt_area.text=null
            strArea=""
            strAreaName=""
        }
        if(applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0).getString("TypeName", null).equals("null")) {
            edt_txt_accType.text=null
            strTypecode=""
            strAccounttype=""
        }*/


        if(modulejarray!!.length()!=1){
            edt_txt_module.text=null
            strModule=""
            strSubModule=""
            strSubModule=""
        }



        edt_txt_accType.text=null
        strTypecode=""
        strAccounttype=""

        edt_txt_area.text=null
        strArea=""
        strAreaName=""

        finish()
        overridePendingTransition(0, 0);
        val refresh = Intent(this, FilterActivity::class.java)
        startActivity(refresh)
        overridePendingTransition(0, 0);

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
    private fun checkLocationPermission():Boolean{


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
                        startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.perfect.scoreconnect")));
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

    // ── Two-panel filter navigation ──────────────────────────────────────────

    private val categoryIds = listOf(
        R.id.filter_cat_branch,
        R.id.filter_cat_assignee,
        R.id.filter_cat_module,
        R.id.filter_cat_member,
        R.id.filter_cat_acctype,
        R.id.filter_cat_callstatus,
        R.id.filter_cat_sitevisit,
        R.id.filter_cat_risktype,
        R.id.filter_cat_area,
        R.id.filter_cat_pending,
        R.id.filter_cat_calldays,
        R.id.filter_cat_custname,
        R.id.filter_cat_duedate,
        R.id.filter_cat_mobile
    )

    private val panelIds = listOf(
        R.id.filter_panel_branch,
        R.id.filter_panel_assignee,
        R.id.filter_panel_module,
        R.id.filter_panel_member,
        R.id.filter_panel_acctype,
        R.id.filter_panel_callstatus,
        R.id.filter_panel_sitevisit,
        R.id.filter_panel_risktype,
        R.id.filter_panel_area,
        R.id.filter_panel_pending,
        R.id.filter_panel_calldays,
        R.id.filter_panel_custname,
        R.id.filter_panel_duedate,
        R.id.filter_panel_mobile
    )

    private var selectedCatIndex = -1

    private fun setupFilterPanel() {
        // Cache inline assignee views
        lvAssigneeInline = findViewById(R.id.lv_assignee_list)
        tvAssigneeSelected = findViewById(R.id.tv_assignee_selected)

        // Hide Assignee panel title and selected-display field when opened from defaulters
        if (intent.getStringExtra("source") == "defaulters") {
           // findViewById<android.view.View>(R.id.tv_assignee_panel_title)?.visibility = android.view.View.GONE
            findViewById<android.view.View>(R.id.ll_assignee_selected_row)?.visibility = android.view.View.GONE
        }

        // Wire search box
        findViewById<EditText>(R.id.edt_assignee_search)?.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun afterTextChanged(s: android.text.Editable?) {}
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = s?.toString()?.trim()?.lowercase() ?: ""
                    val filtered = searchNamesArrayList4.filter {
                        it.UserName?.lowercase()?.contains(query) == true
                    }
                    array_sort4.clear()
                    array_sort4.addAll(filtered)
                    sadapter4 = UserAdapter(this@FilterActivity, array_sort4, ThemeManager.isDarkMode(this@FilterActivity))
                    sadapter4?.selectedUserId = strUserId
                    lvAssigneeInline?.adapter = sadapter4
                }
            }
        )

        categoryIds.forEachIndexed { index, catId ->
            findViewById<android.view.View>(catId)?.setOnClickListener {
                selectedCatIndex = index
                highlightCategory(index)
                showFilterPanel(index)
                // Load assignee list when Assignee tab is opened
                if (catId == R.id.filter_cat_assignee && !assigneeListLoaded) {
                    loadAssigneeList()
                }
                // Load branch list when Branch tab is opened (admin users only)
                if (catId == R.id.filter_cat_branch && !branchListLoaded && !strAdminMode.isNullOrEmpty()) {
                    loadBranchListInline()
                }
            }
        }
        // Default: first panel visible, no nav item pre-highlighted
        highlightCategory(-1)
        showFilterPanel(0)
        setupInlineFilterLists()
        setupInlineDueDatePanel()
        setupInlineBranchPanel()
        // Branch list is loaded from hideAdminMode() for admin users only
    }

    private fun setupInlineFilterLists() {
        val isDark = ThemeManager.isDarkMode(this)

        // Cache ListView references
        lvModuleList    = findViewById(R.id.lv_module_list)
        lvAcctypeList   = findViewById(R.id.lv_acctype_list)
        lvCallstatusList = findViewById(R.id.lv_callstatus_list)
        lvSitevisitList = findViewById(R.id.lv_sitevisit_list)
        lvRisktypeList  = findViewById(R.id.lv_risktype_list)
        lvAreaList      = findViewById(R.id.lv_area_list)

        // Wire empty state views
        lvModuleList?.emptyView    = findViewById(R.id.empty_module_list)
        lvAcctypeList?.emptyView   = findViewById(R.id.empty_acctype_list)
        lvCallstatusList?.emptyView = findViewById(R.id.empty_callstatus_list)
        lvSitevisitList?.emptyView = findViewById(R.id.empty_sitevisit_list)
        lvRisktypeList?.emptyView  = findViewById(R.id.empty_risktype_list)
        lvAreaList?.emptyView      = findViewById(R.id.empty_area_list)
        lvMembertypeList = findViewById(R.id.lv_membertype_list)
        lvMembertypeList?.emptyView = findViewById(R.id.empty_membertype_list)
        lvPendinginstList = findViewById(R.id.lv_pendinginst_list)
        lvPendinginstList?.emptyView = findViewById(R.id.empty_pendinginst_list)

        // ── Member Type (static: A/B/C/D) ─────────────────────────────────
        val memberTypeItems = resources.getStringArray(R.array.memberNoCode).mapIndexed { i, s ->
            FilterOptionModel(s, s)
        }.let { ArrayList(it) }
        adapterMembertype = FilterOptionAdapter(this, memberTypeItems, isDark)
        lvMembertypeList?.adapter = adapterMembertype
        lvMembertypeList?.setOnItemClickListener { _, _, position, _ ->
            val item = memberTypeItems[position]
            edt_txt_memberno_pop.setText(item.id)
            adapterMembertype?.selectedId = item.id
            adapterMembertype?.notifyDataSetChanged()
        }

        // ── Pending Installment (static) ──────────────────────────────────
        // ids map: "0"=All, "2"=Full OD, "1"=Installment OD
        val pendingItems = arrayListOf(
            FilterOptionModel("0", "All"),
            FilterOptionModel("2", "Full OD"),
            FilterOptionModel("1", "Installment OD")
        )
        adapterPendinginst = FilterOptionAdapter(this, pendingItems, isDark)
        lvPendinginstList?.adapter = adapterPendinginst
        lvPendinginstList?.setOnItemClickListener { _, _, position, _ ->
            val item = pendingItems[position]
            strPendingInst = item.id
            strPendingInstname = item.label
            edt_txt_pendingInstallment.setText(item.label)
            adapterPendinginst?.selectedId = item.id
            adapterPendinginst?.notifyDataSetChanged()
            llOverdue.visibility = if (item.id == "1") View.VISIBLE else View.GONE
        }

        // ── Call Status (static) ──────────────────────────────────────────
        val callStatusItems = arrayListOf(
            FilterOptionModel("0", "All"),
            FilterOptionModel("1", "Attended"),
            FilterOptionModel("2", "Not Connected"),
            FilterOptionModel("3", "Not Attended")
        )
        adapterCallstatus = FilterOptionAdapter(this, callStatusItems, isDark)
        lvCallstatusList?.adapter = adapterCallstatus
        lvCallstatusList?.setOnItemClickListener { _, _, position, _ ->
            val item = callStatusItems[position]
            strCallStatus = item.id
            strCallStatusname = item.label
            adapterCallstatus?.selectedId = item.id
            adapterCallstatus?.notifyDataSetChanged()
        }

        // ── Site Visit Status (static) ────────────────────────────────────
        val siteVisitItems = arrayListOf(
            FilterOptionModel("0", "All"),
            FilterOptionModel("2", "Need Site Visit"),
            FilterOptionModel("3", "Site Visited")
        )
        adapterSitevisit = FilterOptionAdapter(this, siteVisitItems, isDark)
        lvSitevisitList?.adapter = adapterSitevisit
        lvSitevisitList?.setOnItemClickListener { _, _, position, _ ->
            val item = siteVisitItems[position]
            strSiteVisit = item.id
            strSiteVisitname = item.label
            adapterSitevisit?.selectedId = item.id
            adapterSitevisit?.notifyDataSetChanged()
        }

        // ── Risk Type (static) ────────────────────────────────────────────
        val riskItems = arrayListOf(
            FilterOptionModel("0", "All"),
            FilterOptionModel("1", "High"),
            FilterOptionModel("2", "Medium"),
            FilterOptionModel("3", "Low")
        )
        adapterRisktype = FilterOptionAdapter(this, riskItems, isDark)
        lvRisktypeList?.adapter = adapterRisktype
        lvRisktypeList?.setOnItemClickListener { _, _, position, _ ->
            val item = riskItems[position]
            strRisktype = item.id
            strRiskname = item.label
            adapterRisktype?.selectedId = item.id
            adapterRisktype?.notifyDataSetChanged()
        }

        // ── Module search watcher ─────────────────────────────────────────
        findViewById<EditText>(R.id.edt_search_module)?.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase() ?: ""
                val filtered = ArrayList(allModuleOptions.filter { it.label.lowercase().contains(query) })
                adapterModule = FilterOptionAdapter(this@FilterActivity, filtered, ThemeManager.isDarkMode(this@FilterActivity))
                adapterModule?.selectedId = strSubModule.takeIf { !it.isNullOrEmpty() }
                lvModuleList?.adapter = adapterModule
            }
        })

        // ── AccType search watcher ────────────────────────────────────────
        findViewById<EditText>(R.id.edt_search_acctype)?.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase() ?: ""
                val filtered = ArrayList(allAcctypeOptions.filter { it.label.lowercase().contains(query) })
                adapterAcctype = FilterOptionAdapter(this@FilterActivity, filtered, ThemeManager.isDarkMode(this@FilterActivity))
                adapterAcctype?.selectedId = strTypecode.takeIf { !it.isNullOrEmpty() }
                lvAcctypeList?.adapter = adapterAcctype
            }
        })

        // ── Area search watcher ───────────────────────────────────────────
        findViewById<EditText>(R.id.edt_search_area)?.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase() ?: ""
                val filtered = ArrayList(allAreaOptions.filter { it.label.lowercase().contains(query) })
                adapterArea = FilterOptionAdapter(this@FilterActivity, filtered, ThemeManager.isDarkMode(this@FilterActivity))
                adapterArea?.selectedId = strArea.takeIf { !it.isNullOrEmpty() }
                lvAreaList?.adapter = adapterArea
            }
        })
    }

    private fun loadAssigneeList() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPI = applicationContext.getSharedPreferences(Config.SHARED_PREF32, 0).getString("CommonAPI", null)
                val CommonAPIURL = applicationContext.getSharedPreferences(Config.SHARED_PREF33, 0).getString("CommonAPIURL", null)
                val commonCode = applicationContext.getSharedPreferences(Config.SHARED_PREF30, 0).getString("commonappcode", null)
                val odmonuser = getSharedPreferences(Config.SHARED_PREF1, 0).getString("FK_OdMonUsers", null)
                val usertypesp = getSharedPreferences(Config.SHARED_PREF16, 0)

                progressDialog = ProgressDialog(this, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()

                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().setLenient().create()))
                        .client(client)
                        .build()

                    val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                    val token1 = TokenSP.getString("Token", null) ?: ""
                    val requestObject1 = JSONObject().apply {
                        put("Token", token1)
                        put("FK_OdMonUsers", odmonuser)
                        put("Reqmode", "10")
                        put("BankKey", commonCode)
                        put("CommonAPIURL", CommonAPIURL)
                        put("CommonAPI", CommonAPI)
                        put("UserType", usertypesp.getString("UserType", null))
                        put("BranchCode", strBranchTypecode)
                        put("AdminFilterType", AdminFilterType)
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = retrofit.create(com.perfect.bizcorelite.Api.ApiInterface::class.java)
                        .getUserDetailst("perfect_url", token1, body)

                    call.enqueue(object : retrofit2.Callback<String> {
                        @android.annotation.SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response: retrofit2.Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobj = jObject.getJSONObject("UserDetailsInfo")

                                if (jObject.getInt("StatusCode") == 0) {
                                    val jarray = if (jobj.getString("UserDetailsList") != "null")
                                        jobj.getJSONArray("UserDetailsList") else null

                                    array_sort4 = ArrayList()
                                    searchNamesArrayList4 = ArrayList()

                                    jarray?.let {
                                        for (k in 0 until it.length()) {
                                            val jo = it.getJSONObject(k)
                                            val u = UserlistModel(
                                                jo.getString("User_ID"),
                                                jo.getString("BranchCode"),
                                                jo.getString("Branch"),
                                                jo.getString("UserName"),
                                                jo.getString("UsrPower")
                                            )
                                            array_sort4.add(u)
                                            searchNamesArrayList4.add(u)
                                        }
                                    }

                                    sadapter4 = UserAdapter(this@FilterActivity, array_sort4, ThemeManager.isDarkMode(this@FilterActivity))
                                    lvAssigneeInline?.adapter = sadapter4
                                    assigneeListLoaded = true

                                    lvAssigneeInline?.setOnItemClickListener { _, view, position, _ ->
                                        Config.Utils.hideSoftKeyBoard(this@FilterActivity, view)
                                        val user = array_sort4[position]
                                        edt_txt_assignedto?.setText(user.UserName)
                                        tvAssigneeSelected?.text = user.UserName
                                        strUserName = user.UserName
                                        strUserId = user.User_ID
                                        if (AdminFilterType == "2") strBranchTypecode = user.BranchCode
                                        Log.e(TAG, "Assignee selected inline: $strUserName  $strUserId")
                                        // Show green tick on selected item, hide on others
                                        sadapter4?.selectedUserId = user.User_ID
                                        sadapter4?.notifyDataSetChanged()
                                        getModuleList()
                                    }
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Snackbar.make(findViewById(R.id.rl_main), "Some technical issues.", Snackbar.LENGTH_SHORT).show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showFilterPanel(index: Int) {
        panelIds.forEachIndexed { i, panelId ->
            findViewById<android.view.View>(panelId)?.visibility =
                if (i == index) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun highlightCategory(selectedIndex: Int) {
        val isDark = ThemeManager.isDarkMode(this)
        val selectedBg = if (isDark) "#1A3550" else "#FFFFFF"
        val defaultBg  = if (isDark) "#0F1C2A" else "#EDF0F5"
        val selectedTextColor = if (isDark) "#6EC6F5" else "#1B3060"
        val defaultTextColor  = if (isDark) "#537A96" else "#687483"

        categoryIds.forEachIndexed { index, catId ->
            val row = findViewById<android.widget.LinearLayout>(catId) ?: return@forEachIndexed
            val txtId = when (catId) {
                R.id.filter_cat_branch     -> R.id.filter_cat_txt_branch
                R.id.filter_cat_assignee   -> R.id.filter_cat_txt_assignee
                R.id.filter_cat_module     -> R.id.filter_cat_txt_module
                R.id.filter_cat_member     -> R.id.filter_cat_txt_member
                R.id.filter_cat_acctype    -> R.id.filter_cat_txt_acctype
                R.id.filter_cat_callstatus -> R.id.filter_cat_txt_callstatus
                R.id.filter_cat_sitevisit  -> R.id.filter_cat_txt_sitevisit
                R.id.filter_cat_risktype   -> R.id.filter_cat_txt_risktype
                R.id.filter_cat_area       -> R.id.filter_cat_txt_area
                R.id.filter_cat_pending    -> R.id.filter_cat_txt_pending
                R.id.filter_cat_calldays   -> R.id.filter_cat_txt_calldays
                R.id.filter_cat_custname   -> R.id.filter_cat_txt_custname
                R.id.filter_cat_duedate    -> R.id.filter_cat_txt_duedate
                R.id.filter_cat_mobile     -> R.id.filter_cat_txt_mobile
                else -> 0
            }

            if (index == selectedIndex) {
                val sd = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                    setColor(android.graphics.Color.parseColor(selectedBg))
                }
                val ld = android.graphics.drawable.LayerDrawable(
                    arrayOf(
                        sd,
                        android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                            setColor(android.graphics.Color.parseColor(if (isDark) "#5B8DB8" else "#1B3060"))
                        }
                    )
                ).also { it.setLayerInset(1, 0, 0, row.width - 4, 0) }
                row.background = ld
                if (txtId != 0) {
                    row.findViewById<android.widget.TextView>(txtId)?.apply {
                        setTextColor(android.graphics.Color.parseColor(selectedTextColor))
                        setTypeface(null, android.graphics.Typeface.BOLD)
                    }
                }
            } else {
                val gd = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                    setColor(android.graphics.Color.parseColor(defaultBg))
                }
                row.background = gd
                if (txtId != 0) {
                    row.findViewById<android.widget.TextView>(txtId)?.apply {
                        setTextColor(android.graphics.Color.parseColor(defaultTextColor))
                        setTypeface(null, android.graphics.Typeface.NORMAL)
                    }
                }
            }
        }
    }

    // ── Dark / Light theme ───────────────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        applyColorTheme()
    }

    private fun applyColorTheme() {
        val isDark = ThemeManager.isDarkMode(this)

        val screenBg   = if (isDark) "#0F1C2A" else "#F5F7FA"
        val headerBg   = if (isDark) "#0B1520" else "#FFFFFF"
        val panelBg    = if (isDark) "#152130" else "#FFFFFF"
        val leftBg     = if (isDark) "#0F1C2A" else "#EDF0F5"
        val bottomBg   = if (isDark) "#0B1520" else "#FFFFFF"
        val titleColor = if (isDark) "#D9EAF5" else "#17212B"
        val clearColor = if (isDark) "#5BB4E8" else "#1B3060"
        val iconTint   = if (isDark) "#9EC5DF" else "#17212B"

        // Root background
        val makeGd = { hex: String ->
            android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.parseColor(hex))
            }
        }

        findViewById<android.view.View>(R.id.rl_main)?.setBackgroundColor(
            android.graphics.Color.parseColor(screenBg))

        // Header
        val header = findViewById<android.view.View>(R.id.filter_header)
        header?.setBackgroundColor(android.graphics.Color.parseColor(headerBg))

        // Header title
        val headerTitleColor = if (isDark) "#D9EAF5" else "#17212B"
        findViewById<android.widget.TextView>(R.id.tv_filter_title)
            ?.setTextColor(android.graphics.Color.parseColor(headerTitleColor))

        // Back / Home icon tints
        val tintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(iconTint))
        findViewById<android.widget.ImageView>(R.id.imback)?.imageTintList = tintList
        findViewById<android.widget.ImageView>(R.id.imHome)?.imageTintList = tintList

        // Left scroll
        findViewById<android.view.View>(R.id.filter_left_scroll)?.setBackgroundColor(
            android.graphics.Color.parseColor(leftBg))

        // Right frame
        findViewById<android.view.View>(R.id.filter_right_frame)?.setBackgroundColor(
            android.graphics.Color.parseColor(panelBg))

        // Panel titles & hint/text colours
        val panelTitleColor = android.graphics.Color.parseColor(titleColor)
        panelIds.forEach { pid ->
            val panel = findViewById<android.view.View>(pid) ?: return@forEach
            panel.setBackgroundColor(android.graphics.Color.parseColor(panelBg))
            // recursively set title TextViews
            fun tintChildren(vg: android.view.ViewGroup) {
                for (i in 0 until vg.childCount) {
                    val child = vg.getChildAt(i)
                    if (child is android.widget.TextView && child.textSize > 13f * resources.displayMetrics.scaledDensity) {
                        child.setTextColor(panelTitleColor)
                    }
                    if (child is android.view.ViewGroup) tintChildren(child)
                }
            }
            if (panel is android.view.ViewGroup) tintChildren(panel)
        }

        // Bottom bar
        val bottomBar = findViewById<android.view.View>(R.id.filter_bottom_bar)
        bottomBar?.setBackgroundColor(android.graphics.Color.parseColor(bottomBg))

        // Clear button text
        val llReset = findViewById<android.widget.LinearLayout>(R.id.llReset)
        (llReset?.getChildAt(0) as? android.widget.TextView)
            ?.setTextColor(android.graphics.Color.parseColor(clearColor))

        // Apply button
        val applyBg = if (isDark) "#1565C0" else "#1B3060"
        val llProceed = findViewById<android.view.View>(R.id.llProceed)
        llProceed?.setBackgroundColor(android.graphics.Color.parseColor(applyBg))

        // Re-highlight current category with new theme colours
        highlightCategory(selectedCatIndex)

        // Refresh assignee list colours if already loaded
        sadapter4?.isDark = isDark
        sadapter4?.notifyDataSetChanged()

        // Separator lines in left sidebar
        val sepColor = if (isDark) "#1A3050" else "#DDE4EE"
        fun tintSeparators(vg: android.view.ViewGroup) {
            for (i in 0 until vg.childCount) {
                val child = vg.getChildAt(i)
                if (child.tag == "filter_sep") {
                    child.setBackgroundColor(android.graphics.Color.parseColor(sepColor))
                }
                if (child is android.view.ViewGroup) tintSeparators(child)
            }
        }
        (findViewById<android.view.View>(R.id.filter_left_scroll) as? android.view.ViewGroup)
            ?.let { tintSeparators(it) }

        // Assignee search box background + text/hint/icon colours
        val inputBg = if (isDark) R.drawable.filter_input_bg_dark else R.drawable.filter_input_bg
        val inputTextColor = if (isDark) "#D9EAF5" else "#17212B"
        val hintColor      = if (isDark) "#2E5978" else "#9AA3AE"
        val searchIconTint = if (isDark) "#3D6A8A" else "#687483"

        findViewById<android.view.View>(R.id.ll_assignee_search_box)?.setBackgroundResource(inputBg)
        findViewById<android.view.View>(R.id.ll_assignee_selected_row)?.setBackgroundResource(inputBg)

        findViewById<android.widget.EditText>(R.id.edt_assignee_search)?.apply {
            setTextColor(android.graphics.Color.parseColor(inputTextColor))
            setHintTextColor(android.graphics.Color.parseColor(hintColor))
        }
        findViewById<android.widget.ImageView>(R.id.iv_assignee_search_icon)?.imageTintList =
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(searchIconTint))

        tvAssigneeSelected?.setTextColor(android.graphics.Color.parseColor(inputTextColor))

        // Assignee list divider
        val listDividerColor = if (isDark) "#1A3050" else "#EDF0F5"
        val divDrawable = android.graphics.drawable.ColorDrawable(
            android.graphics.Color.parseColor(listDividerColor))
        lvAssigneeInline?.divider = divDrawable
        lvAssigneeInline?.dividerHeight = 1

        // ── Branch panel theming ──────────────────────────────────────────────
        val branchTitleColor = if (isDark) "#D9EAF5" else "#17212B"
        val branchInputBg = if (isDark) R.drawable.filter_input_bg_dark else R.drawable.filter_input_bg

        // Admin/Manager badge (edt_txt_cheked)
        edt_txt_cheked.setBackgroundResource(branchInputBg)
        edt_txt_cheked.setTextColor(android.graphics.Color.parseColor(branchTitleColor))



        // Branch section label
        findViewById<android.widget.TextView>(R.id.tv_branch_list_label)
            ?.setTextColor(android.graphics.Color.parseColor(branchTitleColor))

        // Branch search box
        findViewById<android.view.View>(R.id.ll_branch_search_box)?.setBackgroundResource(branchInputBg)
        findViewById<android.widget.EditText>(R.id.edt_search_branch)?.apply {
            setTextColor(android.graphics.Color.parseColor(inputTextColor))
            setHintTextColor(android.graphics.Color.parseColor(hintColor))
        }
        findViewById<android.widget.ImageView>(R.id.iv_branch_search_icon)?.imageTintList =
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(searchIconTint))

        // Branch list divider
        lvBranchList?.divider = android.graphics.drawable.ColorDrawable(android.graphics.Color.parseColor(listDividerColor))
        lvBranchList?.dividerHeight = 1

        // Branch divider line
        val branchDivColor = if (isDark) "#1A3050" else "#EDF0F5"
        findViewById<android.view.View>(R.id.view_branch_divider)
            ?.setBackgroundColor(android.graphics.Color.parseColor(branchDivColor))

        // Assignee section (in branch panel)
        val branchAssigneeColor = if (isDark) "#D9EAF5" else "#17212B"
        findViewById<android.widget.TextView>(R.id.tv_branch_assignee_label)
            ?.setTextColor(android.graphics.Color.parseColor(branchAssigneeColor))

        // Assignee search in branch panel
        findViewById<android.view.View>(R.id.ll_branch_assignee_search)?.setBackgroundResource(branchInputBg)
        findViewById<android.widget.EditText>(R.id.edt_branch_assignee_search)?.apply {
            setTextColor(android.graphics.Color.parseColor(inputTextColor))
            setHintTextColor(android.graphics.Color.parseColor(hintColor))
        }
        findViewById<android.widget.ImageView>(R.id.iv_branch_assignee_search_icon)?.imageTintList =
            android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(searchIconTint))

        // Branch assignee list divider + refresh adapter
        lvBranchAssigneeList?.divider = android.graphics.drawable.ColorDrawable(android.graphics.Color.parseColor(listDividerColor))
        lvBranchAssigneeList?.dividerHeight = 1
        adapterBranchList?.isDark = isDark
        adapterBranchList?.notifyDataSetChanged()
        adapterBranchAssigneeInline?.isDark = isDark
        adapterBranchAssigneeInline?.notifyDataSetChanged()

        // Radio tab group background + per-item selector
        val tabBg = if (isDark) R.drawable.filter_tab_bg_dark else R.drawable.filter_tab_bg
        val tabItemSelector = if (isDark) R.drawable.rb_tab_item_selector_dark else R.drawable.rb_tab_item_selector
        val radioGroup = findViewById<android.widget.RadioGroup>(R.id.rvfiltertype)
        radioGroup?.setBackgroundResource(tabBg)
        val rbBranchView = radioGroup?.findViewById<android.widget.RadioButton>(R.id.rb_branch)
        val rbStaffView  = radioGroup?.findViewById<android.widget.RadioButton>(R.id.rb_staff)
        rbBranchView?.setBackgroundResource(tabItemSelector)
        rbStaffView?.setBackgroundResource(tabItemSelector)
        // Text color: active tab white/accent, inactive muted
        val activeColor   = if (isDark) "#D9EAF5" else "#17212B"
        val inactiveColor = if (isDark) "#537A96" else "#687483"
        val rbBranchActive = AdminFilterType != "2"
        rbBranchView?.setTextColor(android.graphics.Color.parseColor(if (rbBranchActive) activeColor else inactiveColor))
        rbStaffView?.setTextColor(android.graphics.Color.parseColor(if (!rbBranchActive) activeColor else inactiveColor))

        // Refresh all 6 inline option list adapters
        listOf(adapterModule, adapterAcctype, adapterCallstatus, adapterSitevisit, adapterRisktype, adapterArea, adapterMembertype, adapterPendinginst).forEach { adapter ->
            adapter?.isDark = isDark
            adapter?.notifyDataSetChanged()
        }
        listOf(lvModuleList, lvAcctypeList, lvCallstatusList, lvSitevisitList, lvRisktypeList, lvAreaList, lvMembertypeList, lvPendinginstList).forEach { lv ->
            lv?.divider = android.graphics.drawable.ColorDrawable(android.graphics.Color.parseColor(listDividerColor))
            lv?.dividerHeight = 1
        }

        // Theme search boxes for module, acctype, area panels
        listOf(R.id.ll_module_search_box, R.id.ll_acctype_search_box, R.id.ll_area_search_box).forEach { boxId ->
            findViewById<android.view.View>(boxId)?.setBackgroundResource(inputBg)
        }
        listOf(R.id.edt_search_module, R.id.edt_search_acctype, R.id.edt_search_area).forEach { edtId ->
            findViewById<android.widget.EditText>(edtId)?.apply {
                setTextColor(android.graphics.Color.parseColor(inputTextColor))
                setHintTextColor(android.graphics.Color.parseColor(hintColor))
            }
        }

        // Theme Due Date field
        findViewById<android.view.View>(R.id.rl_duedate_input)?.setBackgroundResource(inputBg)
        etxt_duedate.setTextColor(android.graphics.Color.parseColor(inputTextColor))
        etxt_duedate.setHintTextColor(android.graphics.Color.parseColor(hintColor))

        // Theme Due Date inline panel
        val dueSectionText = if (isDark) "#D9EAF5" else "#17212B"
        val dueOrColor = if (isDark) "#537A96" else "#9AA3AE"

        // Panel label
        findViewById<android.widget.TextView>(R.id.tv_duedate_panel_label)
            ?.setTextColor(android.graphics.Color.parseColor(dueSectionText))

        // Section headers
        listOf(R.id.tv_duedate_day_header, R.id.tv_duedate_date_header, R.id.tv_duedate_picker_header).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(android.graphics.Color.parseColor(dueSectionText))
        }

        // OR dividers
        listOf(R.id.tv_duedate_or1, R.id.tv_duedate_or2).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(android.graphics.Color.parseColor(dueOrColor))
        }

        // Day spinner container background
        findViewById<android.view.View>(R.id.rl_day_spinner_container)
            ?.setBackgroundResource(if (isDark) R.drawable.filter_day_spinner_dark else R.drawable.rounded_shapes)

        // Day spinner — rebuild adapter with full dark/light popup theming
        val daySpinnerView = findViewById<android.widget.Spinner>(R.id.daySpinner)
        val spinnerTextColor = android.graphics.Color.parseColor(if (isDark) "#D9EAF5" else "#17212B")
        val dropdownTextColor = android.graphics.Color.parseColor(if (isDark) "#D9EAF5" else "#17212B")
        val dropdownItemBg = android.graphics.Color.parseColor(if (isDark) "#152130" else "#FFFFFF")
        val dropdownItemBgSelected = android.graphics.Color.parseColor(if (isDark) "#1D3147" else "#EDF0F5")
        val dayItems = arrayOf("01","02","03","04","05","06","07","08","09","10",
            "11","12","13","14","15","16","17","18","19","20",
            "21","22","23","24","25","26","27","28","29","30","31")
        val selectedPos = daySpinnerView?.selectedItemPosition ?: 0
        val dayAdapter = object : android.widget.ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, dayItems) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val v = super.getView(position, convertView, parent)
                (v as? android.widget.TextView)?.setTextColor(spinnerTextColor)
                return v
            }
            override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val v = super.getDropDownView(position, convertView, parent)
                v.setBackgroundColor(if (position == selectedPos) dropdownItemBgSelected else dropdownItemBg)
                (v as? android.widget.TextView)?.apply {
                    setTextColor(dropdownTextColor)
                    setPadding(
                        (16f * resources.displayMetrics.density).toInt(),
                        (12f * resources.displayMetrics.density).toInt(),
                        (16f * resources.displayMetrics.density).toInt(),
                        (12f * resources.displayMetrics.density).toInt()
                    )
                }
                return v
            }
        }
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        daySpinnerView?.adapter = dayAdapter
        // Restore selected position
        if (selectedPos < dayItems.size) daySpinnerView?.setSelection(selectedPos)
        // Theme the popup container background
        if (isDark) {
            daySpinnerView?.setPopupBackgroundResource(R.drawable.spinner_popup_bg_dark)
        } else {
            daySpinnerView?.setPopupBackgroundResource(android.R.color.white)
        }

        // Date chips — delegate to applyDateChipStyle() which respects current selection
        applyDateChipStyle(selectedDateChipId)

        // Toggle themed DatePickers — each was inflated with its own theme overlay, so colours are baked in
        val dpLight = findViewById<android.widget.DatePicker>(R.id.datePicker)
        val dpDark  = findViewById<android.widget.DatePicker>(R.id.datePicker_dark)
        dpLight?.visibility = if (isDark) android.view.View.GONE else android.view.View.VISIBLE
        dpDark?.visibility  = if (isDark) android.view.View.VISIBLE else android.view.View.GONE

        // Calendar wrapper card — matches active picker background
        val calWrapper = findViewById<android.view.View>(R.id.ll_datepicker_wrapper)
        val calBg = android.graphics.drawable.GradientDrawable()
        calBg.shape = android.graphics.drawable.GradientDrawable.RECTANGLE
        calBg.cornerRadius = 10f * resources.displayMetrics.density
        calBg.setColor(android.graphics.Color.parseColor(if (isDark) "#0F1C2A" else "#FFFFFF"))
        calBg.setStroke(
            (1.5f * resources.displayMetrics.density).toInt(),
            android.graphics.Color.parseColor(if (isDark) "#0F7250" else "#D5DCE6")
        )
        calWrapper?.background = calBg

        // Theme Call Days, Customer Name, Mobile input boxes
        listOf(R.id.ll_calldays_input_box, R.id.ll_custname_input_box, R.id.ll_mobile_input_box).forEach { id ->
            findViewById<android.view.View>(id)?.setBackgroundResource(inputBg)
        }
        listOf(R.id.edt_txt_last_call, R.id.etxt_custname, R.id.edt_txt_mobile).forEach { id ->
            findViewById<android.widget.EditText>(id)?.apply {
                setTextColor(android.graphics.Color.parseColor(inputTextColor))
                setHintTextColor(android.graphics.Color.parseColor(hintColor))
            }
        }

        // Theme member/pending panel labels + input box and field
        val memberLabelColor = if (isDark) "#D9EAF5" else "#17212B"
        listOf(R.id.tv_membertype_label, R.id.tv_memberno_label, R.id.tv_pendinginst_label).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(
                android.graphics.Color.parseColor(memberLabelColor)
            )
        }
        // Theme llOverdue section
        val overdueTextColor = if (isDark) "#D9EAF5" else "#17212B"
        val radioTint = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(if (isDark) "#0F7250" else "#0F7250")
        )
        listOf(R.id.tv_criteria_label, R.id.tv_pending_value_label).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(
                android.graphics.Color.parseColor(overdueTextColor)
            )
        }
        listOf(R.id.rb_gte, R.id.rb_lte, R.id.rb_eq, R.id.rb_lt, R.id.rb_gt).forEach { id ->
            findViewById<android.widget.RadioButton>(id)?.apply {
                setTextColor(android.graphics.Color.parseColor(overdueTextColor))
                buttonTintList = radioTint
            }
        }
        findViewById<android.view.View>(R.id.ll_pending_value_box)?.setBackgroundResource(inputBg)
        edt_txt_pending.setTextColor(android.graphics.Color.parseColor(overdueTextColor))
        edt_txt_pending.setHintTextColor(android.graphics.Color.parseColor(hintColor))
        findViewById<android.view.View>(R.id.ll_memberno_input_box)?.setBackgroundResource(inputBg)
        findViewById<android.widget.EditText>(R.id.edt_txt_memberno)?.apply {
            setTextColor(android.graphics.Color.parseColor(inputTextColor))
            setHintTextColor(android.graphics.Color.parseColor(hintColor))
        }

        // Theme empty state views for all 7 panels
        val emptyIconTint = if (isDark) "#2E5978" else "#B0BAC8"
        val emptyTextColor = if (isDark) "#537A96" else "#9AA3AE"
        val emptyIconIds = listOf(
            R.id.iv_empty_module, R.id.iv_empty_acctype, R.id.iv_empty_callstatus,
            R.id.iv_empty_sitevisit, R.id.iv_empty_risktype, R.id.iv_empty_area,
            R.id.iv_empty_membertype, R.id.iv_empty_pendinginst
        )
        val emptyTextIds = listOf(
            R.id.tv_empty_module, R.id.tv_empty_acctype, R.id.tv_empty_callstatus,
            R.id.tv_empty_sitevisit, R.id.tv_empty_risktype, R.id.tv_empty_area,
            R.id.tv_empty_membertype, R.id.tv_empty_pendinginst
        )
        emptyIconIds.forEach { id ->
            findViewById<android.widget.ImageView>(id)?.imageTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(emptyIconTint))
        }
        emptyTextIds.forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(
                android.graphics.Color.parseColor(emptyTextColor)
            )
        }
    }
}

