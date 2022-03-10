package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.database.Cursor
import android.graphics.Color
import android.graphics.Typeface
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.CallLog
import android.support.design.widget.Snackbar
import android.support.v7.app.AppCompatActivity
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.*
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.AgentNoteListAdapter
import com.perfect.scoreconnect.Adapter.CustomerNoteListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AgentNoteModel
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.actionsummaryreport_list.*
import kotlinx.android.synthetic.main.activity_add_remark.*
import kotlinx.android.synthetic.main.activity_add_remark.btnSubmit
import kotlinx.android.synthetic.main.fragment_action_report.*
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.lang.Long
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import javax.net.ssl.*


class AddRemarkActivity : AppCompatActivity() , View.OnClickListener  {

    val TAG: String="AddRemarkActivity"
    lateinit var dbHelper : DBHandler
    private var strCallStatus:String?=""
    private var strRisktype:String?=""

    private var transDate: String? = null
    private var nxtDate: String? = null
    private var tvcustname:TextView?=null
    private var tvaccno:TextView?=null
    private var tvmemberno:TextView?=null

    var Accno : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    var dateValue: Date? = null
    var shortTimeStr:String?=""
    var datevalue:String?=""
    var callDuration:String?=""
    var siteVisit:String?="0"
    var cNotice:Int?=0
    var ack:String?="0"
    var SubModule : String = ""
    var FK_Account : String = ""
    var ReqTypeMode : String = ""
    var CallType : String = ""
    var dircode:Int?=null
    var AudioFile:String =""
    var dateFormatGmt:SimpleDateFormat?=null
    var request: Boolean? = null
    private var progressDialog: ProgressDialog? = null
    private var transTime: String? = null
    private var result:Boolean? = null
    var jsnarray  = JSONArray()

    var SaveNote : String = "false"
    var RemarksType : String = "2"
    var RemarksMode : String = "1"

    lateinit var AgentNoteArrayList : JSONArray
    lateinit var CustomerNoteArrayList : JSONArray



    private var textlength = 0
    private var etxtsearch:EditText? =null
    private var list_view: ListView?=null

    private var array_sort =ArrayList<AgentNoteModel>()
    private var agentNote_ArrayList = ArrayList<AgentNoteModel>()
    private var sadapter: AgentNoteListAdapter? = null

    private var arraysort =ArrayList<CustomerNoteModel>()
    private var customerNote_ArrayList = ArrayList<CustomerNoteModel>()
    private var adapter: CustomerNoteListAdapter? = null

    private var switchlang: Switch?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark)

        switchlang = findViewById<View>(R.id.switchlang) as Switch
        switchlang!!.setOnCheckedChangeListener { v, isChecked ->
            if (isChecked) {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "1"
                RemarksMode = "1"
                tv_custnote.isEnabled = true
                tv_agentnote.setText("")
                tv_custnote.setText("")
                til_agentnote.hint = "ഏജൻറ് നോട്ട് * "
                til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_agentnote.setTypeface(face)
                tv_custnote.setTypeface(face)
            } else {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "2"
                tv_agentnote.setText("")
                tv_custnote.setText("")
                RemarksMode = "1"
                tv_custnote.isEnabled = true
                til_agentnote.hint = "Agent Note * "
                til_custnote.hint = "Customer Note "
                val face = Typeface.createFromAsset(assets, "english.ttf")
                tv_agentnote.setTypeface(face)
                tv_custnote.setTypeface(face)
                val mystring = resources.getString(R.string.digitsEnglish)
                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

            }
        }


        Accno       = intent.getStringExtra("AccountNo")
        Custname    = intent.getStringExtra("Custname")
        val listString1 = intent.getStringExtra("personalJobjArrayList")

        val list2 = JSONArray(listString1)

        val jsonObject: JSONObject = list2.getJSONObject(0)
        val memberno= jsonObject.get("ShaNumber")

        MemberNo = memberno.toString()
        /* AudioFile   = intent.getStringExtra("audiofile")*/
        if(intent.getStringExtra("audiofile")!=null){
            AudioFile   = intent.getStringExtra("audiofile")
        }else{
            AudioFile = "";
        }

        tvcustname  = findViewById(R.id.tvcustname)
        tvaccno     = findViewById(R.id.tvaccno)
        tvmemberno     = findViewById(R.id.tvmemberno)

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+Accno
     //

           tvmemberno!!.text = "[ "+MemberNo+" ]"

        SubModule   = intent.getStringExtra("SubModule")
        FK_Account  = intent.getStringExtra("FK_Account")
        request     = intent.getBooleanExtra("Request", false)
        ReqTypeMode     = intent.getStringExtra("ReqTypeMode")
        CallType     = intent.getStringExtra("CallType")
        // getCallHystory()
      //  cBoxeng.isChecked = true

//        til_agentnote.hint = "Agent Note *"
//        til_custnote.hint = "Customer Note"
//        tv_agentnote.keyListener = DigitsKeyListener.getInstance(resources.getString(R.string.digitsEnglish))
     //   tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

//        tv_custnote.keyListener = DigitsKeyListener.getInstance(resources.getString(R.string.digitsEnglish))
      //  tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

        setcallInfoPref()

        if(request==true){

            tv_date.text!!.clear()
            tv_time.text!!.clear()
            //  tv_CallDuration.text!!.clear()
            tv_callStatus.text!!.clear()
            tv_CallDuration.setText("0")
            tv_date.setOnClickListener(this)
            tv_time.setOnClickListener(this)
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val currentDate = sdf.format(Date())
            tv_date.setText(currentDate)
            val sdf1 = SimpleDateFormat("hh:mm a")
            val currentTime = sdf1.format(Date())
            tv_time.setText(currentTime)


        }else if(request==false){
            tv_CallDuration.keyListener=null
            getCallHystory()
        }
        setRegViews()
        //getVoiceNOte(readBytesFromFile(AudioFile))

        tv_agentnote.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
                if (cBoxAbove.isChecked) {
                    tv_custnote.text = tv_agentnote.text
                }
                // cBoxAbove.isChecked = false
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
            }
        })

      //  getAgentNoteHistory()
