package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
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
import android.provider.CallLog.Calls.LIMIT_PARAM_KEY
import android.text.Editable
import android.text.TextWatcher
import android.text.method.KeyListener
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.AgentNoteListAdapter
import com.perfect.scoreconnect.Adapter.CustomerNoteListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Model.AgentNoteModel
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_add_remark.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark.cBoxAbove
import kotlinx.android.synthetic.main.activity_add_remark.cBoxSave
import kotlinx.android.synthetic.main.activity_add_remark.chkAcknowledgement
import kotlinx.android.synthetic.main.activity_add_remark.chkNotice
import kotlinx.android.synthetic.main.activity_add_remark.chkReview
import kotlinx.android.synthetic.main.activity_add_remark.chkVisit
import kotlinx.android.synthetic.main.activity_add_remark.imHome
import kotlinx.android.synthetic.main.activity_add_remark.imback
import kotlinx.android.synthetic.main.activity_add_remark.til_agentnote
import kotlinx.android.synthetic.main.activity_add_remark.til_custnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_CallDuration
import kotlinx.android.synthetic.main.activity_add_remark.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_callStatus
import kotlinx.android.synthetic.main.activity_add_remark.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_date
import kotlinx.android.synthetic.main.activity_add_remark.tv_risk
import kotlinx.android.synthetic.main.activity_add_remark.tv_time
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
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import kotlin.Array
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.CharSequence
import kotlin.Exception
import kotlin.Int
import kotlin.String
import kotlin.Throwable
import kotlin.Throws
import kotlin.arrayOf
import kotlin.plus
import kotlin.toString
import android.graphics.drawable.GradientDrawable
import androidx.cardview.widget.CardView

class AddRemarkActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "AddRemarkActivity"
    lateinit var dbHelper: DBHandler
    private var strCallStatus: String? = ""
    private var strRisktype: String? = ""
    private var transDate: String? = null
    private var nxtDate: String? = null
    private var tvcustname: TextView? = null
    private var tvaccno: TextView? = null
    private var tvmemberno: TextView? = null
    private var imacustnote: ImageView? = null
    private var imagentnote: ImageView? = null
    private var immaster: ImageView? = null
    private var imagentsave: ImageView? = null
    private var imcustsave: ImageView? = null
    private var im_down: LinearLayout? = null
    var Accno: String = ""
    var Custname: String = ""
    var MemberNo: String = ""
    private var mYear: Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    var dateValue: Date? = null
    var shortTimeStr: String? = ""
    var datevalue: String? = ""
    var callDuration: String? = ""
    var siteVisit: String? = "0"
    var cNotice: Int? = 0
    var ack: String? = "0"
    var SubModule: String = ""
    var FK_Account: String = ""
    var ReqTypeMode: String = ""
    var CallType: String = ""
    var dircode: Int? = null
    var dir: String? = null
    var AudioFile: String = ""
    var dateFormatGmt: SimpleDateFormat? = null
    var request: Boolean? = null
    private var progressDialog: ProgressDialog? = null
    private var transTime: String? = null
    private var result: Boolean? = null
    var jsnarray = JSONArray()
    var SaveNote: String = "false"
    var RemarksType: String = "2"
    var RemarksMode: String = "1"
    lateinit var AgentNoteArrayList: JSONArray
    lateinit var CustomerNoteArrayList: JSONArray
    private var textlength = 0
    private var etxtsearch: EditText? = null
    private var list_view: ListView? = null
    private var array_sort = ArrayList<AgentNoteModel>()
    private var agentNote_ArrayList = ArrayList<AgentNoteModel>()
    private var sadapter: AgentNoteListAdapter? = null
    private var arraysort = ArrayList<CustomerNoteModel>()
    private var customerNote_ArrayList = ArrayList<CustomerNoteModel>()
    private var adapter: CustomerNoteListAdapter? = null
    private var switchlang: Switch? = null
    private var agentswitchlang: Switch? = null
    private var customerswitchlang: Switch? = null
    private var tl_adminReview: TextInputLayout? = null
    private var tv_adminReview: TextInputEditText? = null
    var adminReview: String? = "0"

    private var callDurationKeyListener: KeyListener? = null
    var RemarksTypeParty: String = "2"
    var RemarksTypeUser: String = "2"
    var SaveNoteParty: String = "false"
    var SaveNoteUser: String = "false"

    private var personalJobDet: String? = null
    private var ID_Customer: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark)
        callDurationKeyListener = tv_CallDuration.keyListener
        Log.v("sdfsdfdsfd", "in")
        try {
            Accno = intent.getStringExtra("AccountNo")!!
            Custname = intent.getStringExtra("Custname")!!
            personalJobDet = intent.getStringExtra("personalJobjArrayList")
            ID_Customer = intent.getStringExtra("ID_Customer")
            Log.v("sfsdfsdfd", "ID_Customer " + ID_Customer)
            val listString1 = intent.getStringExtra("personalJobjArrayList")
            val list2 = JSONArray(listString1)
            val jsonObject: JSONObject = list2.getJSONObject(0)
            val memberno = jsonObject.get("ShaNumber")
            MemberNo = memberno.toString()
            if (intent.getStringExtra("audiofile") != null) {
                AudioFile = intent.getStringExtra("audiofile")!!
            } else {
                AudioFile = "";
            }

            Log.e(TAG, "Accno           212212001 " + Accno)
            Log.e(TAG, "customername    212212002 " + Custname)
            Log.e(TAG, "ID_Customer     212212003 " + ID_Customer)
            Log.e(TAG, "ShaNumber       212212004 " + MemberNo)
            Log.e(TAG, "AudioFile       212212005 " + AudioFile)
            Log.e(TAG, "JobjArrayList   212212006 " + list2)

        } catch (e: Exception) {
            Log.e(TAG, "Exception   162   " + e.toString())
        }


        tvcustname = findViewById(R.id.tvcustname)
        tvaccno = findViewById(R.id.tvaccno)
        tvmemberno = findViewById(R.id.tvmemberno)
        imacustnote = findViewById(R.id.imacustnote)
        imagentnote = findViewById(R.id.imagentnote)
        immaster = findViewById(R.id.immaster)
        imagentsave = findViewById(R.id.imagentsave)
        imcustsave = findViewById(R.id.imcustsave)
        im_down = findViewById(R.id.im_down)
        tv_adminReview = findViewById(R.id.tv_adminReview)
        tl_adminReview = findViewById(R.id.tl_adminReview)

        imacustnote!!.setOnClickListener(this)
        imagentnote!!.setOnClickListener(this)
        im_down!!.setOnClickListener(this)
        immaster!!.setOnClickListener(this)
        imagentsave!!.setOnClickListener(this)
        imcustsave!!.setOnClickListener(this)

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : " + Accno
        tvmemberno!!.text = "[ Member No : " + MemberNo + " ]"
        SubModule = intent.getStringExtra("SubModule")!!
        FK_Account = intent.getStringExtra("FK_Account")!!
        request = intent.getBooleanExtra("Request", false)
        ReqTypeMode = intent.getStringExtra("ReqTypeMode")!!
        CallType = intent.getStringExtra("CallType")!!


        Log.e(TAG, "request   194   " + request)
        setcallInfoPref()
        if (request == true) {
            Log.e(TAG, "request   1941   " + request)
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


        } else if (request == false) {
            Log.e(TAG, "request   1942   " + request)
            tv_CallDuration.keyListener = null
            // getCallHystory()
            getCallDetails()
        }
        setRegViews()
        applyColorTheme()
        ChecknGoOffLine()
        tv_agentnote.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {

            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
//                if (cBoxAbove.isChecked) {
//                    tv_custnote.text = tv_agentnote.text
//                }


                // cBoxAbove.isChecked = false
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                val strAgeNote = tv_agentnote.text.toString()
                if (strAgeNote.equals("")) {
                    if (RemarksMode.equals("0")) {
                        RemarksMode = "1"
                        immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                        tv_custnote.setText("")
                    }

                }

                if (RemarksMode.equals("0")) {
                    tv_custnote.text = tv_agentnote.text
                }
            }
        })

        tv_custnote.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
                //  RemarksMode = "1"


            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                val strAgeNote = tv_agentnote.text.toString()
                val strCusNote = tv_custnote.text.toString()

                if (!strAgeNote.equals("")) {
                    if (strAgeNote.equals(strCusNote)) {
                        RemarksMode = "0"
                        immaster!!.setColorFilter(getResources().getColor(R.color.colorPrimary));
                    } else {
                        RemarksMode = "1"
                        immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                    }
                }


            }
        })


        agentswitchlang = findViewById<View>(R.id.agentswitchlang) as Switch

        agentswitchlang!!.setText("E")
        agentswitchlang!!.setOnCheckedChangeListener { v, isChecked ->
            if (isChecked) {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "1"
                RemarksTypeParty = "1"
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                tv_agentnote.setText("")
                // tv_custnote.setText("")
                til_agentnote.hint = "ഏജൻറ് നോട്ട് * "
                //  til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_agentnote.setTypeface(face)
                agentswitchlang!!.setText("മ")

                //   tv_custnote.setTypeface(face)
            } else {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "2"
                RemarksTypeParty = "2"
                tv_agentnote.setText("")
                //  tv_custnote.setText("")
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                til_agentnote.hint = "Agent Note * "
                // til_custnote.hint = "Customer Note "
                val face = Typeface.createFromAsset(assets, "english.ttf")
                tv_agentnote.setTypeface(face)
                agentswitchlang!!.setText("E")
                //  tv_custnote.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsEnglish)
//                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
//                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

            }
        }


        customerswitchlang = findViewById<View>(R.id.customerswitchlang) as Switch
        customerswitchlang!!.setText("E")
        customerswitchlang!!.setOnCheckedChangeListener { v, isChecked ->
            if (isChecked) {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "1"
                RemarksTypeUser = "1"
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                tv_custnote.setText("")
                til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_custnote.setTypeface(face)
                customerswitchlang!!.setText("മ")
            } else {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                RemarksType = "2"
                RemarksTypeUser = "2"
                tv_custnote.setText("")
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                til_custnote.hint = "Customer Note "
                val face = Typeface.createFromAsset(assets, "english.ttf")
                customerswitchlang!!.setText("E")
                tv_custnote.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsEnglish)
//                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
//                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

            }
        }


    }

    private fun ChecknGoOffLine() {
        when (ConnectivityUtils.isConnected(this!!)) {
            true -> {

            }

            false -> {
                try {

                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                        this@AddRemarkActivity,
                        R.style.MyDialogTheme
                    )
                    dialogBuilder.setMessage("No internet connection!!. Make sure that Wi-Fi or mobile data is turned on, then try again")
                        .setCancelable(false)
                        .setPositiveButton(
                            "Go To Offline",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                                val intOffline = Intent(
                                    applicationContext,
                                    OfflineCallRemarkActivity::class.java
                                )
                                intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                intOffline.putExtra("FK_Account", FK_Account)
                                intent.putExtra("personalJobjArrayList", personalJobDet)
                                intOffline.putExtra("SubModule", SubModule)
                                intOffline.putExtra("Custname", Custname)
                                intOffline.putExtra("AccountNo", Accno)
                                intOffline.putExtra("Request", false)
                                // intOffline.putExtra("Request", isRecord)
                                intOffline.putExtra("CallType", CallType)
                                intOffline.putExtra("ReqTypeMode", "1")
                                applicationContext.startActivity(intOffline)
                                finish()

                            })
                        .setNegativeButton(
                            "Retry",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                                ChecknGoOffLine()
                            })
                        .setNeutralButton(
                            "Cancel",
                            DialogInterface.OnClickListener { dialog, which ->
                                dialog.dismiss()
                                finish()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.BLUE)
                    val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                    nbutton.setTextColor(Color.BLUE)
                    val pnubutton = alert.getButton(DialogInterface.BUTTON_NEUTRAL)
                    pnubutton.setTextColor(Color.BLUE)


//                    val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
//                    builder.setCancelable(false)
//                    val inflater1 =getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//                    val layout = inflater1.inflate(R.layout.go_offline_popup, null)
//
//                    val tv_retry  = layout.findViewById<TextView>(R.id.tv_retry)
//                    val tv_offline  = layout.findViewById<TextView>(R.id.tv_offline)
//                    builder.setView(layout)
//                    val alertDialog = builder.create()
//                    tv_retry.setOnClickListener {
//                        alertDialog.dismiss()
//                        ChecknGoOffLine()
//                    }
//                    tv_offline.setOnClickListener {
//                        alertDialog.dismiss()
//                        val intOffline = Intent(applicationContext, OfflineCallRemarkActivity::class.java)
//                        intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                        intOffline.putExtra("FK_Account", FK_Account)
//                        intent.putExtra("personalJobjArrayList", personalJobDet)
//                        intOffline.putExtra("SubModule", SubModule)
//                        intOffline.putExtra("Custname", Custname)
//                        intOffline.putExtra("AccountNo", Accno)
//                        intOffline.putExtra("Request", false)
//                        // intOffline.putExtra("Request", isRecord)
//                        intOffline.putExtra("CallType", "1")
//                        intOffline.putExtra("ReqTypeMode", "1")
//                        applicationContext.startActivity(intOffline)
//                        finish()
//                    }
//
//
//                    alertDialog.show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }


            }
        }
    }

    private fun getCallDetails() {
        var context: Context
        val sb = StringBuffer()


        try {
            try {
                val managedCursor: Cursor

                managedCursor =
                    contentResolver.query(
                        CallLog.Calls.CONTENT_URI,
                        null,
                        null,
                        null,
                        CallLog.Calls.DATE + " DESC limit 1;"
                    )!!
                //   Log.i("CURSOR", managedCursor.toString())

                val number = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                val type = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                val date = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                val duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                sb.append("Call Details :" + date)

                while (managedCursor.moveToNext()) {
                    val rowDataCall = HashMap<String, String>()

                    val phNumber = managedCursor.getString(number)
                    val callType = managedCursor.getString(type)
                    val callDate = managedCursor.getString(date)
                    val callDayTime = Date(java.lang.Long.valueOf(callDate)).toString()
                    Log.e("CALLDATE  4041   ", callDayTime);
                    // long timestamp = convertDateToTimestamp(callDayTime);
                    // long timestamp = convertDateToTimestamp(callDayTime);
                    val callDuration = managedCursor.getString(duration)
                    Log.e("CALLDURATION  4042   ", callDuration);
                    var dir: String? = null
                    val dircode = callType.toInt()
                    when (dircode) {
                        CallLog.Calls.OUTGOING_TYPE -> dir = "OUTGOING"
                        CallLog.Calls.INCOMING_TYPE -> dir = "INCOMING"
                        CallLog.Calls.MISSED_TYPE -> dir = "MISSED"
                    }
                    sb.append("\nPhone Number:--- $phNumber \nCall Type:--- $dir \nCall Date:--- $callDayTime \nCall duration in sec :--- $callDuration")
                    sb.append("\n----------------------------------")


                    var date: Date? = null
                    val formatter = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
                    val temp = callDayTime
                    try {
                        date = formatter.parse(temp)
                        val sdf = SimpleDateFormat("hh:mm aa")
                        shortTimeStr = sdf.format(date)
                        Log.e("formated date ", date.toString() + "")
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }


                    val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                    tv_date.setText(formateDate)
                    tv_time.setText(shortTimeStr)

                    tv_CallDuration.setText(callDuration/*+"(in Second)"*/)
                    if (callDuration.equals("0")) {
                        strCallStatus = "2"
                        tv_callStatus.setText("Not Connected")
                    } else {
                        strCallStatus = "1"
                        tv_callStatus.setText("Attended")

                    }

                    if (dir == "MISSED") {
                        strCallStatus = "3"
                        tv_callStatus.setText("Not Attended")

                    }

                }
                managedCursor.close()
                System.out.println(sb)
            } catch (e: Exception) {
                try {
                    val managedCursor: Cursor
                    managedCursor = getContentResolver().query(
                        CallLog.Calls.CONTENT_URI.buildUpon()
                            .appendQueryParameter(LIMIT_PARAM_KEY, "1")
                            .build(),
                        null, null, null, CallLog.Calls.DATE + " DESC"
                    )!!


                    val number1 = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                    val type1 = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                    val date1 = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                    val duration1 = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                    sb.append("Call Details1 :" + date1)

                    if (date1 == 19) {
                        try {
                            val managedCursor =
                                managedQuery(CallLog.Calls.CONTENT_URI, null, null, null, null)

                            val number2 = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                            val type2 = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                            val date2 = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                            val duration2 = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                            sb.append("Call Details2 :")

                            while (managedCursor.moveToNext()) {
                                val rowDataCall = HashMap<String, String>()

                                val phNumber2 = managedCursor.getString(number2)
                                val callType2 = managedCursor.getString(type2)
                                val callDate2 = managedCursor.getString(date2)
                                val callDayTime2 =
                                    Date(java.lang.Long.valueOf(callDate2)).toString()
                                Log.e("CALLDATE2  501   ", callDayTime2);
                                // long timestamp = convertDateToTimestamp(callDayTime);
                                // long timestamp = convertDateToTimestamp(callDayTime);
                                val callDuration2 = managedCursor.getString(duration2)
                                var dir2: String? = null
                                val dircode2 = callType2.toInt()
                                when (dircode2) {
                                    CallLog.Calls.OUTGOING_TYPE -> dir2 = "OUTGOING"
                                    CallLog.Calls.INCOMING_TYPE -> dir2 = "INCOMING"
                                    CallLog.Calls.MISSED_TYPE -> dir2 = "MISSED"
                                }
                                sb.append("\nPhone Number2:--- $phNumber2 \nCall Type2:--- $dir2 \nCall Date2:--- $callDayTime2 \nCall duration in sec2 :--- $callDuration2")
                                sb.append("\n----------------------------------")


                                var date: Date? = null
                                val formatter = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
                                val temp = callDayTime2
                                try {
                                    date = formatter.parse(temp)
                                    val sdf = SimpleDateFormat("hh:mm aa")
                                    shortTimeStr = sdf.format(date)
                                    Log.e("formated date ", date.toString() + "")
                                } catch (e: ParseException) {
                                    e.printStackTrace()
                                }

                                val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                                tv_date.setText(formateDate)
                                tv_time.setText(shortTimeStr)
                                Log.e("callDuration2  501   ", callDuration2);
                                tv_CallDuration.setText(callDuration2)
                                if (callDuration2.equals("0")) {
                                    strCallStatus = "2"
                                    tv_callStatus.setText("Not Connected")
                                } else {
                                    strCallStatus = "1"
                                    tv_callStatus.setText("Attended")

                                }

                                if (dir2 == "MISSED") {
                                    strCallStatus = "3"
                                    tv_callStatus.setText("Not Attended")

                                }

                            }
                            managedCursor.close()
                            System.out.println(sb)
                            Log.e("sb date  554    ", sb.toString())
                        } catch (e: SecurityException) {
                            // tv_callStatus.setText("Not Connected")
                        }


                    } else {
                        while (managedCursor.moveToNext()) {
                            val rowDataCall = HashMap<String, String>()

                            val phNumber1 = managedCursor.getString(number1)
                            val callType1 = managedCursor.getString(type1)
                            val callDate1 = managedCursor.getString(date1)
                            val callDayTime1 = Date(java.lang.Long.valueOf(callDate1)).toString()
                            Log.e("CALLDATE  572   ", callDayTime1);
                            // long timestamp = convertDateToTimestamp(callDayTime);
                            // long timestamp = convertDateToTimestamp(callDayTime);
                            val callDuration1 = managedCursor.getString(duration1)
                            var dir1: String? = null
                            val dircode1 = callType1.toInt()
                            when (dircode1) {
                                CallLog.Calls.OUTGOING_TYPE -> dir1 = "OUTGOING"
                                CallLog.Calls.INCOMING_TYPE -> dir1 = "INCOMING"
                                CallLog.Calls.MISSED_TYPE -> dir1 = "MISSED"
                            }
                            sb.append("\nPhone Number1:--- $phNumber1 \nCall Type1:--- $dir1 \nCall Date1:--- $callDayTime1 \nCall duration in sec :--- $callDuration1")
                            sb.append("\n----------------------------------")


                            val c = Calendar.getInstance().time
                            println("Current time => $c")

                            val df = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
                            val formattedDate1 = df.format(c)

                            Log.i("CALLS", callDate1 + "\n" + formattedDate1)

                            var date: Date? = null
                            val formatter = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
                            val temp = callDayTime1
                            try {
                                date = formatter.parse(temp)
                                val sdf = SimpleDateFormat("hh:mm aa")
                                shortTimeStr = sdf.format(date)
                                Log.e("formated date ", date.toString() + "")
                            } catch (e: ParseException) {
                                e.printStackTrace()
                                val formatter = SimpleDateFormat(
                                    "EEE MMM dd HH:mm:ss zzzz yyyy",
                                    Locale.ENGLISH
                                )
                                try {
                                    date = formatter.parse(temp)
                                    Log.e("formated date 7052   ", date.toString() + "")
                                    val sdf = SimpleDateFormat("hh:mm aa")
                                    shortTimeStr = sdf.format(date)
                                    Log.e("formated date 7053   ", date.toString() + "")
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }


                            val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                            tv_date.setText(formateDate)
                            tv_time.setText(shortTimeStr)
                            Log.e("callDuration1  572   ", callDuration1);
                            tv_CallDuration.setText(callDuration1/*+"(in Second)"*/)
                            if (callDuration1.equals("0")) {
                                strCallStatus = "2"
                                tv_callStatus.setText("Not Connected")
                            } else {
                                strCallStatus = "1"
                                tv_callStatus.setText("Attended")

                            }

                            if (dir1 == "MISSED") {
                                strCallStatus = "3"
                                tv_callStatus.setText("Not Attended")

                            }


                        }
                        managedCursor.close()
                        System.out.println(sb)

                    }

                } catch (e: Exception) {
                    //  tv_callStatus.setText("Not Connected")
                }
            }
        } catch (e: Exception) {
            try {
                val managedCursor: Cursor
                managedCursor = getContentResolver().query(
                    CallLog.Calls.CONTENT_URI.buildUpon().appendQueryParameter(LIMIT_PARAM_KEY, "1")
                        .build(),
                    null, null, null, CallLog.Calls.DATE + " DESC"
                )!!


                val number1 = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                val type1 = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                val date1 = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                val duration1 = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                sb.append("Call Details1 :" + date1)

                if (date1 == 19) {
                    try {
                        val managedCursor =
                            managedQuery(CallLog.Calls.CONTENT_URI, null, null, null, null)

                        val number2 = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                        val type2 = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                        val date2 = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                        val duration2 = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                        sb.append("Call Details2 :")

                        while (managedCursor.moveToNext()) {
                            val rowDataCall = HashMap<String, String>()

                            val phNumber2 = managedCursor.getString(number2)
                            val callType2 = managedCursor.getString(type2)
                            val callDate2 = managedCursor.getString(date2)
                            val callDayTime2 = Date(java.lang.Long.valueOf(callDate2)).toString()
                            Log.e("CALLDATE2  501   ", callDayTime2);
                            // long timestamp = convertDateToTimestamp(callDayTime);
                            // long timestamp = convertDateToTimestamp(callDayTime);
                            val callDuration2 = managedCursor.getString(duration2)
                            var dir2: String? = null
                            val dircode2 = callType2.toInt()
                            when (dircode2) {
                                CallLog.Calls.OUTGOING_TYPE -> dir2 = "OUTGOING"
                                CallLog.Calls.INCOMING_TYPE -> dir2 = "INCOMING"
                                CallLog.Calls.MISSED_TYPE -> dir2 = "MISSED"
                            }
                            sb.append("\nPhone Number2:--- $phNumber2 \nCall Type2:--- $dir2 \nCall Date2:--- $callDayTime2 \nCall duration in sec2 :--- $callDuration2")
                            sb.append("\n----------------------------------")


                            var date: Date? = null
                            val formatter = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
                            val temp = callDayTime2
                            try {
                                date = formatter.parse(temp)
                                val sdf = SimpleDateFormat("hh:mm aa")
                                shortTimeStr = sdf.format(date)
                                Log.e("formated date ", date.toString() + "")
                            } catch (e: ParseException) {
                                e.printStackTrace()
                            }


                            val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                            tv_date.setText(formateDate)
                            tv_time.setText(shortTimeStr)
                            Log.e("callDuration2  501   ", callDuration2);
                            tv_CallDuration.setText(callDuration2)
                            if (callDuration2.equals("0")) {
                                strCallStatus = "2"
                                tv_callStatus.setText("Not Connected")
                            } else {
                                strCallStatus = "1"
                                tv_callStatus.setText("Attended")

                            }

                            if (dir2 == "MISSED") {
                                strCallStatus = "3"
                                tv_callStatus.setText("Not Attended")

                            }

                        }
                        managedCursor.close()
                        System.out.println(sb)
                        Log.e("sb date  554    ", sb.toString())
                    } catch (e: SecurityException) {
                        // tv_callStatus.setText("Not Connected")
                    }


                } else {
                    while (managedCursor.moveToNext()) {
                        val rowDataCall = HashMap<String, String>()

                        val phNumber1 = managedCursor.getString(number1)
                        val callType1 = managedCursor.getString(type1)
                        val callDate1 = managedCursor.getString(date1)
                        val callDayTime1 = Date(java.lang.Long.valueOf(callDate1)).toString()
                        Log.e("CALLDATE  572   ", callDayTime1);
                        // long timestamp = convertDateToTimestamp(callDayTime);
                        // long timestamp = convertDateToTimestamp(callDayTime);
                        val callDuration1 = managedCursor.getString(duration1)
                        var dir1: String? = null
                        val dircode1 = callType1.toInt()
                        when (dircode1) {
                            CallLog.Calls.OUTGOING_TYPE -> dir1 = "OUTGOING"
                            CallLog.Calls.INCOMING_TYPE -> dir1 = "INCOMING"
                            CallLog.Calls.MISSED_TYPE -> dir1 = "MISSED"
                        }
                        sb.append("\nPhone Number1:--- $phNumber1 \nCall Type1:--- $dir1 \nCall Date1:--- $callDayTime1 \nCall duration in sec :--- $callDuration1")
                        sb.append("\n----------------------------------")


                        val c = Calendar.getInstance().time
                        println("Current time => $c")

                        val df = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
                        val formattedDate1 = df.format(c)

                        Log.i("CALLS", callDate1 + "\n" + formattedDate1)

                        var date: Date? = null
                        val formatter = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
                        val temp = callDayTime1
                        try {
                            date = formatter.parse(temp)
                            val sdf = SimpleDateFormat("hh:mm aa")
                            shortTimeStr = sdf.format(date)
                            Log.e("formated date ", date.toString() + "")
                        } catch (e: ParseException) {
                            val formatter =
                                SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy", Locale.ENGLISH)
                            try {
                                date = formatter.parse(temp)
                                Log.e("formated date 7052   ", date.toString() + "")
                                val sdf = SimpleDateFormat("hh:mm aa")
                                shortTimeStr = sdf.format(date)
                                Log.e("formated date 7053   ", date.toString() + "")
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }


                        val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                        tv_date.setText(formateDate)
                        tv_time.setText(shortTimeStr)
                        Log.e("callDuration1  572   ", callDuration1);
                        tv_CallDuration.setText(callDuration1/*+"(in Second)"*/)
                        if (callDuration1.equals("0")) {
                            strCallStatus = "2"
                            tv_callStatus.setText("Not Connected")
                        } else {
                            strCallStatus = "1"
                            tv_callStatus.setText("Attended")

                        }

                        if (dir1 == "MISSED") {
                            strCallStatus = "3"
                            tv_callStatus.setText("Not Attended")

                        }


                    }
                    managedCursor.close()
                    System.out.println(sb)

                }

            } catch (e: Exception) {
                //  tv_callStatus.setText("Not Connected")
            }


            /*      tv_date.text!!.clear()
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
               e.printStackTrace()*/


        }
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

            R.id.imagentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getAgentNote()
            }

            R.id.imacustnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getCustomerNote()
            }

            R.id.im_down, R.id.immaster -> {
                Log.e(TAG, "immaster  351  " + RemarksMode)
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)

                val txt = tv_agentnote.text.toString()
                Log.e(TAG, "RemarksByUser   357   " + RemarksTypeParty + "   " + txt)
                if (RemarksMode.equals("1")) {
                    RemarksMode = "0"
                    //  tv_custnote.isEnabled = false
                    immaster!!.setColorFilter(getResources().getColor(R.color.colorPrimary));

                    if (RemarksTypeParty.equals("1")) {
                        til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                        val face = Typeface.createFromAsset(assets, "karthika.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = true
                        tv_custnote.setText(txt)
                    }

                    if (RemarksTypeParty.equals("2")) {
                        til_custnote.hint = "Customer Note "
                        val face = Typeface.createFromAsset(assets, "english.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = false
                        tv_custnote.setText(txt)
                    }
                } else {
                    immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                    RemarksMode = "1"
                    tv_custnote.isEnabled = true

                    if (RemarksTypeParty.equals("1")) {
                        til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                        val face = Typeface.createFromAsset(assets, "karthika.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = true
                        tv_custnote.setText("")
                    }

                    if (RemarksTypeParty.equals("2")) {
                        til_custnote.hint = "Customer Note "
                        val face = Typeface.createFromAsset(assets, "english.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = false
                        tv_custnote.setText("")
                    }
                }


                // tv_custnote.isEnabled = false

            }

            R.id.chkReview -> {
                Log.v("sfsdfsdd", "review Clicked")
                Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity, v)
                if (chkReview.isChecked) {
                    tl_adminReview!!.visibility = View.VISIBLE
                    adminReview = "1"
                } else {
                    tl_adminReview!!.visibility = View.GONE
                    tv_adminReview!!.setText("")
                    adminReview = "0"
                }
            }

            R.id.imagentsave -> {
                //    imagentsave!!.colorFilter = resources.getColor()
                if (SaveNoteParty.equals("false")) {
                    imagentsave!!.setColorFilter(getResources().getColor(R.color.colorPrimary));
                    SaveNoteParty = "true"
                } else {
                    imagentsave!!.setColorFilter(getResources().getColor(R.color.greydark));
                    SaveNoteParty = "false"
                }

            }

            R.id.imcustsave -> {
                if (SaveNoteUser.equals("false")) {
                    imcustsave!!.setColorFilter(getResources().getColor(R.color.colorPrimary));
                    SaveNoteUser = "true"
                } else {
                    imcustsave!!.setColorFilter(getResources().getColor(R.color.greydark));
                    SaveNoteUser = "false"
                }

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
                        // RemarksMode = "0"
                    }
                } else {
                    tv_custnote.setText("")
                    tv_custnote.isEnabled = true
                    //  RemarksMode = "1"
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

        if (strCallStatus!!.isEmpty()) {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
        } else if (tv_agentnote.text.toString().trim().isEmpty()) {
            tv_agentnote.error = "Please Enter Agent Note"
        } else if (adminReview.equals("1") && tv_adminReview!!.text!!.length == 0) {
            Log.v("sfsdfsdfs", "in")
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@AddRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Please Enter Review Reason")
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
            offlineActions()
        }


    }

    fun offlineActions() {
        dbHelper = DBHandler(this)
        if (ArrayList(dbHelper.readAllData()).size == 0) {

            Log.e(
                TAG, "requestObject1 792   "
                        + "\n" + "RemarksTypeParty   " + RemarksTypeParty
                        + "\n" + "tv_agentnote   " + tv_agentnote.text.toString()
                        + "\n" + "RemarksTypeParty   " + RemarksTypeUser
                        + "\n" + "tv_custnote   " + tv_custnote.text.toString()
                        + "\n" + "SaveNoteParty   " + SaveNoteParty
                        + "\n" + "SaveNoteUser   " + SaveNoteUser
                        + "\n" + "RemarksMode   " + RemarksMode
            )


            saveDataItems()
        } else {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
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

    @SuppressLint("Range")
    private fun syncData() {
        when (ConnectivityUtils.isConnected(this!!)) {
            true -> {
                try {
                    val CommonAPIpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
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
                    var token1: String = ""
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
                        token1 = TokenSP.getString("Token", null)!!
                        /* val sharedPref  =  getSharedPreferences(Config.SHARED_PREF1, 0)
                         requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))*/
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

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
                                    jsonObject1.put(
                                        "SaveNoteUser",
                                        cursor.getString(cursor.getColumnIndex("savenoteparty"))
                                    )
                                    jsonObject1.put(
                                        "RemarksTypeUser",
                                        cursor.getString(cursor.getColumnIndex("remarktypeparty"))
                                    )
                                    jsonObject1.put(
                                        "RemarksTypeParty",
                                        cursor.getString(cursor.getColumnIndex("remarktypeuser"))
                                    )
                                    jsonObject1.put(
                                        "RemarksMode",
                                        cursor.getString(cursor.getColumnIndex("remarkmode"))
                                    )
                                    jsonObject1.put(
                                        "SaveNoteParty",
                                        cursor.getString(cursor.getColumnIndex("savenoteuser"))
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
                    val call = apiService.getUpdateOffLineDataInfo("perfect_url", token1, body)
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
                                                customermessage = jsonObject.getString("customermessage"),
                                                savenoteparty = jsonObject.getString("savenoteparty"),
                                                savenoteuser = jsonObject.getString("savenoteuser"),
                                                remarktypeparty = jsonObject.getString("remarktypeparty"),
                                                remarktypeuser = jsonObject.getString("remarktypeuser"),
                                                remarkmode = jsonObject.getString("remarkmode")
                                            )
                                        )
                                    }
                                    dbHelper.deleteSiteVisitData()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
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
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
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
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getCallHystory() {
        try {
            val sb = StringBuffer()
            val contacts = CallLog.Calls.CONTENT_URI
            /* val managedCursor = getContentResolver().query(
                 CallLog.Calls.CONTENT_URI.buildUpon().appendQueryParameter(LIMIT_PARAM_KEY, "1")
                     .build(),
                 null, null, null, null);*/

            val managedCursor =
                contentResolver.query(CallLog.Calls.CONTENT_URI, null, null, null, null)
            /* val managedCursor: Cursor = managedQuery(
                 CallLog.Calls.CONTENT_URI,
                 null,
                 null,
                 null,
                 null
             )*/
            //  val managedCursor: Cursor = managedQuery(CallLog.Calls.CONTENT_URI, null, null, null, null)
            /*val managedCursor = applicationContext.contentResolver
                    .query(
                            contacts,
                            null,
                            null,
                            null,
                            CallLog.Calls.DATE + " DESC limit 1;"
                    )*/
            val number = managedCursor!!.getColumnIndex(CallLog.Calls.NUMBER)
            val type = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
            val date = managedCursor.getColumnIndex(CallLog.Calls.DATE)
            val duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
            sb.append("Call Log :")
            while (managedCursor.moveToNext()) {
                val phNumber = managedCursor.getString(number)
                val callType = managedCursor.getString(type)
                val callDate = managedCursor.getString(date)
                val callDayTime = Date(Long.valueOf(callDate))
                callDuration = managedCursor.getString(duration)
                var dir: String? = null
                dircode = callType.toInt()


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
                Log.i("calldetl", callDuration + "\n" + dircode + "\n" + callType)
                if (callDuration.equals("0")) {
                    // strCallStatus = "3"
                    strCallStatus = "2"
                    tv_callStatus.setText("Not Connected")


                } else if (!callDuration.equals("0") && dir == "OUTGOING") {
                    //  strCallStatus = "2"
                    strCallStatus = "3"
                    tv_callStatus.setText("Not Attended")

                } else if (!callDuration.equals("0") && dir == "Rejected") {
                    //  strCallStatus = "2"
                    strCallStatus = "3"
                    tv_callStatus.setText("Not Attended")

                } else {
                    strCallStatus = "1"
                    tv_callStatus.setText("Attended")
                }
                if (dir != null) {
                    Log.i("DIR", dir)
                }


            }
        } catch (e: Exception) {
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
        chkReview.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        tv_custdate.setOnClickListener(this)
//        cBoxeng.setOnClickListener(this)
//        cBoxmal.setOnClickListener(this)
        cBoxSave.setOnClickListener(this)
        cBoxAbove.setOnClickListener(this)
        tv_agentnote.setOnClickListener(this)
        tv_custnote.setOnClickListener(this)
        tv_date.keyListener = null
        tv_time.keyListener = null
        tv_callStatus.keyListener = null
        tv_risk.keyListener = null
        tv_custdate.keyListener = null

        // Language bar tap zones
        findViewById<android.view.View>(R.id.llTapEnglish)?.setOnClickListener {
            agentswitchlang?.isChecked = false
            customerswitchlang?.isChecked = false
            updateLangBar(false)
        }
        findViewById<android.view.View>(R.id.llTapMalayalam)?.setOnClickListener {
            agentswitchlang?.isChecked = true
            customerswitchlang?.isChecked = true
            updateLangBar(true)
        }
        updateLangBar(false) // default: English active
    }

    private fun dateSelector1() {
        showReminderDatePicker(tv_custdate)
    }

    private fun dateSelector2() {
        showReminderDatePicker(tv_date)
    }

    private fun showReminderDatePicker(targetView: TextView) {
        val layout = LayoutInflater.from(this).inflate(R.layout.addremark_date_picker_popup, null)
        val selectedDateField = layout.findViewById<EditText>(R.id.etdate)
        val calendarPanel = layout.findViewById<LinearLayout>(R.id.ll_reminder_calendar)
        val calendarDays = layout.findViewById<LinearLayout>(R.id.ll_calendar_days)
        val calendarMonth = layout.findViewById<TextView>(R.id.tv_calendar_month)
        val calendarYear = layout.findViewById<TextView>(R.id.tv_calendar_year)
        val calendarPrev = layout.findViewById<TextView>(R.id.tv_calendar_prev)
        val calendarNext = layout.findViewById<TextView>(R.id.tv_calendar_next)
        val dateReset = layout.findViewById<TextView>(R.id.tv_date_reset)
        val dateOk = layout.findViewById<TextView>(R.id.tv_date_ok)
        val bottomSheetDialog = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        bottomSheetDialog.setContentView(layout)

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val selectedDate = Calendar.getInstance()
        val visibleMonth = Calendar.getInstance()
        val currentText = targetView.text?.toString()?.trim().orEmpty()
        if (currentText.isNotEmpty()) {
            try {
                selectedDate.time = SimpleDateFormat("dd-MM-yyyy", Locale.US).parse(currentText) ?: selectedDate.time
                visibleMonth.time = selectedDate.time
            } catch (e: Exception) {
                try {
                    selectedDate.time = SimpleDateFormat("d-M-yyyy", Locale.US).parse(currentText) ?: selectedDate.time
                    visibleMonth.time = selectedDate.time
                } catch (ignored: Exception) {
                }
            }
        }

        fun formatSelectedDate() {
            selectedDateField.setText(SimpleDateFormat("dd-MM-yyyy", Locale.US).format(selectedDate.time))
        }

        fun isSelectedDay(dayOfMonth: Int): Boolean {
            return selectedDate.get(Calendar.YEAR) == visibleMonth.get(Calendar.YEAR)
                    && selectedDate.get(Calendar.MONTH) == visibleMonth.get(Calendar.MONTH)
                    && selectedDate.get(Calendar.DAY_OF_MONTH) == dayOfMonth
        }

        fun renderCalendar() {
            calendarMonth.text = SimpleDateFormat("MMMM", Locale.US).format(visibleMonth.time)
            calendarYear.text = SimpleDateFormat("yyyy", Locale.US).format(visibleMonth.time)
            calendarDays.removeAllViews()

            val firstDayOfMonth = visibleMonth.clone() as Calendar
            firstDayOfMonth.set(Calendar.DAY_OF_MONTH, 1)
            val daysInMonth = firstDayOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            val leadingEmptyDays = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
            val totalCells = leadingEmptyDays + daysInMonth
            val rowCount = Math.ceil(totalCells / 7.0).toInt()
            var currentDay = 1
            val isDark = ThemeManager.isDarkMode(this@AddRemarkActivity)
            val normalTextColor = Color.parseColor(if (isDark) "#E8EDF5" else "#1C2530")
            val disabledTextColor = Color.parseColor(if (isDark) "#4A6A8A" else "#C0CAD6")

            for (rowIndex in 0 until rowCount) {
                val row = LinearLayout(this@AddRemarkActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    weightSum = 7f
                }
                calendarDays.addView(
                    row,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (32 * resources.displayMetrics.density).toInt()
                    )
                )

                for (columnIndex in 0 until 7) {
                    val cellIndex = rowIndex * 7 + columnIndex
                    val dayCell = TextView(this@AddRemarkActivity).apply {
                        gravity = android.view.Gravity.CENTER
                        textSize = 12f
                        setTextColor(normalTextColor)
                    }
                    row.addView(dayCell, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))

                    if (cellIndex >= leadingEmptyDays && currentDay <= daysInMonth) {
                        val dayOfMonth = currentDay
                        val cellDate = visibleMonth.clone() as Calendar
                        cellDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        cellDate.set(Calendar.HOUR_OF_DAY, 0)
                        cellDate.set(Calendar.MINUTE, 0)
                        cellDate.set(Calendar.SECOND, 0)
                        cellDate.set(Calendar.MILLISECOND, 0)
                        val isPastDate = cellDate.before(today)

                        dayCell.text = dayOfMonth.toString()
                        when {
                            isSelectedDay(dayOfMonth) -> {
                                dayCell.setTextColor(Color.WHITE)
                                dayCell.background = resources.getDrawable(R.drawable.bg_reminder_date_selected)
                            }
                            isPastDate -> {
                                dayCell.setTextColor(disabledTextColor)
                                dayCell.isEnabled = false
                            }
                        }
                        if (!isPastDate) {
                            dayCell.setOnClickListener {
                                selectedDate.set(
                                    visibleMonth.get(Calendar.YEAR),
                                    visibleMonth.get(Calendar.MONTH),
                                    dayOfMonth
                                )
                                formatSelectedDate()
                                renderCalendar()
                            }
                        }
                        currentDay++
                    }
                }
            }

            val currentVisibleMonth = visibleMonth.clone() as Calendar
            currentVisibleMonth.set(Calendar.DAY_OF_MONTH, 1)
            val currentRealMonth = today.clone() as Calendar
            currentRealMonth.set(Calendar.DAY_OF_MONTH, 1)
            calendarPrev.isEnabled = currentVisibleMonth.after(currentRealMonth)
            calendarPrev.alpha = if (calendarPrev.isEnabled) 1f else 0.35f
        }

        calendarPrev.setOnClickListener {
            visibleMonth.add(Calendar.MONTH, -1)
            renderCalendar()
        }
        calendarNext.setOnClickListener {
            visibleMonth.add(Calendar.MONTH, 1)
            renderCalendar()
        }
        selectedDateField.setOnClickListener {
            calendarPanel.visibility = View.VISIBLE
        }
        dateReset.setOnClickListener {
            selectedDate.time = today.time
            visibleMonth.time = today.time
            formatSelectedDate()
            renderCalendar()
        }
        dateOk.setOnClickListener {
            targetView.text = selectedDateField.text.toString()
            bottomSheetDialog.dismiss()
        }

        formatSelectedDate()
        PopupThemeHelper.applyReminderSetter(layout, ThemeManager.isDarkMode(this))
        renderCalendar()
        bottomSheetDialog.show()
        PopupThemeHelper.transparentWindow(bottomSheetDialog.window)
    }

    fun getTime(textView: TextView, context: Context) {
        val layout = LayoutInflater.from(context).inflate(R.layout.addremark_time_picker_popup, null)
        val selectedTime = layout.findViewById<EditText>(R.id.ettime)
        val timeHour = layout.findViewById<EditText>(R.id.tv_time_hour)
        val timeMinute = layout.findViewById<EditText>(R.id.tv_time_minute)
        val timeAmPm = layout.findViewById<TextView>(R.id.tv_time_ampm)
        val timeOk = layout.findViewById<TextView>(R.id.tv_time_ok)
        val timeReset = layout.findViewById<TextView>(R.id.tv_time_reset)
        val hourUp = layout.findViewById<TextView>(R.id.tv_hour_up)
        val hourDown = layout.findViewById<TextView>(R.id.tv_hour_down)
        val minuteUp = layout.findViewById<TextView>(R.id.tv_minute_up)
        val minuteDown = layout.findViewById<TextView>(R.id.tv_minute_down)
        val ampmUp = layout.findViewById<TextView>(R.id.tv_ampm_up)
        val ampmDown = layout.findViewById<TextView>(R.id.tv_ampm_down)

        val bottomSheetDialog = BottomSheetDialog(context, R.style.CompactBottomSheetDialog)
        bottomSheetDialog.setContentView(layout)
        var isRenderingTime = false

        fun timeFromText(): Calendar {
            val calendar = Calendar.getInstance()
            val value = textView.text?.toString()?.trim().orEmpty()
            if (value.isNotEmpty()) {
                try {
                    calendar.time = SimpleDateFormat("hh:mm a", Locale.US).parse(value) ?: calendar.time
                } catch (e: Exception) {
                    try {
                        calendar.time = SimpleDateFormat("hh:mm a").parse(value) ?: calendar.time
                    } catch (ignored: Exception) {
                    }
                }
            }
            return calendar
        }

        var displayHour = timeFromText().get(Calendar.HOUR)
        if (displayHour == 0) displayHour = 12
        var displayMinute = timeFromText().get(Calendar.MINUTE)
        var displayAmPm = if (timeFromText().get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

        fun updateTimeFieldText() {
            selectedTime.setText(String.format(Locale.US, "%02d:%02d %s", displayHour, displayMinute, displayAmPm))
        }

        fun renderTime() {
            isRenderingTime = true
            timeHour.setText(String.format(Locale.US, "%02d", displayHour))
            timeMinute.setText(String.format(Locale.US, "%02d", displayMinute))
            timeAmPm.text = displayAmPm
            updateTimeFieldText()
            isRenderingTime = false
        }

        fun applyTypedTime() {
            val typedHour = timeHour.text?.toString()?.toIntOrNull()
            val typedMinute = timeMinute.text?.toString()?.toIntOrNull()
            displayHour = when {
                typedHour == null || typedHour < 1 -> 12
                typedHour > 12 -> 12
                else -> typedHour
            }
            displayMinute = when {
                typedMinute == null || typedMinute < 0 -> 0
                typedMinute == 60 -> 0
                typedMinute > 59 -> 59
                else -> typedMinute
            }
            renderTime()
        }

        fun changeHour(delta: Int) {
            applyTypedTime()
            displayHour += delta
            if (displayHour > 12) displayHour = 1
            if (displayHour < 1) displayHour = 12
            renderTime()
        }

        fun changeMinute(delta: Int) {
            applyTypedTime()
            displayMinute += delta
            if (displayMinute > 59) displayMinute = 0
            if (displayMinute < 0) displayMinute = 59
            renderTime()
        }

        fun toggleAmPm() {
            applyTypedTime()
            displayAmPm = if (displayAmPm == "AM") "PM" else "AM"
            renderTime()
        }

        fun createTimeWatcher(isHour: Boolean): TextWatcher {
            return object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    if (isRenderingTime) return
                    val typedValue = s?.toString()?.toIntOrNull() ?: return
                    if (isHour) {
                        displayHour = when {
                            typedValue < 1 -> 12
                            typedValue > 12 -> 12
                            else -> typedValue
                        }
                    } else {
                        displayMinute = when {
                            typedValue < 0 -> 0
                            typedValue > 59 -> 59
                            else -> typedValue
                        }
                    }
                    updateTimeFieldText()
                }
            }
        }

        hourUp.setOnClickListener { changeHour(1) }
        hourDown.setOnClickListener { changeHour(-1) }
        minuteUp.setOnClickListener { changeMinute(1) }
        minuteDown.setOnClickListener { changeMinute(-1) }
        ampmUp.setOnClickListener { toggleAmPm() }
        ampmDown.setOnClickListener { toggleAmPm() }
        timeAmPm.setOnClickListener { toggleAmPm() }
        timeReset.setOnClickListener {
            val now = Calendar.getInstance()
            displayHour = now.get(Calendar.HOUR)
            if (displayHour == 0) displayHour = 12
            displayMinute = now.get(Calendar.MINUTE)
            displayAmPm = if (now.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            renderTime()
        }
        timeOk.setOnClickListener {
            applyTypedTime()
            textView.text = selectedTime.text.toString()
            bottomSheetDialog.dismiss()
        }
        timeHour.addTextChangedListener(createTimeWatcher(isHour = true))
        timeMinute.addTextChangedListener(createTimeWatcher(isHour = false))

        renderTime()
        PopupThemeHelper.applyReminderSetter(layout, ThemeManager.isDarkMode(context))
        bottomSheetDialog.show()
        PopupThemeHelper.transparentWindow(bottomSheetDialog.window)
    }

    private fun getCallStatus() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.callstatus_popup, null)
            val listView = layout.findViewById<ListView>(R.id.listView)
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
                        tv_CallDuration.keyListener = callDurationKeyListener
                        strCallStatus = "1"
                    }
                    if (position == 1) {
                        tv_CallDuration.keyListener = null
                        strCallStatus = "2"
                        tv_CallDuration.setText("0")
                    }
                    if (position == 2) {
                        tv_CallDuration.keyListener = null
                        strCallStatus = "3"
                        tv_CallDuration.setText("0")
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
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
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
                    var token1: String = ""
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
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        // requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("TransDate", transDate)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put(
                            "RemarksByParty",
                            tv_custnote.text.toString()
                        ) // customer
                        requestObject1.put("RemarksByUser", tv_agentnote.text.toString()) // agent
                        requestObject1.put("NextActDate", nxtDate)
                        requestObject1.put("ActionMode", "1")
                        requestObject1.put("ActionReqNotice", cNotice)/*2*/
                        requestObject1.put("ActionReqSitevisit", siteVisit)/*2*/
                        requestObject1.put("AdminReviewMode", adminReview)
                        requestObject1.put("AdminReviewReason", tv_adminReview!!.text.toString())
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
                        requestObject1.put("CustomerMessage", "")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode", ReqTypeMode)
                        requestObject1.put("CallType", CallType)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("SaveNoteParty", SaveNoteUser) // true/false  // customer
                        requestObject1.put(
                            "RemarksTypeUser",
                            RemarksTypeParty
                        ) // eng 2 /mal 1  // agent
                        requestObject1.put("RemarksMode", RemarksMode) //save 0 / 1  // agent
                        requestObject1.put(
                            "RemarksTypeParty",
                            RemarksTypeUser
                        )// eng 2 /mal 1 // customer
                        requestObject1.put("SaveNoteUser", SaveNoteParty)

                        Log.e(TAG, "requestObject1 792   " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonActionDetails("perfect_url", token1, body)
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
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddRemarkActivity)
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

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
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
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.riskstatus_popup, null)
            val listView = layout.findViewById<ListView>(R.id.listView)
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
                    if (position == 1) {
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

    private fun getAgentNote() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch = layout.findViewById(R.id.etsearch)
            list_view!!.emptyView = layout.findViewById(R.id.tv_no_data)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            val tv_subtitle = layout.findViewById<android.widget.TextView>(R.id.tv_popup_subtitle)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
            val isDark = ThemeManager.isDarkMode(this)
            PopupThemeHelper.applyAgentNotePopup(layout, isDark)
            if (RemarksTypeParty.equals("1")) {
                tv_popuptitle.setText("ഏജന്റ് കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                tv_subtitle?.setText("കുറിപ്പ് ടെംപ്ലേറ്റ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഏജന്റ് കുറിപ്പിനായ് തിരയുക"
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
            }
            if (RemarksTypeParty.equals("2")) {
                tv_popuptitle.setText("Choose Agent Note")
                tv_subtitle?.setText("Select a note template")
                etxtsearch!!.hint = "Search for agent note"
                val face = Typeface.createFromAsset(assets, "english.ttf")
                etxtsearch!!.setTypeface(face)
            }
            getAgentNoteList(alertDialog)
            alertDialog.show()
            PopupThemeHelper.applyAgentNotePopup(layout, isDark, alertDialog.window)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun getCustomerNote() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch = layout.findViewById(R.id.etsearch)
            list_view!!.emptyView = layout.findViewById(R.id.tv_no_data)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            val tv_subtitle = layout.findViewById<android.widget.TextView>(R.id.tv_popup_subtitle)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
            val isDark = ThemeManager.isDarkMode(this)
            PopupThemeHelper.applyAgentNotePopup(layout, isDark)
            if (RemarksTypeUser.equals("1")) {
                tv_popuptitle.setText("ഉപഭോക്തൃ കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                tv_subtitle?.setText("കുറിപ്പ് ടെംപ്ലേറ്റ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഉപഭോക്തൃ കുറിപ്പിനായ് തിരയുക"
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
            }
            if (RemarksTypeUser.equals("2")) {
                tv_popuptitle.setText("Choose Customer Note")
                tv_subtitle?.setText("Select a note template")
                etxtsearch!!.hint = "Search for customer note"
                val face = Typeface.createFromAsset(assets, "english.ttf")
                etxtsearch!!.setTypeface(face)
            }
            getCustomerNoteList(alertDialog)
            alertDialog.show()
            PopupThemeHelper.applyAgentNotePopup(layout, isDark, alertDialog.window)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAgentNoteList(dialog: AlertDialog) {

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
                    var token1: String = ""
                    try {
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
                        requestObject1.put("Reqmode", "24")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        // requestObject1.put("RemarksType", RemarksType)
                        requestObject1.put("RemarksType", RemarksTypeParty)
                        requestObject1.put("RemarksTypeCustomer", RemarksTypeUser)

                        Log.e(TAG, "requestObject1  1699   " + requestObject1)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAgentNoteHistoryDetails("perfect_url", token1, body)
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
                                        agentNote_ArrayList = ArrayList<AgentNoteModel>()
                                        array_sort = ArrayList<AgentNoteModel>()
                                        sadapter = AgentNoteListAdapter(
                                            this@AddRemarkActivity,
                                            array_sort,
                                            ThemeManager.isDarkMode(this@AddRemarkActivity)
                                        )
                                        list_view!!.adapter = sadapter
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
                                            array_sort,
                                            ThemeManager.isDarkMode(this@AddRemarkActivity)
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
                                                array_sort,
                                                ThemeManager.isDarkMode(this@AddRemarkActivity)
                                            )
                                            list_view!!.adapter = sadapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
                    var token1: String = ""
                    try {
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
                        requestObject1.put("Reqmode", "24")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        // requestObject1.put("RemarksType", RemarksType)
                        requestObject1.put("RemarksType", RemarksTypeParty)
                        requestObject1.put("RemarksTypeParty", RemarksTypeUser)

                        Log.e(TAG, "requestObject1  1927   " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAgentNoteHistoryDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  2178   " + response.body())
                                val jObject = JSONObject(response.body())
                                if (jObject.getInt("StatusCode").equals(0)) {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")

                                    if (jobjt.getString("CustomerNoteHistoryDetails") == "null") {
                                        customerNote_ArrayList = ArrayList<CustomerNoteModel>()
                                        arraysort = ArrayList<CustomerNoteModel>()
                                        adapter = CustomerNoteListAdapter(
                                            this@AddRemarkActivity,
                                            arraysort,
                                            ThemeManager.isDarkMode(this@AddRemarkActivity)
                                        )
                                        list_view!!.adapter = adapter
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
                                            arraysort,
                                            ThemeManager.isDarkMode(this@AddRemarkActivity)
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
                                                arraysort,
                                                ThemeManager.isDarkMode(this@AddRemarkActivity)
                                            )
                                            list_view!!.adapter = adapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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

    override fun onResume() {  // After a pause OR at startup
        super.onResume()
        Log.e(TAG, "request   1943   " + request)
        if (request == true) {
            Log.e(TAG, "request   1941   " + request)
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


        } else if (request == false) {
            Log.e(TAG, "request   1942   " + request)
            tv_CallDuration.keyListener = null
            // getCallHystory()
            getCallDetails()
        }
        //  getCallDetails()
        applyColorTheme()
    }

    override fun onRestart() {
        super.onRestart()
        Log.e(TAG, "request   1944   " + request)
        if (request == true) {
            Log.e(TAG, "request   1941   " + request)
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


        } else if (request == false) {
            Log.e(TAG, "request   1942   " + request)
            tv_CallDuration.keyListener = null
            // getCallHystory()
            getCallDetails()
        }
        // getCallDetails()
    }

    private fun updateLangBar(isMalayalam: Boolean) {
        val dark = ThemeManager.resolve(this).isDark

        // Active pill: dark navy in dark mode, standard blue in light mode
        val activePillColor = if (dark) "#1A3A5C" else "#1976D2"
        // Active label: white on the coloured pill in both modes
        val activeText  = android.graphics.Color.WHITE
        // Inactive label: white (dark) or muted grey (light)
        val inactiveText = if (dark)
            android.graphics.Color.WHITE
        else
            android.graphics.Color.parseColor("#7B8794")

        val tvEn = findViewById<android.widget.TextView>(R.id.tvLangEnglish)
        val tvMl = findViewById<android.widget.TextView>(R.id.tvLangMalayalam)
        tvEn?.setTextColor(if (isMalayalam) inactiveText else activeText)
        tvMl?.setTextColor(if (isMalayalam) activeText else inactiveText)

        // Draw a pill behind the active side
        val pillEn = findViewById<android.view.View>(R.id.frmLangEnPill)
        val pillMl = findViewById<android.view.View>(R.id.frmLangMlPill)
        val activeBg = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 20f
            setColor(android.graphics.Color.parseColor(activePillColor))
        }
        val clearBg = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.TRANSPARENT)
        }
        pillEn?.background = if (isMalayalam) clearBg else activeBg
        pillMl?.background = if (isMalayalam) activeBg else clearBg
    }

    private fun applyColorTheme() {
        val c    = ThemeManager.resolve(this)
        val dp   = resources.displayMetrics.density
        val dark = c.isDark

        // ── Palette ──────────────────────────────────────────────────
        val bgScreen    = if (dark) "#0D1B2E" else "#F0F4F8"
        val bgToolbar   = if (dark) "#0A1623" else "#FFFFFF"
        val bdrToolbar  = if (dark) "#1A2E45" else "#E5E9EE"
        val bgCard      = if (dark) "#142233" else "#FFFFFF"
        val bgInput     = if (dark) "#1E2D42" else "#F0F4F8"
        val bdrInput    = if (dark) "#2A3F5A" else "#DDE4EE"
        val colDivider  = if (dark) "#2A3F5A" else "#DDE4EE"
        val colText     = if (dark) "#FFFFFF"  else "#1F2933"
        val colMuted    = if (dark) "#8899AA"  else "#7B8794"
        val colIcon     = if (dark) "#FFFFFF"  else "#1F2933"
        val colIconMuted= if (dark) "#7B9BB5"  else "#9CA3AF"
        val bgIconBtn   = if (dark) "#1E3450"  else "#FFFFFF"
        val bdrIconBtn  = if (dark) "#2A4060"  else "#DDE4EE"
        val colNoteBar  = if (dark) "#1A3450"  else "#E8EEF6"

        fun color(hex: String) = android.graphics.Color.parseColor(hex)
        fun dp(v: Float) = (v * dp).toInt()
        fun csl(hex: String) = android.content.res.ColorStateList.valueOf(color(hex))

        fun shapeRect(bg: String, bdr: String, r: Float = 0f) =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = r * dp
                setColor(color(bg))
                setStroke(dp(1f), color(bdr))
            }

        // ── Root ─────────────────────────────────────────────────────
        findViewById<android.view.View>(R.id.rl_main)
            ?.setBackgroundColor(color(bgScreen))

        // ── Toolbar ──────────────────────────────────────────────────
        findViewById<android.view.View>(R.id.header)
            ?.background = shapeRect(bgToolbar, bdrToolbar)
        findViewById<android.widget.TextView>(R.id.tvToolbarTitle)
            ?.setTextColor(color(colText))
        listOf(R.id.imback, R.id.imHome, R.id.imgHeaderSort, R.id.imgHeaderFilter).forEach { id ->
            findViewById<ImageView>(id)?.apply {
                background = shapeRect(bgIconBtn, bdrIconBtn, 8f)
                setColorFilter(color(colIcon))
            }
        }

        // ── All cards (except profile) ────────────────────────────────
        listOf(R.id.cardCallInfo, R.id.cardNotes, R.id.cardActions).forEach { id ->
            findViewById<androidx.cardview.widget.CardView>(id)
                ?.setCardBackgroundColor(color(bgCard))
        }

        // ── Profile card: blue→red gradient in both dark and light ────────
        val profileCard = findViewById<androidx.cardview.widget.CardView>(R.id.cardProfile)
        profileCard?.setCardBackgroundColor(android.graphics.Color.TRANSPARENT)
        val profileGrad = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(color("#073B78"), color("#0B6FB7"), color("#E43F4F"))
        )
        findViewById<android.view.View>(R.id.llProfileInner)?.background = profileGrad

        // ── Profile text (always white on gradient/dark bg) ─────────────
        tvcustname?.setTextColor(android.graphics.Color.WHITE)
        tvmemberno?.setTextColor(android.graphics.Color.parseColor("#9CA3AF"))
        tvaccno?.setTextColor(android.graphics.Color.parseColor("#9CA3AF"))
        findViewById<android.widget.TextView>(R.id.tvAvatar)
            ?.setTextColor(android.graphics.Color.WHITE)

        // ── Call Info ────────────────────────────────────────────────
        val mutedColor = color(colMuted)
        val textColor  = color(colText)
        val divColor   = color(colDivider)

        listOf(R.id.tvLabelDate, R.id.tvLabelTime, R.id.tvLabelCallStatus,
               R.id.tvLabelCallDuration, R.id.tvLabelRisk).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(mutedColor)
        }
        listOf(R.id.divDate, R.id.divTime, R.id.divCallStatus,
               R.id.divCallDuration, R.id.divRisk).forEach { id ->
            findViewById<android.view.View>(id)?.setBackgroundColor(divColor)
        }
        listOf(tv_date, tv_time, tv_callStatus, tv_CallDuration, tv_risk).forEach { et ->
            et?.setTextColor(textColor)
            et?.setHintTextColor(mutedColor)
            et?.background = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
            et?.compoundDrawables.orEmpty().filterNotNull().forEach { d -> d.setTint(color(colIconMuted)) }
        }

        // ── Notes card: language bar ──────────────────────────────────
        findViewById<android.view.View>(R.id.llLangBar)
            ?.background = shapeRect(bgInput, bdrInput, 10f)
        // pill backgrounds are set by updateLangBar(); text colours already handled there
        // just ensure inactive side is muted
        findViewById<ImageView>(R.id.imgLangSwap)?.setColorFilter(color(colIconMuted))

        // ── Notes card: section labels ────────────────────────────────
        listOf(R.id.tvLabelAgentNote, R.id.tvLabelCustNote, R.id.tvLabelCustDate).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(mutedColor)
        }

        // ── Notes card: outer box wrappers ────────────────────────────
        listOf(R.id.llAgentNoteBox, R.id.llCustNoteBox).forEach { id ->
            findViewById<android.view.View>(id)?.background = shapeRect(bgInput, bdrInput, 12f)
        }

        // ── Notes card: inner bar separators ─────────────────────────
        listOf(R.id.divAgentBar, R.id.divCustBar).forEach { id ->
            findViewById<android.view.View>(id)?.setBackgroundColor(color(colNoteBar))
        }

        // ── Notes card: TextInputLayouts ─────────────────────────────
        // Material 1.0.0 has no hintTextColor/setBoxBackgroundColorStateList API;
        // Clear TIL backgrounds; also force hint colour via reflection (Material 1.0.0)
        val hintCsl = android.content.res.ColorStateList.valueOf(mutedColor)
        listOf(R.id.til_agentnote, R.id.til_custnote).forEach { id ->
            (findViewById<android.view.View>(id) as?
                com.google.android.material.textfield.TextInputLayout)?.apply {
                try {
                    background = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
                } catch (e: Exception) { /* ignore */ }
                // Material 1.0.0 does not expose setDefaultHintTextColor(); use reflection.
                try {
                    val f = com.google.android.material.textfield.TextInputLayout::class.java
                        .getDeclaredField("mDefaultTextColor")
                    f.isAccessible = true
                    f.set(this, hintCsl)
                    invalidate()
                } catch (e1: Exception) {
                    try {
                        // newer field name fallback
                        val f = com.google.android.material.textfield.TextInputLayout::class.java
                            .getDeclaredField("defaultHintTextColor")
                        f.isAccessible = true
                        f.set(this, hintCsl)
                        invalidate()
                    } catch (e2: Exception) { /* ignore */ }
                }
            }
        }

        // ── Notes card: TextInputEditTexts ────────────────────────────
        listOf(tv_agentnote, tv_custnote).forEach { et ->
            et?.setTextColor(textColor)
            et?.setHintTextColor(mutedColor)  // covers EditText-drawn hint
            et?.background = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        }
        tv_adminReview?.setTextColor(textColor)
        tv_adminReview?.setHintTextColor(mutedColor)
        tv_adminReview?.background = shapeRect(bgInput, bdrInput, 8f)

        // ── Notes card: action icons ──────────────────────────────────
        listOf(R.id.imagentsave, R.id.imgAgentCopy, R.id.imagentnote,
               R.id.immaster, R.id.imcustsave, R.id.imacustnote).forEach { id ->
            findViewById<ImageView>(id)?.apply {
                background = shapeRect(bgIconBtn, bdrIconBtn, 8f)
                setColorFilter(color(colIcon))
            }
        }

        // ── Notes card: dividers ──────────────────────────────────────
        listOf(R.id.divNoteSection, R.id.divCustDate).forEach { id ->
            findViewById<android.view.View>(id)?.setBackgroundColor(divColor)
        }

        // ── Notes card: customer date ─────────────────────────────────
        tv_custdate?.setTextColor(textColor)
        tv_custdate?.setHintTextColor(mutedColor)
        tv_custdate?.background = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        tv_custdate?.compoundDrawables.orEmpty().filterNotNull().forEach { d -> d.setTint(color(colIconMuted)) }

        // ── Actions card: clock frames + icons ────────────────────────
        listOf(R.id.frameClockVisit, R.id.frameClockNotice, R.id.frameClockReview).forEach { id ->
            findViewById<android.view.View>(id)?.background = shapeRect(bgIconBtn, bdrIconBtn, 8f)
        }
        listOf(R.id.imgClockVisit, R.id.imgClockNotice, R.id.imgClockReview).forEach { id ->
            findViewById<ImageView>(id)?.setColorFilter(color(colIcon))
        }

        // ── Actions card: row labels + dividers ───────────────────────
        listOf(R.id.tvLabelSiteVisit, R.id.tvLabelNotice, R.id.tvLabelAdminReview).forEach { id ->
            findViewById<android.widget.TextView>(id)?.setTextColor(textColor)
        }
        listOf(R.id.divSiteNotice, R.id.divNoticeReview).forEach { id ->
            findViewById<android.view.View>(id)?.setBackgroundColor(divColor)
        }

        // ── Actions card: Switches ────────────────────────────────────
        val switchTrack = android.content.res.ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(color("#3B82F6"), color(bdrInput))
        )
        val switchThumb = android.content.res.ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(android.graphics.Color.WHITE, color(colIconMuted))
        )
        listOf(R.id.chkVisit, R.id.chkNotice, R.id.chkReview).forEach { id ->
            (findViewById<android.view.View>(id) as? android.widget.Switch)?.apply {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    trackTintList = switchTrack
                    thumbTintList = switchThumb
                }
            }
        }

        // ── Acknowledgement ───────────────────────────────────────────
        findViewById<android.widget.CheckBox>(R.id.chkAcknowledgement)
            ?.setTextColor(textColor)

        // ── Bottom bar ────────────────────────────────────────────────
        findViewById<android.view.View>(R.id.llBottomBar)
            ?.background = shapeRect(bgToolbar, bdrToolbar)
        findViewById<android.widget.Button>(R.id.btnCancel)?.apply {
            background = shapeRect(bgInput, bdrInput, 8f)
            setTextColor(color(colText))
        }
        // btnSubmit keeps its blue drawable
    }

}
