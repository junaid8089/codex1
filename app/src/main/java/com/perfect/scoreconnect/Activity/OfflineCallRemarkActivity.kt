package com.perfect.scoreconnect.Activity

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
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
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


class OfflineCallRemarkActivity : AppCompatActivity() , View.OnClickListener  {

    lateinit var dbHelper : DBHandler
    private var strCallStatus:String?=""
    private var strRisktype:String?=""
    private var odmonuseradmin:String?=""

    private var tvcustname:TextView?=null
    private var tvaccno:TextView?=null
    var Accno : String = ""
    var Custname : String = ""
    var membernumb : String = ""
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    var dateValue: Date? = null
    var shortTimeStr:String?=""
    var datevalue:String?=""
    var callDuration:String?=""
    var siteVisit:String?="0"
    var cNotice:Int?=0
    var SubModule : String = ""
    var FK_Account : String = ""
    var dircode:Int?=null
    var dateFormatGmt:SimpleDateFormat?=null
    var request: Boolean? = null
    private var progressDialog: ProgressDialog? = null
    private var result:Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark)

        val sdf = SimpleDateFormat("dd-MM-yyyy")
        val currentDate = sdf.format(Date())
        tv_date.setText(currentDate)
        val sdf1 = SimpleDateFormat("hh:mm a")
        val currentTime = sdf1.format(Date())
        tv_time.setText(currentTime)
        Accno       = intent.getStringExtra("AccountNo")
        Custname    = intent.getStringExtra("Custname")

     //   membernumb = intent.getStringExtra("membernumb")



        tvcustname = findViewById(R.id.tvcustname)
        tvaccno = findViewById(R.id.tvaccno)
       tvcustname!!.text = Custname
     //   tvcustname!!.text = Custname + "\n("+ membernumb+")"
        tvaccno!!.text = Accno
        SubModule   = intent.getStringExtra("SubModule")
        FK_Account  = intent.getStringExtra("FK_Account")
        request     = intent.getBooleanExtra("Request",false)
       // getCallHystory()
        dbHelper = DBHandler(this)

        if(request==true){
            tv_callStatus.text!!.clear()
            tv_date.setOnClickListener(this)
            tv_time.setOnClickListener(this)
        }
        else if(request==false) {
            tv_CallDuration.keyListener=null
          getCallHystory()
        }

        setRegViews()
        chkAcknowledgement.visibility = View.GONE


    }
    private fun getCallHystory() {
        val sb = StringBuffer()
        val contacts = CallLog.Calls.CONTENT_URI
        val managedCursor = applicationContext.contentResolver.query(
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
            tv_CallDuration.setText(callDuration)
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
                getCallStatus()
            }
            R.id.tv_risk -> {
                getRisk()
            }
            R.id.btnSubmit ->{
                checkValidation()
            }
            R.id.chkVisit->{
                if(chkVisit.isChecked){
                    siteVisit= "2"
                }else{
                    siteVisit= "0"
                }
            }
            R.id.chkNotice->{
                if(chkNotice.isChecked){
                    cNotice = 1
                }else{
                    cNotice = 0
                }
            }
            R.id.tv_custdate -> {
                dateSelector1()
            }
        }
    }

    private fun checkValidation() {

        if(tv_callStatus.text.toString().trim().isEmpty()){
            tv_callStatus.error = "Please select call status"
        }
        else if(tv_agentnote.text.toString().trim().isEmpty()){
            tv_agentnote.error = "Please Enter Agent Note"
        }
        else{
            saveDataItems()
        }

    }

