package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.GONE
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.LoanHistoryTrackerAdapter
import com.perfect.scoreconnect.Adapter.LoanHistoryTrackerAdapter1
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_details.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_loan_details.tv_Email
import kotlinx.android.synthetic.main.activity_loan_details.tv_Post
import kotlinx.android.synthetic.main.activity_loan_details.tv_address
import kotlinx.android.synthetic.main.activity_loan_details.tv_mob_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_name
import kotlinx.android.synthetic.main.activity_loan_history_traking.btn_drctliablty
import kotlinx.android.synthetic.main.activity_loan_history_traking.btn_indrctliablty
import kotlinx.android.synthetic.main.activity_loan_history_traking.included
import kotlinx.android.synthetic.main.activity_loan_history_traking.rvOverduelist1
import kotlinx.android.synthetic.main.activity_loan_history_traking.tvTitle
import kotlinx.android.synthetic.main.activity_loan_history_traking.tv_membernumb
import kotlinx.android.synthetic.main.activity_loan_history_traking.txtvheading
import kotlinx.android.synthetic.main.activity_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_loan_listing.imback
import kotlinx.android.synthetic.main.activity_loan_listing.rvOverduelist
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
import java.util.Date
import java.util.StringTokenizer
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoanHistoryTrackingActivity : BaseActivity(), View.OnClickListener{

    private var progressDialog: ProgressDialog? = null
    var TAG : String="LoanHistoryTrackingActivity";

    var SubModule : String = ""
    var AccountNo : String = ""
    var acc1 : String = ""
    var DirectLiability : String? = "1" //1
    var active : String? = "0" //
//    var active_list : String = "0" //1

    lateinit var dbHelper : DBHandler
    var ID_Customer : String = ""
    var Custname : String = ""
    var ShaNumber : String = ""
    var CusNumber : String = ""
    var address : String = ""
    var cusAddress1 : String = ""
    var Place : String = ""
    var Post : String = ""
    var District : String = ""
    var CusMobile : String = ""
    var Email : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_loan_history_traking)

        SubModule   = intent.getStringExtra("SubModule")!!
        AccountNo = intent.getStringExtra("AccountNo")!!
        Log.i("ACC",AccountNo)
        val tokens = StringTokenizer(AccountNo, "(")
        acc1 = tokens.nextToken() // this will contain "Fruit"
        Log.i("ACC1",acc1)



        ID_Customer = intent.getStringExtra("ID_Customer")!!
        Custname = intent.getStringExtra("Custname")!!
        address = intent.getStringExtra("address")!!
        cusAddress1 = intent.getStringExtra("cusAddress1")!!
        Place = intent.getStringExtra("Place")!!
        Post = intent.getStringExtra("Post")!!
        District = intent.getStringExtra("District")!!
        CusMobile = intent.getStringExtra("CusMobile")!!
        Email = intent.getStringExtra("Email")!!
        CusNumber = intent.getStringExtra("CusNumber")!!
        ShaNumber = intent.getStringExtra("ShaNumber")!!

        setRegViews()

        tv_name.text        = Custname +"\n( Customer No : "+ CusNumber +")"
        tv_membernumb.text  = "Member No : "+ ShaNumber +""
        tv_address.text     = address
        tv_CusAddress1.text = cusAddress1+", "+Place
        tv_Post.text        = Post+", "+District


        if(!CusMobile.isEmpty()) {
            tv_mob_no.text = CusMobile
        }
        else{
            tv_mob_no.visibility = GONE
        }
        if(!Email.isEmpty()) {
            tv_Email.text ="Email Id : "+Email
        }
        else{
            tv_Email.visibility = GONE
        }
        Log.e(TAG,"AccountNo   1944    "+AccountNo)
        rvOverduelist.visibility=View.VISIBLE
        getdirectList(active!!)

    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        included.setOnClickListener(this)
        btn_drctliablty.setOnClickListener(this)
        btn_indrctliablty.setOnClickListener(this)
    }

    @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
