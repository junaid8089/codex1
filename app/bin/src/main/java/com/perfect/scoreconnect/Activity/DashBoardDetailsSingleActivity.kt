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
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.DecimalRemover1
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_dash_board_details_single.imHome
import kotlinx.android.synthetic.main.activity_dash_board_details_single.imback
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


class DashBoardDetailsSingleActivity : BaseActivity(), View.OnClickListener {


    val TAG: String = "DashBoardDetailsSingleActivity"
    private var progressDialog: ProgressDialog? = null

    var mode :String = ""
    var tv_header : TextView? =null
    protected var barChart: BarChart? = null
    val color = intArrayOf(R.color.color_dash1, R.color.red1, R.color.red, R.color.red1,R.color.red1)
    var lstKey = java.util.ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_dash_board_details_single)

        mode = intent.getStringExtra("mode")!!
        setRegViews()

        if (mode.equals("1")){
            tv_header!!.setText("Total Job")
        }
        if (mode.equals("2")){
            tv_header!!.setText("Call Status")
        }
        if (mode.equals("3")){
            tv_header!!.setText("Site Visit")
        }
        if (mode.equals("4")){
            tv_header!!.setText("Site Verification")
        }
        if (mode.equals("5")){
            tv_header!!.setText("FollowUp")
        }


        barChart = findViewById(R.id.barchart1) as BarChart

//        if (mode.equals("1")){
//            getBarchartDataotal()
//        }else{
//            getBarchartData()
//        }
//
        getBarchartData()


    }

    private fun getBarchartDataotal() {
        TODO("Not yet implemented")
//
//        val group1: ArrayList<BarEntry> = ArrayList()
//        val group2: ArrayList<BarEntry> = ArrayList()
//        val group3: ArrayList<BarEntry> = ArrayList()
//
//        group1.add(BarEntry(6f, 0))
//        group1.add(BarEntry(6f, 1))
//        group2.add(BarEntry(6f, 2))

    }

    @SuppressLint("LongLogTag")
    private fun getBarchartData() {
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
                progressDialog = ProgressDialog(this@DashBoardDetailsSingleActivity, R.style.Progress)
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
                        requestObject1.put("Reqmode","17")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Submode", mode)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1   "+requestObject1)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashBoardCountDetailsView("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        @SuppressLint("LongLogTag")
                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  138   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusCode  141 "+jObject.getString("StatusCode")+"   ")
                            val jobjt = jObject.getJSONObject("DashBoardDetailsView")

                            if (jObject.getString("StatusCode") == "0") {

                                val ja: JSONArray = jobjt.getJSONArray("DashBoardCountData")
                                val json = ja.getJSONObject(0)
                                val str = json.getString("Details")
                                val myListsAll = JSONArray(str)

                                barChart!!.setScaleEnabled(false); // zooming
                                val y: YAxis = barChart!!.getAxisLeft()
                                y.setDrawGridLines(false)

                                val xAxis = barChart!!.xAxis
                                xAxis.labelRotationAngle = -45f

                                barChart!!.xAxis.setDrawGridLines(false)
                                val entries: ArrayList<BarEntry> = ArrayList()
                                val labels = ArrayList<String>()

                                for (x in 0 until myListsAll.length()){
                                    val jsonobject = myListsAll[x] as JSONObject
                                    entries.add(BarEntry(jsonobject.getString("Value").toFloat(), x))
                                    lstKey.add(jsonobject.getString("Key"))
                                    labels.add(""+jsonobject.getString("Key"))
                                }

                                val bardataset = BarDataSet(entries, "")
                                Log.e(TAG,"19666   "+labels)


                                barChart!!.setDescription("") // set the description
                                val data = BarData(labels, bardataset)
                                barChart!!.setData(data) // set the data and list of lables into chart
                                barChart!!.data.setValueFormatter(DecimalRemover1(DecimalFormat("########")))
                                barChart!!.getAxisRight().setEnabled(false);
                                barChart!!.setDescription("") // set the description
                                bardataset.setColors(color,this@DashBoardDetailsSingleActivity)
                                bardataset.valueTextSize=13f
                                barChart!!.animateY(1000)
                                val l: Legend = barChart!!.getLegend()
                                l.setEnabled(false);



                            }


                            else{
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardDetailsSingleActivity, R.style.MyDialogTheme)
                                dialogBuilder.setMessage(""+jObject.getString("EXMessage"))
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

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tv_header =  findViewById(R.id.tv_header);
    }

    override fun onClick(v: View?) {

        when(v!!.id){

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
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

}