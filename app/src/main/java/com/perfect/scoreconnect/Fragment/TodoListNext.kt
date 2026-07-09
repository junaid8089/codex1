package com.perfect.scoreconnect.Fragment

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.CalendarContract
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.Activity.TodoListActivity
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.ToDueListNextAdapter
import com.perfect.scoreconnect.Adapter.UserAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AreaModel
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.UserlistModel
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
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
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class TodoListNext: Fragment(), View.OnClickListener {
    val callbackId = 42
    val TAG : String ="TodoListNext";
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var AdminFilterType:String?="1"
    private var strAdminMode:String?=""
    protected var tvAdminMode: TextView? = null
    protected var tvReminder: TextView? = null
    var sharedPreferences: SharedPreferences? =null
    internal var etdate: EditText? = null
    internal var ettime: EditText? = null
    private var mYear: Int =0
    private var mMonth:Int = 0
    private var mDay:Int = 0
    private var mHour:Int = 0
    private var mMinute:Int = 0
    internal var yr: Int =0
    internal var month:Int = 0
    internal var day:Int = 0
    internal var hr:Int = 0
    internal var min:Int = 0

    protected var edt_txt_name: EditText? = null
    protected var edt_txt_branch: EditText? = null
    protected var edt_txt_assignedto: EditText? = null
    protected var ll_cancel: LinearLayout? = null
    protected var ll_ok: LinearLayout? = null

    private var textlength = 0
    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""

    private var list_view3: ListView?=null
    private var strUserName:String?=""
    private var strUserId:String?=""
    private var searchNamesArrayList = ArrayList<AreaModel>()

    private var list_view4: ListView?=null
    private var array_sort4 = java.util.ArrayList<UserlistModel>()
    private var searchNamesArrayList4 = java.util.ArrayList<UserlistModel>()
    private var sadapter4: UserAdapter? = null

    private var etxtsearch:EditText? =null
    private var llsearchs:LinearLayout? =null
    private var rvOverduelist:RecyclerView? =null

    private var array_sort3 = java.util.ArrayList<BranchtypeModel>()
    private var searchNamesArrayList3 = java.util.ArrayList<BranchtypeModel>()
    private var sadapter3: BranchtypeListAdapter? = null

    protected var tvTitle: TextView? = null
    protected var tv_nadata: TextView? = null
    private var masterJarray: org.json.JSONArray? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_todolist_next, container, false)
        rvOverduelist = rootView.findViewById(R.id.rvOverduelist)
        sharedPreferences = context!!.getSharedPreferences("AccountNo", Context.MODE_PRIVATE)
        val strUserIds = getActivity()!!.applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
        strUserId = strUserIds.getString("strUserId", null)
        setRegViews(rootView)
        applyFragmentTheme(rootView)
        hideAdminMode()
        Log.e(TAG,"12341")
        getNextTodueList(strUserId,strUserName,strBranchTypecode)
        getCalendarId()
        return rootView
    }
    private fun setRegViews(rootView: View?) {
        tvReminder = rootView!!.findViewById(R.id.tvReminder) as TextView
        tvAdminMode = rootView!!.findViewById(R.id.tvAdminMode) as TextView
        tvTitle = rootView!!.findViewById(R.id.tvTitle) as TextView
        tv_nadata = rootView!!.findViewById(R.id.tv_nadata) as TextView
        tvReminder!!.setOnClickListener(this)
        tvAdminMode!!.setOnClickListener(this)
    }

    private fun hideAdminMode() {
        Log.e(TAG,"Userpref   ")
        val Userpref = context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
        Log.e(TAG,"Userpref   "+Userpref.getString("UserType",null))
        if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "1" ) {
            tvAdminMode!!.visibility=View.VISIBLE
            strAdminMode ="Admin"
        }
        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "2" ) {
            tvAdminMode!!.visibility=View.VISIBLE
            strAdminMode ="Admin"
        }

    }

    private fun getNextTodueList(strUserIds: String?, strUserName: String?, strBranchCode: String?) {

        rvOverduelist!!.adapter=null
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
                        requestObject1.put("Reqmode","1")
                        val FK_OdMonUsers = activity!!.applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        val sdf = SimpleDateFormat("yyyy-MM-dd")
                        val currentDate = sdf.format(Date())
                        requestObject1.put("TransDate",currentDate)
                        val TokenSP = activity!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
//                        val strUserId = getActivity()!!.applicationContext.getSharedPreferences(Config.SHARED_PREF19, 0)
//                        requestObject1.put("User_ID", strUserId.getString("strUserId", null))
                        requestObject1.put("User_ID", strUserIds)
                        requestObject1.put("BranchCode", strBranchCode)
                        Log.e(TAG,"SADASDASDASDASD"+requestObject1)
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
                    val call = apiService.getTodueList("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                tv_nadata!!.visibility =View.GONE
                                rvOverduelist!!.visibility =View.VISIBLE
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("Response Next",jObject.toString())
                                val jobjt = jObject.getJSONObject("TodueListDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jarray = jobjt.getJSONArray("TodueListFutureData")
                                    masterJarray = jarray
                                    tvTitle!!.text= "Count : "+jarray.length().toString()
                                    (activity as? TodoListActivity)?.updateTabCount(2, jarray.length())
                                    if(jarray.length()>0) {
                                    val lLayout = GridLayoutManager(activity, 1)
                                    rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvOverduelist!!.setHasFixedSize(true)
                                    val adapter = activity?.let { ToDueListNextAdapter(it, jarray, strUserName!!) }
                                    rvOverduelist!!.adapter = adapter
                                }else{
                                        rvOverduelist!!.visibility =View.GONE
                                        tv_nadata!!.visibility =View.VISIBLE
                                        tv_nadata!!.setText(jobjt.getString("TodueListFutureDataRequestMesssage"))
//                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity, R.style.MyDialogTheme)
//                                    dialogBuilder.setMessage("No Future Data Found")
//                                        .setCancelable(false)
//                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
//                                                dialog, id -> dialog.dismiss()
//                                        })
//                                    val alert = dialogBuilder.create()
//                                    alert.show()
//                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                    pbutton.setTextColor(Color.RED)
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
                                }
                                else {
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

    // Called from TodoListActivity's sort bottom sheet. Filters the already-loaded
    // Upcoming/Future list by status (Attended/Site Visited/Not Attended/Not Connected)
    // without re-hitting the network. Pass null to clear the filter ("All").
    fun applyStatusFilter(filter: String?) {
        val source = masterJarray ?: return
        if (rvOverduelist == null || tvTitle == null || tv_nadata == null) return

        val filtered = if (filter == null) {
            source
        } else {
            val result = org.json.JSONArray()
            for (i in 0 until source.length()) {
                val obj = source.optJSONObject(i) ?: continue
                val status = obj.optString("Status")
                val callStatus = obj.optString("CallStatus")
                val matches = when (filter) {
                    "attended" -> status == "1" && callStatus == "1"
                    "sitevisited" -> status == "2"
                    "notattended" -> status == "1" && callStatus == "3"
                    "notconnected" -> status == "1" && callStatus == "2"
                    else -> true
                }
                if (matches) result.put(obj)
            }
            result
        }

        tvTitle?.text = "Count : " + filtered.length().toString()
        if (filtered.length() > 0) {
            tv_nadata?.visibility = View.GONE
            rvOverduelist?.visibility = View.VISIBLE
            val lLayout = GridLayoutManager(activity, 1)
            rvOverduelist?.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvOverduelist?.setHasFixedSize(true)
            val adapter = activity?.let { ToDueListNextAdapter(it, filtered, strUserName ?: "") }
            rvOverduelist?.adapter = adapter
        } else {
            rvOverduelist?.visibility = View.GONE
            tv_nadata?.visibility = View.VISIBLE
            tv_nadata?.text = "No matching records found"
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

    private fun applyFragmentTheme(rootView: View) {
        val isDark = ThemeManager.isDarkMode(requireContext())
        val dp = resources.displayMetrics.density

        val screenBg = if (isDark) "#0D1B2E" else "#F0F4F8"
        val btnBg    = if (isDark) "#1E3A52" else "#FFFFFF"
        val btnBdr   = if (isDark) "#2A4060" else "#DDE4EE"
        val btnText  = if (isDark) "#D9EAF5" else "#1F2933"

        rootView.setBackgroundColor(android.graphics.Color.parseColor(screenBg))

        // Theme Select User and Set Reminder buttons
        val btnShape: () -> android.graphics.drawable.GradientDrawable = {
            android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(android.graphics.Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
            }
        }
        tvAdminMode?.background = btnShape()
        tvAdminMode?.setTextColor(android.graphics.Color.parseColor(btnText))
        tvReminder?.background = btnShape()
        tvReminder?.setTextColor(android.graphics.Color.parseColor(btnText))
        val iconColor = android.graphics.Color.parseColor(btnText)
        tvAdminMode?.compoundDrawables?.filterNotNull()?.forEach { it.mutate().setTint(iconColor) }
        tvReminder?.compoundDrawables?.filterNotNull()?.forEach { it.mutate().setTint(iconColor) }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.tvReminder -> {
                var accountNo: String=""
                var ii: Int=0
                val gson = Gson()
                val json = sharedPreferences!!.getString("Set", "")
                var lstChkArray = ArrayList<String>()
                if (json!!.isNotEmpty()){
                    val collectionType: Type = object : TypeToken<List<String?>?>() {}.getType()
                    val arrPackageData: List<String> = gson.fromJson(json, collectionType)
                    for (accountNos in arrPackageData) {
                        Log.e("lstChk_size   ","lstChk_size   "+accountNo)
                        if (ii==0){
                            ii++
                            accountNo = accountNos
                        }else{
                            accountNo = accountNo+","+accountNos
                        }
                        lstChkArray.add(accountNos)

                    }
                }
                if (!lstChkArray.isEmpty()){
                    setReminder("You have set reminder for following defaulters accounts "+lstChkArray.toString())
                }else{
                    Toast.makeText(context,"Select Account",Toast.LENGTH_SHORT).show()
                }
              //  setReminder("You have set reminder for following defaulters accounts "+lstChkArray.toString())
            }

            R.id.tvAdminMode->{

                adminPop()
            }

            R.id.edt_txt_branch->{
                // Toast.makeText(context,"Branch ",Toast.LENGTH_LONG).show()
                Config.Utils.hideSoftKeyBoard(context!!,v)
                strBranchTypecode=""
                strBranchtype=""
                getBranchType()
            }

            R.id.edt_txt_assignedto->{
                Config.Utils.hideSoftKeyBoard(context!!,v)
                /*if (strBranchTypecode!!.isEmpty()){
                    Toast.makeText(context,"Select Branch ", Toast.LENGTH_LONG).show()
                }else{
                    getUser()
                }*/
                getUser()
            }
        }
    }

    private fun setReminder(title: String) {

        try
        {

            val layout = layoutInflater.inflate(R.layout.reminder_popup, null)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyReminder(
                layout, ThemeManager.isDarkMode(requireContext())
            )
            val ll_ok = layout.findViewById(R.id.ll_ok) as LinearLayout
            val ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
            etdate = layout.findViewById(R.id.etdate) as EditText
            ettime = layout.findViewById(R.id.ettime) as EditText
            val etdis = layout.findViewById(R.id.etdis) as EditText

            etdate!!.setKeyListener(null)
            ettime!!.setKeyListener(null)

            val alertDialog = BottomSheetDialog(requireContext(), R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            etdis.setText(title+". Please do the needful actions."
            )
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val sdf1 = SimpleDateFormat("hh:mm a")
            val sdf2 = SimpleDateFormat("hh:mm")

            yr = c.get(Calendar.YEAR)
            month = c.get(Calendar.MONTH)
            day = c.get(Calendar.DAY_OF_MONTH)
            etdate!!.setText( sdf.format(c.time))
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
                Config.Utils.hideSoftKeyBoard(context!!,it)
                alertDialog.dismiss() }
            ll_ok.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(context!!,it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), title + " Due Notification")
                alertDialog.dismiss()
            }
            alertDialog.show()
        }
        catch (e:Exception) {
            e.printStackTrace()
        }

    }

    fun timeSelector() {
        val c = Calendar.getInstance()
        mHour = c.get(Calendar.HOUR_OF_DAY)
        mMinute = c.get(Calendar.MINUTE)
        // Launch Time Picker Dialog
        val timePickerDialog = TimePickerDialog(context,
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
                context!!,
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

    fun addEvent(iyr: Int, imnth: Int, iday: Int, ihour: Int, imin: Int,  descriptn: String,  Title: String) {


        val cr = activity!!.contentResolver
        val beginTime = Calendar.getInstance()
        beginTime.set(2019, 11 - 1, 28, 9, 30)
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues()
        values.put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
        values.put(CalendarContract.Events.DTEND, endTime.timeInMillis)
        values.put(CalendarContract.Events.TITLE, Title)
        values.put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")

        val calendarId = getCalendarId()
        Log.i("Calender", calendarId.toString())
        if(calendarId != null) {
            values.put(CalendarContract.Events.CALENDAR_ID, calendarId)
        }
      //  values.put(CalendarContract.Events.CALENDAR_ID, 1)
        val tz = TimeZone.getDefault()
        values.put(CalendarContract.Events.EVENT_TIMEZONE, tz.id)
        values.put(CalendarContract.Events.EVENT_LOCATION, "India")

        val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
        val reminders = ContentValues()
        reminders.put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
        reminders.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
        reminders.put(CalendarContract.Reminders.MINUTES, 10)
        cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)


        val resultView = layoutInflater.inflate(R.layout.bottom_sheet_result_message, null)
        val resultSheet = BottomSheetDialog(requireContext(), R.style.CompactBottomSheetDialog)
        resultSheet.setContentView(resultView)
        com.perfect.scoreconnect.Helper.PopupThemeHelper.applyResultMessage(resultView, ThemeManager.isDarkMode(requireContext()), true)
        resultView.findViewById<android.widget.TextView>(R.id.tvResultTitle)?.text = "Success"
        resultView.findViewById<android.widget.TextView>(R.id.tvResultMessage)?.text = "Due date reminder set on calendar successfully."
        resultView.findViewById<android.widget.Button>(R.id.btnResultOk)?.setOnClickListener { resultSheet.dismiss() }
        resultSheet.show()

    }

    private fun adminPop() {
        strBranchTypecode=""
        strUserId=""
        val layout = layoutInflater.inflate(R.layout.todolist_popup, null)

        edt_txt_name = layout.findViewById(R.id.edt_txt_name) as EditText
        edt_txt_branch = layout.findViewById(R.id.edt_txt_branch) as EditText
        edt_txt_assignedto = layout.findViewById(R.id.edt_txt_assignedto) as EditText
        ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
        ll_ok = layout.findViewById(R.id.ll_ok) as LinearLayout

        val rb_staff = layout.findViewById<RadioButton>(R.id.rb_staff)
        val rb_branch = layout.findViewById<RadioButton>(R.id.rb_branch)
        val llbranch = layout.findViewById<TextInputLayout>(R.id.llbranch)

        edt_txt_branch!!.setOnClickListener(this)
        edt_txt_branch!!.keyListener=null
        edt_txt_assignedto!!.setOnClickListener(this)
        edt_txt_assignedto!!.keyListener=null

        val CustomerName = context!!.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Designation = context!!.getSharedPreferences(Config.SHARED_PREF11, 0)
//        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Designation.getString("Designation", null)
//        edt_txt_name!!.setText(""+strdata)
        headerData()

        val alertDialog = BottomSheetDialog(requireContext(), R.style.CompactBottomSheetDialog)
        alertDialog.setContentView(layout)
        if(Designation.getString("Designation", null).equals("Administrator")){
            rb_staff.visibility= View.VISIBLE
            rb_branch.visibility= View.VISIBLE
        }else if(Designation.getString("Designation", null).equals("Manager")){
            rb_staff.visibility= View.VISIBLE
            rb_branch.visibility= View.VISIBLE
        }else{
            rb_staff.visibility= View.GONE
            rb_branch.visibility= View.GONE
        }

        rb_staff!!.setOnClickListener(View.OnClickListener {
            AdminFilterType = "2"
            llbranch.visibility= View.GONE
            edt_txt_assignedto!!.setText("")
            strUserId=""
            strUserName=""

        })
        rb_branch!!.setOnClickListener(View.OnClickListener {
            AdminFilterType = "1"
            llbranch.visibility= View.VISIBLE
            edt_txt_assignedto!!.setText("")
            strUserId=""
            strUserName=""
            headerData()
        })
        layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener {
            alertDialog.dismiss()
        }
        ll_cancel!!.setOnClickListener(View.OnClickListener {
            alertDialog.dismiss()
        })
        ll_ok!!.setOnClickListener(View.OnClickListener {

            if(AdminFilterType.equals("1")) {
                if (strBranchTypecode!!.isEmpty()) {
                    Toast.makeText(context, "Select Branch", Toast.LENGTH_LONG).show()
                } else if (strUserId!!.isEmpty()) {
                    Toast.makeText(context, "Select User", Toast.LENGTH_LONG).show()
                } else {
                    alertDialog.dismiss()
                    getNextTodueList(strUserId, strUserName, strBranchTypecode)
                }
            }
            else if(AdminFilterType.equals("2")) {
                if (strUserId!!.isEmpty()) {
                    Toast.makeText(context, "Select User", Toast.LENGTH_LONG).show()
                } else {
                    alertDialog.dismiss()
                    getNextTodueList(strUserId, strUserName, strBranchTypecode)
                }
            }


        })

        val isDarkPopup = ThemeManager.isDarkMode(requireContext())
        com.perfect.scoreconnect.Helper.PopupThemeHelper.applyTodolistPopup(layout, isDarkPopup)
        alertDialog.show()
    }

    private fun headerData() {
        val CustomerName = context!!.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Designation = context!!.getSharedPreferences(Config.SHARED_PREF11, 0)
        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Designation.getString("Designation", null)
        edt_txt_name!!.setText("" + strdata)

        val CustBranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10, 0)
        edt_txt_branch!!.setText("" + CustBranchSP.getString("Branch", null))

        val CustBranchCode = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
        strBranchTypecode = CustBranchCode.getString("BranchCode", null)

        val strUserIds =context!!.getSharedPreferences(Config.SHARED_PREF19, 0)
        strUserId = strUserIds.getString("strUserId", null)
        //   edt_txt_assignedto.setText("" + strdata)

        Log.e(TAG, "Branch  13562  " + strBranchTypecode + "  User   " + strUserId)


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
                        val TokenSP = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val usertypesp: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
                        val BranchCodesp: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "8")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))


                        Log.e(TAG,"BRANCH   "+requestObject1)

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
                            progressDialog!!.dismiss()
                            Log.e(TAG,"RESPONSE    "+response.body())
                            val jObject = JSONObject(response.body())
                            val jobj = jObject.getJSONObject("BranchDetails")

                            if (jObject.getInt("StatusCode").equals(0)){
                                if (jobj.getString("BranchDetailsLists") == "null") {
                                }else {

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

                                    Log.e(TAG,"array_sort3   "+array_sort3)
                                    sadapter3 = BranchtypeListAdapter(context!!, array_sort3, isDark)
                                    list_view3!!.setAdapter(sadapter3)
                                    list_view3!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                        Config.Utils.hideSoftKeyBoard(context!!,view)
                                        array_sort3.get(position).BranchName
                                        edt_txt_branch!!.setText(array_sort3[position].BranchName)
                                        strBranchtype=array_sort3[position].BranchName
                                        strBranchTypecode=array_sort3[position].BranchCode
                                        dialog.dismiss()
                                        edt_txt_assignedto!!.setText("")
                                        strUserId=""
                                        strUserName=""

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
                                        sadapter3 = BranchtypeListAdapter(context!!, array_sort3, isDark)
                                        list_view3!!.adapter = sadapter3


                                    }
                                })

                            }
                            else if(jObject.getString("StatusCode") == "1") {
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                    .setCancelable(false)
                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                            dialog, id -> dialog.dismiss()
                                        dologoutchanges()
                                        startActivity(Intent(context!!, SplashActivity::class.java))
                                    })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            }
                            else {
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                }
                catch (e: Exception) {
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

                    val sharedPref: SharedPreferences = context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val usertypesp: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF16, 0)
                    val BranchCodesp: SharedPreferences =  context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Reqmode", "10")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", strBranchTypecode)
                        requestObject1.put("AdminFilterType", AdminFilterType)// Add