//    private fun getCallHystory() {
//        val sb = StringBuffer()
//        val contacts = CallLog.Calls.CONTENT_URI
//        val managedCursor = applicationContext.contentResolver
//            .query(
//                contacts,
//                null,
//                null,
//                null,
//                CallLog.Calls.DATE + " DESC limit 1;"
//            )
//        val number = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
//        val type = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
//        val date = managedCursor.getColumnIndex(CallLog.Calls.DATE)
//        val duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
//        sb.append("Call Log :")
//        while (managedCursor.moveToNext()) {
//            val phNumber = managedCursor.getString(number)
//            val callType = managedCursor.getString(type)
//            val callDate = managedCursor.getString(date)
//            val callDayTime      = Date(Long.valueOf(callDate))
//            callDuration         = managedCursor.getString(duration)
//            var dir: String?     = null
//            dircode              = callType.toInt()
//            when (dircode) {
//                CallLog.Calls.OUTGOING_TYPE -> dir = "OUTGOING"
//                CallLog.Calls.REJECTED_TYPE -> dir = "Rejected"
//                CallLog.Calls.INCOMING_TYPE -> dir = "INCOMING"
//                CallLog.Calls.MISSED_TYPE -> dir = "MISSED"
//            }
//        /*    sb.append(
//                "\nPhone Number:--- " + phNumber
//                        + " \nCall Type:--- " + dir
//                        + " \nCall Date:--- " + callDayTime
//                        + " \nCall duration in sec :--- " + callDuration
//            )
//            sb.append("\n----------------------------------")*/
//
//            dateFormatGmt = SimpleDateFormat("dd:MM:yyyy", Locale.ENGLISH)
//           // dateFormatGmt!!.timeZone = TimeZone.getTimeZone("GMT")
//            try {
//                val df = SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH)
//                dateValue = df.parse(callDayTime.toString())
//                val sdf = SimpleDateFormat("hh:mm aa")
//                shortTimeStr = sdf.format(dateValue)
//                println(shortTimeStr)
//            } catch (e: ParseException) { // To change body of catch statement use File | Settings | File Templates.
//                e.printStackTrace()
//            }
//
//
//            datevalue = dateFormatGmt!!.format(callDayTime)
//            tv_date.setText(datevalue)
//            tv_time.setText(shortTimeStr)
//            tv_CallDuration.setText(callDuration+"(in Second)")
//            if(callDuration.equals("0")){
//                strCallStatus = "3"
//                tv_callStatus.setText("Not Connected")
//
//
//            }else if(dir=="MISSED"){
//                strCallStatus = "2"
//                tv_callStatus.setText("Not Attended")
//
//            }else {
//                strCallStatus = "1"
//                tv_callStatus.setText("Attended")
//            }
//
//        }
//    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imHome.visibility=View.INVISIBLE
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
        val datePickerDialog = DatePickerDialog(this@OfflineCallRemarkActivity,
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
        progressDialog = ProgressDialog(this@OfflineCallRemarkActivity, R.style.Progress)
        progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
        progressDialog!!.setCancelable(false)
        progressDialog!!.isIndeterminate = true
        progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
        progressDialog!!.show()

        val d= Date()
        val sdf= SimpleDateFormat("hh:mm a")
        var currentDateTimeString = sdf.format(d)

        val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
        val sharedPrefadmin: SharedPreferences = getSharedPreferences(Config.SHARED_PREF20, 0)
        val Userpref = applicationContext.getSharedPreferences(Config.SHARED_PREF16, 0)
        if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "1" ) {
            odmonuseradmin = sharedPrefadmin.getString("FK_OdMonUsersAdmin", null)
        }
        else if (Userpref.getString("UserType",null) != null &&
            !Userpref.getString( "UserType",null )!!.isEmpty() &&
            Userpref.getString("UserType", null) == "2" ) {
            odmonuseradmin = sharedPrefadmin.getString("FK_OdMonUsersAdmin", null)
        }else {
            odmonuseradmin = sharedPref.getString("FK_OdMonUsers", null)
        }




        result = dbHelper.insertCusSiteVisit(
            SiteVisitModel(
                cusname             = Custname,
                loannumber          = Accno,
                fkodmonusers        = odmonuseradmin!!,
                transdate           = tv_date.text.toString(),
                submodule           = SubModule,
                fkaccount           = FK_Account,
                remarksbyparty      = tv_agentnote.text.toString(),
                remarksbyuser       = tv_custnote.text.toString(),
                nextactiondate      = tv_custdate.text.toString(),
                actionmode          = "1",
                actionreqnotice     = cNotice.toString(),
                actionreqsitevisit  = siteVisit.toString(),
                actiontime          = currentDateTimeString,
                actionduration      = tv_CallDuration.text.toString(),
                callstatus          = strCallStatus.toString(),
                landmarkimg         = null.toString(),
                voicenote           = "0",
                accountrisktype     = strRisktype.toString(),
                collectionamount    = "0",
                cusloclongitude     = "",
                cusloclatitude      = "",
                cuslocname          = "",
                cusloclandmark1     = "",
                cusloclandmark2     = "",
                sendackno           = "0",
                customermessage     = ""
            )
        )

        if (result!!.equals(true)){
            progressDialog!!.dismiss()
            val dialogBuilder = android.app.AlertDialog.Builder(
                this@OfflineCallRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Site visit details added successfully.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        val intent= Intent(this, OfflineModeActivity::class.java)
                        startActivity(intent)
                        finish()
                        dialog.dismiss()
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }
        else{
            progressDialog!!.dismiss()
            val dialogBuilder = android.app.AlertDialog.Builder(
                this@OfflineCallRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Failed to add Site visit details.")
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

}