//
//            R.id.included->{
//
//                Log.e(TAG,"included  401  ")
//                if (included!!.isChecked){
//                    active = "0"
//                }else{
//                    Log.e(TAG,"included  201  ")
//                    active = "1"
//                }
//                getdirectList()
//            }
            R.id.btn_drctliablty->{
                rvOverduelist.visibility=View.VISIBLE
                rvOverduelist1.visibility=View.GONE


                included.setChecked(false)
                active = "0"
                DirectLiability = "1"
                btn_drctliablty.setBackgroundResource(R.color.colorWhite)
                btn_drctliablty.setTextColor(resources.getColor(R.color.black))

                btn_indrctliablty.setBackgroundResource(0)
                btn_indrctliablty.setTextColor(resources.getColor(R.color.colorWhite))
                Log.e(TAG,"AccountNo   1943    "+AccountNo)
                getdirectList(active!!)
            }
            R.id.btn_indrctliablty->{
                rvOverduelist.visibility=View.GONE
                rvOverduelist1.visibility=View.VISIBLE


                included.setChecked(false)
                DirectLiability = "0"
                active = "0"

                btn_indrctliablty.setBackgroundResource(R.color.colorWhite)
                btn_indrctliablty.setTextColor(resources.getColor(R.color.black))

                btn_drctliablty.setBackgroundResource(0)
                btn_drctliablty.setTextColor(resources.getColor(R.color.colorWhite))

                Log.e(TAG,"AccountNo   1941    "+AccountNo)

                getIndirectList(active!!)

            }

            R.id.included->{
                if (included.isChecked){
                    active = "1"
                    Log.e(TAG,"AccountNo   1942    "+AccountNo)
                    if (DirectLiability.equals("0")){
                        getIndirectList(active!!)

                    }
                    else{
                        getdirectList(active!!)
                    }
                }
                else{
                    active = "0"
                    if (DirectLiability.equals("0")){
                        getIndirectList(active!!)

                    }
                    else{
                        getdirectList(active!!)
                    }
                }
                Log.e(TAG,"included Clicked  671 ")

            }

        }
    }

    private fun getIndirectList(active: String) {
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                rvOverduelist1.adapter = null
                progressDialog = ProgressDialog(this@LoanHistoryTrackingActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try{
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
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1= Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("DirectLiability",DirectLiability)
                        requestObject1.put("Active", active)
                        Log.i("values indirect",DirectLiability+"\n"+ active);
//                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("SubModule","")
                        requestObject1.put("LoanNumber",acc1)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("BankKey",  commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("requestindirect  2001 ",requestObject1.toString())

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getLoanHistoryDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        @SuppressLint("SuspiciousIndentation")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("INDIRECT 2004 ",response.body())
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")

                                    if (jObject.getString("StatusCode") == "0") {

                                        txtvheading.visibility = View.VISIBLE
                                        val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                        txtvheading.text =
                                            "* Data showing as on " + dateFormat.format(Date())

                                        val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")
                                        tvTitle!!.text = "" + jarray.length().toString() + ""

                                        val lLayout =
                                            GridLayoutManager(this@LoanHistoryTrackingActivity, 1)
                                        rvOverduelist1!!.layoutManager =
                                            lLayout as RecyclerView.LayoutManager?
                                        rvOverduelist1!!.setHasFixedSize(true)
                                        val adapter = LoanHistoryTrackerAdapter1(
                                            this@LoanHistoryTrackingActivity,
                                            jarray
                                        )
                                        rvOverduelist1!!.adapter = adapter
                                    }


                                else if(jObject.getString("StatusCode") == "1") {

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                                Config.dologoutchanges(this@LoanHistoryTrackingActivity)
                                                startActivity(Intent(this@LoanHistoryTrackingActivity, SplashActivity::class.java))

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    // val jobt = jobjt.getJSONObject("LoanHistoryDetails")

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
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


    private fun getdirectList(active: String) {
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
                rvOverduelist.adapter = null
                progressDialog = ProgressDialog(this@LoanHistoryTrackingActivity, R.style.Progress)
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
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("DirectLiability",DirectLiability)
                        Log.i("values",DirectLiability+"\n"+ active);
                        requestObject1.put("Active", active)
//                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("LoanNumber",acc1)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("BankKey",  commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("requestdirect  2001   ",requestObject1.toString())

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getLoanHistoryDetails("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.e("ResponseLiab 2002  ",response.body())
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")
                                if (jObject.getString("StatusCode") == "0") {


                                    txtvheading.visibility= View.VISIBLE
                                    val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                    txtvheading.text = "* Data showing as on "+ dateFormat.format(Date())

                                    val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")
                                    tvTitle!!.text= ""+jarray.length().toString()+""

                                    val lLayout = GridLayoutManager(this@LoanHistoryTrackingActivity, 1)
                                    rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvOverduelist!!.setHasFixedSize(true)
                                    val adapter = LoanHistoryTrackerAdapter(this@LoanHistoryTrackingActivity, jarray)
                                    rvOverduelist!!.adapter = adapter
                                }

                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@LoanHistoryTrackingActivity)
                                            startActivity(Intent(this@LoanHistoryTrackingActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                   // val jobt = jobjt.getJSONObject("LoanHistoryDetails")

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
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


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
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

/*    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
        if (included is CheckBox) {
            var checked: Boolean = included.isChecked

            if (checked){
                active = "1"

            }
            else{
                active = "0"

            }

            Log.e(TAG,"onCheckedChanged  671 ")
            if (DirectLiability.equals("0")){
                getIndirectList()
            }
            else{
                getdirectList()
            }


//
//            DirectLiability  --- 1 for direct Liability
//                    0 for indirect Liability
//
//                    Active ---- 0 for active loans
//            1 all loans
//
//            when (included.id) {
//                R.id.included -> {
//                    Log.e(TAG, "included  401  ")
//                    if (checked) {
//                        getdirectList()
//                        active = "1"
//                    }else if (checked) {
//                            Log.e(TAG, "included  301  ")
//                            getIndirectList()
//                            active = "1"
//                    } else {
//                        Log.e(TAG, "included  201  ")
//                        active = "0"
//                    }
//                }
//            }
        }
    }*/

    }

/*
package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.perfect.scoreconnect.session.BaseActivity
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.WindowManager
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.LoanDuelistAdapter
import com.perfect.scoreconnect.Adapter.LoanHistoryTrackerAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_listing.*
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
import java.util.*
import javax.net.ssl.*

class LoanHistoryTrackingActivity : BaseActivity(), View.OnClickListener {

    private var progressDialog: ProgressDialog? = null

    var SubModule : String = ""
    var AccountNo : String = ""
    lateinit var dbHelper : DBHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_loan_history_traking)


        SubModule   = intent.getStringExtra("SubModule")
        AccountNo = intent.getStringExtra("AccountNo")

        setRegViews()
        getList()


    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }


    private fun getList() {
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@LoanHistoryTrackingActivity, R.style.Progress)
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
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("LoanNumber",AccountNo)
                        requestObject1.put("BankKey",  resources.getString(R.string.BankKey))

                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getLoanHistoryDetails(body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")
                                if (jObject.getString("StatusCode") == "0") {


                                    val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")

                                    val lLayout = GridLayoutManager(this@LoanHistoryTrackingActivity, 1)
                                    rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvOverduelist!!.setHasFixedSize(true)
                                    val adapter = LoanHistoryTrackerAdapter(this@LoanHistoryTrackingActivity, jarray)
                                    rvOverduelist!!.adapter = adapter


                                }

                               else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@LoanHistoryTrackingActivity, LoginActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanHistoryTrackingActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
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


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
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
}
*/
