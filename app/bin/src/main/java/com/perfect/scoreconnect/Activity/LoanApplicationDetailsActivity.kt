package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.SpeacialInstructionAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.CustomAlertDialog
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.PhoneCallStatesService
import kotlinx.android.synthetic.main.activity_loan_details.add_callremark
import kotlinx.android.synthetic.main.activity_loan_details.btn_due_info
import kotlinx.android.synthetic.main.activity_loan_details.btn_loan_info
import kotlinx.android.synthetic.main.activity_loan_details.call_lonee
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import kotlinx.android.synthetic.main.activity_loan_details.ln_info
import kotlinx.android.synthetic.main.activity_loan_details.more_info
import kotlinx.android.synthetic.main.activity_loan_details.overdue_info
import kotlinx.android.synthetic.main.activity_loan_details.personal_img
import kotlinx.android.synthetic.main.activity_loan_details.tvLoc
import kotlinx.android.synthetic.main.activity_loan_details.tvMsg
import kotlinx.android.synthetic.main.activity_loan_details.tvNotices
import kotlinx.android.synthetic.main.activity_loan_details.tvSurety
import kotlinx.android.synthetic.main.activity_loan_details.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_loan_details.tv_Email
import kotlinx.android.synthetic.main.activity_loan_details.tv_Period
import kotlinx.android.synthetic.main.activity_loan_details.tv_Post
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_type
import kotlinx.android.synthetic.main.activity_loan_details.tv_address
import kotlinx.android.synthetic.main.activity_loan_details.tv_branch
import kotlinx.android.synthetic.main.activity_loan_details.tv_due_date
import kotlinx.android.synthetic.main.activity_loan_details.tv_mob_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_name
import kotlinx.android.synthetic.main.activity_loan_details.tv_start_date
import kotlinx.android.synthetic.main.activity_loan_details.tvheading
import kotlinx.android.synthetic.main.activity_loan_details.tvtracker
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoanApplicationDetailsActivity : BaseActivity(), View.OnClickListener {
    private var tvtrackercount: TextView? = null

    lateinit var dbHelper: DBHandler
    private var progressDialog: ProgressDialog? = null
    var SubModule: String = ""
    var FK_Account: String = ""
    var ID_Customer: String = ""
    var mobileno: String = ""
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    var emailid: String = ""
    var lat = ""
    private val PERMISSION_REQUEST_CODE = 200
    var long = ""
    var subjectStr: String = "Intimation"
    lateinit var suretyJobjArrayList: JSONArray
    lateinit var actionSummaryJobjArrayList: JSONArray
    lateinit var personalJobjArrayList: JSONArray
    lateinit var CourtActionJobjArrayList: JSONArray
    lateinit var SpcialInstructionDetails: JSONArray
    var accno: String = ""
    var customername: String = ""
    var AppliedDate: String = ""
    var AppliedAmount: String = ""
    var LoanPurpose: String = ""
    var LoanType: String = ""
    var BranchName: String = ""
    var CusNumber: String = ""
    var ShaNumber: String = ""
    private var isSpecialFirst: Int = 0

    var Custname: String = ""
    var address: String = ""
    var cusAddress1: String = ""
    var Place: String = ""
    var Post: String = ""
    var District: String = ""
    var CusMobile: String = ""
    var Email: String = ""

    @SuppressLint("ResourceAsColor")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_loan_application_details)
        checkLocationPermission()
        SubModule = intent.getStringExtra("SubModule")!!
        FK_Account = intent.getStringExtra("FK_Account")!!
        ID_Customer = intent.getStringExtra("ID_Customer")!!
        Log.v("sfsdfsddd", "ID_Customer1 " + ID_Customer)!!
        accno = intent.getStringExtra("AccountNo")!!
        customername = intent.getStringExtra("Custname")!!
        AppliedDate = intent.getStringExtra("AppliedDate")!!
        AppliedAmount = intent.getStringExtra("AppliedAmount")!!
        LoanPurpose = intent.getStringExtra("LoanPurpose")!!
        LoanType = intent.getStringExtra("LoanType")!!
        BranchName = intent.getStringExtra("BranchName")!!


        val i = Intent(this@LoanApplicationDetailsActivity, PhoneCallStatesService::class.java)
        i.putExtra("SubModule", SubModule)
        i.putExtra("FK_Account", FK_Account)
        i.putExtra("AccountNo", accno)
        i.putExtra("Custname", customername)
        i.putExtra("ID_Customer", ID_Customer)
        i.putExtra("type", "loanee")
        startService(i)

        setRegViews()

        getPersonalDetail()

        gettrackerListcount()
        tv_acc_type.text = accno
        tv_acc_no.text = "₹  " + AppliedAmount
        tv_start_date.text = AppliedDate
        tv_due_date.text = LoanType
        tv_Period.text = LoanPurpose
        tv_branch.text = BranchName
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        call_lonee.setOnClickListener(this)
        more_info.setOnClickListener(this)
        add_callremark.setOnClickListener(this)
        btn_loan_info.setOnClickListener(this)
        btn_due_info.setOnClickListener(this)
        tvSurety.setOnClickListener(this)
        tvMsg.setOnClickListener(this)
        tvLoc.setOnClickListener(this)
        tvNotices.setOnClickListener(this)
        tvtracker.setOnClickListener(this)

        tvtrackercount = findViewById(R.id.tvtrackercount)

    }

    private fun checkLocationPermission(): Boolean {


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
                        startActivity(
                            Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:com.perfect.scoreconnect")
                            )
                        );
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

    @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.tvtracker -> {
                /*   val i = Intent(this, LoanHistoryTrackingActivity::class.java)
                   i.putExtra("SubModule",SubModule)
                   i.putExtra("AccountNo",accno)
                   startActivity(i)*/
                val i = Intent(this, LoanHistoryTrackingActivity::class.java)
                i.putExtra("SubModule", SubModule)
                i.putExtra("ID_Customer", ID_Customer)
                i.putExtra("AccountNo", accno)
                i.putExtra("Custname", Custname)
                i.putExtra("address", address)
                i.putExtra("cusAddress1", cusAddress1)
                i.putExtra("Place", Place)
                i.putExtra("Post", Post)
                i.putExtra("District", District)
                i.putExtra("CusMobile", CusMobile)
                i.putExtra("Email", Email)
                i.putExtra("CusNumber", CusNumber)
                i.putExtra("ShaNumber", ShaNumber)
                startActivity(i)
            }

            R.id.tvSurety -> {

                var JobjArrayList: JSONArray
                JobjArrayList = personalJobjArrayList;
                //  Log.e(TAG,"JobjArrayList    342    "+JobjArrayList)

                val jsonObject: JSONObject = JobjArrayList.getJSONObject(0)
                val CusImage = jsonObject.get("CusImage")
                jsonObject.put("CusImage", "")

                val i = Intent(this, LoanDetailsSuretyActivity::class.java)
                i.putExtra("suretyJobjArrayList", suretyJobjArrayList.toString())
                // i.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                i.putExtra("personalJobjArrayList", JobjArrayList.toString())
                i.putExtra("Callsummarydetails", actionSummaryJobjArrayList.toString())
                i.putExtra("SubModule", SubModule)
                i.putExtra("FK_Account", FK_Account)
                i.putExtra("AccountNo", accno)
                i.putExtra("Custname", customername)
                i.putExtra("Custid", ID_Customer)
                i.putExtra("ShaNumber", "")
                startActivity(i)
            }

            R.id.tvNotices -> {
                Log.v("sfsdfsddd", "ID_Customer " + ID_Customer)
                val i = Intent(this, SitevisitRemarkActivity::class.java)
                i.putExtra("SubModule", SubModule)
                i.putExtra("FK_Account", FK_Account)
                i.putExtra("AccountNo", accno)
                i.putExtra("Custname", customername)
                i.putExtra("ID_Customer", ID_Customer)
                i.putExtra("ReqTypeMode", "2")
                startActivity(i)
            }

            R.id.tvMsg -> {
                var toNumber = tv_mob_no.text.toString()
                toNumber = toNumber.replace("Mobile No : ", "")
                var toEmail = tv_Email.text.toString()
                toEmail = toEmail.replace("Email Id : ", "")
                sendMessage(toNumber, toEmail)
            }

            R.id.btn_loan_info -> {
                btn_loan_info.setBackgroundResource(R.color.colorWhite)
                btn_due_info.setBackgroundResource(0)

                btn_loan_info.setTextColor(resources.getColor(R.color.black))
                btn_due_info.setTextColor(resources.getColor(R.color.colorWhite))

                ln_info.visibility = View.VISIBLE
                overdue_info.visibility = View.GONE
            }

            R.id.btn_due_info -> {

                btn_loan_info.setTextColor(resources.getColor(R.color.colorWhite))
                btn_due_info.setTextColor(resources.getColor(R.color.black))

                btn_loan_info.setBackgroundResource(0)
                btn_due_info.setBackgroundResource(R.color.colorWhite)

                ln_info.visibility = View.GONE
                overdue_info.visibility = View.VISIBLE
            }

            R.id.call_lonee -> {
                if (mobileno.isEmpty()) {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                        this@LoanApplicationDetailsActivity,
                        R.style.MyDialogTheme
                    )
                    dialogBuilder.setMessage("No Mobile number registered in this account.")
                        .setCancelable(false)
                        .setPositiveButton(
                            "OK",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.BLUE)
                } else {
                    if (ContextCompat.checkSelfPermission(
                            this@LoanApplicationDetailsActivity,
                            Manifest.permission.CALL_PHONE
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(
                                this@LoanApplicationDetailsActivity,
                                Manifest.permission.CALL_PHONE
                            )
                        ) {
                        } else {
                            // No explanation needed, we can request the permission.
                            ActivityCompat.requestPermissions(
                                this@LoanApplicationDetailsActivity,
                                arrayOf(Manifest.permission.CALL_PHONE), 1
                            )
                        }
                    } else {
                        if (ContextCompat.checkSelfPermission(
                                this@LoanApplicationDetailsActivity,
                                Manifest.permission.READ_CALL_LOG
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(
                                    this@LoanApplicationDetailsActivity,
                                    Manifest.permission.READ_CALL_LOG
                                )
                            ) {
                            } else {
                                // No explanation needed, we can request the permission.
                                ActivityCompat.requestPermissions(
                                    this@LoanApplicationDetailsActivity,
                                    arrayOf(Manifest.permission.READ_CALL_LOG), 1
                                )
                            }
                        } else {
                            val recCall = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF23,
                                0
                            )
                            val CallRec = recCall.edit()
                            CallRec.putString("SCall", "ScCall")

//                            CallRec.putString("Record", "Yes")
                            CallRec.commit()
                            Log.v("dfdsfddd", "callrec")
                            intent =
                                Intent(Intent.ACTION_CALL, Uri.parse("tel:" + "+91" + mobileno))
                            startActivity(intent)
                        }
                    }
                }


                /* if(mobileno.isEmpty()){
                     val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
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

                     val ALL_PERMISSIONS = 101

                     val permissions = arrayOf(
                         Manifest.permission.CALL_PHONE,
                         Manifest.permission.READ_CALL_LOG,
                         Manifest.permission.RECORD_AUDIO
                     )
                     if( ContextCompat.checkSelfPermission(
                             this@LoanDetailsActivity,
                             Manifest.permission.CALL_PHONE
                         )+ContextCompat.checkSelfPermission(
                             this@LoanDetailsActivity,
                             Manifest.permission.RECORD_AUDIO)
                         +ContextCompat.checkSelfPermission(
                             this@LoanDetailsActivity,
                             Manifest.permission.READ_CALL_LOG
                         ) != PackageManager.PERMISSION_GRANTED){
                         ActivityCompat.requestPermissions(this, permissions, ALL_PERMISSIONS)
                     }else{
                         intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:" + "+91" + mobileno))
                         startActivity(intent)

                     }

                 }*/


            }

            R.id.tvMsg -> {
                CustomAlertDialog.showOpenDialog(this)
            }

            R.id.more_info -> {
                var memberno = ""
                try {
                    val list2 = personalJobjArrayList as JSONArray
                    val jsonObject: JSONObject = list2.getJSONObject(0)
                    memberno = jsonObject.get("ShaNumber").toString()

                } catch (e: Exception) {
                    Log.v("dsfdsfdsfd", "exp " + e);
                }
                val intent = Intent(this, LoanActionSummaryActivity::class.java)
                intent.putExtra("Callsummarydetails", actionSummaryJobjArrayList.toString())
//                intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                intent.putExtra("ShaNumber", memberno)
                intent.putExtra("AccountNo", accno)
                intent.putExtra("fk_account", ID_Customer)
                intent.putExtra("Custname", customername)
                startActivity(intent)
            }

            R.id.add_callremark -> {

                when (ConnectivityUtils.isConnected(this)) {
                    false -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                            this@LoanApplicationDetailsActivity,
                            R.style.MyDialogTheme
                        )
                        dialogBuilder.setMessage("No Internet Connection!! Go to offline mode for Further Purpose.")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    val fromSP = applicationContext.getSharedPreferences(
                                        Config.SHARED_PREF14,
                                        0
                                    )
                                    val fromEditer = fromSP.edit()
                                    fromEditer.putString("From", "MPIN")
                                    fromEditer.commit()
                                    intent =
                                        Intent(applicationContext, OfflineModeActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                })
                            .setNegativeButton(
                                "cancel",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                        val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                        nbutton.setTextColor(Color.BLUE)

                    }

                    true -> {
                        Log.v("sfsfsdfdsfsd", "ID_Customer " + ID_Customer)
                        val intent = Intent(this, AddRemarkActivity::class.java)
                        intent.putExtra("SubModule", SubModule)
                        intent.putExtra("FK_Account", FK_Account)
                        intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                        intent.putExtra("Request", true)
                        intent.putExtra("AccountNo", accno)
                        intent.putExtra("Custname", customername)
                        intent.putExtra("ID_Customer", ID_Customer)
                        intent.putExtra("CallType", "2")
                        intent.putExtra("ReqTypeMode", "2")
                        startActivity(intent)
                    }
                }

            }

            /*  {
                  val intent = Intent(this, AddRemarkActivity::class.java)
                  intent.putExtra("SubModule",SubModule)
                  intent.putExtra("FK_Account",FK_Account)
                  intent.putExtra("Request",true)
                  intent.putExtra("AccountNo",accno)
                  intent.putExtra("Custname",customername)
                  startActivity(intent)
              }*/
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }

            R.id.imback -> {
                onBackPressed()
            }

            R.id.tvLoc -> {
                /*   val intent = Intent(this, MapsActivity::class.java)
                   intent.putExtra("lat",lat)
                   intent.putExtra("long",long)
                   startActivity(intent)*/



                try {
                    val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
                    val inflater1 =
                        getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                    val layout = inflater1.inflate(R.layout.loc_popup, null)
                    val llWhatsup = layout.findViewById<LinearLayout>(R.id.llWhatsup)
                    val llEmail = layout.findViewById<LinearLayout>(R.id.llEmail)
                    val llTextMsg = layout.findViewById<LinearLayout>(R.id.llTextMsg)
                    builder.setView(layout)
                    val alertDialog = builder.create()
                    llWhatsup.setOnClickListener(object : View.OnClickListener {
                        override fun onClick(v: View?) {
                            alertDialog.dismiss()
                            imageIntent("1")
                        }
                    })
                    llEmail.setOnClickListener(object : View.OnClickListener {
                        override fun onClick(v: View?) {
                            alertDialog.dismiss()
                            imageIntent("2")

                        }
                    })
                    llTextMsg.setOnClickListener(object : View.OnClickListener {
                        override fun onClick(v: View?) {
                            alertDialog.dismiss()
                            locIntent()
                        }
                    })
                    alertDialog.show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun locIntent() {

        val intent = Intent(this, MapsActivity::class.java)
        intent.putExtra("lat", lat)
        intent.putExtra("long", long)
        intent.putExtra("reqmode", "")
        startActivity(intent)
    }

    private fun imageIntent(reqmode: String) {

        val intent = Intent(this, LandmarkImageActivity::class.java)
        intent.putExtra("ReqMode", reqmode)
        intent.putExtra("selectedID", "0")
        intent.putExtra("Submode", "")
        intent.putExtra("ID_Customer", ID_Customer)
        intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
        startActivity(intent)
    }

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
                progressDialog =
                    ProgressDialog(this@LoanApplicationDetailsActivity, R.style.Progress)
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
                    var token1: String = ""
                    try {
                        val todayDate = Calendar.getInstance().getTime()
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =
                            getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sharedPref.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("ReqTypeMode", "2")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e("TAG", "requestObject1  57331 " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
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
                                Log.e("TAG", "response  57332  " + response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                    tvheading.visibility = View.VISIBLE
                                    val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                    tvheading.text =
                                        "* Data showing as on " + dateFormat.format(Date())

                                    personalJobjArrayList =
                                        jobjt.getJSONArray("personalDetailsList")

                                    lat = personalJobjArrayList.getJSONObject(0)
                                        .getString("LocationLatitude")
                                    long = personalJobjArrayList.getJSONObject(0)
                                        .getString("LocationLongitude")

                                    /*   if(!lat.equals("") && !long.equals(""))
                                       {
                                           tvLoc.visibility = View.VISIBLE
                                       }else{
                                           tvLoc.visibility = View.GONE
                                       }*/

                                    Custname =
                                        personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    CusNumber = personalJobjArrayList.getJSONObject(0)
                                        .getString("CusNumber")
                                    address = personalJobjArrayList.getJSONObject(0)
                                        .getString("ParentName")
                                    cusAddress1 = personalJobjArrayList.getJSONObject(0)
                                        .getString("CusAddress1")
                                    Place =
                                        personalJobjArrayList.getJSONObject(0).getString("Place")
                                    Post = personalJobjArrayList.getJSONObject(0).getString("Post")
                                    District =
                                        personalJobjArrayList.getJSONObject(0).getString("District")
                                    CusMobile = personalJobjArrayList.getJSONObject(0)
                                        .getString("CusMobile")
                                    Email =
                                        personalJobjArrayList.getJSONObject(0).getString("Email")

                                    tv_name.text =
                                        personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    tv_address.text = personalJobjArrayList.getJSONObject(0)
                                        .getString("ParentName")
                                    tv_CusAddress1.text = personalJobjArrayList.getJSONObject(0)
                                        .getString("CusAddress1") + ", " +
                                            personalJobjArrayList.getJSONObject(0)
                                                .getString("Place")
                                    tv_Post.text = personalJobjArrayList.getJSONObject(0)
                                        .getString("Post") + ", " +
                                            personalJobjArrayList.getJSONObject(0)
                                                .getString("District")
                                    if (!personalJobjArrayList.getJSONObject(0)
                                            .getString("CusMobile").isEmpty()
                                    ) {
                                        tv_mob_no.text =
                                            "Mobile No : " + personalJobjArrayList.getJSONObject(
                                                0
                                            ).getString("CusMobile")
                                        mobileno = personalJobjArrayList.getJSONObject(0)
                                            .getString("CusMobile")
                                    }
                                    if (!personalJobjArrayList.getJSONObject(0).getString("Email")
                                            .isEmpty()
                                    ) {
                                        tv_Email.text =
                                            "Email Id : " + personalJobjArrayList.getJSONObject(0)
                                                .getString("Email")
                                        emailid = personalJobjArrayList.getJSONObject(0)
                                            .getString("Email")
                                    }

                                    val CusImage =
                                        personalJobjArrayList.getJSONObject(0).getString("CusImage")
                                    if (!CusImage!!.isEmpty()) {
                                        try {
                                            val decodedString =
                                                Base64.decode(CusImage, Base64.DEFAULT)
                                            ByteArrayToBitmap(decodedString)
                                            val decodedByte = BitmapFactory.decodeByteArray(
                                                decodedString,
                                                0,
                                                decodedString.size
                                            )
                                            val stream = ByteArrayOutputStream()
                                            decodedByte.compress(
                                                Bitmap.CompressFormat.PNG,
                                                100,
                                                stream
                                            )
                                            Glide.with(this@LoanApplicationDetailsActivity)
                                                .load(stream.toByteArray())
                                                .placeholder(R.drawable.person)
                                                .error(R.drawable.person).into(personal_img)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                    suretyJobjArrayList = jobjt.getJSONArray("securityDetailsList")
                                    actionSummaryJobjArrayList =
                                        jobjt.getJSONArray("CallSummaryDetailsinfo")
                                    CourtActionJobjArrayList =
                                        jobjt.getJSONArray("CourtActionDetails")

                                    val loanDueJobjArrayList = jobjt.getJSONArray("LoanDetailsList")
                                    var isSpclinstruction = loanDueJobjArrayList.getJSONObject(0)
                                        .getBoolean("Spclinstruction")

//
                                    SpcialInstructionDetails = jobjt.getJSONArray("SpcialInstructionDetails")
                                    Log.v("dsfdsfdd","SpcialInstructionDetails size "+SpcialInstructionDetails.length())
                                    if (isSpecialFirst == 0) {
                                        isSpecialFirst = 1
                                        if (SpcialInstructionDetails.length() > 0) {
                                            alertSpeacialInstruction(SpcialInstructionDetails)
                                        }
                                    }

                                    /* if(SubModule.equals("ODGD")){
                                         tvSanction.setText("Sala Amount")
                                         tvbalance.setText("Installment Amount")
                                         tvIntrest.setText("Fine")
                                         tvdueamt.setText("Bonus Amount")
                                         tvPenal.setText("Forfeit")
                                         llIntPeriod.visibility=View.GONE
                                         llROI.visibility=View.GONE
                                     }else{
                                         tvSanction.setText("Sanction Amount")
                                         tvbalance.setText("Principal Balance")
                                         tvIntrest.setText("Interest")
                                         tvdueamt.setText("Principal Due")
                                         tvPenal.setText("Penal Interest")
                                         llIntPeriod.visibility=View.VISIBLE
                                         llROI.visibility=View.VISIBLE
                                     }*/

                                    tv_branch.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString("BraName")
                                    //  tv_acc_type.text = loanDueJobjArrayList.getJSONObject(0).getString("TypeName")
                                    //  tv_acc_no.text = loanDueJobjArrayList.getJSONObject(0).getString("AccountNo")
                                    //   tv_start_date.text = loanDueJobjArrayList.getJSONObject(0).getString("StartDate")
                                    //  tv_due_date.text = loanDueJobjArrayList.getJSONObject(0).getString("DueDate")
                                    //  tv_Period.text = ""+loanDueJobjArrayList.getJSONObject(0).getInt("Period")
                                    //   tv_sanc_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("SanctionAmount")
                                    // tv_paid_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("PaidAmount")
                                    //tv_insta_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("InstallmentAmount")
                                    //tv_insta_period.text = ""+loanDueJobjArrayList.getJSONObject(0).getInt("InstallmentPeriod")
                                    //tv_loan_roi.text = loanDueJobjArrayList.getJSONObject(0).getString("LoanRoi") + " %"
                                    //tv_lasttransdate.text = loanDueJobjArrayList.getJSONObject(0).getString("LastTransactionDate")
                                    //tv_lasttransamt.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("LastTransactionAmount")


                                    //  tv_balance_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("Balance")
                                    //tv_due_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("DueAmount")
                                    //tv_pending_instalment.text = ""+loanDueJobjArrayList.getJSONObject(0).getInt("PendingInstalments")
//                                    tv_intrest.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("Interest")
//                                    tv_penal_intrest.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("PenalInterest")
//                                    tv_total_expa.text ="₹ "+ loanDueJobjArrayList.getJSONObject(0).getString("TotalExp")
//                                    tv_tax_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("TaxAmount")
//                                    tv_total_due.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("TotalDue")


                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanApplicationDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@LoanApplicationDetailsActivity)
                                                startActivity(
                                                    Intent(
                                                        this@LoanApplicationDetailsActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanApplicationDetailsActivity,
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
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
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

    @SuppressLint("MissingInflatedId")
    private fun alertSpeacialInstruction(jsonArray: JSONArray) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 =
                getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.speacial_inst_popup, null)
            val txt_close = layout.findViewById<ImageView>(R.id.txt_close)
            val txt_head = layout.findViewById<TextView>(R.id.txt_head)
            val recycler = layout.findViewById<RecyclerView>(R.id.recycler)

            var adapter = SpeacialInstructionAdapter(this@LoanApplicationDetailsActivity, jsonArray)
            recycler!!.setHasFixedSize(true)
            recycler!!.setLayoutManager(LinearLayoutManager(this@LoanApplicationDetailsActivity))
            recycler!!.setAdapter(adapter);

            builder.setView(layout)
//            txt_body.setText(message)
            val alertDialog = builder.create()
            txt_close.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                }
            })
            alertDialog.window!!.setBackgroundDrawableResource(android.R.drawable.screen_background_light_transparent)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun dologoutchanges() {


        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5, 0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7, 0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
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
        CertificateException::class, KeyStoreException::class, IOException::class,
        NoSuchAlgorithmException::class, KeyManagementException::class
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


    private fun sendMessage(Mobile: String, Mailid: String) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.msg_popup, null)
            val llWhatsup = layout.findViewById<LinearLayout>(R.id.llWhatsup)
            val llEmail = layout.findViewById<LinearLayout>(R.id.llEmail)
            val llTextMsg = layout.findViewById<LinearLayout>(R.id.llTextMsg)
            builder.setView(layout)
            val alertDialog = builder.create()
            llWhatsup.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    whtsuppopup(Mobile)
                }
            })
            llEmail.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    if (Mailid.equals("")) {

                        val mAlertDialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanApplicationDetailsActivity)
                        mAlertDialog.setMessage("There is no EMail id saved against this surety")
                        mAlertDialog.setNegativeButton("cancel") { dialogInterface: DialogInterface,
                                                                   i: Int ->
                            dialogInterface.dismiss()
                        }
                        mAlertDialog.show()
                    } else {
                        sendEmail(Mailid)
                    }
                }
            })
            llTextMsg.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    sendMsg(Mobile)
                }
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun whtsuppopup(Mobile: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.alert_layout)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val etxtmsg = dialog.findViewById(R.id.txtMsg) as EditText

        send.setOnClickListener(View.OnClickListener {
            Config.Utils.hideSoftKeyBoard(this@LoanApplicationDetailsActivity, it)
            var msg = etxtmsg.text.toString()
            openWhatsApp(msg, Mobile)
            dialog.dismiss()
        })
        dialog.show()
    }

    private fun openWhatsApp(msg: String, Mobile: String) {
        val pm = packageManager
        try {

            val isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp")
            if (isWhatsappInstalled) {

                var toNumber = Mobile
                toNumber = toNumber.replace("+", "").replace(" ", "")

                sendData(5, "", "", msg, Mobile)

                val sendIntent = Intent("android.intent.action.MAIN")
                sendIntent.putExtra("jid", "$toNumber@s.whatsapp.net")
                sendIntent.putExtra(Intent.EXTRA_TEXT, msg)
                sendIntent.action = Intent.ACTION_SEND
                sendIntent.setPackage("com.whatsapp")
                sendIntent.type = "text/plain"
                startActivity(sendIntent)

            } else {
                val uri = Uri.parse("market://details?id=com.whatsapp")
                val goToMarket = Intent(Intent.ACTION_VIEW, uri)
                Toast.makeText(
                    this, "WhatsApp not Installed",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(goToMarket)
            }

        } catch (e: PackageManager.NameNotFoundException) {
            Toast.makeText(this, "WhatsApp not Installed", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun whatsappInstalledOrNot(uri: String): Boolean {
        val pm = packageManager
        var app_installed = false
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES)
            app_installed = true
        } catch (e: PackageManager.NameNotFoundException) {
            app_installed = false
        }
        return app_installed
    }

    private fun sendMsg(Mobile: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.alert_layout1)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val Msg = dialog.findViewById(R.id.txtMsg) as EditText
        send.setOnClickListener {
            if (Msg.text.toString().trim().length > 0) {

                Config.Utils.hideSoftKeyBoard(this@LoanApplicationDetailsActivity, it)
                sendData(3, "", "", Msg.text.toString(), Mobile)

                dialog.dismiss()
            } else {
                Config.Utils.hideSoftKeyBoard(this@LoanApplicationDetailsActivity, it)
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                    this@LoanApplicationDetailsActivity,
                    R.style.MyDialogTheme
                )
                dialogBuilder.setMessage("Please Enter Message to Send.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            }
        }
        dialog.show()
    }

    private fun sendEmail(Mailid: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.emailalert_layout)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val Msg = dialog.findViewById(R.id.txtMsg) as EditText
        val rbIntimation = dialog.findViewById(R.id.rbIntimation) as RadioButton
        rbIntimation.setOnClickListener {
            subjectStr = "Intimation"
        }
        val rbReminder = dialog.findViewById(R.id.rbReminder) as RadioButton
        rbReminder.setOnClickListener {
            subjectStr = "Reminder"
        }
        val rbOthers = dialog.findViewById(R.id.rbOthers) as RadioButton
        rbOthers.setOnClickListener {
            subjectStr = "Others"
        }

        send.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@LoanApplicationDetailsActivity, it)
            if (Msg.text.toString().trim().length <= 0) {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                    this@LoanApplicationDetailsActivity,
                    R.style.MyDialogTheme
                )
                dialogBuilder.setMessage("Please Enter Message to Send.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            } else {
                sendData(4, Mailid, subjectStr, Msg.text.toString(), "")

                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun sendData(
        Reqmode: Int,
        Mailid: String,
        messagesubdata: String,
        messagedata: String,
        Mobile: String
    ) {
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
                progressDialog =
                    ProgressDialog(this@LoanApplicationDetailsActivity, R.style.Progress)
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
                        var sp1 = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", Reqmode)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Mailid", Mailid)
                        requestObject1.put("Subject", messagesubdata)
                        requestObject1.put("CustomerMessage", messagedata)
                        requestObject1.put("Mobile", Mobile)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sp1.getString("FK_OdMonUsers", null)!!.toInt()
                        )
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getCustomerSendMessage("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (Reqmode != 5) {
                                    val jobjt = jObject.getJSONObject("CustomerSendMessage")
                                    if (jObject.getString("StatusCode") == "0") {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanApplicationDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("Message"))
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
                                    if (jObject.getString("StatusCode") == "1") {
                                        progressDialog!!.dismiss()

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanApplicationDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                    Config.dologoutchanges(this@LoanApplicationDetailsActivity)
                                                    startActivity(
                                                        Intent(
                                                            this@LoanApplicationDetailsActivity,
                                                            SplashActivity::class.java
                                                        )
                                                    )

                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    } else {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanApplicationDetailsActivity,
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
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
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

    private fun gettrackerListcount() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                try {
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
                        val FK_OdMonUsers =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1= Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers",
                            FK_OdMonUsers.getString("FK_OdMonUsers", null)
                        )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("DirectLiability", "1")
                        requestObject1.put("Active", "0")
                        requestObject1.put("LoanNumber", accno)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("BankKey",  commonCode)

                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.i("HistResp", requestObject1.toString());

                    } catch (e: Exception) {

                        // progressDialog!!.dismiss()
                        e.printStackTrace()
                        /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                  " Some technical issues.", Snackbar.LENGTH_SHORT
                          )
                          mySnackbar.show()*/
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getLoanHistoryDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //    progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")
                                    val count = "" + jarray.length()
                                    tvtrackercount!!.setText("" + jarray.length())

                                } else {
                                    tvtrackercount!!.setText("0")

                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()
                                tvtrackercount!!.setText("0")
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            tvtrackercount!!.setText("0")

                        }
                    })

                } catch (e: Exception) {
                    tvtrackercount!!.setText("0")
                    e.printStackTrace()

                }
            }

            false -> {

            }
        }

    }

    override fun onRestart() {
//        super.onRestart()
//        Log.e("TAG", "LoanApplicationDetailsActivity onRestart   13021")
//        val recCall = this!!.getSharedPreferences(Config.SHARED_PREF24, 0)
//        val mode = recCall.getString("callInfod", "")
//        Log.e("TAG", "LoanApplicationDetailsActivity onRestart   13022    "+mode)
//        if (mode.equals("0")) {
//            finish()
//            onBackPressed()
//        }

        super.onRestart();
        finish();
        startActivity(getIntent());
    }
}