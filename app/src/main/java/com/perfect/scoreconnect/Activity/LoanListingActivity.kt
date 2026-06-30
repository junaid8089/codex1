package com.perfect.scoreconnect.Activity

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.LoanDuelistAdapter
import com.perfect.scoreconnect.Adapter.UserListViewAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ItemClickListener
import com.perfect.scoreconnect.Model.UserDetailsListItem
import com.perfect.scoreconnect.Model.UserList
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_listing.FilterData
import kotlinx.android.synthetic.main.activity_loan_listing.cvFilterData
import kotlinx.android.synthetic.main.activity_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_loan_listing.imback
import kotlinx.android.synthetic.main.activity_loan_listing.llaccount
import kotlinx.android.synthetic.main.activity_loan_listing.llarea
import kotlinx.android.synthetic.main.activity_loan_listing.llcall
import kotlinx.android.synthetic.main.activity_loan_listing.llcallDays
import kotlinx.android.synthetic.main.activity_loan_listing.llcstnme
import kotlinx.android.synthetic.main.activity_loan_listing.llduedte
import kotlinx.android.synthetic.main.activity_loan_listing.llmember
import kotlinx.android.synthetic.main.activity_loan_listing.llmobile
import kotlinx.android.synthetic.main.activity_loan_listing.llmodule
import kotlinx.android.synthetic.main.activity_loan_listing.llpending
import kotlinx.android.synthetic.main.activity_loan_listing.llrisk
import kotlinx.android.synthetic.main.activity_loan_listing.llsiteVist
import kotlinx.android.synthetic.main.activity_loan_listing.lluser
import kotlinx.android.synthetic.main.activity_loan_listing.rvOverduelist
import kotlinx.android.synthetic.main.activity_loan_listing.tvCallDays
import kotlinx.android.synthetic.main.activity_loan_listing.tvRiskType
import kotlinx.android.synthetic.main.activity_loan_listing.tvSetIntimation
import kotlinx.android.synthetic.main.activity_loan_listing.tvSiteVist
import kotlinx.android.synthetic.main.activity_loan_listing.tvUserName
import kotlinx.android.synthetic.main.activity_loan_listing.tvacctype
import kotlinx.android.synthetic.main.activity_loan_listing.tvarea
import kotlinx.android.synthetic.main.activity_loan_listing.tvcall
import kotlinx.android.synthetic.main.activity_loan_listing.tvcustnme
import kotlinx.android.synthetic.main.activity_loan_listing.tvduedte
import kotlinx.android.synthetic.main.activity_loan_listing.tvheading
import kotlinx.android.synthetic.main.activity_loan_listing.tvmember
import kotlinx.android.synthetic.main.activity_loan_listing.tvmobile
import kotlinx.android.synthetic.main.activity_loan_listing.tvmodule
import kotlinx.android.synthetic.main.activity_loan_listing.tvpending
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.lang.reflect.Type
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

class LoanListingActivity : BaseActivity(), View.OnClickListener, ItemClickListener {

    val TAG: String="LoanListingActivity"
    private var progressDialog: ProgressDialog? = null
    var module : String = ""
    var SubModule : String = ""
    var accountType : String = ""
    var TypeCode : String = ""
    var callstatus : String = ""
    var CallStatus : String = ""
    var area : String = ""
    var mobile_number : String = ""
    var pending_installment : String = ""
    var last_call : String = ""
    var sitevisit : String = ""
    var strSiteVisitname : String = ""
    var areacode : String = ""
    var AccountStatus : String = ""
    var AccountRiskType : String = ""
    var strRiskname : String = ""
    var strCallStatusname : String = ""
    var strPendingInstname : String = ""
    var PendingInstcriteria : String = ""
    var strCustname : String = ""
    var strBranchTypecode : String = ""
    lateinit var dbHelper : DBHandler
    var lstChk = ArrayList<String>()
    var sharedPreferences: SharedPreferences? =null
    var jsArray = JSONArray()
    private var array_sort1 = java.util.ArrayList<UserDetailsListItem>()
    var Useradapter: UserListViewAdapter?=null
    val alertDialog1=null;
    private var strUserId:String?=""
    private var strUserName:String?=""
    private var strMemberNo:String?=""
    private var strduedate:String?=""
    private var strdueday:String?=""
    private var etxt_custname:EditText?=null
    private var imSort: ImageView?=null
    private var imFilter: ImageView?=null

    private var strDemandDate:String?=""
    private var strMinAmnt:String?=""
    private var strMaxAmnt:String?=""
    private var strCriteria:String?="1"
    private var strMode:String?=""

    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var modeBack:Int = 0
    private var selPosition:Int = 0

