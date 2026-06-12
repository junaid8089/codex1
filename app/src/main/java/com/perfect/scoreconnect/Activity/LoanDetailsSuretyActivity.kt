package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.SuretyListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_details_surety.imHome
import kotlinx.android.synthetic.main.activity_loan_details_surety.imback
import kotlinx.android.synthetic.main.activity_loan_details_surety.rvsuretylist
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoanDetailsSuretyActivity : BaseActivity(), View.OnClickListener {

    val TAG : String = "LoanDetailsSuretyActivity"
    var SubModule : String = ""
    var FK_Account : String = ""
    var AccountNo : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    var listString : String =""
    var firstTime : Boolean =true
    var list : String =""
    var FK_OdMonUsers : Int? = null
    var custid:String=""
    var ShaNumber : String =""
    private var tvTitle: TextView?=null
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null
    lateinit var personalJobjArrayList : JSONArray
    internal lateinit var Callsummarydetails: String
    lateinit var suretyJobjArrayList: JSONArray
    @SuppressLint("ResourceAsColor", "LongLogTag")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_loan_details_surety)

        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        var sp1   = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        FK_OdMonUsers   = sp1.getString("FK_OdMonUsers", null)!!.toInt()

        listString = intent.getStringExtra("suretyJobjArrayList")!!
        val listString1 = intent.getStringExtra("personalJobjArrayList")
        Callsummarydetails = intent.getStringExtra("Callsummarydetails")!!
        Log.e("erwfqaf","jbiknbns"+listString)

        val list2 = JSONArray(listString1)

        val jsonObject: JSONObject = list2.getJSONObject(0)
        val memberno= jsonObject.get("ShaNumber")



      //  personalJobjArrayList = jObject.getJSONArray(jObject)



        SubModule   = intent.getStringExtra("SubModule")!!
        FK_Account  = intent.getStringExtra("FK_Account")!!
        AccountNo  = intent.getStringExtra("AccountNo")!!
        Custname  = intent.getStringExtra("Custname")!!
        MemberNo = memberno.toString()
        list= listString

        tvTitle  = findViewById(R.id.tvTitle)
        tvcustname  = findViewById(R.id.tvcustname)
        tvaccno     = findViewById(R.id.tvaccno)
        tvmemberno     = findViewById(R.id.tvmemberno)
        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        suretyJobjArrayList = JSONArray(listString)
         personalJobjArrayList = JSONArray(listString1)

        Log.e(TAG,"suretyJobjArrayList    871   "+suretyJobjArrayList)
        Log.e(TAG,"personalJobjArrayList  872   "+personalJobjArrayList)

        tvTitle!!.text= ""+suretyJobjArrayList.length().toString()+""

        if(suretyJobjArrayList.length()>0){
                val lLayout = GridLayoutManager(this@LoanDetailsSuretyActivity, 1)
                rvsuretylist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                rvsuretylist!!.setHasFixedSize(true)
            val adapter = SuretyListAdapter(this@LoanDetailsSuretyActivity, suretyJobjArrayList,personalJobjArrayList,findViewById(R.id.rl_main),SubModule,FK_Account, FK_OdMonUsers!!,Custname,MemberNo,AccountNo,listString,Callsummarydetails)
                rvsuretylist!!.adapter = adapter
            }
        else{
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsSuretyActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("No Data Found.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id -> dialog.dismiss()
                    finish()
                })
    val alert = dialogBuilder.create()
    alert.show()
    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
    pbutton.setTextColor(Color.RED)}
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
        }
    }


    fun callHistory() {
        val intent = Intent(this, LoanActionSummaryActivity::class.java)
        intent.putExtra("Callsummarydetails", Callsummarydetails.toString())
        intent.putExtra("ShaNumber", MemberNo)
        intent.putExtra("AccountNo", AccountNo)
        intent.putExtra("Custname", Custname)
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

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { hostname, session -> true }
    }

    @SuppressLint("LongLogTag")
    private fun getPersonalDetail() {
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
                    var token1: String = ""
                    try {
                        val todayDate = Calendar.getInstance().getTime()
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        requestObject1.put(
                            "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode", "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG, "requestObject loanindividual   " + requestObject1)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.",
                            Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonLoanIndividualDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {
                                    Callsummarydetails =
                                        jobjt.getJSONArray("CallSummaryDetailsinfo").toString()
                                    if(suretyJobjArrayList.length()>0){
                                        val lLayout = GridLayoutManager(this@LoanDetailsSuretyActivity, 1)
                                        rvsuretylist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                        rvsuretylist!!.setHasFixedSize(true)
                                        val adapter = SuretyListAdapter(this@LoanDetailsSuretyActivity, suretyJobjArrayList,personalJobjArrayList,findViewById(R.id.rl_main),SubModule,FK_Account, FK_OdMonUsers!!,Custname,MemberNo,AccountNo,listString,Callsummarydetails)
                                        rvsuretylist!!.adapter = adapter
                                    }
                                } else {

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsSuretyActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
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
                            } catch (e: Exception) {
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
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

    override fun onResume() {
        super.onResume()
        if(firstTime) {
            firstTime=false
        }
        else
        {
            getPersonalDetail()
        }
    }

}