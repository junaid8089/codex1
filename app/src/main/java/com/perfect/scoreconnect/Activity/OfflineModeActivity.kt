package com.perfect.scoreconnect.Activity

import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AccountModel
import com.perfect.scoreconnect.Model.NoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_offline_mode.imHome
import kotlinx.android.synthetic.main.activity_offline_mode.imback
import kotlinx.android.synthetic.main.activity_offline_mode.llarchives
import kotlinx.android.synthetic.main.activity_offline_mode.lnrDataSync
import kotlinx.android.synthetic.main.activity_offline_mode.lnrLoanListing
import kotlinx.android.synthetic.main.activity_offline_mode.offline_actions
import kotlinx.android.synthetic.main.activity_offline_mode.tvLastsync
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
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class OfflineModeActivity : BaseActivity(), View.OnClickListener {

    public var TAG : String = "OfflineModeActivity"
    private var progressDialog: ProgressDialog? = null
    lateinit var dbHelper : DBHandler
    private var result:Boolean? = null
    internal var transactionlist = ArrayList<AccountModel>()
    internal var sitevisitlist = ArrayList<SiteVisitModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_offline_mode)
        dbHelper = DBHandler(this)


        lnrDataSync.setOnClickListener(this)
        lnrLoanListing.setOnClickListener(this)
        offline_actions.setOnClickListener(this)
        llarchives.setOnClickListener(this)
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        val from = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        if (!from.getString("From", null).equals("HOME")){
            imback.visibility=View.GONE
            imHome.visibility=View.GONE
        }
        else{
            imback.visibility=View.VISIBLE
            imHome.visibility=View.VISIBLE
        }


    //    tvLastsync.setText("Last Synced On : " +applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0).getString("LastSync",null))

        var s ="Last Synced On : " +applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0).getString("LastSync",null)
        if(s.contains("null"))
        {
            tvLastsync.visibility = View.GONE
        }
        else
        {
            tvLastsync.setText(s)

            tvLastsync.visibility = View.VISIBLE
        }



    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.lnrDataSync->{
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please do data synchronization while online, to get data for accessing in offline mode.")
                        .setCancelable(false)
                        .setPositiveButton(
                            "SYNC",
                            DialogInterface.OnClickListener { dialog, id ->
                                dataSync()
                                dialog.dismiss()
                            })
                val alert = dialogBuilder.create()
                    alert.show()
                val pbutton =
                    alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
            }
