package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.perfect.scoreconnect.Helper.ThemeManager
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.UserListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.UserModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_admin_home.buttonSubmit
import kotlinx.android.synthetic.main.activity_admin_home.edt_txt_branch
import kotlinx.android.synthetic.main.activity_admin_home.tvHeaderdata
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

class AdminHomeActivity : BaseActivity(), View.OnClickListener {

    val TAG : String = "AdminHomeActivity"
    private var strBranchTypecode:String?=""
    lateinit var dbHelper : DBHandler
    private var strBranchtype:String?=""
    private var strUserName:String?=""
    private var strUserId:String?=""
    private var progressDialog      : ProgressDialog?           = null
    private var textlength = 0
    private var etxtsearch: EditText? =null
    private var list_view: ListView?=null
    private var edt_txt_assignedto: EditText?=null

    private var array_sort1 =ArrayList<BranchtypeModel>()
    private var searchNamesArrayList1 = ArrayList<BranchtypeModel>()
    private var sadapter1: BranchtypeListAdapter? = null

    private var array_sort =ArrayList<UserModel>()
    private var searchNamesArrayList = ArrayList<UserModel>()
    private var sadapter: UserListAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)
        setRegViews()
        headerData()
    }

    private fun headerData() {
        val CustomerName = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val Designation = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val strdata = CustomerName.getString("CustomerName", null) + ", \n" + Designation.getString("Designation", null)
        tvHeaderdata!!.text = strdata
    }

    private fun setRegViews() {
        edt_txt_branch.setOnClickListener(this)
        edt_txt_branch.keyListener = null
        edt_txt_assignedto=findViewById(R.id.edt_txt_assignedto)

        edt_txt_assignedto!!.setOnClickListener(this)
        edt_txt_assignedto!!.keyListener = null
        buttonSubmit.setOnClickListener(this)
    }

    private fun validation() {
        if(strBranchtype!!.isEmpty()){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this,R.style.MyDialogTheme)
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
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this,R.style.MyDialogTheme)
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
        else{
            Log.i(TAG,"HomeActivity=>")
            val i = Intent(this, HomeActivity::class.java)
            startActivity(i)
        }
    }

    override fun onBackPressed() {
      //quit()
        super.onBackPressed()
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

    override fun onClick(v: View) {
        when(v.id){
            R.id.buttonSubmit->{
                validation()
            }
            R.id.edt_txt_branch->{
                Config.Utils.hideSoftKeyBoard(this@AdminHomeActivity,v)
                strBranchTypecode=""
                strBranchtype=""
                getBranchType()

            }
            R.id.edt_txt_assignedto->{
                Config.Utils.hideSoftKeyBoard(this@AdminHomeActivity,v)
                getUser()

            }
        }
    }

    private fun getUser() {
        try {
            val layout = layoutInflater.inflate(R.layout.searchuser_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Select Assignee")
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
                progressDialog = ProgressDialog(this@AdminHomeActivity, R.style.Progress)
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
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val usertypesp: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF16, 0)
                    val BranchCodesp: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF17, 0)
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Reqmode", "10")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))

                        Log.e(TAG,"BRANCh  user "+requestObject1)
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
                                        array_sort = ArrayList<UserModel>()
                                        searchNamesArrayList = ArrayList<UserModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            searchNamesArrayList.add(
                                                UserModel(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                            array_sort.add(
                                                UserModel(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                        }
                                        sadapter = UserListAdapter(this@AdminHomeActivity, array_sort)
                                        list_view!!.setAdapter(sadapter)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

                                            Config.Utils.hideSoftKeyBoard(this@AdminHomeActivity,view)
                                            array_sort.get(position).UserName
                                            edt_txt_assignedto!!.setText(array_sort[position].UserName)
                                            strUserName=array_sort[position].UserName
                                            strUserId=array_sort[position].User_ID

                                            val AssigneduserSP = applicationContext.getSharedPreferences(Config.SHARED_PREF18,0)
                                            val AssigneduserEditer = AssigneduserSP.edit()
                                            AssigneduserEditer.putString("strUserName", strUserName)
                                            AssigneduserEditer.commit()

                                            val AssigneduseridSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                            val AssigneduseridEditer = AssigneduseridSP.edit()
                                            AssigneduseridEditer.putString("strUserId", strUserId)
                                            AssigneduseridEditer.commit()

                                            val FK_OdMonAssignmentUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF21,0)
                                            val FK_OdMonAssignmentUsersEditer = FK_OdMonAssignmentUsersSP.edit()
                                            FK_OdMonAssignmentUsersEditer.putString("FK_OdMonAssignmentUsers", strUserId)
                                            FK_OdMonAssignmentUsersEditer.commit()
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
                                            array_sort.clear()
                                            for (i in searchNamesArrayList.indices) {
                                                if (textlength <= searchNamesArrayList[i].UserName!!.length) {
                                                    if (searchNamesArrayList[i].UserName!!.toLowerCase().trim().contains(
                                                            etxtsearch!!.text.toString().toLowerCase().trim { it <= ' ' })
                                                    ) {
                                                        array_sort.add(searchNamesArrayList[i])
                                                    }
                                                }
                                            }
                                            sadapter = UserListAdapter(this@AdminHomeActivity, array_sort)
                                            list_view!!.adapter = sadapter
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AdminHomeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AdminHomeActivity)
                                            startActivity(Intent(this@AdminHomeActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AdminHomeActivity, R.style.MyDialogTheme)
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

    private fun getBranchType() {
        try {
            val layout = layoutInflater.inflate(R.layout.branchtype_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            tv_popuptitle.setText("Choose Branch Type")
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
                        val usertypesp: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF16, 0)
                        val BranchCodesp: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "8")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("UserType", usertypesp.getString("UserType", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))

                        Log.e(TAG,"BRANCh   "+requestObject1)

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
                                        sadapter1 = BranchtypeListAdapter(this@AdminHomeActivity, array_sort1, isDark)
                                        list_view!!.setAdapter(sadapter1)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            Config.Utils.hideSoftKeyBoard(this@AdminHomeActivity,view)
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
                                            sadapter1 = BranchtypeListAdapter(this@AdminHomeActivity, array_sort1, isDark)
                                            list_view!!.adapter = sadapter1
                                        }
                                    })
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AdminHomeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AdminHomeActivity)
                                            startActivity(Intent(this@AdminHomeActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AdminHomeActivity, R.style.MyDialogTheme)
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
}
