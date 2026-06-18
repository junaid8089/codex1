package com.perfect.scoreconnect.Activity

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.PieChart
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
import com.perfect.scoreconnect.Adapter.DashBoardlistAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.DecimalRemover
import com.perfect.scoreconnect.Model.DashModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_dash_board.imHome
import kotlinx.android.synthetic.main.activity_dash_board.imback
import kotlinx.android.synthetic.main.activity_dash_board.piechart
import kotlinx.android.synthetic.main.activity_dash_board.rvOverduelist
import kotlinx.android.synthetic.main.activity_dash_board.tv_date
import kotlinx.android.synthetic.main.activity_dash_board.tv_fromdate
import kotlinx.android.synthetic.main.activity_dash_board.tv_todate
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class DashBoardActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "DashBoardActivity"
    var text: TextView?=null

    var pieChart: PieChart?=null
    var piechart_call: PieChart?=null
    var piechart_site: PieChart?=null
    var piechart_verificaton: PieChart?=null
    var piechart_follow: PieChart?=null

    var PieEntryLabelsTotal: ArrayList<String>? = null
    var entriesTotal: ArrayList<Entry>? = null
    var pieDataSetTotal: PieDataSet? = null
    var pieDataTotal: PieData? = null

    var PieEntryLabelsCall: ArrayList<String>? = null
    var entriesCall: ArrayList<Entry>? = null
    var pieDataSetCall: PieDataSet? = null
    var pieDataCall: PieData? = null

    var PieEntryLabelsSite: ArrayList<String>? = null
    var entriesSite: ArrayList<Entry>? = null
    var pieDataSetSite: PieDataSet? = null
    var pieDataSite: PieData? = null

    var PieEntryLabelsVerification: ArrayList<String>? = null
    var entriesVerification: ArrayList<Entry>? = null
    var pieDataSetVerification: PieDataSet? = null
    var pieDataVerification: PieData? = null

    var PieEntryLabelsFollow: ArrayList<String>? = null
    var entriesFollow: ArrayList<Entry>? = null
    var pieDataSetFollow: PieDataSet? = null
    var pieDataFollow: PieData? = null

    private var progressDialog: ProgressDialog? = null
    private var progressDialogTotal: ProgressDialog? = null
    private var progressDialogCall: ProgressDialog? = null
    private var progressDialogSite: ProgressDialog? = null
    private var progressDialogVerification: ProgressDialog? = null
    private var progressDialogFollow: ProgressDialog? = null


    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    var ss : Int=0
   // var tv_fromdate:EditText?=null

    private var strtodate:String?=""
    private var strfromdate:String?=""
 //   var modelDash: ArrayList<DashModel> = ArrayList()
    var colrChk = ArrayList<Int>()
    var lstKey = ArrayList<String>()
    var arrayList_details:ArrayList<DashModel> = ArrayList();
   // val color = intArrayOf(R.color.color_dash1, R.color.color_dash2, R.color.color_dash3, R.color.color_dash4,R.color.color_dash5)
    val color = intArrayOf(R.color.red1, R.color.light_green, R.color.lightred, R.color.color_dash4,R.color.red1)
    var PieEntryLabels: ArrayList<String>? = null
    var entries: ArrayList<Entry>? = null
    var pieDataSet: PieDataSet? = null
    var pieData: PieData? = null


    var nnnn : Int=0
    var dashTextSize : Float = 10f


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_dash_board)

        setRegViews()
        getDates()
        
    }

    private fun getDates() {

        val sdf = SimpleDateFormat("yyyy-MM-dd")
        val sdf1 = SimpleDateFormat("dd-MM-yyyy")
        val currentDate = sdf.format(Date())
        strtodate = sdf.format(Date())

        val mydate = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 24)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")
        val dateFormat1 = SimpleDateFormat("dd-MM-yyyy")
        val yestr = dateFormat.format(mydate)
        strfromdate = dateFormat.format(mydate)

        tv_fromdate.setText(""+strfromdate)
        tv_todate.setText(""+strtodate)

     //   getDashDetail1()
        nnnn =0
    //   getDashDetail()


        getTotalDashDetail()
        getCallDashDetail()
        getSiteDashDetail()
        getVerificationDashDetail()
        getFollowUpDashDetail()



    }

    private fun getTotalDashDetail() {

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
                progressDialogTotal = ProgressDialog(this@DashBoardActivity, R.style.Progress)
                progressDialogTotal!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogTotal!!.setCancelable(false)
                progressDialogTotal!!.setIndeterminate(true)
                progressDialogTotal!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogTotal!!.show()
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Submode", "1")

                        Log.e(TAG,"requestObject1   20911     "+requestObject1)

                    } catch (e: Exception) {
                        progressDialogTotal!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialogTotal!!.dismiss()
                            Log.e(TAG,"Response  2051   "+response.body())

                            val jObject = JSONObject(response.body())

                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)