    private var tvTitle: TextView?=null
    private lateinit var jarray1: JSONArray
    private lateinit var adapter: LoanDuelistAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //MultiDex.install(this)
        window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_loan_listing)
        applyColorTheme()

        if (getIntent().hasExtra("strUserId")) {
            strUserId = intent.getStringExtra("strUserId")
        }

        if (getIntent().hasExtra("strUserName")) {
            strUserName = intent.getStringExtra("strUserName")
        }
        if (getIntent().hasExtra("module")) {
            module = intent.getStringExtra("module")!!
        }
        if (getIntent().hasExtra("strSubModule")) {
        SubModule = intent.getStringExtra("strSubModule")!!
        }
        if(getIntent().hasExtra("accountType")) {
        accountType = intent.getStringExtra("accountType")!!
        }
        if (getIntent().hasExtra("TypeCode")) {
        TypeCode = intent.getStringExtra("TypeCode")!!
        }
        if (getIntent().hasExtra("area")) {
        area = intent.getStringExtra("area")!!
        }
        if (getIntent().hasExtra("areacode")) {
        areacode = intent.getStringExtra("areacode")!!
        }
        if (getIntent().hasExtra("mobile_number")) {
        mobile_number = intent.getStringExtra("mobile_number")!!
        }
        if (getIntent().hasExtra("pending_installment")) {
        pending_installment = intent.getStringExtra("pending_installment")!!
        }
        if (getIntent().hasExtra("callstatus")) {
        callstatus = intent.getStringExtra("callstatus")!!
        }
        if (getIntent().hasExtra("last_call")) {
        last_call = intent.getStringExtra("last_call")!!
        }
        if (getIntent().hasExtra("AccountStatus")) {
        AccountStatus = intent.getStringExtra("AccountStatus")!!
        }
        if (getIntent().hasExtra("AccountRiskType")) {
        AccountRiskType = intent.getStringExtra("AccountRiskType")!!
        }
        if (getIntent().hasExtra("strRiskname")) {
            strRiskname = intent.getStringExtra("strRiskname")!!
        }
        if (getIntent().hasExtra("sitevisit")) {
        sitevisit = intent.getStringExtra("sitevisit")!!
        }
        if (getIntent().hasExtra("strSiteVisitname")) {
            strSiteVisitname = intent.getStringExtra("strSiteVisitname")!!
        }
        if (getIntent().hasExtra("strCallStatusname")) {
            strCallStatusname = intent.getStringExtra("strCallStatusname")!!
        }
        if (getIntent().hasExtra("strPendingInstname")) {
            strPendingInstname = intent.getStringExtra("strPendingInstname")!!
        }
        if (getIntent().hasExtra("PendingInstcriteria")) {
            PendingInstcriteria = intent.getStringExtra("PendingInstcriteria")!!
        }

        if (getIntent().hasExtra("MemberNumber")) {
            strMemberNo = intent.getStringExtra("MemberNumber")
        }

        if (getIntent().hasExtra("CustomerName")) {
            strCustname = intent.getStringExtra("CustomerName")!!
        }

        if (getIntent().hasExtra("DueDateMode")){
            if (getIntent().getStringExtra("DueDateMode").equals("0")){
                if (getIntent().hasExtra("DueDate")) {
                    strduedate = intent.getStringExtra("DueDate")
                    //  strduedate = "09-03-2022"
                    Log.i("strduedate  2002223   ", strduedate!!);
                }
            }
            if (getIntent().getStringExtra("DueDateMode").equals("1")){
                if (getIntent().hasExtra("DueDate")) {
                    strdueday = intent.getStringExtra("DueDate")
                    //  strdueday = "09"
                }
            }

        }

        if (getIntent().hasExtra("strBranchTypecode")) {
            strBranchTypecode = intent.getStringExtra("strBranchTypecode")!!
        }

       // strduedate="5-4-2018"
        Log.e(TAG, "CUST_NAME  168  " + strCustname + "\n" + strduedate)


        if(strUserName!!.isEmpty()||strUserName!!.equals("null")){
            lluser.visibility=GONE
        }else{
            lluser.visibility= VISIBLE
            tvUserName.text=strUserName
        }


        if(module.isEmpty()||module.equals("null")){
            llmodule.visibility=GONE
        }else{
            llmodule.visibility= VISIBLE
            tvmodule.text=module
        }

        if(strCustname.isEmpty()||strCustname.equals("null")){
            llcstnme.visibility=GONE
        }else{
            llcstnme.visibility= VISIBLE
            tvcustnme.text=strCustname
        }


        if(strMemberNo!!.isEmpty()||strMemberNo.equals("null")){
            llmember.visibility=GONE
        }else{
            llmember.visibility= VISIBLE
            tvmember.text=strMemberNo
        }


        if(strduedate!!.isEmpty()||strduedate.equals("null")){
            llduedte.visibility=GONE
        }else{
            llduedte.visibility= VISIBLE
            tvduedte.text=strduedate
        }
        if(accountType.isEmpty()||accountType.equals("null")){
            llaccount.visibility=GONE
        }else{
            llaccount.visibility= VISIBLE
            tvacctype.text=accountType
        }
        if(callstatus.isEmpty()||callstatus.equals("null")){
            llcall.visibility=GONE
        }else{
            llcall.visibility= VISIBLE
            tvcall.text=strCallStatusname
        }
        if(strSiteVisitname.isEmpty()||strSiteVisitname.equals("null")){
            llsiteVist.visibility=GONE
        }else{
            llsiteVist.visibility= VISIBLE
            tvSiteVist.text=strSiteVisitname
        }
        if(area.isEmpty()||area.equals("null")){
            llarea.visibility=GONE
        }else{
            llarea.visibility= VISIBLE
            tvarea.text=area
        }
        if(mobile_number.isEmpty()||mobile_number.equals("null")){
            llmobile.visibility=GONE
        }else{
            llmobile.visibility= VISIBLE
            tvmobile.text=mobile_number
        }
        if(strPendingInstname.isEmpty()||strPendingInstname.equals("null")){
            llpending.visibility=GONE
        }else{
            llpending.visibility= VISIBLE
            tvpending.text=strPendingInstname
        }
        if(strRiskname.isEmpty()||strRiskname.equals("null")){
            llrisk.visibility=GONE
        }else{
            llrisk.visibility= VISIBLE
            tvRiskType.text=strRiskname
        }
        if(last_call.isEmpty()||last_call.equals("null")){
            llcallDays.visibility=GONE
        }else{
            llcallDays.visibility= VISIBLE
            tvCallDays.text=last_call
        }



        setRegViews()
        Log.e(TAG,"00000000000")
        Log.e(TAG,"112233  Start")
        getList(0)
        sharedPreferences = getSharedPreferences("AccountNo", Context.MODE_PRIVATE)


    }

    private fun applyColorTheme() {
        val tm = com.perfect.scoreconnect.Helper.ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density

        val isDark = c.isDark
        val screenBg   = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val cardBg     = if (isDark) "#142233" else "#FFFFFF"
        val cardBdr    = if (isDark) "#1E3450" else "#DDE4EE"
        val textMain   = if (isDark) "#FFFFFF" else "#1F2933"
        val textMuted  = if (isDark) "#6B84A0" else "#7B8794"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"
        val filterBg   = if (isDark) "#1A2E45" else "#EBF0F7"
        val intimationBg = if (isDark) "#1B4070" else "#145C8A"
        val badgeBg    = if (isDark) "#1B4070" else "#145C8A"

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
        val iconBtnShape = {
            android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(android.graphics.Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
            }
        }
        listOf(R.id.imback, R.id.imSort, R.id.imFilter, R.id.imHome).forEach { id ->
            val v = findViewById<android.view.View?>(id)
            v?.background = iconBtnShape()
            (v as? android.widget.ImageView)?.imageTintList = iconTint
        }

        // Toolbar title
        (findViewById<android.view.View?>(R.id.tvScreenTitle) as? android.widget.TextView)
            ?.setTextColor(android.graphics.Color.parseColor(textMain))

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

        // Info card (CardView containing heading + Set Intimation + filter panel)
        (findViewById<android.view.View?>(R.id.tvheading) as? android.widget.TextView)
            ?.setTextColor(android.graphics.Color.parseColor(textMuted))
        (findViewById<android.view.View?>(R.id.tvSetIntimation) as? android.widget.TextView)?.apply {
            val bgShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(android.graphics.Color.parseColor(intimationBg))
            }
            background = bgShape
            setTextColor(android.graphics.Color.WHITE)
        }

        // Filter panel background
        (findViewById<android.view.View?>(R.id.cvFilterData) as? android.widget.LinearLayout)?.apply {
            val bgShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(android.graphics.Color.parseColor(filterBg))
            }
            background = bgShape
        }

        // "Filtered Data" header button — background + text colour
        val filterHeaderBg = if (isDark) "#1A3A55" else "#E8F3FB"
        val filterHeaderText = if (isDark) "#6EC6F5" else "#145C8A"
        (findViewById<android.view.View?>(R.id.FilterData) as? android.widget.TextView)?.apply {
            val bgShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(android.graphics.Color.parseColor(filterHeaderBg))
            }
            background = bgShape
            setTextColor(android.graphics.Color.parseColor(filterHeaderText))
        }

        // Filter row labels and values inside the panel
        val filterLabelColor = android.graphics.Color.parseColor(if (isDark) "#6B84A0" else "#7B8794")
        val filterValueColor = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
        listOf(
            R.id.tvUserName, R.id.tvmember, R.id.tvmodule, R.id.tvacctype,
            R.id.tvcall, R.id.tvSiteVist, R.id.tvRiskType, R.id.tvarea,
            R.id.tvpending, R.id.tvcustnme, R.id.tvduedte, R.id.tvmobile, R.id.tvCallDays
        ).forEach { id ->
            (findViewById<android.view.View?>(id) as? android.widget.TextView)
                ?.setTextColor(filterValueColor)
        }
        // Label TextViews are identified by style — walk the filter panel rows
        val panel = findViewById<android.view.View?>(R.id.cvFilterData) as? android.widget.LinearLayout
        panel?.let {
            for (i in 0 until it.childCount) {
                val row = it.getChildAt(i)
                if (row is android.widget.LinearLayout && row.childCount >= 1) {
                    (row.getChildAt(0) as? android.widget.TextView)
                        ?.setTextColor(filterLabelColor)
                }
            }
        }

        // Outer info CardView — light blue in both themes
        val infoBlueBg = if (isDark) "#0D2545" else "#E3F0FF"
        val infoCard = (findViewById<android.view.View?>(R.id.tvheading))?.parent?.parent
        if (infoCard is androidx.cardview.widget.CardView) {
            infoCard.setCardBackgroundColor(android.graphics.Color.parseColor(infoBlueBg))
        }
    }

    private fun setRegViews() {

        tvTitle = findViewById<TextView>(R.id.tvTitle)
        etxt_custname = findViewById<EditText>(R.id.etxt_custname)
        imSort= findViewById<ImageView>(R.id.imSort)
        imFilter= findViewById<ImageView>(R.id.imFilter)
        tvTitle!!.text= "0"
        imSort!!.setOnClickListener(this)
        imFilter!!.setOnClickListener(this)
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        FilterData.setOnClickListener(this)
        tvSetIntimation.setOnClickListener(this)

    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.FilterData -> {
                if (cvFilterData.visibility == GONE) {
                    cvFilterData.visibility = VISIBLE
                } else {
                    cvFilterData.visibility = GONE
                }

            }
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imSort -> {
                Config.disableClick1(v)
                SortData()
            }

            R.id.imFilter ->{
                Config.disableClick1(v)
                FilterData()
            }


            R.id.imback -> {
                onBackPressed()
            }
            R.id.tvSetIntimation -> {
                var accountNo: String = ""
                val gson = Gson()
                val json = sharedPreferences!!.getString("Set", "")
                if (json!!.isEmpty()) {
                    Toast.makeText(applicationContext, "Select Notification", Toast.LENGTH_LONG)
                            .show();
                } else {
                    val collectionType: Type = object : TypeToken<List<String?>?>() {}.getType()
                    val arrPackageData: List<String> = gson.fromJson(json, collectionType)
                    for (accountNos in arrPackageData) {
                        Log.e("lstChk_size   ", "lstChk_size   " + accountNo)
                        if (accountNo.isEmpty()) {
                            accountNo = accountNos
                        } else {
                            accountNo = accountNo + "," + accountNos
                        }


                        //   accountNo =accountNos
                        //  accountNo ="001029010270    001029010271    001029010276"
                    }
                    if (accountNo!!.isNotEmpty()) {
                        LoanNotificaationPopup(accountNo)
                    }

                }

            }
        }
    }

    private fun SortData() {

            strDemandDate=""
            strMinAmnt =""
            strMaxAmnt = ""

            try {
                val builder1 = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
                val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                val layout1 = inflater1.inflate(R.layout.defaulter_sort_popup, null)

                val tv_sortDemanddate  = layout1.findViewById<EditText>(R.id.tv_sortDemanddate)
                val tv_sortAmountMin  = layout1.findViewById<EditText>(R.id.tv_sortAmountMin)
                val tv_sortAmountMax  = layout1.findViewById<EditText>(R.id.tv_sortAmountMax)
                val btnSort  = layout1.findViewById<Button>(R.id.btnSort)

                val checkbox_asc = layout1.findViewById<CheckBox>(R.id.checkbox_asc)
                val checkbox_dsc = layout1.findViewById<CheckBox>(R.id.checkbox_dsc)

                val checkbox_dueDate = layout1.findViewById<CheckBox>(R.id.checkbox_dueDate)
                val checkbox_dueAmnt = layout1.findViewById<CheckBox>(R.id.checkbox_dueAmnt)
                val checkbox_pendInst = layout1.findViewById<CheckBox>(R.id.checkbox_pendInst)
                val checkbox_name = layout1.findViewById<CheckBox>(R.id.checkbox_name)
                val checkbox_memno = layout1.findViewById<CheckBox>(R.id.checkbox_memno)
                val checkbox_accno = layout1.findViewById<CheckBox>(R.id.checkbox_accno)


                if (strCriteria=="1"){
                    checkbox_asc.isChecked=true
                    checkbox_dsc.isChecked=false
                }else{
                    checkbox_asc.isChecked=false
                    checkbox_dsc.isChecked=true
                }

                if (strMode=="1"){
                    checkbox_dueDate.isChecked=true
                }
                else if (strMode=="2"){
                    checkbox_dueAmnt!!.isChecked=true
                }
                else if (strMode=="3"){
                    checkbox_pendInst.isChecked=true
                }
                else if (strMode=="4"){
                    checkbox_name.isChecked=true
                }
                else if (strMode=="5"){
                    checkbox_memno.isChecked=true
                }
                else if (strMode=="6"){
                    checkbox_accno.isChecked=true
                }



                val c = Calendar.getInstance()
                tv_sortDemanddate.setText(
                        c.get(Calendar.DAY_OF_MONTH)
                                .toString() + "-" + (c.get(Calendar.MONTH) + 1) + "-" + c.get(
                                Calendar.YEAR
                        )
                )

                tv_sortDemanddate.keyListener=null
                tv_sortDemanddate.setOnClickListener(View.OnClickListener {
                    val c = Calendar.getInstance()
                    mYear = c.get(Calendar.YEAR)
                    mMonth = c.get(Calendar.MONTH)
                    mDay = c.get(Calendar.DAY_OF_MONTH)
                    val datePickerDialog = DatePickerDialog(
                            this@LoanListingActivity,
                            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                                tv_sortDemanddate.setText(
                                        dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                                )
                            }, mYear, mMonth, mDay
                    )
                    //  datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
                    c.add(Calendar.YEAR, -2)
                    datePickerDialog.datePicker.minDate = c.timeInMillis
                    val maxDate = Calendar.getInstance()
                    maxDate.set(Calendar.DAY_OF_MONTH, mDay)
                    maxDate.set(Calendar.MONTH, mMonth)
                    maxDate.set(Calendar.YEAR, mYear)
                    datePickerDialog.show()
                })


                checkbox_asc.setOnClickListener(View.OnClickListener {
                    checkbox_asc.isChecked = true
                    checkbox_dsc.isChecked = false
                    strCriteria = "1"
                })


                checkbox_dsc.setOnClickListener(View.OnClickListener {
                    checkbox_asc.isChecked = false
                    checkbox_dsc.isChecked = true
                    strCriteria = "2"
                })

                checkbox_dueDate.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = true
                    checkbox_dueAmnt.isChecked = false
                    checkbox_pendInst.isChecked = false
                    checkbox_name.isChecked = false
                    checkbox_memno.isChecked = false
                    checkbox_accno.isChecked = false
                    strMode = "1"

                })

                checkbox_dueAmnt.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = false
                    checkbox_dueAmnt.isChecked = true
                    checkbox_pendInst.isChecked = false
                    checkbox_name.isChecked = false
                    checkbox_memno.isChecked = false
                    checkbox_accno.isChecked = false
                    strMode = "2"

                })
                checkbox_pendInst.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = false
                    checkbox_dueAmnt.isChecked = false
                    checkbox_pendInst.isChecked = true
                    checkbox_name.isChecked = false
                    checkbox_memno.isChecked = false
                    checkbox_accno.isChecked = false
                    strMode = "3"

                })

                checkbox_name.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = false
                    checkbox_dueAmnt.isChecked = false
                    checkbox_pendInst.isChecked = false
                    checkbox_name.isChecked = true
                    checkbox_memno.isChecked = false
                    checkbox_accno.isChecked = false
                    strMode = "4"

                })

                checkbox_memno.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = false
                    checkbox_dueAmnt.isChecked = false
                    checkbox_pendInst.isChecked = false
                    checkbox_name.isChecked = false
                    checkbox_memno.isChecked = true
                    checkbox_accno.isChecked = false
                    strMode = "5"

                })
                checkbox_accno.setOnClickListener(View.OnClickListener {
                    checkbox_dueDate.isChecked = false
                    checkbox_dueAmnt.isChecked = false
                    checkbox_pendInst.isChecked = false
                    checkbox_name.isChecked = false
                    checkbox_memno.isChecked = false
                    checkbox_accno.isChecked = true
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

                    if (strMode!!.isEmpty()) {
                        Toast.makeText(
                                applicationContext,
                                "Select Sorting Value",
                                Toast.LENGTH_SHORT
                        ).show()
                    } else {

                        Log.e(TAG,"112233  Sort")
                        modeBack = 1
                        getList(0)
                        alertDialogSort.dismiss()
                    }

                    Log.e(
                            "SORT_DATA   ",
                            "SORT_DATA    " + strDemandDate + "  " + strMode + "  " + strCriteria
                    )

                })
                com.perfect.scoreconnect.Helper.PopupThemeHelper.applySortPopup(layout1, com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this))
                layout1.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialogSort.dismiss() }
                alertDialogSort.show()
                alertDialogSort.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))

            }catch (e: Exception){

            }

    }

    private fun FilterData() {
       // strSubModule = ""
        strCustname = ""
        mobile_number=""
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

            btn_Ok.setOnClickListener(View.OnClickListener {

                strCustname = tv_demandCustName.text.toString();
                mobile_number = tv_demandphone.text.toString();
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
                Log.e(TAG,"112233  Filter")
                modeBack = 1
                getList(0)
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

    private fun LoanNotificaationPopup(AccountNo: String) {

        try {

            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.notification_popup, null)

            var btnSubmit = layout.findViewById<Button>(R.id.btnSubmit)
            var rv_recycler_view = layout.findViewById<RecyclerView>(R.id.rv_recycler_view)
            var tv_agentnote = layout.findViewById<EditText>(R.id.tv_agentnote)

            builder.setView(layout)
            val alertDialog1 = builder.create()


            getTabData(layout, rv_recycler_view)
            Log.e(TAG, "Loan Account    " + AccountNo)
            tv_agentnote.setText("Loan Account : " + AccountNo)
            btnSubmit.setOnClickListener(View.OnClickListener {
                //Toast.makeText(context,"Click   ",Toast.LENGTH_LONG).show()
                CheckValidation(tv_agentnote, alertDialog1)
                //  alertDialog1.dismiss()
            })

            alertDialog1.show()

        }catch (e: Exception){

        }

    }

    private fun getTabData(view: View, rv_recycler_view: RecyclerView) {

        when(ConnectivityUtils.isConnected(this)) {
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
                    progressDialog = ProgressDialog(this, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(resources.getDrawable(R.drawable.progress))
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
                        val TokenSP = getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        val BranchCodesp: SharedPreferences = getSharedPreferences(
                                Config.SHARED_PREF17,
                                0
                        )
                        requestObject1.put("Reqmode", "14")
                        requestObject1.put(
                                "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                        )
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1    655   "+requestObject1)
                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                            okhttp3.MediaType.parse("application/json; charset=utf-8"),
                            requestObject1.toString()
                    )
                    val call = apiService.getHigerAutList("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                val jobj = jObject.getJSONObject("UserDetailsInfo")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jArray = jobj.getJSONArray("UserDetailsList")
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    } else {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        array_sort1 = java.util.ArrayList<UserDetailsListItem>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)
                                            array_sort1.add(
                                                    UserDetailsListItem(
                                                            jsonObject.getString("User_ID"),
                                                            jsonObject.getString("UserName")
                                                    )
                                            )
                                        }

                                        rv_recycler_view.layoutManager = LinearLayoutManager(
                                                this@LoanListingActivity,
                                                RecyclerView.VERTICAL,
                                                false
                                        )
                                        Useradapter = UserListViewAdapter(this@LoanListingActivity,
                                                jArray,
                                                UserList { ListData ->
                                                    val jsonData = JSONObject()
                                                    val userListData = getSharedPreferences(
                                                            Config.SHARED_PREF22,
                                                            0
                                                    )
                                                    if (ListData.size == 0) {
                                                        userListData.edit().clear().apply()
                                                    } else {
                                                        var mStringArray =
                                                                arrayOfNulls<String>(ListData!!.size)
                                                        mStringArray = ListData.toArray(mStringArray)
                                                        jsArray = JSONArray();

                                                        for (i in 0 until mStringArray.size) {
                                                            Log.e(TAG, "408   " + mStringArray[i])
                                                            val jsonData = JSONObject()
                                                            jsonData.put("User_ID", mStringArray[i])
                                                            jsArray.put(jsonData)
                                                        }

                                                        userListData.edit()
                                                                .putString("jsData", jsArray.toString())
                                                                .apply()
                                                        val jsData = userListData.getString(
                                                                "jsData",
                                                                null
                                                        )
                                                        Log.e(
                                                                "ListData",
                                                                "ListData   348    " + jsData
                                                        );
                                                    }

                                                })
                                        rv_recycler_view.adapter = Useradapter

                                    }


                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()
                                                        Config.dologoutchanges(this@LoanListingActivity)

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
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

                            } catch (e: java.lang.Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }

                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                            Log.e(TAG, "onFailure   " + t.toString())
                        }

                    });

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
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


    private fun CheckValidation(
            tv_agentnote: EditText,
            alertDialog1: AlertDialog
    ) {
        val jsUserList  = getSharedPreferences(Config.SHARED_PREF22, 0)
        val jsData = jsUserList.getString("jsData", null)
        if(tv_agentnote.text.toString().isEmpty()){
            tv_agentnote.setError("Please Enter notification note")
        }else if(jsData==null){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please select recipient.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                    dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }else{


            getNotificationResult(jsData, tv_agentnote, alertDialog1)
           // alertDialog1.dismiss()

        }
    }

    private fun getNotificationResult(
            jsData: String?,
            tv_agentnote: EditText,
            alertDialog1: AlertDialog
    ) {
        val userListData = getSharedPreferences(Config.SHARED_PREF22, 0)
        userListData.edit().clear().apply()
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                try {
                    progressDialog = ProgressDialog(this, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(resources.getDrawable(R.drawable.progress))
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
                        val TokenSP = getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        val strDate = Calendar.getInstance().time
                        val df = SimpleDateFormat("yyyy-MM-dd")
                        val formattedDate = df.format(strDate)
                        jsArray = JSONArray(jsData)

                        Log.e(TAG, "jsArray   556  " + jsArray);
                        /* val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                         val DtDate = sdf1.parse(strDate)
                         val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                         strDate = sdf2.format(DtDate)*/

                        requestObject1.put(
                                "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                        )
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("TransDate", formattedDate)
                        requestObject1.put("List", jsArray)
                        requestObject1.put("NotificationMessage", tv_agentnote.text.toString())
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "requestObject1  569  " + requestObject1)

                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                            okhttp3.MediaType.parse("application/json; charset=utf-8"),
                            requestObject1.toString()
                    )
                    val call = apiService.getNotificationData("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {

                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                alertDialog1.dismiss()
                                progressDialog!!.dismiss()

                                val jObject = JSONObject(response!!.body())
                                Log.e(TAG, "RESPONSE 543 " + response!!.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jsonObj =
                                            jObject.getJSONObject("notificationDetailsUpdateInfo")
                                    //Toast.makeText(this@NotificationActivity,jsonObj.getString("Message"),Toast.LENGTH_LONG).show()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setIcon(R.drawable.logo)
                                    dialogBuilder.setTitle(R.string.app_name)
                                    dialogBuilder.setMessage(jsonObj.getString("Message"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        // finish()
                                                        Log.e(TAG, "CLOSE  555")
                                                        //  alertDialog1.dismiss()
                                                        dialog.dismiss()


                                                    })
                                    val alert = dialogBuilder.create()
                                    alert.show()


                                } else if (jObject.getString("StatusCode") == "1") {
                                    //   progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()
                                                        Config.dologoutchanges(this@LoanListingActivity)
                                                        // alertDialog1.dismiss()

                                                    })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    //   progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()
                                                        //  alertDialog1.dismiss()
                                                    })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }


                            } catch (e: java.lang.Exception) {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "catch   602   " + e.toString())
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            Log.e(TAG, "onFailure   607   " + t.toString())
                            alertDialog1!!.dismiss()
                            // progressDialog!!.dismiss()

                        }

                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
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


    private fun getList(value : Int) {
       // rvOverduelist.adapter = null
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@LoanListingActivity, R.style.Progress)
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



                        Log.e(TAG,"DATA SEARCH    7391    "
                                +"\n"+"User_ID              : "+strUserId
                                +"\n"+"SubModule            : "+SubModule
                                +"\n"+"TypeCode             : "+TypeCode
                                +"\n"+"ID_Area              : "+areacode
                                +"\n"+"Mobile               : "+mobile_number
                                +"\n"+"PendingInst          : "+pending_installment
                                +"\n"+" CallStatusId        : "+callstatus
                                +"\n"+"CallDays             : "+last_call
                                +"\n"+"AccountStatus        : " +AccountStatus
                                +"\n"+"AccountRiskType      : "+AccountRiskType
                                +"\n"+"SiteVisitRequest     : "+sitevisit
                                +"\n"+"PendingInstcriteria  : "+PendingInstcriteria
                                +"\n"+"MemberNumber         : "+strMemberNo
                                +"\n"+"CustomerName         : "+strCustname
                                +"\n"+"DueDate              : "+strduedate
                                +"\n"+"BranchCode           : "+strBranchTypecode)



                        //    val strUserId = applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserId)
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF1,
                                0
                        )
                        val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                        val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                        val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                        val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                        val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                        val commonCode = CommonCodepref.getString("commonappcode", null)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1= Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                                "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                        )
                        )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("TypeCode", TypeCode)
                        requestObject1.put("Status", 0)
                        requestObject1.put("ID_Area", areacode)
                        requestObject1.put("Mobile", mobile_number)
                        requestObject1.put("PendingInst", pending_installment)
                        requestObject1.put("CallStatusId", callstatus)
                        requestObject1.put("CallDays", last_call)
                        requestObject1.put("AccountStatus", AccountStatus)
                        requestObject1.put("AccountRiskType", AccountRiskType)
                        requestObject1.put("SiteVisitRequest", sitevisit)
                        requestObject1.put("PendingInstcriteria", PendingInstcriteria)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("MemberNumber", strMemberNo)
                        requestObject1.put("CustomerName", strCustname)
                        requestObject1.put("BranchCode", strBranchTypecode)
                         if(strduedate.equals(""))
                        {
                            requestObject1.put("DueDate", "")
                        }
                        else
                        {
                        requestObject1.put("DueDate", tvduedte.text.toString())
                         }

                        if(strdueday.equals("")){
                            requestObject1.put("DueDay", "")
                        }else{
                            requestObject1.put("DueDay", strdueday)
                        }


                        requestObject1.put("Mode", strMode)
                        requestObject1.put("criteria", strCriteria)
                        requestObject1.put("criteria", strCriteria)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "requestObject1  73920 " + token1)
                        Log.e(TAG, "requestObject1  739210 " + requestObject1)

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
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
                    val call = apiService.getList("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                                call: retrofit2.Call<String>, response:
                                Response<String>
                        ) {
                            try {

                                Log.e(TAG, "onResponse   759 " + response.body())

                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonitoringProcessData")
                                if (jObject.getString("StatusCode") == "0") {
                                    tvheading.visibility = VISIBLE
                                   val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                    //   tvheading.text = "* Data showing as on "+ dateFormat.format(getDaysAgo(1))
                                     /* tvheading.text =
                                              //"* Data showing as on " + strduedate
                                      "* Data showing as on " + dateFormat.format(Date())*/
                                   /* val date = SimpleDateFormat("dd-MM-yyyy").parse("14-02-2018")
                                     Log.i("DATE", date.toString());*/
                                  /* tvheading.text =
                                            "* Data showing as on " + date
*/
                                  //  tvheading.text = "* Data showing as on " + dateFormat.format(Date())
                                    if (this@LoanListingActivity.strduedate.equals("")){
                                        tvheading.text = "* Data showing as on " + dateFormat.format(Date())
                                    }
                                    else {
                                        tvheading.text = "* Data showing as on " + this@LoanListingActivity.strduedate
                                    }


//                                    val jarray = jobjt.getJSONArray("odMonitoringProcessDataLists")
                                    jarray1 = jobjt.getJSONArray("odMonitoringProcessDataLists")
                                    tvTitle!!.text= ""+jarray1.length().toString()+""

                                    if (value == 0){

                                        Log.e(TAG,"00112233   ")
                                        val lLayout = GridLayoutManager(this@LoanListingActivity, 1)
                                        rvOverduelist!!.layoutManager =
                                            lLayout as RecyclerView.LayoutManager?
                                        rvOverduelist!!.setHasFixedSize(true)
                                        adapter = LoanDuelistAdapter(applicationContext, jarray1, strUserName!!, com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(applicationContext))
                                        rvOverduelist!!.adapter = adapter
                                        adapter!!.setClickListener(this@LoanListingActivity)
                                    }else{
                                        jarray1 = jobjt.getJSONArray("odMonitoringProcessDataLists")
                                        tvTitle!!.text= ""+jarray1.length().toString()+""
                                        Log.e(TAG,"001122441   ")
                                        Log.e(TAG,"001122442   "+jarray1.getJSONObject(2))
                                        Log.e(TAG,"001122443   "+jarray1.getJSONObject(1))
                                        var jsonObject = jarray1.getJSONObject(selPosition)

                                        jarray1.put(selPosition, jsonObject)
                                        Log.e(TAG,"00112244400   "+jarray1.getJSONObject(0))
                                        adapter.updateData(jarray1,selPosition)  // Use updateData() to refresh adapter
                                    }




                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()


                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()

                                                        if (modeBack == 0){
                                                            Config.dologoutchanges(this@LoanListingActivity)
                                                            startActivity(
                                                                Intent(
                                                                    this@LoanListingActivity,
                                                                    SplashActivity::class.java
                                                                )
                                                            )
                                                        }




                                                    })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanListingActivity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()
                                                        if (modeBack == 0){
                                                            finish()
                                                        }

                                                    })
                                        .setCancelable(false)

                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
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
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        "No Internet Connection!!",
                        Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }

    }

    private fun getList1() {
        // rvOverduelist.adapter = null
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@LoanListingActivity, R.style.Progress)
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



                        Log.e(TAG,"DATA SEARCH    7391    "
                                +"\n"+"User_ID              : "+strUserId
                                +"\n"+"SubModule            : "+SubModule
                                +"\n"+"TypeCode             : "+TypeCode
                                +"\n"+"ID_Area              : "+areacode
                                +"\n"+"Mobile               : "+mobile_number
                                +"\n"+"PendingInst          : "+pending_installment
                                +"\n"+" CallStatusId        : "+callstatus
                                +"\n"+"CallDays             : "+last_call
                                +"\n"+"AccountStatus        : " +AccountStatus
                                +"\n"+"AccountRiskType      : "+AccountRiskType
                                +"\n"+"SiteVisitRequest     : "+sitevisit
                                +"\n"+"PendingInstcriteria  : "+PendingInstcriteria
                                +"\n"+"MemberNumber         : "+strMemberNo
                                +"\n"+"CustomerName         : "+strCustname
                                +"\n"+"DueDate              : "+strduedate
                                +"\n"+"BranchCode           : "+strBranchTypecode)



                        //    val strUserId = applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserId)
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                        val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                        val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                        val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                        val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                        val commonCode = CommonCodepref.getString("commonappcode", null)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1= Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("TypeCode", TypeCode)
                        requestObject1.put("Status", 0)
                        requestObject1.put("ID_Area", areacode)
                        requestObject1.put("Mobile", mobile_number)
                        requestObject1.put("PendingInst", pending_installment)
                        requestObject1.put("CallStatusId", callstatus)
                        requestObject1.put("CallDays", last_call)
                        requestObject1.put("AccountStatus", AccountStatus)
                        requestObject1.put("AccountRiskType", AccountRiskType)
                        requestObject1.put("SiteVisitRequest", sitevisit)
                        requestObject1.put("PendingInstcriteria", PendingInstcriteria)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("MemberNumber", strMemberNo)
                        requestObject1.put("CustomerName", strCustname)
                        requestObject1.put("BranchCode", strBranchTypecode)
                        if(strduedate.equals(""))
                        {
                            requestObject1.put("DueDate", "")
                        }
                        else
                        {
                            requestObject1.put("DueDate", tvduedte.text.toString())
                        }

                        if(strdueday.equals("")){
                            requestObject1.put("DueDay", "")
                        }else{
                            requestObject1.put("DueDay", strdueday)
                        }


                        requestObject1.put("Mode", strMode)
                        requestObject1.put("criteria", strCriteria)
                        requestObject1.put("criteria", strCriteria)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "requestObject1  73920 " + token1)
                        Log.e(TAG, "requestObject1  73921 " + requestObject1)

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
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
                    val call = apiService.getList("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {

                                Log.e(TAG, "onResponse   759 " + response.body())

                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonitoringProcessData")
                                if (jObject.getString("StatusCode") == "0") {
                                    tvheading.visibility = VISIBLE
                                    val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                    //   tvheading.text = "* Data showing as on "+ dateFormat.format(getDaysAgo(1))
                                    /* tvheading.text =
                                             //"* Data showing as on " + strduedate
                                     "* Data showing as on " + dateFormat.format(Date())*/
                                    /* val date = SimpleDateFormat("dd-MM-yyyy").parse("14-02-2018")
                                      Log.i("DATE", date.toString());*/
                                    /* tvheading.text =
                                              "* Data showing as on " + date
  */
                                    //  tvheading.text = "* Data showing as on " + dateFormat.format(Date())
                                    if (this@LoanListingActivity.strduedate.equals("")){
                                        tvheading.text = "* Data showing as on " + dateFormat.format(Date())
                                    }
                                    else {
                                        tvheading.text = "* Data showing as on " + this@LoanListingActivity.strduedate
                                    }



//                                    val jarray = jobjt.getJSONArray("odMonitoringProcessDataLists")

                                    Handler(Looper.getMainLooper()).postDelayed({

                                        jarray1 = jobjt.getJSONArray("odMonitoringProcessDataLists")
                                        tvTitle!!.text= ""+jarray1.length().toString()+""
                                        Log.e(TAG,"001122441   ")
                                        Log.e(TAG,"001122442   "+jarray1.getJSONObject(2))
                                        Log.e(TAG,"001122443   "+jarray1.getJSONObject(1))
                                        var jsonObject = jarray1.getJSONObject(1)



                                        jarray1.put(0, jsonObject)
                                        Log.e(TAG,"00112244400   "+jarray1.getJSONObject(0))
                                        adapter.updateData(jarray1,0)  // Use updateData() to refresh adapter

                                      //  adapter.notifyItemChanged(0)
                                    }, 1000) // Delay for 1 sec







                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()


                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanListingActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()

                                                if (modeBack == 0){
                                                    Config.dologoutchanges(this@LoanListingActivity)
                                                    startActivity(
                                                        Intent(
                                                            this@LoanListingActivity,
                                                            SplashActivity::class.java
                                                        )
                                                    )
                                                }




                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanListingActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                if (modeBack == 0){
                                                    finish()
                                                }

                                            })
                                        .setCancelable(false)

                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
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
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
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
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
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
    }

    fun getDaysAgo(daysAgo: Int): Date {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return calendar.time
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


    fun addRemoveList(accountNo: String?, bool: Boolean) {
        Log.e("HHHH", "HEllo   ")
        if (bool){
            lstChk.add("" + accountNo)
        }else{
            lstChk.remove("" + accountNo)
        }



    }

    override fun onRestart() {
        super.onRestart()
        //recreate()

       getList(1)
//        getList1()
        Log.e(TAG,"112233  onRestart  :  "+jarray1)
//        var jsonObject = jarray1.getJSONObject(1)
//
//        jarray1.put(0, jsonObject)
//        Log.e(TAG,"001122444   "+jarray1.getJSONObject(2))
//        adapter.notifyItemChanged(0)



    }

    override fun onResume() {
        super.onResume()


    }

    override fun onClick(position: Int, data: String) {
       Log.e(TAG,"12121212  "+position+"  :  "+data)

        if (data.equals("LoanListClick")) {
            selPosition = position
            var jsonObject = jarray1.getJSONObject(position)
            val i = Intent(this, LoanDetailsActivity::class.java)
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
            i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
            i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
            i.putExtra("AccountNo",jsonObject!!.getString("AccountNo") )
            i.putExtra("Custname",jsonObject!!.getString("Custname") )
            i.putExtra("ActionType","1" )
            startActivity(i)

        }

        if (data.equals("LoanSiteVisitClick")) {
            selPosition = position
            var jsonObject = jarray1.getJSONObject(position)
            when(ConnectivityUtils.isConnected(this)) {
                false -> {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("No Internet Connection!! Go to offline mode for Further Purpose.")
                        .setCancelable(false)
                        .setPositiveButton(
                            "OK",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                                val fromSP = this.getSharedPreferences(Config.SHARED_PREF14,0)
                                val fromEditer = fromSP.edit()
                                fromEditer.putString("From", "MPIN")
                                fromEditer.commit()
                                var intent = Intent(this, OfflineModeActivity::class.java)
                                startActivity(intent)
                                finish()


                            })
                        .setNegativeButton(
                            "cancel",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert= dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.BLUE)
                    val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                    nbutton.setTextColor(Color.BLUE)

                }
                true -> {
                    try {
                        jsonObject = jarray1.getJSONObject(position)
                        val i = Intent(this, SitevisitRemarkActivity::class.java)
                        i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                        i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
                        i.putExtra("AccountNo",jsonObject!!.getString("AccountNo") )
                        i.putExtra("Custname",jsonObject!!.getString("Custname") )
                        i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        i.putExtra("ReqTypeMode", "1")
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i)
//                                (context as Activity).finish()
//
                    } catch (e: JSONException) {
                        e.printStackTrace()
                        Log.e(TAG,"JSONException   "+e.toString())
                    }
                }
            }

        }
    }





}
