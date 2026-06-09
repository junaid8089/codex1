package com.perfect.scoreconnect.Fragment

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.DashBoardlistAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.fragment_call_attended.rvOverduelist
import okhttp3.OkHttpClient
import okhttp3.RequestBody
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
import java.text.SimpleDateFormat
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class CallAttendedFragment : Fragment() {

//    https://stackoverflow.com/questions/12443207/bar-chart-android

    val TAG : String ="CallAttendedFragment"
    private var progressDialog: ProgressDialog? = null
    protected var barChart: BarChart? = null
    val color = intArrayOf(R.color.color_dash1, R.color.color_dash2, R.color.color_dash3, R.color.color_dash4,R.color.color_dash5)
    var lstKey = java.util.ArrayList<String>()
    private var strtodate:String?=""
    private var strfromdate:String?=""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val rootView = inflater.inflate(R.layout.fragment_call_attended, container, false)
       // getDetails(rootView)
        strfromdate = arguments!!.getString("strfromdate")
        strtodate = arguments!!.getString("strtodate")
        Log.e(TAG,"strfromdate   "+strfromdate)
        barChart = rootView.findViewById(R.id.barchart1) as BarChart
         getDates(rootView)

        return rootView
    }

    private fun getDates(rootView: View) {
        val sdf = SimpleDateFormat("yyyy-MM-dd")
        val sdf1 = SimpleDateFormat("dd-MM-yyyy")
        val currentDate = sdf.format(Date())
        strtodate = sdf.format(Date())

        val mydate = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 24)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")
        val dateFormat1 = SimpleDateFormat("dd-MM-yyyy")
        val yestr = dateFormat.format(mydate)
        strfromdate = dateFormat.format(mydate)

        getDetails(rootView)

    }

    private fun getDetails(rootView: View) {
//        val barChart = rootView.findViewById(R.id.barchart1) as BarChart

        lstKey.clear()
        when (ConnectivityUtils.isConnected(context!!)) {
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
                     //   Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = context!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = context!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("FromDate",strfromdate)
                        requestObject1.put("ToDate",strtodate)
                        requestObject1.put("Submode", "1")
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1   "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(rootView.findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getCallStatus("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  "+response.body())


                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"Status   "+jObject.getString("StatusCode"))

                            if (jObject.getString("StatusCode")=="0"){
                                val jobjt = jObject.getJSONObject("DashBoardCallDetailsList")
                                Log.e(TAG,"DashBoardCallDetailsList   "+jObject.toString())
                                Log.e(TAG+123,"DashBoardCallDetailsList   "+jObject.getString("DashBoardCallDetailsList"))

                                val jObject1 = JSONObject(jObject.getString("DashBoardCallDetailsList"))
                                Log.e(TAG,"Status11   "+jObject1.getString("CallAttended"))

                                barChart!!.setScaleEnabled(false); // zooming
                                //  barChart.setMaxVisibleValueCount(1000)
                                val y: YAxis = barChart!!.getAxisLeft()
                                // y.setAxisMaxValue(100f)
                                y.setDrawGridLines(false)
                                barChart!!.xAxis.setDrawGridLines(false)
                                val entries: ArrayList<BarEntry> = ArrayList()
                                val labels = ArrayList<String>()

                                entries.add(BarEntry(jObject1.getString("Total").toFloat(), 0))
                                lstKey.add("Total")
                                labels.add("")

                                entries.add(BarEntry(jObject1.getString("CallAttended").toFloat(), 1))
                                lstKey.add("Call Attended")
                                labels.add("")

                                entries.add(BarEntry(jObject1.getString("CallNotConnected").toFloat(), 2))
                                lstKey.add("Call Not Connected")
                                labels.add("")

                                entries.add(BarEntry(jObject1.getString("CallNotAttended").toFloat(), 3))
                                lstKey.add("Call Not Attended")
                                labels.add("")

                                entries.add(BarEntry(jObject1.getString("Pending").toFloat(), 4))
                                lstKey.add("Pending")
                                labels.add("")




//                                for (x in 0 until myListsAll.length()){
//                                    val jsonobject = myListsAll[x] as JSONObject
//                                    entries.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
//                                    labels.add("")
//                                    lstKey.add(jsonobject.optString("Key"))
//                                }
                                val bardataset = BarDataSet(entries, " ")



                                barChart!!.setDescription("") // set the description
                                val data = BarData(labels, bardataset)
                                barChart!!.setData(data) // set the data and list of lables into chart
                                barChart!!.getAxisRight().setEnabled(false);
                                barChart!!.setDescription("") // set the description
                                bardataset.setColors(color,activity)
                                bardataset.valueTextSize=13f
                                barChart!!.animateY(1000)
                                val l: Legend = barChart!!.getLegend()
                                l.setEnabled(false);

                                rvOverduelist!!.adapter=null
                                val lLayout = GridLayoutManager(context, 1)
                                rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                rvOverduelist!!.setHasFixedSize(true)
                                val adapter = DashBoardlistAdapter(context!!, lstKey)
                                rvOverduelist!!.adapter = adapter


                            }else if (jObject.getString("StatusCode")=="-1"){
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                dialogBuilder.setMessage("Invalid Token")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                            dialog, id -> dialog.dismiss()


                                    })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            }
                            else if (jObject.getString("StatusCode")=="-2"){
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                dialogBuilder.setMessage("Invalid User")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                            dialog, id -> dialog.dismiss()


                                    })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            }
                            else if (jObject.getString("StatusCode")=="-3"){
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                dialogBuilder.setMessage("No data Found")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                            dialog, id -> dialog.dismiss()


                                    })
                                val alert = dialogBuilder.create()
                                alert.show()
                                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                pbutton.setTextColor(Color.RED)
                            }
                            else{
                                progressDialog!!.dismiss()
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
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





//                            if (jObject.getString("StatusCode") == "0") {
//                                val ja: JSONArray = jobjt.getJSONArray("Data")
//                                Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
//                                val json = ja.getJSONObject(0)
//                                Log.e(TAG,"Response111  "+json)
//                                val str = json.getString("Details")
//                                Log.e(TAG,"Response11122  "+str)
//                                val myListsAll = JSONArray(str)
//                                Log.e(TAG,"Response3  ")
//
//
//                                barChart!!.setScaleEnabled(false); // zooming
//                                //  barChart.setMaxVisibleValueCount(1000)
//                                val y: YAxis = barChart!!.getAxisLeft()
//                                // y.setAxisMaxValue(100f)
//                                y.setDrawGridLines(false)
//                                barChart!!.xAxis.setDrawGridLines(false)
//                                val entries: ArrayList<BarEntry> = ArrayList()
//                                val labels = ArrayList<String>()
//                                for (x in 0 until myListsAll.length()){
//                                    val jsonobject = myListsAll[x] as JSONObject
//                                    entries.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
//                                    labels.add("")
//                                    lstKey.add(jsonobject.optString("Key"))
//                                }
//                                val bardataset = BarDataSet(entries, " ")
//
//
//
//                                barChart!!.setDescription("") // set the description
//                                val data = BarData(labels, bardataset)
//                                barChart!!.setData(data) // set the data and list of lables into chart
//                                barChart!!.getAxisRight().setEnabled(false);
//                                barChart!!.setDescription("") // set the description
//                                bardataset.setColors(color,activity)
//                                barChart!!.animateY(1000)
//                                val l: Legend = barChart!!.getLegend()
//                                l.setEnabled(false);
//
//                                rvOverduelist!!.adapter=null
//                                val lLayout = GridLayoutManager(context, 1)
//                                rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
//                                rvOverduelist!!.setHasFixedSize(true)
//                                val adapter = DashBoardlistAdapter(context!!, lstKey)
//                                rvOverduelist!!.adapter = adapter
//
//
//                            }


                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(rootView.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }

            }
            false -> {
                val mySnackbar = Snackbar.make(
                    rootView.findViewById(R.id.rl_main),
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
            context!!.assets.open(Config.CERT_NAME)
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


