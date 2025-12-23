


































package com.perfect.scoreconnect.Adapter
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Activity.AddRemarkActivity
import com.perfect.scoreconnect.Activity.AddlocationSurety
import com.perfect.scoreconnect.Activity.LoanActionSummaryActivity
import com.perfect.scoreconnect.Activity.LoanHistoryTrackingActivity
import com.perfect.scoreconnect.Activity.LocationDetailsSurety
import com.perfect.scoreconnect.Activity.MapsActivity
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.PhoneCallStatesService
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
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
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class SuretyListAdapter(
    internal var context: Context,
    internal var jsonArray: JSONArray,
    internal var personalJobjArrayList: JSONArray,
    internal var mainLayout: RelativeLayout,
    internal var SubModule: String,
    internal var FK_Account: String,
    internal var FK_OdMonUsers: Int,
    internal var custname: String,
    internal var memberNo: String,
    internal var accountNo: String,
    internal var listString: String,
    internal var Callsummarydetails: String,
):
    RecyclerView.Adapter<RecyclerView.ViewHolder>()
{

    internal val TAG : String = "SuretyListAdapter"
   // internal var jsonObject1: JSONObject? = null
    private var progressDialog: ProgressDialog? = null
    var subjectStr : String ="Intimation"

    var SmsIntimationContent: String = ""
    var SmsReminderContent: String = ""

    var chk_whats: String = "fasle"
    var chk_email: String = "fasle"
    var chk_text: String = "fasle"
    var Mode: String = "1"
    var Sec_CustomerId: String = ""
    var Sec_Email: String = ""
    var Sec_Mobile: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.surety_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    interface clickListner {
        fun callHistory()
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        try {
            Log.e(TAG,"jsonArray   86   "+jsonArray.length())
            Log.e(TAG,"jsonArray   86   "+jsonArray)
            var jsonObject = jsonArray.getJSONObject(position)
          //  jsonObject1 = personalJobjArrayList.getJSONObject(position)
            if (holder is MainViewHolder) {

//                Log.e(TAG,"CusNumber   86   "+jsonObject1!!.getString("CusNumber"))
                holder.txtv_cusid.text        = "Customer No : "+jsonObject!!.getString("Sec_CusNumber")
                holder.tvsuretyname.text        = jsonObject!!.getString("Sec_CusName")
                holder.tvsuretyaddress.text     = jsonObject!!.getString("Sec_ParentName")
                holder.tv_CusAddress1.text      = jsonObject!!.getString("Sec_Cusaddress") + ", "+
                                                    jsonObject!!.getString("Sec_PlaceName")
                holder.tv_Post.text             = jsonObject!!.getString("Sec_PostName") + ", "+
                                                    jsonObject!!.getString("Sec_District")
                holder.tvsuretyphonenumber.text = jsonObject!!.getString("Sec_Mobile")
                holder.tvsuretyemail.text       = jsonObject!!.getString("Sec_Email")
                holder.tvtrackercount.text       = jsonObject!!.getString("Sec_TrackerCount")

                holder.tvCall.setTag(position)
                holder.tvCall.setOnClickListener(View.OnClickListener {

                    Log.e(TAG, "SubModule     2122120001 " + SubModule)
                    Log.e(TAG, "FK_Account    2122120002 " + FK_Account)
                    Log.e(TAG, "Custname      2122120003 " + jsonObject!!.getString("Sec_CusName"))
                    Log.e(TAG, "ID_Customer   2122120003 " + jsonObject!!.getString("Sec_CustomerId"))
                    Log.e(TAG, "AccountNo     2122120004 " + accountNo)
                    Log.e(TAG, "ShaNumber     2122120005 " + jsonObject!!.getString("Sec_MemberNo"))
                    Log.e(TAG, "personalJobjArrayList   212212006 " + personalJobjArrayList.toString())

//                    Log.e(TAG, "Accno           212212001 " + Accno)
//                    Log.e(TAG, "customername    212212002 " + Custname)
//                    Log.e(TAG, "ID_Customer     212212003 " + ID_Customer)
//                    Log.e(TAG, "ShaNumber       212212004 " + MemberNo)
//                    Log.e(TAG, "AudioFile       212212005 " + AudioFile)
//                    Log.e(TAG, "JobjArrayList   212212006 " + list2)


//                    intent.putExtra("SubModule", SubModule)
//                    intent.putExtra("FK_Account", FK_Account)
//                    intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
//                    intent.putExtra("Request", true)
//                    intent.putExtra("AccountNo", accountNo)
//                    intent.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
//                    intent.putExtra("ID_Customer", jsonObject!!.getString("Sec_CustomerId"))
//                    intent.putExtra("CallType", "2")
//                    intent.putExtra("ReqTypeMode", "1")
//                    intent.putExtra("ShaNumber", jsonObject!!.getString("Sec_MemberNo"))
//                    startActivity(intent)
//
//                    i.putExtra("SubModule", SubModule)
//                    i.putExtra("FK_Account", FK_Account)
//                    i.putExtra("AccountNo", accountNo)
//                    i.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
//                    i.putExtra("ID_Customer", jsonObject!!.getString("Sec_CustomerId"))
//                    i.putExtra("type", "loanee")
//                    context.startService(i)

                    try {
                        jsonObject = jsonArray.getJSONObject(position)
//                        val i = Intent(context, LoanDetailsActivity::class.java)
//                        i.putExtra("Sec_Mobile",jsonObject!!.getString("Sec_Mobile") )
//                        context.startActivity(i)
//                        (context as Activity).finish()

                        val mobileno=jsonObject!!.getString("Sec_Mobile")
                        if(mobileno.isEmpty()){
                            val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                            dialogBuilder.setMessage("No Mobile number registered in this account.")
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
                        else {
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CALL_PHONE
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                if (ActivityCompat.shouldShowRequestPermissionRationale(
                                        Activity(),
                                        Manifest.permission.CALL_PHONE
                                    )
                                ) {
                                } else {
                                    // No explanation needed, we can request the permission.
                                    ActivityCompat.requestPermissions(
                                        Activity(),
                                        arrayOf(Manifest.permission.CALL_PHONE), 1
                                    )
                                }
                            } else {
                                if (ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.READ_CALL_LOG
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                                            Activity(),
                                            Manifest.permission.READ_CALL_LOG
                                        )
                                    ) {
                                    } else {
                                        // No explanation needed, we can request the permission.
                                        ActivityCompat.requestPermissions(
                                            Activity(),
                                            arrayOf(Manifest.permission.READ_CALL_LOG), 1
                                        )
                                    }
                                } else {
                                    Log.e(TAG, "JobjArrayList   212212006 " + personalJobjArrayList.toString())
                                    val i = Intent(context, PhoneCallStatesService::class.java)
                                    i.putExtra("SubModule", SubModule)
                                    i.putExtra("FK_Account", FK_Account)
                                    i.putExtra("AccountNo", accountNo)
                                    i.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
                                    i.putExtra("ID_Customer", jsonObject!!.getString("Sec_CustomerId"))
                                    i.putExtra("type", "loanee")
                                    context.startService(i)

                                    val recCall = context.getSharedPreferences(
                                        Config.SHARED_PREF23,
                                        0
                                    )
                                    val CallRec = recCall.edit()
                                    CallRec.putString("SCall", "ScCall")

                                    // CallRec.putString("Record", "Yes")
                                    CallRec.commit()
                                   val intent =
                                        Intent(Intent.ACTION_CALL, Uri.parse("tel:" + "+91" + mobileno))
                                    context.startActivity(intent)
                                }
                            }
                        }




                    } catch (e: Exception) {
                        e.printStackTrace()
                        Log.e(TAG,"Exception   1731   "+e.toString())
                    }
                })

                holder.tvmsg.setTag(position)
                holder.tvmsg.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
//                        sendMessage(jsonObject!!.getString("Sec_Mobile"),jsonObject!!.getString("Sec_Email"),jsonObject!!.getString("Sec_CustomerId"))
                        Sec_Mobile      = jsonObject!!.getString("Sec_Mobile")
                        Sec_Email       = jsonObject!!.getString("Sec_Email")
                        Sec_CustomerId  = jsonObject!!.getString("Sec_CustomerId")

                        getMessage(Sec_CustomerId)
//                        sendMessageValidation(Sec_Mobile,Sec_Email,Sec_CustomerId)


                    } catch (e: JSONException) {
                        e.printStackTrace()
                        Log.e(TAG,"Exception   1732   "+e.toString())
                    }
                })
                holder.tvhistory.setOnClickListener(View.OnClickListener {
                    val intent = Intent(context, LoanActionSummaryActivity::class.java)
                    intent.putExtra("Callsummarydetails", Callsummarydetails.toString())
//                intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                    intent.putExtra("ShaNumber", jsonObject!!.getString("Sec_MemberNo"))
                    intent.putExtra("AccountNo", jsonObject!!.getString("Sec_CusNumber"))
                    intent.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
                    intent.putExtra("fk_account", FK_Account)
                    intent.putExtra("SubModule", SubModule)
                    intent.putExtra("ID_Customer", jsonObject!!.getString("Sec_CustomerId"))
                    context.startActivity(intent)
                })

                holder.tvcallinfo.setOnClickListener(View.OnClickListener {

                    var JobjArrayList: JSONArray
                    JobjArrayList = personalJobjArrayList;
//                    val CusImage = jsonObject.get("CusImage")
//                    jsonObject.put("CusImage", "")
//                    val CusImage1 = jsonObject.get("CusImage")
                    Log.e(TAG, "SubModule       3200001 " + SubModule)
                    Log.e(TAG, "FK_Account      3200002 " + FK_Account)
                    Log.e(TAG, "JobjArrayList   3200003 " + JobjArrayList)
                    Log.e(TAG, "accno           3200004 " + accountNo)
                    Log.e(TAG, "customername    3200005 " + jsonObject!!.getString("Sec_CusName"))
                    Log.e(TAG, "ID_Customer     3200006 " + jsonObject!!.getString("Sec_CustomerId"))
                    Log.e(TAG, "ShaNumber       3200007 " + jsonObject!!.getString("Sec_MemberNo"))



                    val intent = Intent(context, AddRemarkActivity::class.java)
                    intent.putExtra("SubModule", SubModule)
                    intent.putExtra("FK_Account", FK_Account)
                    //  intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                    intent.putExtra("personalJobjArrayList", JobjArrayList.toString())
                    intent.putExtra("Request", true)
                    intent.putExtra("AccountNo", accountNo)
                    intent.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
                    intent.putExtra("ID_Customer", jsonObject!!.getString("Sec_CustomerId"))
                    intent.putExtra("CallType", "2")
                    intent.putExtra("ReqTypeMode", "1")
                    intent.putExtra("ShaNumber", jsonObject!!.getString("Sec_MemberNo"))
                    context.startActivity(intent)

//                    val intent = Intent(context, LoanActionSummaryActivity::class.java)
//                    intent.putExtra("Callsummarydetails", Callsummarydetails.toString())
////                intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
//                    intent.putExtra("ShaNumber", jsonObject!!.getString("Sec_MemberNo"))
//                    intent.putExtra("AccountNo", jsonObject!!.getString("Sec_CusNumber"))
//                    intent.putExtra("Custname", jsonObject!!.getString("Sec_CusName"))
//                    intent.putExtra("fk_account", jsonObject!!.getString("Sec_CustomerId"))
//                    context.startActivity(intent)
//
                })

                holder.tvlocation.setTag(position)
                holder.tvlocation.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val custid =jsonObject!!.getString("Sec_CustomerId")
                        val submodule =SubModule
                        val fkacnt =FK_Account
                        val fkodmonuser =FK_OdMonUsers
                        val custname =custname
                        val memberno =memberNo
                        val accno =accountNo
                        val list =listString

                        val i = Intent(context, AddlocationSurety::class.java)
                      //  val i = Intent(context, AddRemarkAdminActivity::class.java)
                        i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId") )
                        i.putExtra("cusname",jsonObject!!.getString("Sec_CusName") )
                        i.putExtra("parentname",jsonObject!!.getString("Sec_ParentName") )
                        // i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        i.putExtra("address",jsonObject!!.getString("Sec_Cusaddress") + ", "+
                                jsonObject!!.getString("Sec_PlaceName"))
                        i.putExtra("post",jsonObject!!.getString("Sec_PostName")+ ", "+
                                jsonObject!!.getString("Sec_District"))
                        i.putExtra("ReqTypeMode", "1")
                        i.putExtra("mobile",jsonObject!!.getString("Sec_Mobile") )
                        i.putExtra("email",jsonObject!!.getString("Sec_Email") )
                        i.putExtra("Callsummarydetails", Callsummarydetails.toString())
                        i.putExtra("submodule",submodule)