//            R.id.lnrLoanListing->{
//
//                val i = Intent(this, OfflineLoanListingActivity::class.java)
//                startActivity(i)
//
//
//            }

            R.id.lnrLoanListing->{

                when(ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                    }
                    false -> {
                        if (ArrayList(dbHelper.readAllUsers()).size != 0){
                            val i = Intent(this, OfflineLoanListingActivity::class.java)
                            startActivity(i)
                        }
                        else{
                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                            dialogBuilder.setMessage("No data to display.")
                                .setCancelable(false)
                                .setPositiveButton(
                                    "OK",
                                    DialogInterface.OnClickListener { dialog, id ->
                                        dialog.dismiss()
                                    })
                            val alert= dialogBuilder.create()
                            alert.show()
                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                            pbutton.setTextColor(Color.BLUE)
                        }
                    }
                }


            }
            R.id.offline_actions->{
                offlineSearch()
            /*    when(ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                    }
                    false -> {
                        offlineSearch()
                    }
                }*/
            }
            R.id.llarchives->{

                val archsitevisitlist = ArrayList(dbHelper.readAllArchData())

                if (archsitevisitlist.size != 0){

                    val i = Intent(this, OfflineArchActionSummaryActivity::class.java)
                    startActivity(i)
                }
                else {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("No data to display.")
                        .setCancelable(false)
                        .setPositiveButton(
                            "OK",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert= dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.BLUE)
                }

            }

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }

    fun offlineSearch(){

        sitevisitlist = ArrayList(dbHelper.readAllData())

        if (sitevisitlist.size != 0){

            val i = Intent(this, OfflineActionSummaryActivity::class.java)
            startActivity(i)
        }
        else {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("No data to display.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
            val alert= dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.BLUE)
        }
    }


    private fun dataSync() {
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
                progressDialog = ProgressDialog(this@OfflineModeActivity, R.style.Progress)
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
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1   293   "+requestObject1)
                    }
                    catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOffLineProcessDataDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>)
                        {
                            try {
                                Log.e(TAG,"response   293   "+response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                if (jObject.getString("StatusCode") == "0") {
                                    dbHelper.deleteOfflineData()
                                    val jobjt = jObject.getJSONObject("OffLineProcessDataDetails")
                                    val jobjtArray = jobjt.getJSONArray("OffLineProcessDataDetailsList")

                                    for (i in 0..jobjtArray.length()-1) {
                                        val jsonObject=jobjtArray.getJSONObject(i)
                                        result =  dbHelper.insertCustomer(
                                            AccountModel(branchcode = jsonObject.getString("BranchCode"),
                                            branchname      = jsonObject.getString("BraName"),
                                            cusname         = jsonObject.getString("CusName"),
                                            cusaddress      = jsonObject.getString("ParentName") + "\n"+
                                                                jsonObject.getString("CusAddress1") + "\n"+
                                                                jsonObject.getString("Place") + "\n"+
                                                                jsonObject.getString("Post")+ "\n"+
                                                                jsonObject.getString("District"),
                                            mobilenumber    = jsonObject.getString("CusMobile"),
                                            email           = jsonObject.getString("Email"),
                                            submodule       = jsonObject.getString("SubModule"),
                                            fkaccountno     = jsonObject.getString("Fk_AccountNo"),
                                            loannumber      = jsonObject.getString("AccountNo"),
                                            startdate       = jsonObject.getString("StartDate"),
                                            duedate         = jsonObject.getString("DueDate"),
                                            period          = jsonObject.getString("Period"),
                                            sanctionamount  = jsonObject.getString("SanctionAmount"),
                                            balance         = jsonObject.getString("Balance"),
                                            prndueamount    = jsonObject.getString("PrnDueAmount"),
                                            pendinginst     = jsonObject.getString("PendingInst"),
                                            interest        = jsonObject.getString("Interest"),
                                            penalinterest   = jsonObject.getString("PenalInterest"),
                                            totalexp        = jsonObject.getString("TotalExp"),
                                            taxamount       = jsonObject.getString("TaxAmount"),
                                            totaldue        = jsonObject.getString("TotalDue"),
                                            typename        = jsonObject.getString("TypeName"),
                                            typecode        = jsonObject.getString("TypeCode"),
                                            odstatus        = jsonObject.getString("ODStatus"),
                                                    membernumb = jsonObject.getString("ShareNumber")
                                        )
                                        )
                                    }

                                    NoteSync()

//                                    val sdf = SimpleDateFormat("dd-MM-yyyy hh:mm a")
//                                    val currentDate = sdf.format(Date())
//                                    val currentDateSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15,0)
//                                    val currentDateEditer = currentDateSP.edit()
//                                    currentDateEditer.putString("LastSync", currentDate)
//                                    currentDateEditer.commit()
//
//                                    tvLastsync.setText("Last Synced On : " + currentDate)
//
//
//                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
//                                        this@OfflineModeActivity,
//                                        R.style.MyDialogTheme
//                                    )
//                                    dialogBuilder.setMessage("Data synchronized Successfully.")
//                                        .setCancelable(false)
//                                        .setPositiveButton(
//                                            "OK",
//                                            DialogInterface.OnClickListener { dialog, id ->
//                                                dialog.dismiss()
//                                            })
//                                    val alert = dialogBuilder.create()
//                                    alert.show()
//                                    val pbutton =
//                                        alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                    pbutton.setTextColor(Color.RED)


                                }

                               else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    Log.e(TAG,"response   2931   ")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@OfflineModeActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else {
                                    progressDialog!!.dismiss()
                                    Log.e(TAG,"response   2931   ")
                                    /*val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT)
                                    mySnackbar.show()*/
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineModeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data synchronization failed.")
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
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT)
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

    private fun NoteSync() {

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
                progressDialog = ProgressDialog(this@OfflineModeActivity, R.style.Progress)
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
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "25")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        // requestObject1.put("RemarksType", RemarksType)

//                        {"FK_OdMonUsers":"13","Token":"56B6FADE-BB32-477F-A9CC-90016806AA04",
//                            "Reqmode":"25","BankKey":"-500"}

                        Log.e(TAG, "requestObject1  506   " + requestObject1)
                    }
                    catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAgentNoteHistoryDetailedList("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>)
                        {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  5062   " + response.body())
                                val jObject = JSONObject(response.body())

                                if (jObject.getString("StatusCode") == "0") {
                                    dbHelper.deleteNoteHistoryData()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetailedList")
                                    val jobjtArray = jobjt.getJSONArray("AgentNoteHistoryList")

                                    Log.e(TAG,"jobjtArray  5063 "+jobjtArray)

                                    for (i in 0..jobjtArray.length()-1) {
                                        val jsonObject=jobjtArray.getJSONObject(i)
                                        result =  dbHelper.insertNote(
                                            NoteModel(agentnote    = jsonObject.getString("AgentNote"),
                                                customernote       = jsonObject.getString("CustomerNote"),
                                                agentnotetype      = jsonObject.getString("AgentNoteType"),
                                                customernotetype   = jsonObject.getString("CustomerType")
                                            )
                                        )
                                    }




                                    val sdf = SimpleDateFormat("dd-MM-yyyy hh:mm a")
                                    val currentDate = sdf.format(Date())
                                    val currentDateSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15,0)
                                    val currentDateEditer = currentDateSP.edit()
                                    currentDateEditer.putString("LastSync", currentDate)
                                    currentDateEditer.commit()

                                    tvLastsync.setText("Last Synced On : " + currentDate)


                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineModeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data synchronized Successfully.")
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

                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@OfflineModeActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else {
                                    progressDialog!!.dismiss()
                                    /*val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT)
                                    mySnackbar.show()*/
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@OfflineModeActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data synchronization failed.")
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
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT)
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

    override fun onBackPressed() {
        val from = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        if (from.getString("From", null) == "HOME"){
            val i = Intent(this, HomeActivity::class.java)
            startActivity(i)
            finish()
        }
        else{
            quit()
        }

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

}
