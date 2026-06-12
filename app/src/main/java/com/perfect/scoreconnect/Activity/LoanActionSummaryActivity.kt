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
import android.view.WindowManager
import android.widget.TextView
import com.perfect.scoreconnect.session.BaseActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.LoanActionAgentAdapter
import com.perfect.scoreconnect.Adapter.LoanActionMainListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.DecimalRemover
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_dash_board.piechart
import kotlinx.android.synthetic.main.activity_loan_action_summary.rvActionlist
import kotlinx.android.synthetic.main.activity_loan_action_summary.rvAgentlist
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.DecimalFormat
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoanActionSummaryActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "LoanActionSummaryActivity";
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null
    private var tvTitle: TextView?=null
    private var card_agent: CardView?=null

    var AccountNo : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    var ShaNumber : String =""
    var fk_account : String =""
    var SubModule : String =""
    var ID_Customer : String =""
    var count : Int = 0

    private var progressDialog: ProgressDialog? = null
    lateinit var agentArrayList: JSONArray

    @SuppressLint("LongLogTag", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags( WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN )
        setContentView(R.layout.activity_loan_action_summary)
        setRegViews()


        var bundle :Bundle ?= intent.extras
        var message = bundle!!.getString("Callsummarydetails")
        AccountNo  = intent.getStringExtra("AccountNo")!!
        Custname  = intent.getStringExtra("Custname")!!
        ShaNumber = intent.getStringExtra("ShaNumber")!!
        fk_account = intent.getStringExtra("fk_account")!!
        ID_Customer = intent.getStringExtra("ID_Customer")!!
        SubModule = intent.getStringExtra("SubModule")!!
        MemberNo = ShaNumber.toString()

        Log.e(TAG,"2220002200100   "+message)
        Log.e(TAG,"22200022001   "+AccountNo)
        Log.e(TAG,"22200022002   "+Custname)
        Log.e(TAG,"22200022003   "+ShaNumber)
        Log.e(TAG,"22200022004   "+fk_account)
        Log.e(TAG,"22200022005   "+ID_Customer)
        Log.e(TAG,"22200022006   "+SubModule)

        tvTitle  = findViewById(R.id.tvTitle)
        tvcustname  = findViewById(R.id.tvcustname)
        tvmemberno     = findViewById(R.id.tvmemberno)
        tvaccno     = findViewById(R.id.tvaccno)
        card_agent     = findViewById(R.id.card_agent)

        val callInfo = applicationContext.getSharedPreferences(Config.SHARED_PREF24, 0)
        val pCallInfo = callInfo.edit()
        pCallInfo.putString("callInfod", "")
        pCallInfo.commit()

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        val callsummaryJobjArrayList = JSONArray(message)
        val finalJsonArray = JSONArray()
        for(i in 0..callsummaryJobjArrayList.length()-1)
        {
            val jsonObject1 = JSONObject()//
            val filteredArray = JSONArray()
            val jsonObject = callsummaryJobjArrayList.getJSONObject(i)
            val jarray = jsonObject!!.getJSONArray("loanData")
            val date=jsonObject!!.getString("Date")
            Log.v("sdfsdfsdf","date "+date)
            for (i in 0 until jarray.length()) {
                val loanDataObject = jarray.getJSONObject(i)
                val Fk_SuretyCusID = loanDataObject.getString("Fk_SuretyCusID")
                if (Fk_SuretyCusID==ID_Customer) {
                    filteredArray.put(loanDataObject)
                }
            }
            if(filteredArray.length() != 0) {
                jsonObject1.put("Date", date)
                jsonObject1.put("loanData", filteredArray)
                finalJsonArray.put(jsonObject1)
            }
        }


        //  jsonObject1.put("Date", "24-02-2024")
        Log.e(TAG,"finalJsonArray  000112220  "+finalJsonArray.toString())
        count+=finalJsonArray.length()
        val strCount=count.toString()
        tvTitle!!.text= ""+strCount+""
        if(finalJsonArray.length()>0) {
            val lLayout = GridLayoutManager(this@LoanActionSummaryActivity, 1)
            rvActionlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvActionlist!!.setHasFixedSize(true)
            val adapter = LoanActionMainListAdapter(this@LoanActionSummaryActivity, finalJsonArray)
            rvActionlist!!.adapter = adapter
        }else{
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanActionSummaryActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("No Data Found.")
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

//        if(finalJsonArray.length()>0) {
//            card_agent!!.visibility = View.VISIBLE
//            val lLayout = GridLayoutManager(this@LoanActionSummaryActivity, 1)
//            rvAgentlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
//            rvAgentlist!!.setHasFixedSize(true)
//            val adapter = LoanActionAgentAdapter(this@LoanActionSummaryActivity, finalJsonArray)
//            rvAgentlist!!.adapter = adapter
//        }


        getFollowupUserList()


    }

    @SuppressLint("LongLogTag")
    private fun getFollowupUserList() {
        card_agent!!.visibility = View.GONE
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
                progressDialog = ProgressDialog(this@LoanActionSummaryActivity, R.style.Progress)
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

                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

//                        {
//                            "FK_OdMonUsers": "2",
//                            "Token": "090FB889-D15A-4ABB-8DA0-ACEABCBAF52E",
//                            "SubModule": "TLML",
//                            "FK_Account": "54806",
//                            "FK_customer": "85578",
//                            "TransDate": "2025-03-17",
//                            "BankKey": "d.22333",
//                            "CommonAPIURL": "",
//                            "CommonAPI": "false"
//                        }

                        val formattedDate2 = DateUtils.getCurrentDate(DateUtils.Companion.DateFormatMode.FORMAT_2)

                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", fk_account)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("TransDate", formattedDate2)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1   20911     "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonActivityHistory("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        @SuppressLint("LongLogTag")
                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  2051   "+response.body())

                            val jObject = JSONObject(response.body())


                            if (jObject.getString("StatusCode")=="0"){
                                val jobj = jObject.getJSONObject("OdMonActivityHistory")
                                agentArrayList = jobj.getJSONArray("ActivityHistory")
                                if(agentArrayList.length()>0) {
                                    Log.e(TAG,"0022002200  "+agentArrayList)
                                    card_agent!!.visibility = View.VISIBLE
                                    val lLayout = GridLayoutManager(this@LoanActionSummaryActivity, 1)
                                    rvAgentlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvAgentlist!!.setHasFixedSize(true)
                                    val adapter = LoanActionAgentAdapter(this@LoanActionSummaryActivity, agentArrayList)
                                    rvAgentlist!!.adapter = adapter
                                }

                              //  val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
//                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
//                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)





                                }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanActionSummaryActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Invalid Token")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {

                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@LoanActionSummaryActivity)

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                }



                            }
                        }



                        @SuppressLint("LongLogTag")
                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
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

    fun containsName(finalJsonArray2: JSONArray, targetName: String): Boolean {
        return (0 until finalJsonArray2.length()).any {
            finalJsonArray2.getJSONObject(it).getString("Name") == targetName
        }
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

}