//                        i.putExtra("Sec_LocationLandMark1",jsonObject!!.getString("Sec_LocationLandMark1"))
//                        i.putExtra("Sec_LocationLandMark2",jsonObject!!.getString("Sec_LocationLandMark2"))
                        i.putExtra("fkaccount",fkacnt)
                        i.putExtra("list",listString)
                        i.putExtra("custname",custname)
                        i.putExtra("memberno",memberno)
                        i.putExtra("accno",accno)
                        i.putExtra("list",list)
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                        context.startActivity(i)

                    } catch (e: JSONException) {
                        e.printStackTrace()

                    }
                })

                holder.tvlocation1.setTag(position)
                holder.tvlocation1.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val custid =jsonObject!!.getString("Sec_CustomerId")
                        val submodule =SubModule
                        val fkacnt =FK_Account
                    //    val fkodmonuser =FK_OdMonUsers
                        val custname =custname
                        val memberno =memberNo
                        val accno =accountNo
                        val list =listString

                        val builder = AlertDialog.Builder(context)
                            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                            val layout = inflater1.inflate(R.layout.loc_popup, null)
                            val llWhatsup  = layout.findViewById<LinearLayout>(R.id.llWhatsup)
                            val llEmail  = layout.findViewById<LinearLayout>(R.id.llEmail)
                            val llTextMsg  = layout.findViewById<LinearLayout>(R.id.llTextMsg)
                            builder.setView(layout)
                            val alertDialog = builder.create()
                            llWhatsup.setOnClickListener(object : View.OnClickListener{
                                override fun onClick(v: View?) {
                                    alertDialog.dismiss()
                                    var from ="1"
                                    val i = Intent(context, LocationDetailsSurety::class.java)
                                    i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId") )
                                    i.putExtra("cusname",jsonObject!!.getString("Sec_CusName") )
                                    i.putExtra("from", from)
                                    i.putExtra("Sec_Cusaddress", jsonObject!!.getString("Sec_Cusaddress"))
                                    i.putExtra("Sec_ParentName", jsonObject!!.getString("Sec_ParentName"))
                                    i.putExtra("Sec_PlaceName", jsonObject!!.getString("Sec_PlaceName"))
                                    i.putExtra("Sec_PostName", jsonObject!!.getString("Sec_PostName"))
                                    i.putExtra("Sec_District", jsonObject!!.getString("Sec_District"))
                                    i.putExtra("Sec_Mobile", jsonObject!!.getString("Sec_Mobile"))
                                    i.putExtra("Sec_Email", jsonObject!!.getString("Sec_Email"))
//
//                                    Log.e("wwweeeww","bbnnccsee23112"+Sec_Cusaddress)

                                    i.putExtra("submodule",submodule)
                                    i.putExtra("fkaccount",fkacnt)
                                //    i.putExtra("fkodmonuser",fkodmonuser)
                                    i.putExtra("custname",custname)
                                    i.putExtra("memberno",memberno)
                                    i.putExtra("accno",accno)
                                    i.putExtra("list",list)

                                    Log.e("awewewg","nhntyjtyj"+list)
                                    context.startActivity(i)
                                }})
                            llEmail.setOnClickListener(object : View.OnClickListener{
                                override fun onClick(v: View?) {
                                    alertDialog.dismiss()
                                    var from ="2"
                                    val i = Intent(context, LocationDetailsSurety::class.java)
                                    i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId"))
                                    i.putExtra("cusname",jsonObject!!.getString("Sec_CusName") )
                                    i.putExtra("from", from)
                                    i.putExtra("Sec_Cusaddress", jsonObject!!.getString("Sec_Cusaddress"))
                                    i.putExtra("Sec_ParentName", jsonObject!!.getString("Sec_ParentName"))
                                    i.putExtra("Sec_PlaceName", jsonObject!!.getString("Sec_PlaceName"))
                                    i.putExtra("Sec_PostName", jsonObject!!.getString("Sec_PostName"))
                                    i.putExtra("Sec_District", jsonObject!!.getString("Sec_District"))
                                    i.putExtra("Sec_Mobile", jsonObject!!.getString("Sec_Mobile"))
                                    i.putExtra("Sec_Email", jsonObject!!.getString("Sec_Email"))

                                    i.putExtra("submodule",submodule)
                                    i.putExtra("fkaccount",fkacnt)
                                 //   i.putExtra("fkodmonuser",fkodmonuser)
                                    i.putExtra("custname",custname)
                                    i.putExtra("memberno",memberno)
                                    i.putExtra("accno",accno)
                                    i.putExtra("list",list)
                                    context.startActivity(i)

                                }})
                            llTextMsg.setOnClickListener(object : View.OnClickListener{
                                override fun onClick(v: View?) {
                                    alertDialog.dismiss()
                                    jsonObject = jsonArray.getJSONObject(position)
                                    val custid =jsonObject!!.getString("Sec_CustomerId")
                                    getcustomerlocationfetch(custid,submodule,fkacnt,custname,memberno,accno,list)
                                }})
                            alertDialog.show()


                    } catch (e: JSONException) {
                        e.printStackTrace()
                        Log.e(TAG,"Exception   1734   "+e.toString())
                    }
                })

                holder.tvtracker.setTag(position)
                holder.tvtracker.setOnClickListener(View.OnClickListener {


                    Log.e(TAG, "ID_Customer         320000001 " + jsonObject.getString("Sec_CustomerId"))
                    Log.e(TAG, "Custname            320000002 " + jsonObject.getString("Sec_CusName"))
                    Log.e(TAG, "address             320000003 " + jsonObject.getString("Sec_Cusaddress"))
                    Log.e(TAG, "cusAddress1         320000004 " + jsonObject.getString("Sec_Cusaddress"))
                    Log.e(TAG, "Place               320000005 " + jsonObject!!.getString("Sec_PlaceName"))
                    Log.e(TAG, "Post                320000006 " + jsonObject!!.getString("Sec_PostName"))
                    Log.e(TAG, "District            320000007 " + jsonObject!!.getString("Sec_District"))
                    Log.e(TAG, "CusMobile           320000008 " + jsonObject!!.getString("Sec_Mobile"))
                    Log.e(TAG, "Email               320000009 " + jsonObject!!.getString("Sec_Email"))
                    Log.e(TAG, "CusNumber           3200000010 " + jsonObject!!.getString("Sec_CusNumber"))
                    Log.e(TAG, "ShaNumber           3200000011 " + jsonObject!!.getString("Sec_MemberNo"))

                    val i = Intent(context, LoanHistoryTrackingActivity::class.java)
                    i.putExtra("SubModule", SubModule)
                    i.putExtra("ID_Customer", jsonObject.getString("Sec_CustomerId"))
                    i.putExtra("AccountNo", accountNo)
                    i.putExtra("Custname", jsonObject.getString("Sec_CusName"))
                    i.putExtra("ShaNumber", jsonObject!!.getString("Sec_MemberNo"))
                    i.putExtra("address", jsonObject.getString("Sec_Cusaddress"))
                    i.putExtra("cusAddress1", jsonObject.getString("Sec_Cusaddress"))
                    i.putExtra("Place", jsonObject!!.getString("Sec_PlaceName"))
                    i.putExtra("Post", jsonObject!!.getString("Sec_PostName"))
                    i.putExtra("District", jsonObject!!.getString("Sec_District"))
                    i.putExtra("CusMobile", jsonObject!!.getString("Sec_Mobile"))
                    i.putExtra("Email", jsonObject!!.getString("Sec_Email"))
                    i.putExtra("CusNumber", jsonObject!!.getString("Sec_CusNumber"))
                    context.startActivity(i)

                })

            }
        } catch (e: JSONException) {
            e.printStackTrace()
            Log.e(TAG,"Exception   1735   "+e.toString())
        }

    }

    private fun getcustomerlocationfetch(custid: String, submodule: String, fkaccount: String, custname: String, memberNo: String, accno: String, list: String) {
        when (ConnectivityUtils.isConnected(context)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(context.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                var token1:String=""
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
                    try {

                        val TokenSP = context.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val Fkodmonuser = context.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Fkcustomer = context.getSharedPreferences(Config.SHARED_PREF2, 0)
                        requestObject1.put("Reqmode", "20")
                        requestObject1.put("FK_OdMonUsers", Fkodmonuser.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Customer", custid)

                        Log.e("requestObject1","requestObject1adp   328  "+requestObject1)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                      /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()*/
                        Log.e(TAG,"Exception   1736   "+e.toString())
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashBoardcustlocationdets("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                //     val jobjt = jObject.getJSONObject("UserLoginInfodet")


                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("CustomerLoactionDets")
                                    val CuslocLocName = jobjt.getString("CuslocLocName")
                                    val CuslocLandmark1 = jobjt.getString("CuslocLandMark1")
                                    val CuslocLandmark2 = jobjt.getString("CuslocLandMark2")
                                    val CuslocLongitude = jobjt.getString("CuslocLongitude")
                                    val CuslocLatitude = jobjt.getString("CuslocLatitude")


                                    val i = Intent(context, MapsActivity::class.java)
                                    i.putExtra("lat",CuslocLatitude)
                                    i.putExtra("long",CuslocLongitude)
                                    i.putExtra("reqmode","")

                                    i.putExtra("submodule",submodule)
                                    i.putExtra("fkaccount",fkaccount)
                           //         i.putExtra("fkodmonuser",fkodmonuser)
                                    i.putExtra("custname",custname)
                                    i.putExtra("memberno",memberNo)
                                    i.putExtra("a",memberNo)
                                    i.putExtra("list",list)
                                    context.startActivity(i)
                                    //   tv_address.text=CuslocLocName


                                    /*  if(jobjt.getString("UserType") == "1"||jobjt.getString("UserType") == "2"){

                                          val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                          val UserIDSPEditer = UserIDSP.edit()
                                          UserIDSPEditer.putString("strUserId", jobjt.getString("User_ID"))
                                          UserIDSPEditer.commit()
                                      }
                                      else{

                                          val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                          val UserIDSPEditer = UserIDSP.edit()
                                          UserIDSPEditer.putString("strUserId", jobjt.getString("FK_OdMonUsers"))
                                          UserIDSPEditer.commit()
                                      }

                                      val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
                                      val loginEditer = loginSP.edit()
                                      loginEditer.putString("loginsession", "OTP")
                                      loginEditer.commit()

                                      val FK_OdMonUsersAdminSP = applicationContext.getSharedPreferences(Config.SHARED_PREF20,0)
                                      val FK_OdMonUsersAdminEditer = FK_OdMonUsersAdminSP.edit()
                                      FK_OdMonUsersAdminEditer.putString("FK_OdMonUsersAdmin", jobjt.getString("FK_OdMonUsers"))
                                      FK_OdMonUsersAdminEditer.commit()

                                      val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
                                      val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
                                      FK_OdMonUsersEditer.putString("FK_OdMonUsers", jobjt.getString("FK_OdMonUsers"))
                                      FK_OdMonUsersEditer.commit()


                                      val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
                                      val FK_CustomerEditer = FK_CustomerSP.edit()
                                      FK_CustomerEditer.putString("FK_Customer", jobjt.getString("FK_Customer"))
                                      FK_CustomerEditer.commit()


                                      val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
                                      val TokenEditer = TokenSP.edit()
                                      TokenEditer.putString("Token", jobjt.getString("Token"))
                                      TokenEditer.commit()

                                      val CustNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
                                      val CustnameEditer = CustNameSP.edit()
                                      CustnameEditer.putString("CustomerName", jobjt.getString("CustomerName"))
                                      CustnameEditer.commit()

                                      val CustID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
                                      val CustID_AreaEditer = CustID_AreaSP.edit()
                                      CustID_AreaEditer.putString("ID_Area", jobjt.getString("ID_Area"))
                                      CustID_AreaEditer.commit()

                                      val CustAreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
                                      val CustAreaEditer = CustAreaSP.edit()
                                      CustAreaEditer.putString("AreaName", jobjt.getString("AreaName"))
                                      CustAreaEditer.commit()


                                      val CustTypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
                                      val CustTypeCodeEditer = CustTypeCodeSP.edit()
                                      CustTypeCodeEditer.putString("TypeCode", jobjt.getString("TypeCode"))
                                      CustTypeCodeEditer.commit()


                                      val CustTypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
                                      val CustTypeNameEditer = CustTypeNameSP.edit()
                                      CustTypeNameEditer.putString("TypeName", jobjt.getString("TypeName"))
                                      CustTypeNameEditer.commit()


                                      val CustSubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
                                      val CustSubModuleEditer = CustSubModuleSP.edit()
                                      CustSubModuleEditer.putString("SubModule", jobjt.getString("SubModule"))
                                      CustSubModuleEditer.commit()


                                      val CustBranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
                                      val CustBranchEditer = CustBranchSP.edit()
                                      CustBranchEditer.putString("Branch", jobjt.getString("Branch"))
                                      CustBranchEditer.commit()

                                      val CustDesignationSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
                                      val CustDesignationEditer = CustDesignationSP.edit()
                                      CustDesignationEditer.putString("Designation", jobjt.getString("Designation"))
                                      CustDesignationEditer.commit()

                                      val CustCusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF12,0)
                                      val CustCusImageEditer = CustCusImageSP.edit()
                                      CustCusImageEditer.putString("CusImage", jobjt.getString("CusImage"))
                                      CustCusImageEditer.commit()

                                      val UserTypeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF16,0)
                                      val UserTypeEditer = UserTypeSP.edit()
                                      UserTypeEditer.putString("UserType", jobjt.getString("UserType"))
                                      UserTypeEditer.commit()

                                      val BranchCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF17,0)
                                      val BranchCodeEditer = BranchCodeSP.edit()
                                      BranchCodeEditer.putString("BranchCode", jobjt.getString("BranchCode"))
                                      BranchCodeEditer.commit()

                                      intent = Intent(applicationContext, SetMpinActivity::class.java)
                                      startActivity(intent)
                                      finish()*/
                                } else if (jObject.getString("StatusCode") == "1") {
                                    /*    progressDialog!!.dismiss()

                                        val dialogBuilder = android.app.AlertDialog.Builder(this@AddlocationSurety, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(Intent(this@AddlocationSurety, LoginActivity::class.java))

                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)*/
                                } else {
                                    /*  progressDialog!!.dismiss()

                                      val dialogBuilder = android.app.AlertDialog.Builder(this@AddlocationSurety, R.style.MyDialogTheme)
                                      dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                          .setCancelable(false)
                                          .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                  dialog, id -> dialog.dismiss()
                                          })
                                      val alert = dialogBuilder.create()
                                      alert.show()
                                      val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                      pbutton.setTextColor(Color.RED)*/
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                              /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()*/
                                Log.e(TAG,"Exception   1737   "+e.toString())
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                          /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()*/
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                /*    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()*/
                    Log.e(TAG,"Exception   1738   "+e.toString())
                }
            }
            false -> {
               /* val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()*/
            }
        }
    }


    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvsuretyname           : TextView
        internal var tvsuretyaddress        : TextView
        internal var tvsuretyphonenumber    : TextView
        internal var tvsuretyemail          : TextView
        internal var tv_CusAddress1           : TextView
        internal var tv_Post            : TextView
        internal var txtv_cusid       : TextView
        internal var tvtrackercount       : TextView

        internal var tvCall            : LinearLayout
        internal var tvmsg            : LinearLayout
        internal var tvlocation       : LinearLayout
        internal var tvlocation1       : LinearLayout
        internal var tvhistory       : LinearLayout
        internal var tvtracker       : LinearLayout
        internal var tvcallinfo       : LinearLayout


        init {
            tvtrackercount        = v.findViewById<View>(R.id.tvtrackercount) as TextView
            txtv_cusid        = v.findViewById<View>(R.id.txtv_cusid) as TextView
            tvsuretyname        = v.findViewById<View>(R.id.tvsuretyname) as TextView
            tvsuretyaddress     = v.findViewById<View>(R.id.tvsuretyaddress) as TextView
            tvsuretyphonenumber = v.findViewById<View>(R.id.tvsuretyphonenumber) as TextView
            tvsuretyemail       = v.findViewById<View>(R.id.tvsuretyemail) as TextView
            tv_CusAddress1        = v.findViewById<View>(R.id.tv_CusAddress1) as TextView
            tv_Post         = v.findViewById<View>(R.id.tv_Post) as TextView
            tvCall         = v.findViewById<View>(R.id.tvCall) as LinearLayout
            tvmsg         = v.findViewById<View>(R.id.tvmsg) as LinearLayout
            tvlocation         = v.findViewById<View>(R.id.tvlocation) as LinearLayout
            tvlocation1         = v.findViewById<View>(R.id.tvlocation1) as LinearLayout
            tvhistory         = v.findViewById<View>(R.id.tvhistory) as LinearLayout
            tvtracker         = v.findViewById<View>(R.id.tvtracker) as LinearLayout
            tvcallinfo         = v.findViewById<View>(R.id.tvcallinfo) as LinearLayout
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
                    Log.e(TAG,"Exception   1739   "+e.toString())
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
                    Log.e(TAG,"Exception   17310   "+e.toString())
                }

            }
        })
    }
    @Throws(CertificateException::class, KeyStoreException::class, IOException::class,
        NoSuchAlgorithmException::class, KeyManagementException::class)
    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput =
            context.assets.open(Config.CERT_NAME)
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


    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun getMessage(ID_Customer: String) {
        when(ConnectivityUtils.isConnected(context)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = context.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = context.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

                progressDialog = ProgressDialog(context, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(context.getDrawable(R.drawable.progress))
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


                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val transDate = sdf.format(Date())

                        Log.e(TAG,"date....... "+transDate)

                        val FK_OdMonUsers = context.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = context.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("FK_Customer",ID_Customer)
                        requestObject1.put("FK_Account",FK_Account)
                        requestObject1.put("TransDate",transDate)
                        requestObject1.put("ActionType","1")
                        requestObject1.put("ReqTypeMode","0")
                        requestObject1.put("Mode",Mode)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1213....  "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
//                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
//                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonSmsContentTemplate("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonSmsContentTemplate")
                                if (jObject.getString("StatusCode") == "0") {


                                    SmsIntimationContent = jobjt.getString("SmsIntimationContent")
                                    SmsReminderContent = jobjt.getString("SmsReminderContent")

                                    sendMessageValidation(Sec_Mobile,Sec_Email,Sec_CustomerId)
                                    Log.e(TAG,"smsmsms21   "+SmsIntimationContent)
                                    Log.e(TAG,"smsmsms12   "+SmsReminderContent)

                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {
                                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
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
//                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
//                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
//                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
//                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
//                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
//                    mySnackbar.show()
                }
            }
            false -> {
//                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
//                mySnackbar.show()
            }
        }
    }

    private fun sendMessage(Mobile:String,Mailid:String,ID_Customer:String) {
        try {
            val builder = AlertDialog.Builder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.msg_popup, null)
            val llWhatsup  = layout.findViewById<LinearLayout>(R.id.llWhatsup)
            val llEmail  = layout.findViewById<LinearLayout>(R.id.llEmail)
            val llTextMsg  = layout.findViewById<LinearLayout>(R.id.llTextMsg)
            builder.setView(layout)
            val alertDialog = builder.create()
            llWhatsup.setOnClickListener(object : View.OnClickListener{
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    whtsuppopup(Mobile,ID_Customer)
                }})
            llEmail.setOnClickListener(object : View.OnClickListener{
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    if (Mailid.equals("")){

                        val mAlertDialog = AlertDialog.Builder(context)
                        mAlertDialog.setMessage("There is no EMail id saved against this surety")
                        mAlertDialog.setNegativeButton("cancel") {
                                dialogInterface: DialogInterface,
                                i: Int -> dialogInterface.dismiss() }
                        mAlertDialog.show()
                    }
                    else{
                        sendEmail(Mailid,ID_Customer)
                    }
                }})
            llTextMsg.setOnClickListener(object : View.OnClickListener{
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    sendMsg(Mobile,ID_Customer)
                }})
            alertDialog.show()
        }
        catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG,"Exception   17311   "+e.toString())
        }

    }

    private fun sendMessageValidation(Mobile: String, Mailid: String,ID_Customer: String) {

        chk_whats = "fasle"
        chk_email = "fasle"
        chk_text = "fasle"

        try {
            val builder = AlertDialog.Builder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.send_message, null)
            builder.setCancelable(false)

            val rbIntimation = layout.findViewById(R.id.rbIntimation) as RadioButton
            var txtMsg = layout.findViewById(R.id.txtMsg) as EditText
            val cb_whatsapp = layout.findViewById(R.id.cb_whatsapp) as CheckBox
            val cb_mail = layout.findViewById(R.id.cb_mail) as CheckBox
            val cb_message = layout.findViewById(R.id.cb_message) as CheckBox

            val ll_send = layout.findViewById(R.id.ll_send) as LinearLayout
            val ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout

            var Cust_name: String = ""

            subjectStr = "Intimation"
            txtMsg.isEnabled = false
            txtMsg.setText(SmsIntimationContent)

            Log.e("fsdsdsdsd","checkkvnjdf "+SmsIntimationContent)


            rbIntimation.setOnClickListener {
                subjectStr = "Intimation"
                txtMsg.isEnabled = false
                txtMsg.setText(SmsIntimationContent)

            }
            val rbReminder = layout.findViewById(R.id.rbReminder) as RadioButton
            rbReminder.setOnClickListener {
                subjectStr = "Reminder"
                txtMsg.isEnabled = false
                txtMsg.setText(SmsReminderContent)
            }
            val rbOthers = layout.findViewById(R.id.rbOthers) as RadioButton
            rbOthers.setOnClickListener {
                subjectStr = "Others"
                txtMsg.isEnabled = true
                txtMsg.setText("")
            }

            cb_whatsapp.setOnClickListener {
                if (cb_whatsapp.isChecked()) {
                    chk_whats = "true"
                } else {
                    chk_whats = "false"
                }

            }

            cb_mail.setOnClickListener {

                if (cb_mail.isChecked()) {
                    chk_email = "true"
                } else {
                    chk_email = "false"
                }

            }

            cb_message.setOnClickListener {

                if (cb_message.isChecked()) {
                    chk_text = "true"
                } else {
                    chk_text = "false"
                }

            }

            builder.setView(layout)
            val alertDialog = builder.create()


            ll_send.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(context, it)
                if (txtMsg.text.toString().trim().length <= 0) {
                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Enter Message to Send.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                            dialog.dismiss()


                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)

//                    sendData(3,ID_Customer ,"","",txtMsg.toString(),Mobile)

                } else if (!cb_whatsapp.isChecked() && !cb_mail.isChecked() && !cb_message.isChecked()) {

                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please select sending option")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                            dialog.dismiss()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)
                    Log.e(TAG, "NOT CHECKED")

                }
                else {
                    //  sendData(4,Mailid,subjectStr,Msg.text.toString(),"")
                    Log.e(TAG, "CHECKED")
                    val isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp")
                    if (isWhatsappInstalled) {
                        alertDialog.dismiss()
                        Log.e(
                            TAG,
                            "SEND MESSAGE   16691  " + Mobile + "  " + Mailid + "  " + subjectStr + "  " + txtMsg.text.toString() + "  " + chk_whats + "  " + chk_email + "  " + chk_text
                        )

                        sendData(
                            Mobile,
                            Mailid,
                            subjectStr,
                            txtMsg.text.toString(),
                            chk_whats,
                            chk_email,
                            chk_text,
                            ID_Customer
                        )

                    } else {

                        if (cb_whatsapp.isChecked()) {
                            val dialogBuilder = android.app.AlertDialog.Builder(
                                context,
                                R.style.MyDialogTheme
                            )
                            dialogBuilder.setMessage("WhatsApp not Installed")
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
                        } else {
                            alertDialog.dismiss()
                            Log.e(
                                TAG,
                                "SEND MESSAGE   16692  " + Mobile + "  " + Mailid + "  " + subjectStr + "  " + txtMsg.text.toString() + "  " + chk_whats + "  " + chk_email + "  " + chk_text
                            )
                            sendData (
                                Mobile,
                                Mailid,
                                subjectStr,
                                txtMsg.text.toString(),
                                chk_whats,
                                chk_email,
                                chk_text,
                                ID_Customer
                            )

                        }

                    }

                }
            }

            ll_cancel.setOnClickListener {
                alertDialog.dismiss()
            }

            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("errorr  ","checkkkkk  "+e)
        }

    }

    private fun whtsuppopup(Mobile:String,ID_Customer:String) {
        val dialog = Dialog(context)
        dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog .setCancelable(true)
        dialog .setContentView(R.layout.alert_layout)
        val send = dialog .findViewById(R.id.btn_send) as Button
        val etxtmsg = dialog .findViewById(R.id.txtMsg) as EditText

        send.setOnClickListener(View.OnClickListener {
            Config.Utils.hideSoftKeyBoard(context, it)
            var msg = etxtmsg.text.toString()
            openWhatsApp(msg,Mobile,ID_Customer)
            dialog.dismiss()
        })
        dialog.show()
    }

    private fun openWhatsApp(msg:String,Mobile:String,ID_Customer:String) {
        val pm = context.packageManager
        try {

            val isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp")
            if (isWhatsappInstalled) {

                var toNumber = Mobile
                toNumber = toNumber.replace("+", "").replace(" ", "")

//                sendData(5,ID_Customer,"","",msg,Mobile)

                val sendIntent = Intent("android.intent.action.MAIN")
                sendIntent.putExtra("jid", "$toNumber@s.whatsapp.net")
                sendIntent.putExtra(Intent.EXTRA_TEXT, msg)
                sendIntent.action = Intent.ACTION_SEND
                sendIntent.setPackage("com.whatsapp")
                sendIntent.type = "text/plain"
                context.startActivity(sendIntent)

            } else {
                val uri = Uri.parse("market://details?id=com.whatsapp")
                val goToMarket = Intent(Intent.ACTION_VIEW, uri)
                Toast.makeText(
                    context, "WhatsApp not Installed",
                    Toast.LENGTH_SHORT
                ).show()
                context.startActivity(goToMarket)
            }

        } catch (e: PackageManager.NameNotFoundException) {
            Toast.makeText(context, "WhatsApp not Installed", Toast.LENGTH_SHORT)
                .show()
            Log.e(TAG,"Exception   1732   "+e.toString())
        }
    }

    private fun whatsappInstalledOrNot(uri: String): Boolean {
        val pm = context.packageManager
        var app_installed = false
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES)
            app_installed = true
        } catch (e: PackageManager.NameNotFoundException) {
            app_installed = false
        }
        return app_installed
    }

    private fun sendMsg(Mobile: String,ID_Customer:String) {
        val dialog = Dialog(context)
        dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog .setCancelable(true)
        dialog .setContentView(R.layout.alert_layout1)
        val send = dialog .findViewById(R.id.btn_send) as Button
        val Msg = dialog .findViewById(R.id.txtMsg) as EditText
        send.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(context, it)
            if(Msg.text.toString().trim().length>0) {
//                sendData(3,ID_Customer ,"","",Msg.text.toString(),Mobile)
                dialog .dismiss()
            }
            else{
                val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                dialogBuilder.setMessage("Please Enter Message to Send.")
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
        dialog .show()
    }

    private fun sendEmail(Mailid:String,ID_Customer:String) {
        val dialog = Dialog(context)
        dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog .setCancelable(true)
        dialog .setContentView(R.layout.emailalert_layout)
        val send = dialog .findViewById(R.id.btn_send) as Button
        val Msg = dialog .findViewById(R.id.txtMsg) as EditText
        val rbIntimation = dialog .findViewById(R.id.rbIntimation) as RadioButton
        rbIntimation.setOnClickListener {
            subjectStr = "Intimation"
        }
        val rbReminder = dialog .findViewById(R.id.rbReminder) as RadioButton
        rbReminder.setOnClickListener {
            subjectStr = "Reminder"
        }
        val rbOthers = dialog .findViewById(R.id.rbOthers) as RadioButton
        rbOthers.setOnClickListener {
            subjectStr = "Others"
        }

        send.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(context, it)
            if(Msg.text.toString().trim().length<=0) {
                val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                dialogBuilder.setMessage("Please Enter Message to Send.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            }
            else  {
//                sendData(4,ID_Customer,Mailid,subjectStr,Msg.text.toString(),"")
                dialog .dismiss()
            }
        }
        dialog .show()
    }



    private fun sendData(mobile: String, mailid: String, subject: String, message: String, chkWhats: String, chkEmail: String, chkText: String,ID_Customer :String) {
        when(ConnectivityUtils.isConnected(context)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(context, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(context.resources.getDrawable(R.drawable.progress))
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
                        val TokenSP = context.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "0")
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Mailid",mailid)
                        requestObject1.put("Subject", subject)
                        requestObject1.put("CustomerMessage", message)
                        requestObject1.put("Mobile", mobile)
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("EnabledSMS", chkText)
                        requestObject1.put("EnabledEMAIL", chkEmail)
                        requestObject1.put("EnabledSMEDIA", chkWhats)

                        Log.e(TAG,"qqqqqqqqwwwwwwdxxsurety "+requestObject1)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(mainLayout,
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getCustomerSendMessage("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  1860   " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("CustomerSendMessage")
                                if (jObject.getString("StatusCode") == "0") {
                                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                if (chkWhats.equals("true")) {
                                                    val isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp")
                                                    if (isWhatsappInstalled) {
                                                        val sendIntent = Intent("android.intent.action.MAIN")
                                                        sendIntent.putExtra("", "$mobile@s.whatsapp.net")
                                                        sendIntent.putExtra(Intent.EXTRA_TEXT, message)
                                                        sendIntent.action = Intent.ACTION_SEND
                                                        sendIntent.setPackage("com.whatsapp")
                                                        sendIntent.type = "text/plain"
                                                        context.startActivity(sendIntent)
                                                    }
                                                }
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = android.app.AlertDialog.Builder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
//                                                dologoutchanges()
//                                                startActivity(Intent(this@LoanDetailsActivity, SplashActivity::class.java))

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        context,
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
                                progressDialog!!.dismiss()
//                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
//                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(mainLayout,
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(mainLayout,
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(mainLayout,
                    "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }




}