//
//        tv_custnote.addTextChangedListener(object : TextWatcher {
//
//            override fun afterTextChanged(s: Editable) {}
//
//            override fun beforeTextChanged(s: CharSequence, start: Int,
//                                           count: Int, after: Int) {
//                cBoxAbove.isChecked = false
//            }
//
//            override fun onTextChanged(s: CharSequence, start: Int,
//                                       before: Int, count: Int) {
//            }
//        })
    }


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.tv_callStatus -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                getCallStatus()
            }
            R.id.tv_agentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getAgentNote()
            }
            R.id.tv_custnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getCustomerNote()
            }
            R.id.tv_risk -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                getRisk()
            }
            R.id.btnSubmit -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                checkValidation()

            }
            R.id.chkVisit -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                if (chkVisit.isChecked) {
                    siteVisit = "2"
                } else {
                    siteVisit = "0"
                }
            }
            R.id.chkNotice -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                if (chkNotice.isChecked) {
                    cNotice = 1
                } else {
                    cNotice = 0
                }
            }
            R.id.chkAcknowledgement -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                if (chkAcknowledgement.isChecked) {
                    ack = "1"
                } else {
                    ack = "0"
                }
            }
            R.id.tv_custdate -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                dateSelector1()
            }
            R.id.tv_date -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                dateSelector2()
            }
            R.id.tv_time -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                getTime(tv_time, this)
            }

       /*     R.id.cBoxeng -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                cBoxmal.isChecked = false
                RemarksType = "2"
                tv_agentnote.setText("")
                tv_custnote.setText("")
                RemarksMode = "1"
                tv_custnote.isEnabled = true
                cBoxAbove.isChecked = false

                til_agentnote.hint = "Agent Note * "
                til_custnote.hint = "Customer Note "
                //   tv_agentnote.setHint("Agent Note * ")
                val face = Typeface.createFromAsset(assets, "english.ttf")
//                val face = Typeface.createFromAsset(assets, "enh.ttf")
////                val face = Typeface.createFromAsset(assets, "akshar.ttf")
                tv_agentnote.setTypeface(face)
                tv_custnote.setTypeface(face)
                val mystring = resources.getString(R.string.digitsEnglish)
                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

//                tv_agentnote.setRawInputType(InputType.TYPE_CLASS_NUMBER)
//                tv_agentnote.setRawInputType(InputType.TYPE_CLASS_TEXT)
                //  tv_agentnote.keyListener = DigitsKeyListener.getInstance("abcdefghijklmnopqrstuvwxyz,ABCDEFGHIJKLMNOPQRSTUVWXYZ")


                //  tv_custnote.keyListener = DigitsKeyListener.getInstance("abcdefghijklmnopqrstuvwxyz,ABCDEFGHIJKLMNOPQRSTUVWXYZ ~`!@#\$%^*()-_+={}[]|\\/:;\"',.? \"\\`*-+÷0123456789 &amp;amp")
//                tv_custnote.setRawInputType(InputType.)
            }

            R.id.cBoxmal -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                cBoxeng.isChecked = false
                RemarksType = "1"
                RemarksMode = "1"
                tv_custnote.isEnabled = true
                cBoxAbove.isChecked = false
                tv_agentnote.setText("")
                tv_custnote.setText("")
                til_agentnote.hint = "ഏജൻറ് നോട്ട് * "
                til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                // tv_agentnote.setHint("ഏജൻറ് നോട്ട് * ")

                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_agentnote.setTypeface(face)
                tv_custnote.setTypeface(face)
                //  val mystring = resources.getString(R.string.digitsMalayalam)
//                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
//
//                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

                //   tv_agentnote.keyListener = DigitsKeyListener.getInstance(resources.getString(R.string.digitsMalayalam))
                //   tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

                //  tv_custnote.keyListener = DigitsKeyListener.getInstance(resources.getString(R.string.digitsMalayalam))
                //  tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
            }*/

            R.id.cBoxAbove -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                val txt = tv_agentnote.text.toString()
                if (cBoxAbove.isChecked) {
                    tv_custnote.isEnabled = true
                    if (txt.equals("")) {
                        cBoxAbove.isChecked = false
                    } else {
                        tv_custnote.setText(txt)
                        tv_custnote.isEnabled = false
                        RemarksMode = "0"
                    }
                } else {
                    tv_custnote.setText("")
                    tv_custnote.isEnabled = true
                    RemarksMode = "1"
                }


            }
            R.id.cBoxSave -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                if (cBoxSave.isChecked) {
                    SaveNote = "true"
                } else {
                    SaveNote = "false"
                }

            }
        }
    }

    private fun checkValidation() {

        if(strCallStatus!!.isEmpty()){
            val dialogBuilder = android.app.AlertDialog.Builder(
                this@AddRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Please Select Call Status.")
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
        else if(tv_agentnote.text.toString().trim().isEmpty()){
            tv_agentnote.error = "Please Enter Agent Note"
        }else{
            offlineActions()
        }



    }

    fun offlineActions() {
        dbHelper = DBHandler(this)
        if (ArrayList(dbHelper.readAllData()).size == 0) {
            saveDataItems()
        }
        else {
            val dialogBuilder = android.app.AlertDialog.Builder(this, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please synchronize your offline data & continue.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                    syncData()
                    dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            nbutton.setTextColor(Color.MAGENTA)
        }
    }

    private fun syncData(){
        when(ConnectivityUtils.isConnected(this!!)) {
            true -> {
                try {
                    progressDialog = ProgressDialog(this@AddRemarkActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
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
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        val sharedPrefadmin: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF20,
                            0
                        )
                        val Userpref = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF16,
                            0
                        )
                        if (Userpref.getString("UserType", null) != null &&
                            !Userpref.getString("UserType", null)!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "1"
                        ) {
                            requestObject1.put(
                                "FK_OdMonUsers", sharedPrefadmin.getString(
                                    "FK_OdMonUsersAdmin",
                                    null
                                )
                            )
                        } else if (Userpref.getString("UserType", null) != null &&
                            !Userpref.getString("UserType", null)!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "2"
                        ) {
                            requestObject1.put(
                                "FK_OdMonUsers", sharedPrefadmin.getString(
                                    "FK_OdMonUsersAdmin",
                                    null
                                )
                            )
                        } else {
                            requestObject1.put(
                                "FK_OdMonUsers", sharedPref.getString(
                                    "FK_OdMonUsers",
                                    null
                                )
                            )
                        }
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        /* val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)
                         requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))*/
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey", resources.getString(R.string.BankKey))

                        Log.e(TAG, "requestObject1   252 " + requestObject1)

                        val jsonArray = JSONArray()
                        val db = DBHandler(this!!)

                        val cursor = db.select("sitevisittable")
                        var i = 0
                        if (cursor.moveToFirst()) {
                            do {
                                val jsonObject1 = JSONObject()
                                try {

                                    var strDate =
                                        cursor.getString(cursor.getColumnIndex("transdate"))
                                    val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                                    val DtDate = sdf1.parse(strDate)
                                    val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                                    strDate = sdf2.format(DtDate)

                                    var strTime =
                                        cursor.getString(cursor.getColumnIndex("actiontime"))
                                    val sdf3 = SimpleDateFormat("hh:mm a")
                                    val TmTime = sdf3.parse(strTime)
                                    val sdf4 = SimpleDateFormat("HH:mm:ss")
                                    strTime = sdf4.format(TmTime)

                                    var strNextDate =
                                        cursor.getString(cursor.getColumnIndex("nextactiondate"))
                                    if (!strNextDate.equals("")) {
                                        val DtNextDate = sdf1.parse(strNextDate)
                                        strNextDate = sdf2.format(DtNextDate)
                                    }

                                    jsonObject1.put(
                                        "FK_OdMonUsers", cursor.getString(
                                            cursor.getColumnIndex(
                                                "fkodmonusers"
                                            )
                                        )
                                    )
                                    jsonObject1.put("TransDate", strDate)
                                    jsonObject1.put(
                                        "SubModule", cursor.getString(
                                            cursor.getColumnIndex(
                                                "submodule"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "FK_AccountCode", cursor.getString(
                                            cursor.getColumnIndex(
                                                "fkaccount"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRemarksByParty", cursor.getString(
                                            cursor.getColumnIndex(
                                                "remarksbyparty"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRemarksByUser", cursor.getString(
                                            cursor.getColumnIndex(
                                                "remarksbyuser"
                                            )
                                        )
                                    )
                                    jsonObject1.put("OdmdtlNextActDate", strNextDate)
                                    jsonObject1.put(
                                        "OdmdtlActionMode", cursor.getString(
                                            cursor.getColumnIndex(
                                                "actionmode"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlActionReqNotice", cursor.getString(
                                            cursor.getColumnIndex(
                                                "actionreqnotice"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlActionReqSitevisit", cursor.getString(
                                            cursor.getColumnIndex(
                                                "actionreqsitevisit"
                                            )
                                        )
                                    )
                                    jsonObject1.put("OdmdtlActTime", strTime)
                                    jsonObject1.put(
                                        "OdmdtlActDur", cursor.getString(
                                            cursor.getColumnIndex(
                                                "actionduration"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlCallStatus", cursor.getInt(
                                            cursor.getColumnIndex(
                                                "callstatus"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdMonactdtlLandMark", cursor.getString(
                                            cursor.getColumnIndex(
                                                "landmarkimg"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdMonactdtlVoice", cursor.getString(
                                            cursor.getColumnIndex(
                                                "voicenote"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlRiskType", cursor.getInt(
                                            cursor.getColumnIndex(
                                                "accountrisktype"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlCollectionAmount", cursor.getInt(
                                            cursor.getColumnIndex(
                                                "collectionamount"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "CuslocLongitude", cursor.getString(
                                            cursor.getColumnIndex(
                                                "cusloclongitude"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "CuslocLatitude", cursor.getString(
                                            cursor.getColumnIndex(
                                                "cusloclatitude"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "CuslocLocName", cursor.getString(
                                            cursor.getColumnIndex(
                                                "cuslocname"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "CuslocLandMark1", cursor.getString(
                                            cursor.getColumnIndex(
                                                "cusloclandmark1"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "CuslocLandMark2", cursor.getString(
                                            cursor.getColumnIndex(
                                                "cusloclandmark2"
                                            )
                                        )
                                    )
                                    jsonObject1.put(
                                        "OdmdtlAckMenthod", cursor.getInt(
                                            cursor.getColumnIndex(
                                                "sendackno"
                                            )
                                        )
                                    )

                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                try {
                                    jsonArray.put(i, jsonObject1)
                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                i++
                            } while (cursor.moveToNext())
                        }
                        cursor.close()
                        requestObject1.put("OffLineData", jsonArray)

                        Log.e(TAG, "requestObject1   323 " + requestObject1)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getUpdateOffLineDataInfo(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {

                            Log.e(TAG, "onResponse   333 " + response.body())
                            try {


                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    var i = 0
                                    var size: Int = jsnarray.length()
                                    for (i in 0..size - 1) {
                                        val jsonObject = jsnarray.getJSONObject(i)

                                        dbHelper = DBHandler(this@AddRemarkActivity)
                                        result = dbHelper.insertArchCusSiteVisit(
                                            SiteVisitModel(
                                                cusname = jsonObject.getString("cusname"),
                                                loannumber = jsonObject.getString("loannumber"),
                                                fkodmonusers = jsonObject.getString("fkodmonusers"),
                                                transdate = jsonObject.getString("transdate"),
                                                submodule = jsonObject.getString("submodule"),
                                                fkaccount = jsonObject.getString("fkaccount"),
                                                remarksbyparty = jsonObject.getString("remarksbyparty"),
                                                remarksbyuser = jsonObject.getString("remarksbyuser"),
                                                nextactiondate = jsonObject.getString("nextactiondate"),
                                                actionmode = jsonObject.getString("actionmode"),
                                                actionreqnotice = jsonObject.getString("actionreqnotice"),
                                                actionreqsitevisit = jsonObject.getString("actionreqsitevisit"),
                                                actiontime = jsonObject.getString("actiontime"),
                                                actionduration = jsonObject.getString("actionduration"),
                                                callstatus = jsonObject.getString("callstatus"),
                                                landmarkimg = jsonObject.getString("landmarkimg"),
                                                voicenote = jsonObject.getString("voicenote"),
                                                accountrisktype = jsonObject.getString("accountrisktype"),
                                                collectionamount = jsonObject.getString("collectionamount"),
                                                cusloclongitude = jsonObject.getString("cusloclongitude"),
                                                cusloclatitude = jsonObject.getString("cusloclatitude"),
                                                cuslocname = jsonObject.getString("cuslocname"),
                                                cusloclandmark1 = jsonObject.getString("cusloclandmark1"),
                                                cusloclandmark2 = jsonObject.getString("cusloclandmark2"),
                                                sendackno = jsonObject.getString("sendackno"),
                                                customermessage = jsonObject.getString("customermessage")
                                            )
                                        )
                                    }
                                    dbHelper.deleteSiteVisitData()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data Synced Successffully.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                // finish()
                                                dialog.dismiss()
                                                saveDataItems()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        LoginActivity::class.java
                                                    )
                                                )
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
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
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                progressDialog!!.dismiss()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                        }
                    })
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = android.app.AlertDialog.Builder(this, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
            }
        }
    }

    private fun getVoiceNOte(readBytesFromFile: ByteArray?) {
        try {
            val mytemp = File.createTempFile("TCL", "mp3", cacheDir)
            mytemp.deleteOnExit()
            val fos = FileOutputStream(mytemp)
            fos.write(readBytesFromFile)
            fos.close()
            val myfile = FileInputStream(mytemp)
            val mediaplayer = MediaPlayer.create(applicationContext, Uri.fromFile(mytemp))
            mediaplayer.start()
        }catch (e: Exception){
            e.printStackTrace()
        }
    }


    private fun getCallHystory() {
        try {
            val sb = StringBuffer()
            val contacts = CallLog.Calls.CONTENT_URI
            val managedCursor: Cursor = this.managedQuery(
                CallLog.Calls.CONTENT_URI,
                null,
                null,
                null,
                null
            )
          //  val managedCursor: Cursor = managedQuery(CallLog.Calls.CONTENT_URI, null, null, null, null)
          /*  val managedCursor = applicationContext.contentResolver
                    .query(
                            contacts,
                            null,
                            null,
                            null,
                            CallLog.Calls.DATE + " DESC limit 1;"
                    )*/
            val number = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
            val type = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
            val date = managedCursor.getColumnIndex(CallLog.Calls.DATE)
            val duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
            sb.append("Call Log :")
            while (managedCursor.moveToNext()) {
                val phNumber = managedCursor.getString(number)
                val callType = managedCursor.getString(type)
                val callDate = managedCursor.getString(date)
                val callDayTime      = Date(Long.valueOf(callDate))
                callDuration         = managedCursor.getString(duration)
                var dir: String?     = null
                dircode              = callType.toInt()
                when (dircode) {
                    CallLog.Calls.OUTGOING_TYPE -> dir = "OUTGOING"
                    CallLog.Calls.REJECTED_TYPE -> dir = "Rejected"
                    CallLog.Calls.INCOMING_TYPE -> dir = "INCOMING"
                    CallLog.Calls.MISSED_TYPE -> dir = "MISSED"
                }
                /*    sb.append(
                        "\nPhone Number:--- " + phNumber
                                + " \nCall Type:--- " + dir
                                + " \nCall Date:--- " + callDayTime
                                + " \nCall duration in sec :--- " + callDuration
                    )
                    sb.append("\n----------------------------------")*/

                dateFormatGmt = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
                // dateFormatGmt!!.timeZone = TimeZone.getTimeZone("GMT")
                try {
                    val df = SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH)
                    dateValue = df.parse(callDayTime.toString())
                    val sdf = SimpleDateFormat("hh:mm aa")
                    shortTimeStr = sdf.format(dateValue)
                    println(shortTimeStr)
                } catch (e: ParseException) { // To change body of catch statement use File | Settings | File Templates.
                    e.printStackTrace()
                }


                datevalue = dateFormatGmt!!.format(callDayTime)
                tv_date.setText(datevalue)
                tv_time.setText(shortTimeStr)
                tv_CallDuration.setText(callDuration/*+"(in Second)"*/)
                if(callDuration.equals("0")){
                   // strCallStatus = "3"
                    strCallStatus = "2"
                    tv_callStatus.setText("Not Connected")


                }else if(dir=="MISSED"){
                  //  strCallStatus = "2"
                    strCallStatus = "3"
                    tv_callStatus.setText("Not Attended")

                }else {
                    strCallStatus = "1"
                    tv_callStatus.setText("Attended")
                }

            }
        }
        catch (e: Exception)
        {
            tv_date.text!!.clear()
            tv_time.text!!.clear()
            //  tv_CallDuration.text!!.clear()
            tv_callStatus.text!!.clear()
            tv_CallDuration.setText("0")
            tv_date.setOnClickListener(this)
            tv_time.setOnClickListener(this)
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val currentDate = sdf.format(Date())
            tv_date.setText(currentDate)
            val sdf1 = SimpleDateFormat("hh:mm a")
            val currentTime = sdf1.format(Date())
            tv_time.setText(currentTime)
            e.printStackTrace()
        }

    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tv_callStatus.setOnClickListener(this)
        tv_risk.setOnClickListener(this)
        chkVisit.setOnClickListener(this)
        chkNotice.setOnClickListener(this)
        chkAcknowledgement.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        tv_custdate.setOnClickListener(this)
//        cBoxeng.setOnClickListener(this)
//        cBoxmal.setOnClickListener(this)
        cBoxSave.setOnClickListener(this)
        cBoxAbove.setOnClickListener(this)
        tv_agentnote.setOnClickListener(this)
        tv_custnote.setOnClickListener(this)
        tv_date.keyListener=null
        tv_time.keyListener=null
        tv_callStatus.keyListener=null
        tv_risk.keyListener=null
        tv_custdate.keyListener=null
    }
    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            this@AddRemarkActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_custdate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
            }, mYear, mMonth, mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }
    private fun dateSelector2() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            this@AddRemarkActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_date.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
            }, mYear, mMonth, mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }

    fun getTime(textView: TextView, context: Context){

        val cal = Calendar.getInstance()

        val timeSetListener = TimePickerDialog.OnTimeSetListener { timePicker, hour, minute ->
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)

            //textView.text = SimpleDateFormat("HH:mm").format(cal.time)
            textView.text = SimpleDateFormat("hh:mm a").format(cal.time)
        }

        textView.setOnClickListener {
            TimePickerDialog(
                context, timeSetListener, cal.get(Calendar.HOUR_OF_DAY), cal.get(
                    Calendar.MINUTE
                ), true
            ).show()
        }
    }

    private fun getCallStatus() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.callstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.status)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.adapter = adapter
            listView.onItemClickListener =
                AdapterView.OnItemClickListener { adapterView, view, position, l ->
                    // TODO Auto-generated method stub
                    val value = adapter.getItem(position)
                    tv_callStatus.setText(value)
                    if (position == 0) {
                        strCallStatus = "1"
                    }
                    if (position == 1) {
                        strCallStatus = "2"
                    }
                    if (position == 2) {
                        strCallStatus = "3"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }




    private fun saveDataItems() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@AddRemarkActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.isIndeterminate = true
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {

                    if (tv_date.text.toString().isEmpty()) {
                        transDate = ""
                    } else {
                        val parser = SimpleDateFormat("dd-MM-yyyy")
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        transDate = formatter.format(parser.parse(tv_date.text.toString()))
                    }
                    if (tv_custdate.text.toString().isEmpty()) {
                        nxtDate = ""
                    } else {
                        val parser = SimpleDateFormat("dd-MM-yyyy")
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        nxtDate = formatter.format(parser.parse(tv_custdate.text.toString()))
                    }
                    val audioByte = android.util.Base64.encodeToString(
                        readBytesFromFile(AudioFile),
                        0
                    )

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

                    val apiService = retrofit.create(ApiInterface::class.java)
                    val requestObject1 = JSONObject()
                    try {

                        transTime = tv_time.text.toString()
                        val sdf3 = SimpleDateFormat("hh:mm a")
                        val TmTime = sdf3.parse(transTime)
                        val sdf4 = SimpleDateFormat("HH:mm:ss")
                        transTime = sdf4.format(TmTime)

                        val sharedPref: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        var odmonuser = sharedPref.getString("FK_OdMonUsers", null)
                        val sharedPrefadmin: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF20,
                            0
                        )
                        val Userpref = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF16,
                            0
                        )
                        if (Userpref.getString("UserType", null) != null &&
                            !Userpref.getString("UserType", null)!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "1"
                        ) {
                            requestObject1.put(
                                "FK_OdMonUsers", sharedPrefadmin.getString(
                                    "FK_OdMonUsersAdmin",
                                    null
                                )
                            )
                        } else if (Userpref.getString("UserType", null) != null &&
                            !Userpref.getString("UserType", null)!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "2"
                        ) {
                            requestObject1.put(
                                "FK_OdMonUsers", sharedPrefadmin.getString(
                                    "FK_OdMonUsersAdmin",
                                    null
                                )
                            )
                        } else {
                            requestObject1.put("FK_OdMonUsers", odmonuser)
                        }
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        // requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("TransDate", transDate)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("RemarksByParty", tv_agentnote.text.toString())
                        requestObject1.put("RemarksByUser", tv_custnote.text.toString())
                        requestObject1.put("NextActDate", nxtDate)
                        requestObject1.put("ActionMode", "1")
                        requestObject1.put("ActionReqNotice", cNotice)/*2*/
                        requestObject1.put("ActionReqSitevisit", siteVisit)/*2*/
                        requestObject1.put("ActionTime", transTime)
                        requestObject1.put("ActionDuration", tv_CallDuration.text.toString())
                        requestObject1.put("CallStatus", strCallStatus)
                        requestObject1.put("LandMarkimage", null)
                        requestObject1.put("VoiceNote", audioByte)
                        requestObject1.put("AccountRiskType", strRisktype)
                        requestObject1.put("OdmdtlCollectionAmount", "0")
                        requestObject1.put("CuslocLongitude", "")
                        requestObject1.put("CuslocLatitude", "")
                        requestObject1.put("CuslocLocName", "")
                        requestObject1.put("CuslocLandMark1", "")
                        requestObject1.put("CuslocLandMark2", "")
                        requestObject1.put("OdmdtlAckMenthod", ack)
                        requestObject1.put("CustomerMessage", "dfzvgdSZGsZG")
                        requestObject1.put("BankKey", resources.getString(R.string.BankKey))
                        requestObject1.put("ReqTypeMode", ReqTypeMode)
                        requestObject1.put("CallType", CallType)
                        requestObject1.put("SaveNote", SaveNote)
                        requestObject1.put("RemarksType", RemarksType)
                        requestObject1.put("RemarksMode", RemarksMode)

                        Log.e(TAG, "requestObject1 792   " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonActionDetails(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            Log.e(TAG, "onResponse 804   " + response!!.body())
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("OdMonActionDetailsList")
                                    val ResponseCode = jobjt.getString("ResponseCode")
                                    if (ResponseCode.equals("0")) {
                                        val builder = AlertDialog.Builder(this@AddRemarkActivity)
                                        //  builder.setTitle("Add Remark")
                                        builder.setMessage(jobjt.getString("ResponseMessage"))
                                        builder.setIcon(android.R.drawable.ic_btn_speak_now)
                                        //performing positive action
                                        builder.setPositiveButton("Ok") { dialogInterface, which ->
                                            dialogInterface.dismiss()
//                                            val intent = Intent(
//                                                this@AddRemarkActivity,
//                                                LoanDetailsActivity::class.java
//                                            )
//
//                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                                            startActivity(intent)
                                            val callInfo = applicationContext.getSharedPreferences(
                                                Config.SHARED_PREF24,
                                                0
                                            )
                                            val pCallInfo = callInfo.edit()
                                            pCallInfo.putString("callInfod", "0")
                                            pCallInfo.commit()

                                            onBackPressed()
                                            finish()
                                        }
                                        val alertDialog: AlertDialog = builder.create()
                                        // Set other dialog properties
                                        alertDialog.setCancelable(false)
                                        alertDialog.show()

                                    }
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        LoginActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    // dialogBuilder.setMessage("Failed to add Call details.")
                                    dialogBuilder.setMessage("" + jObject.getString("EXMessage"))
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
                                e.printStackTrace()
                            }

                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                            Toast.makeText(applicationContext, "Fail", Toast.LENGTH_LONG).show()

                        }

                    })


                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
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
    private fun readBytesFromFile(filePath: String): ByteArray? {
        var fileInputStream: FileInputStream? = null
        var bytesArray: ByteArray? = null
        try {
            val file = File(filePath)
            bytesArray = ByteArray(file.length().toInt())

            //read file into bytes[]
            fileInputStream = FileInputStream(file)
            fileInputStream.read(bytesArray)
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return bytesArray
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

    private fun getRisk() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.riskstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.risk_type)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.adapter = adapter
            listView.onItemClickListener =
                AdapterView.OnItemClickListener { adapterView, view, position, l ->
                    // TODO Auto-generated method stub
                    val value = adapter.getItem(position)
                    tv_risk.setText(value)
                    if (position == 0) {
                        strRisktype = "1"
                    }
                    if (position == 1 ){
                        strRisktype = "2"
                    }
                    if (position == 2) {
                        strRisktype = "3"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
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

    private fun setcallInfoPref() {
        val callInfo = applicationContext.getSharedPreferences(Config.SHARED_PREF24, 0)
        val pCallInfo = callInfo.edit()
        pCallInfo.putString("callInfod", "")
        pCallInfo.commit()
    }


/*
    private fun getAgentNoteHistory() {
        when(ConnectivityUtils.isConnected(this!!)) {
            true -> {
                try {
                    progressDialog = ProgressDialog(this@AddRemarkActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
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
                        val sharedPref = getSharedPreferences(Config.SHARED_PREF1, 0)
                        val sharedPrefadmin: SharedPreferences = getSharedPreferences(Config.SHARED_PREF20, 0)
                        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)

                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "24")
                        requestObject1.put("BankKey", resources.getString(R.string.BankKey))

                        Log.e(TAG, "requestObject1   1308 " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getAgentNoteHistoryDetails(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {

                            Log.e(TAG, "onResponse   333 " + response.body())
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")

                                    Log.e(TAG, "jObject1  13281   " + jobjt)

                                    AgentNoteArrayList =
                                            jobjt.getJSONArray("AgentNoteHistoryDetail")
                                    Log.e(TAG, "AgentNoteArrayList  13282   " + AgentNoteArrayList)
                                    CustomerNoteArrayList =
                                            jobjt.getJSONArray("CustomerNoteHistoryDetails")
                                    Log.e(TAG, "CustomerNoteArrayList  13283   " + CustomerNoteArrayList)

                                }


                            } catch (e: Exception) {
                                e.printStackTrace()
                                progressDialog!!.dismiss()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                progressDialog!!.dismiss()
            }
        }
    }
*/

    private fun getAgentNote() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 =getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            if (RemarksType.equals("1")){
                tv_popuptitle.setText("ഏജന്റ് കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഏജന്റ് കുറിപ്പിനായി തിരയുക"
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsMalayalam)
//                etxtsearch!!.keyListener = DigitsKeyListener.getInstance(mystring)
            }
            if (RemarksType.equals("2")){
                tv_popuptitle.setText("Choose Agent Note")
                etxtsearch!!.hint = "Search for agent note"
                val face = Typeface.createFromAsset(assets, "english.ttf")
                etxtsearch!!.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsEnglish)
//                etxtsearch!!.keyListener = DigitsKeyListener.getInstance(mystring)
            }

            builder.setView(layout)
            val alertDialog = builder.create()
            getAgentNoteList(alertDialog)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getCustomerNote() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 =getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView

            if (RemarksType.equals("1")){
                tv_popuptitle.setText("ഉപഭോക്തൃ കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഉപഭോക്തൃ കുറിപ്പിനായി തിരയുക"
//
//                val mystring = resources.getString(R.string.digitsMalayalam)
//                etxtsearch!!.keyListener = DigitsKeyListener.getInstance(mystring)


                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
            }
            if (RemarksType.equals("2")){
                tv_popuptitle.setText("Choose Customer Note")
                etxtsearch!!.hint="search for customer note"

//                val mystring = resources.getString(R.string.digitsEnglish)
//                etxtsearch!!.keyListener = DigitsKeyListener.getInstance(mystring)
                val face = Typeface.createFromAsset(assets, "english.ttf")
                etxtsearch!!.setTypeface(face)
            }
            builder.setView(layout)
            val alertDialog = builder.create()
            getCustomerNoteList(alertDialog)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAgentNoteList(dialog: AlertDialog) {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this, R.style.Progress)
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
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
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
                        requestObject1.put("Reqmode", "24")
                        requestObject1.put("BankKey", resources.getString(R.string.BankKey))
                        requestObject1.put("RemarksType", RemarksType)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAgentNoteHistoryDetails(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (jObject.getInt("StatusCode").equals(0)) {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")

                                    if (jobjt.getString("AgentNoteHistoryDetail") == "null") {
                                    } else {

                                        val jarray = jobjt.getJSONArray("AgentNoteHistoryDetail")
                                        array_sort = java.util.ArrayList<AgentNoteModel>()
                                        agentNote_ArrayList = ArrayList<AgentNoteModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            agentNote_ArrayList.add(
                                                AgentNoteModel(
                                                    jsonObject.getString("AgentNote"),
                                                    jsonObject.getString("NoteType")
                                                )
                                            )
                                            array_sort.add(
                                                AgentNoteModel(
                                                    jsonObject.getString("AgentNote"),
                                                    jsonObject.getString("NoteType")
                                                )
                                            )
                                        }
                                        sadapter = AgentNoteListAdapter(
                                            this@AddRemarkActivity,
                                            array_sort
                                        )
                                        list_view!!.setAdapter(sadapter)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,view)
                                            array_sort.get(position).AgentNote
                                            tv_agentnote.setText(array_sort[position].AgentNote)
                                            // strBranchtype=array_sort[position].AgentNote
                                            // strBranchTypecode=array_sort[position].BranchCode
                                            dialog.dismiss()
                                        })
                                    }
                                    etxtsearch!!.addTextChangedListener(object : TextWatcher {
                                        override fun afterTextChanged(p0: Editable?) {
                                        }

                                        override fun beforeTextChanged(
                                            p0: CharSequence?,
                                            p1: Int,
                                            p2: Int,
                                            p3: Int
                                        ) {
                                        }

                                        override fun onTextChanged(
                                            p0: CharSequence?,
                                            p1: Int,
                                            p2: Int,
                                            p3: Int
                                        ) {

                                            list_view!!.setVisibility(View.VISIBLE)
                                            textlength = etxtsearch!!.text.length
                                            array_sort.clear()
                                            for (i in agentNote_ArrayList.indices) {
                                                if (textlength <= agentNote_ArrayList[i].AgentNote!!.length) {
                                                    if (agentNote_ArrayList[i].AgentNote!!.toLowerCase()
                                                            .trim().contains(
                                                                etxtsearch!!.text.toString()
                                                                    .toLowerCase()
                                                                    .trim { it <= ' ' })
                                                    ) {
                                                        array_sort.add(agentNote_ArrayList[i])
                                                    }
                                                }
                                            }
                                            sadapter = AgentNoteListAdapter(
                                                this@AddRemarkActivity,
                                                array_sort
                                            )
                                            list_view!!.adapter = sadapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        LoginActivity::class.java
                                                    )
                                                )
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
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
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                this@AddRemarkActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@AddRemarkActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@AddRemarkActivity.findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

    private fun getCustomerNoteList(dialog: AlertDialog) {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this, R.style.Progress)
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
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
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
                        requestObject1.put("Reqmode", "24")
                        requestObject1.put("BankKey", resources.getString(R.string.BankKey))
                        requestObject1.put("RemarksType", RemarksType)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAgentNoteHistoryDetails(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (jObject.getInt("StatusCode").equals(0)) {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")

                                    if (jobjt.getString("CustomerNoteHistoryDetails") == "null") {
                                    } else {

                                        val jarray =
                                            jobjt.getJSONArray("CustomerNoteHistoryDetails")
                                        arraysort = java.util.ArrayList<CustomerNoteModel>()
                                        customerNote_ArrayList = ArrayList<CustomerNoteModel>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)

                                            customerNote_ArrayList.add(
                                                CustomerNoteModel(
                                                    jsonObject.getString("CustomerNote"),
                                                    jsonObject.getString("NoteType")
                                                )
                                            )
                                            arraysort.add(
                                                CustomerNoteModel(
                                                    jsonObject.getString("CustomerNote"),
                                                    jsonObject.getString("NoteType")
                                                )
                                            )
                                        }
                                        adapter = CustomerNoteListAdapter(
                                            this@AddRemarkActivity,
                                            arraysort
                                        )
                                        list_view!!.setAdapter(adapter)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,view)
                                            arraysort.get(position).CustomerNote
                                            tv_custnote.setText(arraysort[position].CustomerNote)
                                            // strBranchtype=array_sort[position].AgentNote
                                            // strBranchTypecode=array_sort[position].BranchCode
                                            dialog.dismiss()
                                        })
                                    }
                                    etxtsearch!!.addTextChangedListener(object : TextWatcher {
                                        override fun afterTextChanged(p0: Editable?) {
                                        }

                                        override fun beforeTextChanged(
                                            p0: CharSequence?,
                                            p1: Int,
                                            p2: Int,
                                            p3: Int
                                        ) {
                                        }

                                        override fun onTextChanged(
                                            p0: CharSequence?,
                                            p1: Int,
                                            p2: Int,
                                            p3: Int
                                        ) {

                                            list_view!!.setVisibility(View.VISIBLE)
                                            textlength = etxtsearch!!.text.length
                                            arraysort.clear()
                                            for (i in customerNote_ArrayList.indices) {
                                                if (textlength <= customerNote_ArrayList[i].CustomerNote!!.length) {
                                                    if (customerNote_ArrayList[i].CustomerNote!!.toLowerCase()
                                                            .trim().contains(
                                                                etxtsearch!!.text.toString()
                                                                    .toLowerCase()
                                                                    .trim { it <= ' ' })
                                                    ) {
                                                        arraysort.add(customerNote_ArrayList[i])
                                                    }
                                                }
                                            }
                                            adapter = CustomerNoteListAdapter(
                                                this@AddRemarkActivity,
                                                arraysort
                                            )
                                            list_view!!.adapter = adapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        LoginActivity::class.java
                                                    )
                                                )
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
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
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                this@AddRemarkActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@AddRemarkActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@AddRemarkActivity.findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

}


/*package com.perfect.scoreconnect.Activity

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.provider.CallLog
import android.support.design.widget.Snackbar
import android.support.v7.app.AppCompatActivity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.*
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_add_remark.*
import kotlinx.android.synthetic.main.activity_add_remark.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark.imHome
import kotlinx.android.synthetic.main.activity_add_remark.imback
import kotlinx.android.synthetic.main.activity_add_remark.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_date
import kotlinx.android.synthetic.main.activity_add_remark.tv_time
import kotlinx.android.synthetic.main.activity_addremark.*
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.lang.Long
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import javax.net.ssl.*

class AddRemarkActivity : AppCompatActivity() , View.OnClickListener  {

    lateinit var dbHelper : DBHandler
    private var strCallStatus:String?=""
    private var strRisktype:String?=""

   // var AudioFile:String =""
    private var transDate: String? = null
    private var nxtDate: String? = null
    private var tvcustname:TextView?=null
    private var tvaccno:TextView?=null
    var Accno : String = ""
    var Custname : String = ""
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    var dateValue: Date? = null
    var shortTimeStr:String?=""
    var datevalue:String?=""
    var callDuration:String?=""
    var siteVisit:String?="0"
    var cNotice:Int?=0
    var ack:String?="0"
    var SubModule : String = ""
    var FK_Account : String = ""
    var dircode:Int?=null
    var dateFormatGmt:SimpleDateFormat?=null
    var request: Boolean? = null
    private var progressDialog: ProgressDialog? = null
    private var transTime: String? = null


    private var result:Boolean? = null
    var jsnarray  = JSONArray()
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.tv_callStatus -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getCallStatus()
            }
            R.id.tv_risk -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getRisk()
            }
            R.id.btnSubmit ->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                checkValidation()
            }
            R.id.chkVisit->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                if(chkVisit.isChecked){
                    siteVisit= "2"
                }else{
                    siteVisit= "0"
                }
            }
            R.id.chkNotice->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                if(chkNotice.isChecked){
                   cNotice = 1
                }else{
                    cNotice = 0
                }
            }
            R.id.chkAcknowledgement->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                if(chkAcknowledgement.isChecked){
                    ack= "1"
                }else{
                    ack= "0"
                }
            }
            R.id.tv_custdate -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                dateSelector1()
            }
            R.id.tv_date -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                dateSelector2()
            }
            R.id.tv_time -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getTime(tv_time,this)
            }
        }
    }

    private fun checkValidation() {

        if(strCallStatus!!.isEmpty()){
            val dialogBuilder = android.app.AlertDialog.Builder(this@AddRemarkActivity,R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please Select Call Status.")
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
        else if(tv_agentnote.text.toString().trim().isEmpty()){
            tv_agentnote.error = "Please Enter Agent Note"
        }else{
            offlineActions()
        }



    }
    fun offlineActions() {
        dbHelper = DBHandler(this)
        if (ArrayList(dbHelper.readAllData()).size == 0) {
            saveDataItems()
        }
        else {
            val dialogBuilder = android.app.AlertDialog.Builder(this, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please synchronize your offline data & continue.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id ->
                    syncData()
                    dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            nbutton.setTextColor(Color.MAGENTA)
        }
    }


    private fun syncData(){
        when(ConnectivityUtils.isConnected(this!!)) {
            true -> {
                try {
                    progressDialog = ProgressDialog(this@AddRemarkActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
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
                        val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        val sharedPrefadmin: SharedPreferences = getSharedPreferences(Config.SHARED_PREF20, 0)
                        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                        if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "1" ) {
                            requestObject1.put("FK_OdMonUsers", sharedPrefadmin.getString("FK_OdMonUsersAdmin", null))
                        }
                        else if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "2" ) {
                            requestObject1.put("FK_OdMonUsers", sharedPrefadmin.getString("FK_OdMonUsersAdmin", null))
                        }else {
                            requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        }
                        val TokenSP     = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                       *//* val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))*//*
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey",  resources.getString(R.string.BankKey))

                        val jsonArray = JSONArray()
                        val db = DBHandler(this!!)

                        val cursor = db.select("sitevisittable")
                        var i = 0
                        if (cursor.moveToFirst()) {
                            do {
                                val jsonObject1 = JSONObject()
                                try {

                                    var strDate = cursor.getString(cursor.getColumnIndex("transdate"))
                                    val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                                    val DtDate = sdf1.parse(strDate)
                                    val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                                    strDate = sdf2.format(DtDate)

                                    var strTime = cursor.getString(cursor.getColumnIndex("actiontime"))
                                    val sdf3 = SimpleDateFormat("hh:mm a")
                                    val TmTime = sdf3.parse(strTime)
                                    val sdf4 = SimpleDateFormat("HH:mm:ss")
                                    strTime = sdf4.format(TmTime)

                                    var strNextDate = cursor.getString(cursor.getColumnIndex("nextactiondate"))
                                    if (!strNextDate.equals("")){
                                        val DtNextDate = sdf1.parse(strNextDate)
                                        strNextDate = sdf2.format(DtNextDate)
                                    }

                                    jsonObject1.put("FK_OdMonUsers", cursor.getString(cursor.getColumnIndex("fkodmonusers")))
                                    jsonObject1.put("TransDate", strDate)
                                    jsonObject1.put("SubModule", cursor.getString(cursor.getColumnIndex("submodule")))
                                    jsonObject1.put("FK_AccountCode", cursor.getString(cursor.getColumnIndex("fkaccount")))
                                    jsonObject1.put("OdmdtlRemarksByParty", cursor.getString(cursor.getColumnIndex("remarksbyparty")))
                                    jsonObject1.put("OdmdtlRemarksByUser", cursor.getString(cursor.getColumnIndex("remarksbyuser")))
                                    jsonObject1.put("OdmdtlNextActDate", strNextDate)
                                    jsonObject1.put("OdmdtlActionMode", cursor.getString(cursor.getColumnIndex("actionmode")))
                                    jsonObject1.put("OdmdtlActionReqNotice", cursor.getString(cursor.getColumnIndex("actionreqnotice")))
                                    jsonObject1.put("OdmdtlActionReqSitevisit", cursor.getString(cursor.getColumnIndex("actionreqsitevisit")))
                                    jsonObject1.put("OdmdtlActTime", strTime)
                                    jsonObject1.put("OdmdtlActDur", cursor.getString(cursor.getColumnIndex("actionduration")))
                                    jsonObject1.put("OdmdtlCallStatus", cursor.getInt(cursor.getColumnIndex("callstatus")))
                                    jsonObject1.put("OdMonactdtlLandMark", cursor.getString(cursor.getColumnIndex("landmarkimg")))
                                    jsonObject1.put("OdMonactdtlVoice", cursor.getString(cursor.getColumnIndex("voicenote")))
                                    jsonObject1.put("OdmdtlRiskType", cursor.getInt(cursor.getColumnIndex("accountrisktype")))
                                    jsonObject1.put("OdmdtlCollectionAmount", cursor.getInt(cursor.getColumnIndex("collectionamount")))
                                    jsonObject1.put("CuslocLongitude", cursor.getString(cursor.getColumnIndex("cusloclongitude")))
                                    jsonObject1.put("CuslocLatitude", cursor.getString(cursor.getColumnIndex("cusloclatitude")))
                                    jsonObject1.put("CuslocLocName", cursor.getString(cursor.getColumnIndex("cuslocname")))
                                    jsonObject1.put("CuslocLandMark1", cursor.getString(cursor.getColumnIndex("cusloclandmark1")))
                                    jsonObject1.put("CuslocLandMark2", cursor.getString(cursor.getColumnIndex("cusloclandmark2")))
                                    jsonObject1.put("OdmdtlAckMenthod", cursor.getInt(cursor.getColumnIndex("sendackno")))

                                }
                                catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                try {
                                    jsonArray.put(i, jsonObject1)
                                }
                                catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                i++
                            }
                            while (cursor.moveToNext())
                        }
                        cursor.close()
                        requestObject1.put("OffLineData", jsonArray)
                    }
                    catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getUpdateOffLineDataInfo(body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    var i = 0
                                    var size:Int = jsnarray.length()
                                    for (i in 0..size-1) {
                                        val jsonObject=jsnarray.getJSONObject(i)

                                        dbHelper = DBHandler(this@AddRemarkActivity)
                                        result = dbHelper.insertArchCusSiteVisit(
                                            SiteVisitModel(
                                                cusname             = jsonObject.getString("cusname"),
                                                loannumber          = jsonObject.getString("loannumber"),
                                                fkodmonusers        = jsonObject.getString("fkodmonusers"),
                                                transdate           = jsonObject.getString("transdate"),
                                                submodule           = jsonObject.getString("submodule"),
                                                fkaccount           = jsonObject.getString("fkaccount"),
                                                remarksbyparty      = jsonObject.getString("remarksbyparty"),
                                                remarksbyuser       = jsonObject.getString("remarksbyuser"),
                                                nextactiondate      = jsonObject.getString("nextactiondate"),
                                                actionmode          = jsonObject.getString("actionmode"),
                                                actionreqnotice     = jsonObject.getString("actionreqnotice"),
                                                actionreqsitevisit  = jsonObject.getString("actionreqsitevisit"),
                                                actiontime          = jsonObject.getString("actiontime"),
                                                actionduration      = jsonObject.getString("actionduration"),
                                                callstatus          = jsonObject.getString("callstatus"),
                                                landmarkimg         = jsonObject.getString("landmarkimg"),
                                                voicenote           = jsonObject.getString("voicenote"),
                                                accountrisktype     = jsonObject.getString("accountrisktype"),
                                                collectionamount    = jsonObject.getString("collectionamount"),
                                                cusloclongitude     = jsonObject.getString("cusloclongitude"),
                                                cusloclatitude      = jsonObject.getString("cusloclatitude"),
                                                cuslocname          = jsonObject.getString("cuslocname"),
                                                cusloclandmark1     = jsonObject.getString("cusloclandmark1"),
                                                cusloclandmark2     = jsonObject.getString("cusloclandmark2"),
                                                sendackno           = jsonObject.getString("sendackno"),
                                                customermessage     = jsonObject.getString("customermessage")
                                            )
                                        )
                                    }
                                    dbHelper.deleteSiteVisitData()
                                    val dialogBuilder = android.app.AlertDialog.Builder(this@AddRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synced Successffully.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                // finish()
                                                dialog.dismiss()
                                                saveDataItems()
                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(this@AddRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@AddRemarkActivity, LoginActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(this@AddRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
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
                            catch (e: Exception) {
                                e.printStackTrace()
                                progressDialog!!.dismiss()}
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {progressDialog!!.dismiss()}
                    })
                }
                catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = android.app.AlertDialog.Builder(this, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark)
        Accno       = intent.getStringExtra("AccountNo")
        Custname    = intent.getStringExtra("Custname")
        tvcustname = findViewById(R.id.tvcustname)
        tvaccno = findViewById(R.id.tvaccno)
        tvcustname!!.text = Custname
        tvaccno!!.text = Accno
        SubModule   = intent.getStringExtra("SubModule")
        FK_Account  = intent.getStringExtra("FK_Account")
        request     = intent.getBooleanExtra("Request",false)
       // getCallHystory()

        if(request==true){

            tv_date.text!!.clear()
            tv_time.text!!.clear()
          //  tv_CallDuration.text!!.clear()
            tv_callStatus.text!!.clear()
            tv_CallDuration.setText("0")
            tv_date.setOnClickListener(this)
            tv_time.setOnClickListener(this)
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val currentDate = sdf.format(Date())
            tv_date.setText(currentDate)
            val sdf1 = SimpleDateFormat("hh:mm a")
            val currentTime = sdf1.format(Date())
            tv_time.setText(currentTime)


        }else if(request==false){
            tv_CallDuration.keyListener=null
            getCallHystory()
        }
        setRegViews()

       *//* if(intent.getStringExtra("audiofile")!=null){
            AudioFile   = intent.getStringExtra("audiofile")
        }else{
            AudioFile = "";
        }*//*
    }


    private fun getCallHystory() {
        val sb = StringBuffer()
        val contacts = CallLog.Calls.CONTENT_URI
        val managedCursor = applicationContext.contentResolver
            .query(
                contacts,
                null,
                null,
                null,
                CallLog.Calls.DATE + " DESC limit 1;"
            )
        val number = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
        val type = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
        val date = managedCursor.getColumnIndex(CallLog.Calls.DATE)
        val duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
        sb.append("Call Log :")
        while (managedCursor.moveToNext()) {
            val phNumber = managedCursor.getString(number)
            val callType = managedCursor.getString(type)
            val callDate = managedCursor.getString(date)
            val callDayTime      = Date(Long.valueOf(callDate))
            callDuration         = managedCursor.getString(duration)
            var dir: String?     = null
            dircode              = callType.toInt()
            when (dircode) {
                CallLog.Calls.OUTGOING_TYPE -> dir = "OUTGOING"
                CallLog.Calls.REJECTED_TYPE -> dir = "Rejected"
                CallLog.Calls.INCOMING_TYPE -> dir = "INCOMING"
                CallLog.Calls.MISSED_TYPE -> dir = "MISSED"
            }
        *//*    sb.append(
                "\nPhone Number:--- " + phNumber
                        + " \nCall Type:--- " + dir
                        + " \nCall Date:--- " + callDayTime
                        + " \nCall duration in sec :--- " + callDuration
            )
            sb.append("\n----------------------------------")*//*

            dateFormatGmt = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
           // dateFormatGmt!!.timeZone = TimeZone.getTimeZone("GMT")
            try {
                val df = SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH)
                dateValue = df.parse(callDayTime.toString())
                val sdf = SimpleDateFormat("hh:mm aa")
                shortTimeStr = sdf.format(dateValue)
                println(shortTimeStr)
            } catch (e: ParseException) { // To change body of catch statement use File | Settings | File Templates.
                e.printStackTrace()
            }


            datevalue = dateFormatGmt!!.format(callDayTime)
            tv_date.setText(datevalue)
            tv_time.setText(shortTimeStr)
            tv_CallDuration.setText(callDuration*//*+"(in Second)"*//*)
            if(callDuration.equals("0")){
                strCallStatus = "3"
                tv_callStatus.setText("Not Connected")


            }else if(dir=="MISSED"){
                strCallStatus = "2"
                tv_callStatus.setText("Not Attended")

            }else {
                strCallStatus = "1"
                tv_callStatus.setText("Attended")
            }

        }
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tv_callStatus.setOnClickListener(this)
        tv_risk.setOnClickListener(this)
        chkVisit.setOnClickListener(this)
        chkNotice.setOnClickListener(this)
        chkAcknowledgement.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        tv_custdate.setOnClickListener(this)
        tv_date.keyListener=null
        tv_time.keyListener=null
        tv_callStatus.keyListener=null
        tv_risk.keyListener=null
        tv_custdate.keyListener=null
    }
    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@AddRemarkActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_custdate.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
            }, mYear, mMonth, mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }
    private fun dateSelector2() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@AddRemarkActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                tv_date.setText(
                    dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )
            }, mYear, mMonth, mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }

    fun getTime(textView: TextView, context: Context){

        val cal = Calendar.getInstance()

        val timeSetListener = TimePickerDialog.OnTimeSetListener { timePicker, hour, minute ->
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)

            //textView.text = SimpleDateFormat("HH:mm").format(cal.time)
            textView.text = SimpleDateFormat("hh:mm a").format(cal.time)
        }

        textView.setOnClickListener {
            TimePickerDialog(context, timeSetListener, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }
    }

    private fun getCallStatus() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.callstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.status)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.adapter = adapter
            listView.onItemClickListener =
                AdapterView.OnItemClickListener { adapterView, view, position, l ->
                    // TODO Auto-generated method stub
                    val value = adapter.getItem(position)
                    tv_callStatus.setText(value)
                    if (position == 0) {
                        strCallStatus = "1"
                    }
                    if (position == 1) {
                        strCallStatus = "2"
                    }
                    if (position == 2) {
                        strCallStatus = "3"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }


    private fun readBytesFromFile(filePath: String): ByteArray? {
        var fileInputStream: FileInputStream? = null
        var bytesArray: ByteArray? = null
        try {
            val file = File(filePath)
            bytesArray = ByteArray(file.length().toInt())

            //read file into bytes[]
            fileInputStream = FileInputStream(file)
            fileInputStream.read(bytesArray)
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return bytesArray
    }

    private fun saveDataItems() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                progressDialog = ProgressDialog(this@AddRemarkActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.isIndeterminate = true
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {

                    if(tv_date.text.toString().isEmpty()){
                        transDate=""
                    }else {
                        val parser = SimpleDateFormat("dd-MM-yyyy")
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        transDate=formatter.format(parser.parse(tv_date.text.toString()))
                    }
                    if(tv_custdate.text.toString().isEmpty()){
                        nxtDate=""
                    }else {
                        val parser = SimpleDateFormat("dd-MM-yyyy")
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        nxtDate= formatter.format(parser.parse(tv_custdate.text.toString()))
                    }
                 //   val audioByte = android.util.Base64.encodeToString(readBytesFromFile(AudioFile),0)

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

                    val apiService = retrofit.create(ApiInterface::class.java)
                    val requestObject1 = JSONObject()
                    try {

                        transTime=tv_time.text.toString()
                        val sdf3 = SimpleDateFormat("hh:mm a")
                        val TmTime = sdf3.parse(transTime)
                        val sdf4 = SimpleDateFormat("HH:mm:ss")
                        transTime = sdf4.format(TmTime)

                        val sharedPref: SharedPreferences =getSharedPreferences(Config.SHARED_PREF1, 0)
                        var odmonuser = sharedPref.getString("FK_OdMonUsers", null)
                      *//*  val sharedPrefadmin: SharedPreferences = getSharedPreferences(Config.SHARED_PREF20, 0)
                        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                        if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "1" ) {
                            requestObject1.put("FK_OdMonUsers", sharedPrefadmin.getString("FK_OdMonUsersAdmin", null))
                        }
                        else if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "2" ) {
                            requestObject1.put("FK_OdMonUsers", sharedPrefadmin.getString("FK_OdMonUsersAdmin", null))
                        }else {
                            requestObject1.put("FK_OdMonUsers", odmonuser)
                        }*//*
                        val sharedPrefadmin: SharedPreferences = getSharedPreferences(Config.SHARED_PREF20, 0)
                        val sharedPrefassignmntuser: SharedPreferences = getSharedPreferences(Config.SHARED_PREF21, 0)
                        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
                        if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "1" ) {
                            requestObject1.put("FK_OdMonAssignmentUsers", sharedPrefassignmntuser.getString("FK_OdMonAssignmentUsers", null))
                        }
                        else if (Userpref.getString("UserType",null) != null &&
                            !Userpref.getString( "UserType",null )!!.isEmpty() &&
                            Userpref.getString("UserType", null) == "2" ) {
                            requestObject1.put("FK_OdMonAssignmentUsers", sharedPrefassignmntuser.getString("FK_OdMonAssignmentUsers", null))
                        }else {
                            requestObject1.put("FK_OdMonAssignmentUsers", odmonuser)
                        }
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                       // requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("TransDate", transDate )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("RemarksByParty", tv_agentnote.text.toString())
                        requestObject1.put("RemarksByUser", tv_custnote.text.toString())
                        requestObject1.put("NextActDate", nxtDate )
                        requestObject1.put("ActionMode", "1")
                        requestObject1.put("ActionReqNotice", cNotice)*//*2*//*
                        requestObject1.put("ActionReqSitevisit", siteVisit)*//*2*//*
                        requestObject1.put("ActionTime", transTime)
                        requestObject1.put("ActionDuration", tv_CallDuration.text.toString())
                        requestObject1.put("CallStatus", strCallStatus)
                        requestObject1.put("LandMarkimage", null)
                        requestObject1.put("VoiceNote", *//*audioByte*//*"0")
                        requestObject1.put("AccountRiskType", strRisktype)
                        requestObject1.put("OdmdtlCollectionAmount", "0")
                        requestObject1.put("CuslocLongitude", "")
                        requestObject1.put("CuslocLatitude", "")
                        requestObject1.put("CuslocLocName", "")
                        requestObject1.put("CuslocLandMark1", "")
                        requestObject1.put("CuslocLandMark2", "")
                        requestObject1.put("OdmdtlAckMenthod", ack)
                        requestObject1.put("CustomerMessage", "dfzvgdSZGsZG")
                        requestObject1.put("BankKey",  resources.getString(R.string.BankKey))

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonActionDetails(body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {

                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("OdMonActionDetailsList")
                                    val ResponseCode = jobjt.getString("ResponseCode")
                                    if (ResponseCode.equals("0")) {

                                        val builder = AlertDialog.Builder(this@AddRemarkActivity)
                                        //  builder.setTitle("Add Remark")
                                        builder.setMessage(jobjt.getString("ResponseMessage"))
                                        builder.setIcon(android.R.drawable.ic_btn_speak_now)
                                        //performing positive action
                                        builder.setPositiveButton("Ok") { dialogInterface, which ->
                                            dialogInterface.dismiss()
                                            val intent = Intent(
                                                this@AddRemarkActivity,
                                                FilterActivity::class.java
                                            )
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            startActivity(intent)
                                            finish()
                                        }
                                        val alertDialog: AlertDialog = builder.create()
                                        // Set other dialog properties
                                        alertDialog.setCancelable(false)
                                        alertDialog.show()

                                    }
                                }

                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = android.app.AlertDialog.Builder(this@AddRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@AddRemarkActivity, LoginActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Failed to add Call details.")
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
                                e.printStackTrace()
                            }

                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                            Toast.makeText(applicationContext, "Fail", Toast.LENGTH_LONG).show()

                        }

                    })


                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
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

    private fun getRisk() {
        try {
            val builder = AlertDialog.Builder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.riskstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.risk_type)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.adapter = adapter
            listView.onItemClickListener =
                AdapterView.OnItemClickListener { adapterView, view, position, l ->
                    // TODO Auto-generated method stub
                    val value = adapter.getItem(position)
                    tv_risk.setText(value)
                    if (position == 0) {
                        strRisktype = "1"
                    }
                    if (position == 1 ){
                        strRisktype = "2"
                    }
                    if (position == 2) {
                        strRisktype = "3"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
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
}*/