//                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null)) // Hide

                        Log.e(TAG,"BRANCH_CODE  "+BranchCodesp.getString("BranchCode", null))
                        Log.e(TAG,"USER   "+requestObject1)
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

                                val jobj = jObject.getJSONObject("UserDetailsInfo")

                                if (jObject.getInt("StatusCode").equals(0)){
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    }
                                    else {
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
                                        sadapter4 = UserAdapter(context!!, array_sort4, isDark)
                                        list_view4!!.setAdapter(sadapter4)
                                        list_view4!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                                            Config.Utils.hideSoftKeyBoard(context!!,view)
                                            array_sort4.get(position).UserName
                                            edt_txt_assignedto!!.setText(array_sort4[position].UserName)
                                            strUserName=array_sort4[position].UserName
                                            strUserId=array_sort4[position].User_ID
                                            if (AdminFilterType.equals("2")){
                                                strBranchTypecode=array_sort4[position].BranchCode
                                            }
//
//                                            val AssigneduserSP = context!!.getSharedPreferences(Config.SHARED_PREF18,0)
//                                            val AssigneduserEditer = AssigneduserSP.edit()
//                                            AssigneduserEditer.putString("strUserName", strUserName)
//                                            AssigneduserEditer.commit()
//
//                                            val AssigneduseridSP = context!!.getSharedPreferences(Config.SHARED_PREF19,0)
//                                            val AssigneduseridEditer = AssigneduseridSP.edit()
//                                            AssigneduseridEditer.putString("strUserId", strUserId)
//                                            AssigneduseridEditer.commit()
//
//                                            val FK_OdMonAssignmentUsersSP = context!!.getSharedPreferences(Config.SHARED_PREF21,0)
//                                            val FK_OdMonAssignmentUsersEditer = FK_OdMonAssignmentUsersSP.edit()
//                                            FK_OdMonAssignmentUsersEditer.putString("FK_OdMonAssignmentUsers", strUserId)
//                                            FK_OdMonAssignmentUsersEditer.commit()

                                            dialog.dismiss()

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
                                            sadapter4 = UserAdapter(context!!, array_sort4, isDark)
                                            list_view4!!.adapter = sadapter4
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(context!!, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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
    private fun getCalendarId(): Long? {

        if (ActivityCompat.checkSelfPermission(
                activity!!,
                Manifest.permission.READ_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                activity!!,
                arrayOf(Manifest.permission.READ_CALENDAR),
                1
            )
        }

        val projection = arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)

        var calCursor = activity!!.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            CalendarContract.Calendars.VISIBLE + " = 1 AND " + CalendarContract.Calendars.IS_PRIMARY + "=1",
            null,
            CalendarContract.Calendars._ID + " ASC"
        )
        if (calCursor != null && calCursor.count <= 0) {
            calCursor = activity!!.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                CalendarContract.Calendars.VISIBLE + " = 1",
                null,
                CalendarContract.Calendars._ID + " ASC"
            )
        }
        if (calCursor != null) {
            if (calCursor.moveToFirst()) {
                val calName: String
                val calID: String
                val nameCol = calCursor.getColumnIndex(projection[1])
                val idCol = calCursor.getColumnIndex(projection[0])

                calName = calCursor.getString(nameCol)
                calID = calCursor.getString(idCol)

                //    Log.d("Calendar name = $calName Calendar ID = $calID")

                calCursor.close()
                return calID.toLong()
            }
        }
        return null




    }

}
