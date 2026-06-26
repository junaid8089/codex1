package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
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
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.SearchListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_account_search.btnReset
import kotlinx.android.synthetic.main.activity_account_search.btnSearch
import kotlinx.android.synthetic.main.activity_account_search.edt_txt_acc_num
import kotlinx.android.synthetic.main.activity_account_search.edt_txt_branch
import kotlinx.android.synthetic.main.activity_account_search.edt_txt_cus_name
import kotlinx.android.synthetic.main.activity_account_search.edt_txt_memberno
import kotlinx.android.synthetic.main.activity_account_search.edt_txt_memberno_pop
import kotlinx.android.synthetic.main.activity_account_search.rvSearchlist
import kotlinx.android.synthetic.main.activity_filter.edt_txt_mobile
import kotlinx.android.synthetic.main.activity_filter.edt_txt_module
import kotlinx.android.synthetic.main.activity_filter.imHome
import kotlinx.android.synthetic.main.activity_filter.imback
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
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class AccountSearchActivity : BaseActivity() , View.OnClickListener {

    val TAG : String = "AccountSearchActivity"
    lateinit var dbHelper : DBHandler
    private var progressDialog      : ProgressDialog?           = null
    private var strModule           : String?                   = ""
    private var strSubModule        : String?                   = ""
    private var memberno        : String?                   = ""
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""
    private var textlength = 0
    private var etxtsearch: EditText? =null
    private var list_view: ListView?=null
    private var array_sort1 =ArrayList<BranchtypeModel>()
    private var searchNamesArrayList1 = ArrayList<BranchtypeModel>()
    private var sadapter1: BranchtypeListAdapter? = null
    var spinner                 : Spinner?  = null
    var Sharenamelist     : String?   = "A"

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_account_search)


        edt_txt_memberno_pop.setOnClickListener(this)
        edt_txt_memberno_pop.keyListener=null


        checkLocationPermission()
        try {
            setRegViews()
        }catch (e: Exception) {
            e.printStackTrace()
        }
        applyColorTheme()
      /*  edt_txt_module.setText("Member Loan")
        strModule = "Member Loan"
        strSubModule = "TLML"*/
    }

    @SuppressLint("InflateParams")
    private fun getModule() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.module_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val isDarkModule = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkModule)
            val listItem = resources.getStringArray(R.array.modulesearch)
            val adapter = makeSimpleAdapter(listItem, isDarkModule)
            listView.adapter = adapter
            listView.onItemClickListener =
                AdapterView.OnItemClickListener { adapterView, view, position, l ->
                    val value = adapter.getItem(position)
                    edt_txt_module.setText(value)
                    if (position == 0) {
                        strModule = "All Loan"
                        strSubModule = "0000"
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
                        strModule = "Jewel Loan"
                        strSubModule = "SLJL"
                    }
                    if (position == 4) {
                        strModule = "Group Deposit Scheme"
                        strSubModule = "ODGD"
                    }
                    if (position == 5) {
                        strModule = "Daily Deposit"
                        strSubModule = "PDDD"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        btnSearch.setOnClickListener(this)
        btnReset.setOnClickListener(this)
        edt_txt_module.setOnClickListener(this)
        edt_txt_module.keyListener=null
        edt_txt_branch.setOnClickListener(this)
        edt_txt_branch.keyListener=null
    }

    override fun onClick(v: View) {
        when(v.id){
            R.id.btnSearch->{
                Config.Utils.hideSoftKeyBoard(this@AccountSearchActivity,v)
              /*  if(strModule!!.isNotEmpty()) {
                    if(edt_txt_branch.text.toString().isEmpty()){
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Please Enter Branch Name.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                    dialog, id -> dialog.dismiss()
                            })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }
                   else if(edt_txt_mobile.text.toString().isEmpty()&&edt_txt_acc_num.text.toString().isEmpty()&&edt_txt_cus_name.text.toString().isEmpty()){
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Please Enter Customer Name, Mobile Number or Account Number.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                    dialog, id -> dialog.dismiss()
                            })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }else {
                        if (edt_txt_mobile.text.toString().isNotEmpty() || edt_txt_acc_num.text.toString().isNotEmpty()) {

                            if (edt_txt_acc_num!!.text.toString().isNotEmpty() && edt_txt_acc_num!!.text.toString().length != 12) {
                                edt_txt_acc_num.error = "Please Enter Valid Account Number"
                            } else if (edt_txt_mobile!!.text.toString().isNotEmpty() && edt_txt_mobile!!.text.toString().length != 10) {
                                edt_txt_mobile.error = "Please Enter Valid Mobile Number"
                            } else {
                                accountSearchList()
                            }
                        } else {
                            accountSearchList()
                        }
                    }

                }
                else{
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)}*/
                if(strModule!!.isNotEmpty()) {
                    if(edt_txt_mobile.text.toString().isEmpty()&&edt_txt_acc_num.text.toString().isEmpty()&&edt_txt_cus_name.text.toString().isEmpty()&&edt_txt_memberno.text.toString().isEmpty()){
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Please Enter Customer Name, Mobile Number, Member Number or Account Number.")
                                .setCancelable(false)
                                .setPositiveButton("OK", DialogInterface.OnClickListener {
                                    dialog, id -> dialog.dismiss()
                                })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }
                    else {
                        if (edt_txt_mobile.text.toString().isNotEmpty() || edt_txt_acc_num.text.toString().isNotEmpty()) {

                            if (edt_txt_acc_num!!.text.toString().isNotEmpty() && edt_txt_acc_num!!.text.toString().length != 12) {
                                edt_txt_acc_num.error = "Please Enter Valid Account Number"
                            } else if (edt_txt_mobile!!.text.toString().isNotEmpty() && edt_txt_mobile!!.text.toString().length != 10) {
                                edt_txt_mobile.error = "Please Enter Valid Mobile Number"
                            } else {
                                accountSearchList()
                            }
                        } else {
                            accountSearchList()
                        }
                    }
                } else{
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)}
            }
            R.id.edt_txt_module->{
                strModule = ""
                strSubModule = ""
                getModule()
            }
            R.id.edt_txt_branch->{
                Config.Utils.hideSoftKeyBoard(this@AccountSearchActivity,v)
                strBranchTypecode=""
                strBranchtype=""
                getBranchType()
            }
            R.id.btnReset->{
                Config.Utils.hideSoftKeyBoard(this@AccountSearchActivity,v)
                resetAll()
            }
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
            R.id.edt_txt_memberno_pop -> {
                getMemberNoCode()
            }
        }
    }

    private fun getMemberNoCode() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.pendinginst_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val isDarkShare = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkShare)
            val listItem = resources.getStringArray(R.array.memberNoCode)
            val adapter = makeSimpleAdapter(listItem, isDarkShare)
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                val value = adapter.getItem(position)
                edt_txt_memberno_pop.setText(value)
                alertDialog.dismiss()
            })
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun resetAll() {

        edt_txt_acc_num.text    =null
        edt_txt_mobile.text     =null
        edt_txt_cus_name.text   =null
        edt_txt_branch.text   =null
        edt_txt_memberno.text   =null
        edt_txt_module.text   =null
        edt_txt_memberno_pop.text   =null

       /* edt_txt_module.setText("Member Loan")
        strModule = "Member Loan"
        strSubModule = "TLML"*/

        strBranchtype=""
        strBranchTypecode=""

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



    private fun accountSearchList() {
        rvSearchlist.adapter = null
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
                progressDialog = ProgressDialog(this@AccountSearchActivity, R.style.Progress)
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
                        if(edt_txt_memberno.text.toString().isEmpty()&&edt_txt_memberno_pop.text.toString().isEmpty()){
                            memberno =""
                        }
                        else if(!edt_txt_memberno.text.toString().isEmpty()&&edt_txt_memberno_pop.text.toString().isEmpty()){
                            memberno =""+edt_txt_memberno.text
                        }
                        else if(edt_txt_memberno.text.toString().isEmpty()&&!edt_txt_memberno_pop.text.toString().isEmpty()){
                            memberno =""
                        }else{
                        memberno =edt_txt_memberno_pop.text.toString() + "-" +edt_txt_memberno.text
                        }
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", strSubModule)
                        requestObject1.put("BranchCode", strBranchTypecode)
                        requestObject1.put("LoanNumber", edt_txt_acc_num.text)
                        requestObject1.put("Mobile", edt_txt_mobile.text)
                        requestObject1.put("CustomerName", edt_txt_cus_name.text)
                        requestObject1.put("MemberNumber", memberno)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1  356  "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getAccountSearchDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("NewApi", "SuspiciousIndentation")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                Log.e(TAG,"response  363   "+response.body())



                                if (jObject.getInt("StatusCode").equals(0)){
                                    val jobj = jObject.getJSONObject("AccountSearchDetails")
                                    val jarray = jobj.getJSONArray("AccountSearchDetailsList")


                                    val lLayout = GridLayoutManager(this@AccountSearchActivity, 1)
                                    rvSearchlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvSearchlist!!.setHasFixedSize(true)
                                    val isDarkResult = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@AccountSearchActivity)
                                    val adapter = SearchListAdapter(this@AccountSearchActivity, jarray, isDarkResult)
                                    rvSearchlist!!.adapter = adapter
                                }

                               else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AccountSearchActivity)
                                            startActivity(Intent(this@AccountSearchActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jObject.getString("EXMessage"))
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


    private fun dologoutchanges() {


        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF12,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13,0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15,0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()

    }

    /** Returns a themed ArrayAdapter for simple_popup_item lists. */
    private fun makeSimpleAdapter(items: Array<String>, isDark: Boolean): ArrayAdapter<String> {
        return object : ArrayAdapter<String>(this, R.layout.simple_popup_item, android.R.id.text1, items) {
            val dp = resources.displayMetrics.density
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                if (isDark) {
                    view.findViewById<android.widget.LinearLayout>(R.id.card_simple_item)
                        ?.background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                            cornerRadius = 10f * dp
                            setColor(android.graphics.Color.parseColor("#1A2535"))
                            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor("#2A3650"))
                        }
                    view.findViewById<android.widget.LinearLayout>(R.id.icon_wrapper)
                        ?.background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.OVAL
                            setColor(android.graphics.Color.parseColor("#0E2233"))
                        }
                    view.findViewById<android.widget.ImageView>(R.id.iv_item_icon)
                        ?.setColorFilter(android.graphics.Color.parseColor("#6EC6F5"))
                    view.findViewById<android.widget.TextView>(android.R.id.text1)
                        ?.setTextColor(android.graphics.Color.parseColor("#E8EDF5"))
                }
                return view
            }
        }
    }

    private fun applyColorTheme() {
        val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        val dp = resources.displayMetrics.density

        val screenBg  = if (isDark) "#0D1B2E" else "#F4F7FB"
        val toolbarBg = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr= if (isDark) "#1A2E45" else "#E5E9EE"
        val cardBg    = if (isDark) "#142233" else "#FFFFFF"
        val textMain  = if (isDark) "#FFFFFF" else "#1F2933"
        val textMuted = if (isDark) "#6B84A0" else "#7B8794"
        val inputBg   = if (isDark) "#1E2D42" else "#F8FAFC"
        val inputBdr  = if (isDark) "#2E3A4E" else "#DDE4EE"
        val inputText = if (isDark) "#E8EDF5" else "#1F2933"
        val inputHint = if (isDark) "#5A6A7A" else "#9AAAB8"
        val iconBg    = if (isDark) "#1A2E45" else "#F0F4F8"
        val iconBdr   = if (isDark) "#2A4060" else "#DDE4EE"
        val iconTint  = if (isDark) "#7EB3E0" else "#1565C0"

        // Screen background
        findViewById<android.widget.LinearLayout>(R.id.rl_main)
            ?.setBackgroundColor(Color.parseColor(screenBg))

        // Toolbar background with border
        val toolbarDrawable = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), Color.parseColor(toolbarBdr))
        }
        findViewById<android.widget.LinearLayout>(R.id.header)?.background = toolbarDrawable

        // Toolbar title
        findViewById<android.widget.TextView>(R.id.tvScreenTitle)
            ?.setTextColor(Color.parseColor(textMain))

        // Icon buttons (back + home)
        fun iconButtonDrawable() = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 8f * dp
            setColor(Color.parseColor(iconBg))
            setStroke((1f * dp).toInt(), Color.parseColor(iconBdr))
        }
        findViewById<android.widget.ImageView>(R.id.imback)?.apply {
            background = iconButtonDrawable()
            setColorFilter(Color.parseColor(iconTint))
        }
        findViewById<android.widget.ImageView>(R.id.imHome)?.apply {
            background = iconButtonDrawable()
            setColorFilter(Color.parseColor(iconTint))
        }

        // Filter card
        findViewById<androidx.cardview.widget.CardView>(R.id.cvFilterCard)
            ?.setCardBackgroundColor(Color.parseColor(cardBg))

        // Filter section label
        findViewById<android.widget.TextView>(R.id.tvFilterLabel)
            ?.setTextColor(Color.parseColor(textMuted))

        // Input fields
        val inputIds = listOf(
            R.id.edt_txt_module, R.id.edt_txt_branch, R.id.edt_txt_cus_name,
            R.id.edt_txt_memberno_pop, R.id.edt_txt_memberno,
            R.id.edt_txt_mobile, R.id.edt_txt_acc_num
        )
        inputIds.forEach { id ->
            val et = findViewById<android.widget.EditText>(id) ?: return@forEach
            et.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.parseColor(inputBg))
                setStroke((1f * dp).toInt(), Color.parseColor(inputBdr))
            }
            et.setTextColor(Color.parseColor(inputText))
            et.setHintTextColor(Color.parseColor(inputHint))
            et.compoundDrawables.forEach { d -> d?.setTint(Color.parseColor(inputHint)) }
        }

        // Reset button
        findViewById<android.widget.Button>(R.id.btnReset)?.apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f * dp
                setColor(Color.parseColor(iconBg))
                setStroke((1f * dp).toInt(), Color.parseColor(iconBdr))
            }
            setTextColor(Color.parseColor(textMuted))
        }
    }

    private fun getBranchType() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 =
                getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.branchtype_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Choose Branch Type")
            builder.setView(layout)
            val alertDialog = builder.create()
            val isDarkBranch = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applySelectUser(layout, isDarkBranch)
            getBranchList(alertDialog, isDarkBranch)
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getBranchList(dialog: AlertDialog, isDark: Boolean = false) {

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
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "8")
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
                                        sadapter1 = BranchtypeListAdapter(this@AccountSearchActivity, array_sort1, isDark)
                                        list_view!!.setAdapter(sadapter1)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            Config.Utils.hideSoftKeyBoard(this@AccountSearchActivity,view)
                                            array_sort1.get(position).BranchName
                                            edt_txt_branch.setText(array_sort1[position].BranchName)
                                            strBranchtype=array_sort1[position].BranchName
                                            strBranchTypecode=array_sort1[position].BranchCode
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
                                            sadapter1 = BranchtypeListAdapter(this@AccountSearchActivity, array_sort1, isDark)
                                            list_view!!.adapter = sadapter1
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AccountSearchActivity)
                                            startActivity(Intent(this@AccountSearchActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AccountSearchActivity, R.style.MyDialogTheme)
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
                            startActivity( Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.perfect.scoreconnect")));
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
}