//                                    entriesTotal = ArrayList()
//                                    PieEntryLabelsTotal = ArrayList<String>()
//                                    PieEntryLabelsTotal = ArrayList<String>()
//
//                                    val json = ja.getJSONObject(0)
//                                    val str = json.getString("Details")
//                                    //val jaTotal1 = json.getJSONArray("Details")
//                                    val myListsAll = JSONArray(str)
//                                  //  floatArrayOf(70f, 40f, 60f, 30f, 0f)
//
//                                    var list = listOf(1, 2, 3)
//                                    var test2 = intArrayOf()
//                                    val arrList = ArrayList<Float>()
//
//                                    for (x in 0 until myListsAll.length()){
//                                        val jsonobject = myListsAll[x] as JSONObject
//                                        arrList.add(jsonobject.optString("Value").toFloat())
//                                        test2[jsonobject.optString("Value").toFloat().toInt()]
////                                        Log.e(TAG,"test2  "+test2)
//                                     //   entriesTotal!!.add(Entry( list[x] f, 0))
////                                        entriesTotal!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
////                                        PieEntryLabelsTotal!!.add(jsonobject.optString("Key") );
//
//                                    }
//
//                                    Log.e(TAG,"arrList    "+arrList)
//
////                                    entriesTotal!!.add(Entry(945f, 0))
////                                    entriesTotal!!.add(Entry(1040f, 1))
//                                    val dataSet = PieDataSet(entriesTotal!!, "Number Of Employees")
//
//                                    val year = ArrayList<Any>()
//
//                                    PieEntryLabelsTotal!!.add("2008")
//                                    PieEntryLabelsTotal!!.add("2009")
//
//
//                                    pieDataSetTotal = PieDataSet(entriesTotal, "")
//                                    pieDataTotal = PieData(PieEntryLabelsTotal, pieDataSetTotal)
//
//                                    pieDataSetTotal!!.setColors(color, applicationContext)
//                                    pieDataSetTotal!!.setValueTextSize(dashTextSize); // <- here
//                                    pieDataSetTotal!!.setDrawValues(true);  // entries enable/disable
//                                    pieDataSetTotal!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));
//
//                                    piechart!!.data = pieDataTotal
//
//                                    piechart!!.data.setValueFormatter(DecimalRemover(DecimalFormat("###,###,###")));
//
//                                    piechart!!.setDescription("")
//                                    piechart!!.setDrawSliceText(true) //// PieEntryLabels enable/disable
//
//                                    // pieChart!!.animateY(1000)
//                                    piechart!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)
//
//                                    val l: Legend = piechart!!.getLegend()
//                                    l.setEnabled(false);



                                    val json = ja.getJSONObject(0)
                                    val str = json.getString("Details")
                                    //val jaTotal1 = json.getJSONArray("Details")
                                    val myListsAll = JSONArray(str)

                                    Log.e(TAG,"Response1  254   "+myListsAll.length()+"  "+myListsAll)

                                    entriesTotal = ArrayList()
                                    PieEntryLabelsTotal = ArrayList<String>()


                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entriesTotal!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
                                        PieEntryLabelsTotal!!.add(jsonobject.optString("Key") );

                                    }


                                    Log.e(TAG,"Response1  266   "+entriesTotal)
                                    Log.e(TAG,"Response1  267   "+PieEntryLabelsTotal+"  ")


                                    pieDataSetTotal = PieDataSet(entriesTotal, "")
                                    pieDataSetTotal!!.valueFormatter = PercentFormatter()

                                    pieDataTotal = PieData(PieEntryLabelsTotal, pieDataSetTotal)

                                    pieDataSetTotal!!.setColors(color, applicationContext)
                                    pieDataSetTotal!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSetTotal!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSetTotal!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    piechart!!.data = pieDataTotal
                                    piechart!!.data.setValueFormatter(DecimalRemover(DecimalFormat("########")))
                                    piechart!!.setDescription("")
                                    piechart!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

                                    // pieChart!!.animateY(1000)
                                    piechart!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = piechart!!.getLegend()
                                    l.setEnabled(false);


                                    piechart!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {

                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "1");
                                            startActivity(i)
                                        }

                                    });



                                }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialogTotal!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Invalid Token")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {

                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@DashBoardActivity)

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else if (jObject.getString("StatusCode")=="-2"){
                                    progressDialogTotal!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogTotal!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogTotal!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialogTotal!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialogTotal!!.dismiss()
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

    private fun getFollowUpDashDetail() {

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
                progressDialogFollow = ProgressDialog(this@DashBoardActivity, R.style.Progress)
                progressDialogFollow!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogFollow!!.setCancelable(false)
                progressDialogFollow!!.setIndeterminate(true)
                progressDialogFollow!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogFollow!!.show()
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Submode", "5")

                        Log.e(TAG,"requestObject1   20915     "+requestObject1)
                    } catch (e: Exception) {
                        progressDialogFollow!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialogFollow!!.dismiss()
                            Log.e(TAG,"Response  2052   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
                                    val json = ja.getJSONObject(0)
                                    Log.e(TAG,"Response111  "+json)
                                    val str = json.getString("Details")
                                    Log.e(TAG,"Response11122  "+str)
                                    val myListsAll = JSONArray(str)
                                    Log.e(TAG,"Response3  ")

                                    entriesFollow = ArrayList()

                                    PieEntryLabelsFollow = ArrayList<String>()
                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entriesFollow!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
                                        PieEntryLabelsFollow!!.add(jsonobject.optString("Key") );

                                    }



                                    pieDataSetFollow = PieDataSet(entriesFollow, "")
                                    pieDataSetFollow!!.valueFormatter = PercentFormatter()

                                    pieDataFollow = PieData(PieEntryLabelsFollow, pieDataSetFollow)

                                    pieDataSetFollow!!.setColors(color, applicationContext)
                                    pieDataSetFollow!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSetFollow!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSetFollow!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    piechart_follow!!.data = pieDataFollow
                                    piechart_follow!!.data.setValueFormatter(DecimalRemover(DecimalFormat("########")))
                                    piechart_follow!!.setDescription("")
                                    piechart_follow!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

                                    // pieChart!!.animateY(1000)
                                    piechart_follow!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = piechart_follow!!.getLegend()
                                    l.setEnabled(false);


                                    piechart_follow!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {

                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "5");
                                            startActivity(i)
                                        }

                                    });

                                }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialogFollow!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogFollow!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogFollow!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogFollow!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialogFollow!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialogFollow!!.dismiss()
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

    private fun getVerificationDashDetail() {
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
                progressDialogVerification = ProgressDialog(this@DashBoardActivity, R.style.Progress)
                progressDialogVerification!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogVerification!!.setCancelable(false)
                progressDialogVerification!!.setIndeterminate(true)
                progressDialogVerification!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogVerification!!.show()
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)

                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Submode", "4")

                        Log.e(TAG,"requestObject1   20914     "+requestObject1)

                    } catch (e: Exception) {
                        progressDialogVerification!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialogVerification!!.dismiss()
                            Log.e(TAG,"Response  2053   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
                                    val json = ja.getJSONObject(0)
                                    Log.e(TAG,"Response111  "+json)
                                    val str = json.getString("Details")
                                    Log.e(TAG,"Response11122  "+str)
                                    val myListsAll = JSONArray(str)
                                    Log.e(TAG,"Response3  ")


                                    entriesVerification = ArrayList()

                                    PieEntryLabelsVerification = ArrayList<String>()
                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entriesVerification!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
                                        PieEntryLabelsVerification!!.add(jsonobject.optString("Key") );

                                    }


                                    // pieChart!!.setUsePercentValues(true)
                                    pieDataSetVerification = PieDataSet(entriesVerification, "")
                                    pieDataSetVerification!!.valueFormatter = PercentFormatter()

                                    pieDataVerification = PieData(PieEntryLabelsVerification, pieDataSetVerification)

                                    pieDataSetVerification!!.setColors(color, applicationContext)
                                    pieDataSetVerification!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSetVerification!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSetVerification!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    piechart_verificaton!!.data = pieDataVerification
                                    piechart_verificaton!!.data.setValueFormatter(DecimalRemover(DecimalFormat("########")))

                                    piechart_verificaton!!.setDescription("")
                                    piechart_verificaton!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

                                    // pieChart!!.animateY(1000)
                                    piechart_verificaton!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = piechart_verificaton!!.getLegend()
                                    l.setEnabled(false);


                                    piechart_verificaton!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {

                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "4");
                                            startActivity(i)
                                        }

                                    });

                                }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialogVerification!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogVerification!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogVerification!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogVerification!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialogVerification!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialogVerification!!.dismiss()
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

    private fun getSiteDashDetail() {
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
                progressDialogSite = ProgressDialog(this@DashBoardActivity, R.style.Progress)
                progressDialogSite!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogSite!!.setCancelable(false)
                progressDialogSite!!.setIndeterminate(true)
                progressDialogSite!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogSite!!.show()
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)

                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Submode", "3")
                        Log.e(TAG,"requestObject1   20913     "+requestObject1)
                    } catch (e: Exception) {
                        progressDialogSite!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialogSite!!.dismiss()
                            Log.e(TAG,"Response  903   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
                                    val json = ja.getJSONObject(0)
                                    Log.e(TAG,"Response111  "+json)
                                    val str = json.getString("Details")
                                    Log.e(TAG,"Response11122  "+str)
                                    val myListsAll = JSONArray(str)
                                    Log.e(TAG,"Response3  ")

                                    entriesSite = ArrayList()

                                    PieEntryLabelsSite = ArrayList<String>()
                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entriesSite!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
                                        PieEntryLabelsSite!!.add(jsonobject.optString("Key") );

                                    }


                                    pieDataSetSite = PieDataSet(entriesSite, "")
                                    pieDataSetSite!!.valueFormatter = PercentFormatter()

                                    pieDataSite = PieData(PieEntryLabelsSite, pieDataSetSite)

                                    pieDataSetSite!!.setColors(color, applicationContext)
                                    pieDataSetSite!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSetSite!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSetSite!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    piechart_site!!.data = pieDataSite
                                    piechart_site!!.data.setValueFormatter(DecimalRemover(DecimalFormat("########")))
                                    piechart_site!!.setDescription("")
                                    piechart_site!!.setDrawSliceText(true) //// PieEntryLabels enable/disable


                                    piechart_site!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = piechart_site!!.getLegend()
                                    l.setEnabled(false);


                                    piechart_site!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {

                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "3");
                                            startActivity(i)
                                        }

                                    });

                                }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialogSite!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogSite!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogSite!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogSite!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialogSite!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialogSite!!.dismiss()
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

    private fun getCallDashDetail() {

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
                progressDialogCall = ProgressDialog(this@DashBoardActivity, R.style.Progress)
                progressDialogCall!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialogCall!!.setCancelable(false)
                progressDialogCall!!.setIndeterminate(true)
                progressDialogCall!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialogCall!!.show()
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)

                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("Submode", "2")

                        Log.e(TAG,"requestObject1   20912     "+requestObject1)
                    } catch (e: Exception) {
                        progressDialogCall!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialogCall!!.dismiss()
                            Log.e(TAG,"Response  2054   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardMainData")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("DashBoardPercData")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
                                    val json = ja.getJSONObject(0)
                                    Log.e(TAG,"Response111  "+json)
                                    val str = json.getString("Details")
                                    Log.e(TAG,"Response11122  "+str)
                                    val myListsAll = JSONArray(str)
                                    Log.e(TAG,"Response3  ")

                                    entriesCall = ArrayList()

                                    PieEntryLabelsCall = ArrayList<String>()
                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entriesCall!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
                                        PieEntryLabelsCall!!.add(jsonobject.optString("Key") );

                                    }


                                    // pieChart!!.setUsePercentValues(true)
                                    pieDataSetCall = PieDataSet(entriesCall, "")
                                    pieDataSetCall!!.valueFormatter = PercentFormatter()

                                    pieDataCall = PieData(PieEntryLabelsCall, pieDataSetCall)

                                    pieDataSetCall!!.setColors(color, applicationContext)
                                    pieDataSetCall!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSetCall!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSetCall!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    piechart_call!!.data = pieDataCall
                                    piechart_call!!.data.setValueFormatter(DecimalRemover(DecimalFormat("########")))
                                    piechart_call!!.setDescription("")
                                    piechart_call!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

                                    // pieChart!!.animateY(1000)
                                    piechart_call!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = piechart_call!!.getLegend()
                                    l.setEnabled(false);


                                    piechart_call!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {

                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "2");
                                            startActivity(i)
                                        }

                                    });

                                }
                                else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialogCall!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogCall!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogCall!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    progressDialogCall!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                        }



                        override fun onFailure(call: Call<String>, t: Throwable) {
                            progressDialogCall!!.dismiss()
                            Log.e(TAG,"Response  "+t.toString())
                        }

                    })

                }catch (e: Exception){
                    progressDialogCall!!.dismiss()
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

        pieChart  = findViewById(R.id.piechart)
        piechart_call  = findViewById(R.id.piechart_call)
        piechart_site  = findViewById(R.id.piechart_site)
        piechart_verificaton  = findViewById(R.id.piechart_verificaton)
        piechart_follow  = findViewById(R.id.piechart_follow)



        var tv_todate = findViewById(R.id.tv_todate) as EditText
        var tv_fromdate = findViewById(R.id.tv_fromdate) as EditText
        var imgSearch = findViewById(R.id.imgSearch) as ImageView

        tv_todate.setOnClickListener(this)
        tv_todate.keyListener=null
        tv_fromdate.setOnClickListener(this)
        tv_fromdate.keyListener=null
        imgSearch.setOnClickListener(this)

        pieChart!!.setOnClickListener(this)
        piechart_call!!.setOnClickListener(this)
        piechart_site!!.setOnClickListener(this)
        piechart_verificaton!!.setOnClickListener(this)
        piechart_follow!!.setOnClickListener(this)

        val dateFormat = SimpleDateFormat("dd MMM yyyy")
        tv_date.text = "* Data showing as on "+dateFormat.format(Date())


    }

    private fun getDashDetail() {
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
                progressDialog = ProgressDialog(this@DashBoardActivity, R.style.Progress)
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

                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","18")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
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
                    val call = apiService.getDashboard("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"Response  2055   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusCode  204 "+jObject.getString("StatusCode")+"   ")

                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("DashBoardMainData")
                                    Log.e(TAG,"ResponseMessage  210  "+jobjt.getString("ResponseMessage")+"   ")



                                    val jaTotal = jobjt.getJSONArray("DashBoardFollowUpData")
                                    Log.e(TAG,"ja  231  "+jaTotal.length())

                                    val jobjtTotal = jaTotal.getJSONObject(0)
                                    Log.e(TAG,"jobjtTotal  234  "+ jobjtTotal)

                                    entries = ArrayList()
                                    PieEntryLabels = ArrayList<String>()

                                    val jaTotal1 = jobjtTotal.getJSONArray("Details")
                                    for (x in 0 until jaTotal1.length()){
                                        val jsonobject1 = jaTotal1[x] as JSONObject
                                        Log.e(TAG,"jsonobject  239  "+ jsonobject1.getString("Key"))
                                        entries!!.add(BarEntry(jsonobject1.optString("Value").toFloat(), x))
                                        PieEntryLabels!!.add(jsonobject1.optString("Key") );

                                       // lstKey.add(jsonobject1.optString("Key"))

                                    }




//                                    if (nnnn==0){
//                                        setDataSetssss()
//                                        nnnn++
//                                    }


                                }


                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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

    private fun setDataSetssss() {

        pieDataSet = PieDataSet(entries, "")
        pieDataSet!!.valueFormatter = PercentFormatter()

        pieData = PieData(PieEntryLabels, pieDataSet)

        pieDataSet!!.setColors(color, applicationContext)
        pieDataSet!!.setValueTextSize(dashTextSize); // <- here
        pieDataSet!!.setDrawValues(true);  // entries enable/disable
        pieDataSet!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

        pieChart!!.data = pieData
        pieChart!!.setDescription("")
        pieChart!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

        // pieChart!!.animateY(1000)
        pieChart!!.animateY(14000, Easing.EasingOption.EaseInOutQuad)

        val l: Legend = pieChart!!.getLegend()
        l.setEnabled(false);
    }

    private fun getDashDetail1() {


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
                progressDialog = ProgressDialog(this@DashBoardActivity, R.style.Progress)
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
                        Log.e(TAG,"requestObject1   "+strfromdate+"  "+strtodate)
                        val FK_OdMonUsers = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext!!.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Reqmode","17")
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("FromDate",strfromdate)
                        requestObject1.put("ToDate",strtodate)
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
                    val call = apiService.getDashboard1("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>, response: Response<String>) {
                            progressDialog!!.dismiss()
                           Log.e(TAG,"Response  2056   "+response.body())

                            val jObject = JSONObject(response.body())
                            Log.e(TAG,"StatusDAsh   "+jObject.getString("StatusCode"))
                            if (jObject.getString("StatusCode")=="0"){

                                val jobjt = jObject.getJSONObject("DashBoardDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val ja: JSONArray = jobjt.getJSONArray("Data")
                                    Log.e(TAG,"Response1  "+ja.length()+"  "+ja)
                                    val json = ja.getJSONObject(0)
                                    Log.e(TAG,"Response111  "+json)
                                    val str = json.getString("Details")
                                    Log.e(TAG,"Response11122  "+str)
                                    val myListsAll = JSONArray(str)
                                    Log.e(TAG,"Response3  ")

                                    entries = ArrayList()

                                    PieEntryLabels = ArrayList<String>()
                                    for (x in 0 until myListsAll.length()){
                                        val jsonobject = myListsAll[x] as JSONObject
                                        entries!!.add(BarEntry(jsonobject.optString("Value").toFloat(), x))
//                                    PieEntryLabels!!.add(jsonobject.optString("Key"));
                                        val ss = "hhhh \n VVV"
                                        Log.e(TAG,"230    "+ss)
//                                        PieEntryLabels!!.add(jsonobject.optString("Value") +"%");
                                        PieEntryLabels!!.add(jsonobject.optString("Key") );
                                     //   PieEntryLabels!!.add(""+ss);
                                        lstKey.add(jsonobject.optString("Key"))

                                    }


                                   // pieChart!!.setUsePercentValues(true)
                                    pieDataSet = PieDataSet(entries, "")
                                    pieDataSet!!.valueFormatter = PercentFormatter()

                                    pieData = PieData(PieEntryLabels, pieDataSet)

                                    pieDataSet!!.setColors(color, applicationContext)
                                    pieDataSet!!.setValueTextSize(dashTextSize); // <- here
                                    pieDataSet!!.setDrawValues(true);  // entries enable/disable
                                    pieDataSet!!.setValueTextColor(ContextCompat.getColor(this@DashBoardActivity,R.color.black));

                                    pieChart!!.data = pieData
                                    pieChart!!.setDescription("")
                                    pieChart!!.setDrawSliceText(true) //// PieEntryLabels enable/disable

                                    // pieChart!!.animateY(1000)
                                    pieChart!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)

                                    val l: Legend = pieChart!!.getLegend()
                                    l.setEnabled(false);

                                    rvOverduelist!!.adapter=null
                                    val lLayout = GridLayoutManager(this@DashBoardActivity, 1)
                                    rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                                    rvOverduelist!!.setHasFixedSize(true)
                                    val adapter = DashBoardlistAdapter(this@DashBoardActivity, lstKey)
                                    rvOverduelist!!.adapter = adapter

                                    pieChart!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
                                        override fun onNothingSelected() {
                                            // Logger.e("Nothing selection")
                                            // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
                                        }

                                        override fun onValueSelected(e: Entry?, dataSetIndex: Int, h: Highlight?) {
                                            //   Toast.makeText(applicationContext,"Values  "+e+"  "+pieEntires[],Toast.LENGTH_LONG).show()
                                            val pieEntry = e as Entry

//                                        val label: String = pieEntry.toString()
//                                        Log.e(TAG,"LABEL  "+label+"  "+pieEntry.toString())
//                                        val indes: Int = lstKey.indexOf(pieEntry.toString())
//                                        Log.e(TAG,"LABEL  "+label+"  "+pieEntry.toString()+"  "+indes+"  "+dataSetIndex+"  "+h)
//                                        pieEntires.add()
//                                        pieEntires.indexOf(""+pieEntry.value)

                                            Log.e(TAG,"LABEL  "+e.xIndex+"  "+pieEntry.toString())
//
//                                            val i = Intent(applicationContext, DashBoardDetailsActivity::class.java)
//                                            i.putExtra("strfromdate", strfromdate);
//                                            i.putExtra("strtodate", strtodate);
//                                            startActivity(i)


                                            val i = Intent(applicationContext, DashBoardDetailsSingleActivity::class.java)
                                            i.putExtra("mode", "1");
                                            startActivity(i)
                                        }

                                    });

                            }else if (jObject.getString("StatusCode")=="-1"){
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@DashBoardActivity, R.style.MyDialogTheme)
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

//.......................................................

//                                pieChart!!.setUsePercentValues(true);
//                                pieChart!!.setDescription("");
//                              //  pieChart!!.setExtraOffsets(5, 10, 5, 5);
//
//                                pieChart!!.setDragDecelerationFrictionCoef(0.95f);
//                                pieChart!!.setDrawHoleEnabled(true);
//                                pieChart!!.setHoleColor(Color.WHITE);
//
//                                pieChart!!.setTransparentCircleColor(Color.WHITE);
//                                pieChart!!.setTransparentCircleAlpha(110);
//
//                                pieChart!!.setHoleRadius(58f);
//                                pieChart!!.setTransparentCircleRadius(61f);
//
//                                pieChart!!.setDrawCenterText(true);
//
//                                pieChart!!.setRotationAngle(0F);
//                                // enable rotation of the chart by touch
//                                pieChart!!.setRotationEnabled(true);
//                                pieChart!!.setHighlightPerTapEnabled(true);
//
//                                // mChart.setUnit(" €");
//                                // mChart.setDrawUnitsInChart(true);
//
//                                // add a selection listener
//                            //    pieChart!!.setOnChartValueSelectedListener(this);
//
//                              //  setData(3, 100);
//                           //     pieChart!!.setDrawSliceText(true)
//                                val yVals1: ArrayList<Entry> = ArrayList<Entry>()
//                                val xVals = ArrayList<String>()
//                                entries = ArrayList()
//                                for (x in 0 until myListsAll.length()){
//                                    val jsonobject = myListsAll[x] as JSONObject
//                                    yVals1.add(Entry((jsonobject.optString("Value").toFloat()), x))
////                                    xVals.add(jsonobject.optString("Key"));
//                                    xVals.add("");
//
//
//                                }
//
//                                val dataSet = PieDataSet(yVals1, "")
//                                dataSet.setSliceSpace(3f)
//                                dataSet.setSelectionShift(5f)
////                                dataSet.setDrawValues(true)
////                                pieChart!!.setDrawSliceText(false);
//
//
////                                val colors = ArrayList<Int>()
//////                                colors.add(R.color.color_dash1)
//////                                colors.add(R.color.color_dash2)
//////                                colors.add(R.color.color_dash3)
//////                                colors.add(R.color.color_dash4)
//////                                colors.add(R.color.color_dash5)
////
////
////                                for (c in R.color.color_dash1) colors.add(c)
////
////                                for (c in ColorTemplate.JOYFUL_COLORS) colors.add(c)
////
////                                for (c in ColorTemplate.COLORFUL_COLORS) colors.add(c)
////
////                                for (c in ColorTemplate.LIBERTY_COLORS) colors.add(c)
////
////                                for (c in ColorTemplate.PASTEL_COLORS) colors.add(c)
////
////                                colors.add(ColorTemplate.getHoloBlue())
////
////                                dataSet.colors = colors
//                                //dataSet.setSelectionShift(0f);
//
//                                dataSet.setColors(color, applicationContext)
//
//                                //dataSet.setSelectionShift(0f);
//                                val data = PieData(xVals, dataSet)
//                               // data.setValueFormatter(PercentFormatter())
//                                data.setValueTextSize(11f)
//                                data.setValueTextColor(Color.WHITE)
//                               // data.setValueTypeface(tf)
//                                pieChart!!.setData(data)
//
//                                // undo all highlights
//
//                                // undo all highlights
//                                pieChart!!.highlightValues(null)
//
//                                pieChart!!.invalidate()
//
//                                pieChart!!.animateY(1400, Easing.EasingOption.EaseInOutQuad)
//                                // mChart.spin(2000, 0, 360);
//
//                                // mChart.spin(2000, 0, 360);
//                                val l: Legend = pieChart!!.getLegend()
//                                l.setPosition(Legend.LegendPosition.RIGHT_OF_CHART)
//                                l.setXEntrySpace(7f)
//                                l.setYEntrySpace(0f)
//                                l.setYOffset(0f)
//                                l.setEnabled(false);

//.......................................................
                                // Old MPAndroidChart:v3.1.0'

//                                val pieEntires: MutableList<PieEntry> = ArrayList()
//                                arrayList_details.clear()
//                                for (x in 0 until myListsAll.length()){
//                                    Log.e(TAG,"Response31  ")
//                                    val jsonobject = myListsAll[x] as JSONObject
//                                    Log.e(TAG,"Response312  "+jsonobject.optString("Key"))
//                                    pieEntires.add(PieEntry(jsonobject.optString("Value").toFloat(), jsonobject.optString("Key")))
//
//                                    lstKey.add(jsonobject.optString("Key"))
//                                }
//
//
//                                val dataSet = PieDataSet(pieEntires, "")
//                           //     dataSet.setColors(*ColorTemplate.COLORFUL_COLORS)
//                                dataSet.setColors(color, applicationContext
//                                )
//                                dataSet.setDrawValues(true);
//                                val data = PieData(dataSet)
//                                data.setValueTextSize(15f);
//
//                                pieChart!!.animateXY(1000,1000)
//                                pieChart!!.setData(data)
//                                pieChart!!.invalidate()
//                                pieChart!!.setCenterText(" ")
//                                pieChart!!.setDrawEntryLabels(false) // add label in chart
//                                pieChart!!.setContentDescription("")
//                                pieChart!!.setDrawMarkers(true);
//                                //pieChart.setMaxHighlightDistance(34);
//                                pieChart!!.setDrawMarkers(false);
//                                //pieChart.setMaxHighlightDistance(34);
//                                pieChart!!.setEntryLabelTextSize(12f)
//                                pieChart!!.setHoleRadius(50f)
//                                //pieChart!!.setDrawSliceText(false)
//                                pieChart!!.getDescription().setEnabled(false)
//
//                                //legend attributes
//
//                                //legend attributes
//                                val legend: Legend = pieChart!!.getLegend()
//                              //  legend.orientation(Legend.LegendOrientation.VERTICAL)
//                                legend.form = Legend.LegendForm.SQUARE
//                                legend.textSize = 20f
//                                legend.formSize = 20f
//                                legend.formToTextSpace = 2f
//                                legend.setEnabled(false);
//                                rvOverduelist!!.adapter=null
//                                val lLayout = GridLayoutManager(this@DashBoardActivity, 1)
//                                rvOverduelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
//                                rvOverduelist!!.setHasFixedSize(true)
//                                val adapter = DashBoardlistAdapter(this@DashBoardActivity, lstKey)
//                                rvOverduelist!!.adapter = adapter
//
//
//                                pieChart!!.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
//                                    override fun onNothingSelected() {
//                                        // Logger.e("Nothing selection")
//                                        // Toast.makeText(applicationContext,"Values  "+e+"   "+h,Toast.LENGTH_LONG).show()
//                                    }
//
//                                    override fun onValueSelected(e: Entry?, h: Highlight?) {
//                                      //   Toast.makeText(applicationContext,"Values  "+e+"  "+pieEntires[],Toast.LENGTH_LONG).show()
//                                        val pieEntry = e as PieEntry
//                                        val label: String = pieEntry.label
//                                        Log.e(TAG,"LABEL  "+label+"  "+pieEntry.value)
//                                        val indes: Int = lstKey.indexOf(pieEntry.label)
//                                        Log.e(TAG,"LABEL  "+label+"  "+pieEntry.value+"  "+indes)
////                                        pieEntires.add()
////                                        pieEntires.indexOf(""+pieEntry.value)
////
//                                        val i = Intent(applicationContext, DashBoardDetailsActivity::class.java)
//                                        startActivity(i)
//                                    }
//
//                                });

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

    override fun onClick(v: View) {
        when(v.id){
            R.id.tv_fromdate->{
                dateSelector1()
               // Toast.makeText(applicationContext,"Hiii",Toast.LENGTH_LONG).show()
            }
            R.id.tv_todate->{
                dateSelector2()
            }
            R.id.imgSearch->{
              //  getDashDetail()
            }

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }

            R.id.piechart->{
               Toast.makeText(applicationContext,"piechart",Toast.LENGTH_SHORT).show()
            }
            R.id.piechart_call->{
                Toast.makeText(applicationContext,"piechart_call",Toast.LENGTH_SHORT).show()
            }
            R.id.piechart_site->{
                Toast.makeText(applicationContext,"piechart_site",Toast.LENGTH_SHORT).show()
            }
            R.id.piechart_verificaton->{
                Toast.makeText(applicationContext,"piechart_verificaton",Toast.LENGTH_SHORT).show()
            }
            R.id.piechart_follow->{
                Toast.makeText(applicationContext,"piechart_follow",Toast.LENGTH_SHORT).show()
            }


        }
    }


    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_fromdate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                strfromdate= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()

    }

    private fun dateSelector2() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_todate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
                strtodate= dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }
}






