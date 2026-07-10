package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.CallLog
import android.text.Editable
import android.text.TextWatcher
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
import com.perfect.scoreconnect.session.BaseActivity
import com.google.android.material.textfield.TextInputLayout
import com.perfect.scoreconnect.Adapter.AgentNoteListAdapter
import com.perfect.scoreconnect.Adapter.CustomerNoteListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Model.AgentNoteModel
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_add_remark.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark.chkAcknowledgement
import kotlinx.android.synthetic.main.activity_add_remark.chkNotice
import kotlinx.android.synthetic.main.activity_add_remark.chkVisit
import kotlinx.android.synthetic.main.activity_add_remark.imHome
import kotlinx.android.synthetic.main.activity_add_remark.imback
import kotlinx.android.synthetic.main.activity_add_remark.tv_CallDuration
import kotlinx.android.synthetic.main.activity_add_remark.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_callStatus
import kotlinx.android.synthetic.main.activity_add_remark.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_date
import kotlinx.android.synthetic.main.activity_add_remark.tv_risk
import kotlinx.android.synthetic.main.activity_add_remark.tv_time
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.lang.Long
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.Boolean
import kotlin.CharSequence
import kotlin.Exception
import kotlin.Int
import kotlin.String
import kotlin.toString


class OfflineCallRemarkActivity : BaseActivity() , View.OnClickListener  {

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
    var TAG = "OfflineCallRemarkActivity"

    private var switchlang: Switch?=null
    private var agentswitchlang: Switch?=null
    private var customerswitchlang: Switch?=null
    private var imagentsave:ImageView?=null
    private var imcustsave:ImageView?=null
    private var im_down:LinearLayout?=null
    private var imacustnote:ImageView?=null
    private var imagentnote:ImageView?=null
    private var immaster:ImageView?=null
    private var til_agentnote: TextInputLayout?=null
    private var til_custnote: TextInputLayout?=null

    var RemarksType : String = "2"
    var RemarksMode : String = "1"
    var RemarksTypeParty : String = "2"
    var RemarksTypeUser : String = "2"
    var SaveNoteParty : String = "false"
    var SaveNoteUser : String = "false"


    //ofline
    private var etxtsearch:EditText? =null
    private var list_view: ListView?=null
    private var array_sort =ArrayList<AgentNoteModel>()
    private var agentNote_ArrayList = ArrayList<AgentNoteModel>()
    private var sadapter: AgentNoteListAdapter? = null
    private var arraysort =ArrayList<CustomerNoteModel>()
    private var customerNote_ArrayList = ArrayList<CustomerNoteModel>()
    private var adapter: CustomerNoteListAdapter? = null
    private var textlength = 0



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
        Accno       = intent.getStringExtra("AccountNo")!!
        Custname    = intent.getStringExtra("Custname")!!

     //   membernumb = intent.getStringExtra("membernumb")



        tvcustname = findViewById(R.id.tvcustname)
        tvaccno = findViewById(R.id.tvaccno)
       tvcustname!!.text = Custname
     //   tvcustname!!.text = Custname + "\n("+ membernumb+")"
        tvaccno!!.text = Accno
        SubModule   = intent.getStringExtra("SubModule")!!
        FK_Account  = intent.getStringExtra("FK_Account")!!
        request     = intent.getBooleanExtra("Request",false)
       // getCallHystory()
        dbHelper = DBHandler(this)
        Log.e(TAG,"readAllData  122    "+dbHelper.readAllData().size)

        getData()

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
                if (strAgeNote.equals("")){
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

                if (!strAgeNote.equals("")){
                    if (strAgeNote.equals(strCusNote)){
                        RemarksMode = "0"
                        immaster!!.setColorFilter(getResources().getColor(R.color.colorPrimary));
                    }else{
                        RemarksMode = "1"
                        immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                    }
                }


            }
        })


        agentswitchlang = findViewById<View>(R.id.agentswitchlang) as Switch
        agentswitchlang!!.setOnCheckedChangeListener { v, isChecked ->
            if (isChecked) {
                Config.Utils.hideSoftKeyBoard(this@OfflineCallRemarkActivity, v)
                RemarksType = "1"
                RemarksTypeParty = "1"
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                tv_agentnote.setText("")
                // tv_custnote.setText("")
                til_agentnote!!.hint = "ഏജൻറ് നോട്ട് * "
                //  til_custnote.hint = "കസ്റ്റമർ നോട്ട് "
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_agentnote.setTypeface(face)
                //   tv_custnote.setTypeface(face)
            } else {
                Config.Utils.hideSoftKeyBoard(this@OfflineCallRemarkActivity, v)
                RemarksType = "2"
                RemarksTypeParty = "2"
                tv_agentnote.setText("")
                //  tv_custnote.setText("")
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                til_agentnote!!.hint = "Agent Note * "
                // til_custnote.hint = "Customer Note "
                val face = Typeface.createFromAsset(assets, "english.ttf")
                tv_agentnote.setTypeface(face)
                //  tv_custnote.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsEnglish)
//                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
//                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

            }
        }


        customerswitchlang = findViewById<View>(R.id.customerswitchlang) as Switch
        customerswitchlang!!.setOnCheckedChangeListener { v, isChecked ->
            if (isChecked) {
                Config.Utils.hideSoftKeyBoard(this@OfflineCallRemarkActivity, v)
                RemarksType = "1"
                RemarksTypeUser = "1"
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                tv_custnote.setText("")
                til_custnote!!.hint = "കസ്റ്റമർ നോട്ട് "
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                tv_custnote.setTypeface(face)
            } else {
                Config.Utils.hideSoftKeyBoard(this@OfflineCallRemarkActivity, v)
                RemarksType = "2"
                RemarksTypeUser = "2"
                tv_custnote.setText("")
                RemarksMode = "1"
                immaster!!.setColorFilter(getResources().getColor(R.color.greydark));
                //  tv_custnote.isEnabled = true
                til_custnote!!.hint = "Customer Note "
                val face = Typeface.createFromAsset(assets, "english.ttf")

                tv_custnote.setTypeface(face)
//                val mystring = resources.getString(R.string.digitsEnglish)
//                tv_agentnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_agentnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
//                tv_custnote.keyListener = DigitsKeyListener.getInstance(mystring)
//                tv_custnote.setRawInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME)

            }
        }


    }

    @SuppressLint("Range")
    private fun getData() {
        val jsonArray = JSONArray()
        val cursor = dbHelper.select("sitevisittable")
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
                    if (!strNextDate.equals("")) {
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

                    jsonObject1.put("savenoteparty", cursor.getString(cursor.getColumnIndex("savenoteparty")))
                    jsonObject1.put("savenoteuser", cursor.getString(cursor.getColumnIndex("savenoteuser")))
                    jsonObject1.put("remarktypeparty", cursor.getString(cursor.getColumnIndex("remarktypeparty")))
                    jsonObject1.put("remarktypeuser", cursor.getString(cursor.getColumnIndex("remarktypeuser")))
                    jsonObject1.put("remarkmode", cursor.getString(cursor.getColumnIndex("remarkmode")))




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


        Log.e(TAG,"jsonArray  212    "+jsonArray)
    }

    private fun getCallHystory() {
        val sb = StringBuffer()

        try {
            val contacts = CallLog.Calls.CONTENT_URI
            val managedCursor = applicationContext.contentResolver.query(
                contacts,
                null,
                null,
                null,
                CallLog.Calls.DATE + " DESC limit 1;"
            )
            val number = managedCursor!!.getColumnIndex(CallLog.Calls.NUMBER)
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
        }catch (e : Exception){
            try {
                val managedCursor: Cursor
                managedCursor  = getContentResolver().query(
                    CallLog.Calls.CONTENT_URI.buildUpon().appendQueryParameter(CallLog.Calls.LIMIT_PARAM_KEY, "1")
                        .build(),
                    null, null, null, CallLog.Calls.DATE+" DESC")!!





                val number1 = managedCursor.getColumnIndex(CallLog.Calls.NUMBER)
                val type1 = managedCursor.getColumnIndex(CallLog.Calls.TYPE)
                val date1 = managedCursor.getColumnIndex(CallLog.Calls.DATE)
                val duration1 = managedCursor.getColumnIndex(CallLog.Calls.DURATION)
                sb.append("Call Details1 :"+date1)

                if (date1==19)
                {
                    try {
                        val managedCursor = managedQuery(CallLog.Calls.CONTENT_URI, null, null, null, null)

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
                            if(callDuration2.equals("0"))
                            {
                                strCallStatus = "2"
                                tv_callStatus.setText("Not Connected")
                            }
                            else {
                                strCallStatus = "1"
                                tv_callStatus.setText("Attended")

                            }

                            if(dir2=="MISSED"){
                                strCallStatus = "3"
                                tv_callStatus.setText("Not Attended")

                            }

                        }
                        managedCursor.close()
                        System.out.println(sb)
                        Log.e("sb date  554    ", sb.toString())
                    }
                    catch (e:SecurityException)
                    {
                        // tv_callStatus.setText("Not Connected")
                    }


                }
                else
                {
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

                        Log.i("CALLS",callDate1+"\n"+formattedDate1)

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
                        }


                        val formateDate = SimpleDateFormat("dd-MM-yyyy").format(date)
                        tv_date.setText(formateDate)
                        tv_time.setText(shortTimeStr)
                        Log.e("callDuration1  572   ", callDuration1);
                        tv_CallDuration.setText(callDuration1/*+"(in Second)"*/)
                        if(callDuration1.equals("0"))
                        {
                            strCallStatus = "2"
                            tv_callStatus.setText("Not Connected")
                        }
                        else {
                            strCallStatus = "1"
                            tv_callStatus.setText("Attended")

                        }

                        if(dir1=="MISSED"){
                            strCallStatus = "3"
                            tv_callStatus.setText("Not Attended")

                        }





                    }
                    managedCursor.close()
                    System.out.println(sb)

                }

            }
            catch(e:SecurityException)
            {
                //  tv_callStatus.setText("Not Connected")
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

            R.id.imagentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getAgentNote()
            }
            R.id.imacustnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkActivity,v)
                getCustomerNote()
            }
            R.id.im_down -> {
                Log.e(TAG, "immaster  351  " + RemarksMode)
                Config.Utils.hideSoftKeyBoard(this@OfflineCallRemarkActivity, v)

                val txt = tv_agentnote.text.toString()
                Log.e(TAG, "RemarksByUser   357   " + RemarksTypeParty + "   " + txt)
                if (RemarksMode.equals("1")) {
                    RemarksMode = "0"
                    //  tv_custnote.isEnabled = false
                    immaster!!.setColorFilter(getResources().getColor(R.color.colorPrimary));

                    if (RemarksTypeParty.equals("1")) {
                        til_custnote!!.hint = "കസ്റ്റമർ നോട്ട് "
                        val face = Typeface.createFromAsset(assets, "karthika.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = true
                        tv_custnote.setText(txt)
                    }

                    if (RemarksTypeParty.equals("2")) {
                        til_custnote!!.hint = "Customer Note "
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
                        til_custnote!!.hint = "കസ്റ്റമർ നോട്ട് "
                        val face = Typeface.createFromAsset(assets, "karthika.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = true
                        tv_custnote.setText("")
                    }

                    if (RemarksTypeParty.equals("2")) {
                        til_custnote!!.hint = "Customer Note "
                        val face = Typeface.createFromAsset(assets, "english.ttf")
                        tv_custnote.setTypeface(face)
                        customerswitchlang!!.isChecked = false
                        tv_custnote.setText("")
                    }
                }


                // tv_custnote.isEnabled = false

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
        }
    }

    private fun getAgentNote() {

        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 =getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView
            // if (RemarksType.equals("1")){
            if (RemarksTypeParty.equals("1")){
                tv_popuptitle.setText("ഏജന്റ് കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഏജന്റ് കുറിപ്പിനായി തിരയുക"
                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
            }
            //  if (RemarksType.equals("2")){
            if (RemarksTypeParty.equals("2")){
                tv_popuptitle.setText("Choose Agent Note")
                etxtsearch!!.hint = "Search for agent note"
                val face = Typeface.createFromAsset(assets, "english.ttf")
                etxtsearch!!.setTypeface(face)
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
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 =getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.agentnote_popup, null)
            list_view = layout.findViewById(R.id.list_view)
            etxtsearch  = layout.findViewById(R.id.etsearch)
            val tv_popuptitle = layout.findViewById(R.id.tv_popuptitle) as TextView

            //  if (RemarksType.equals("1")){
            if (RemarksTypeUser.equals("1")){
                tv_popuptitle.setText("ഉപഭോക്തൃ കുറിപ്പ് തിരഞ്ഞെടുക്കുക")
                etxtsearch!!.hint = "ഉപഭോക്തൃ കുറിപ്പിനായി തിരയുക"
//
//                val mystring = resources.getString(R.string.digitsMalayalam)
//                etxtsearch!!.keyListener = DigitsKeyListener.getInstance(mystring)


                val face = Typeface.createFromAsset(assets, "karthika.ttf")
                etxtsearch!!.setTypeface(face)
            }
            //  if (RemarksType.equals("2")){
            if (RemarksTypeUser.equals("2")){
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

    @SuppressLint("Range")
    private fun getAgentNoteList(dialog: AlertDialog) {

        val db = dbHelper.writableDatabase
        var cursor: Cursor? = null
        array_sort = ArrayList<AgentNoteModel>()
        agentNote_ArrayList = ArrayList<AgentNoteModel>()
        try {
            cursor = db.rawQuery("select * from NoteHistorytable where AgentNoteType='"+RemarksTypeParty+"' and AgentNote != '' " ,null)
            Log.e(TAG,"cursor  601   "+cursor.count)
            if (cursor!!.moveToFirst()) {
                while (!cursor.isAfterLast){

                    agentNote_ArrayList.add(
                        AgentNoteModel(
                            cursor.getString(cursor.getColumnIndex("AgentNote")),
                            cursor.getString(cursor.getColumnIndex("AgentNoteType"))
                        )
                    )
                    array_sort.add(
                        AgentNoteModel(
                            cursor.getString(cursor.getColumnIndex("AgentNote")),
                            cursor.getString(cursor.getColumnIndex("AgentNoteType"))
                        )
                    )
                    cursor.moveToNext()
                }
            }

            sadapter = AgentNoteListAdapter(
                this@OfflineCallRemarkActivity,
                array_sort
            )
            list_view!!.setAdapter(sadapter)
            list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                // Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,view)
                array_sort.get(position).AgentNote
                tv_agentnote.setText(array_sort[position].AgentNote)
                // strBranchtype=array_sort[position].AgentNote
                // strBranchTypecode=array_sort[position].BranchCode
                dialog.dismiss()
            })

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
                        this@OfflineCallRemarkActivity,
                        array_sort
                    )
                    list_view!!.adapter = sadapter
                }
            })


        }
        catch (e: SQLiteException) {

        }
    }

    @SuppressLint("Range")
    private fun getCustomerNoteList(dialog: AlertDialog) {

        val db = dbHelper.writableDatabase
        var cursor: Cursor? = null
        arraysort = ArrayList<CustomerNoteModel>()
        customerNote_ArrayList = ArrayList<CustomerNoteModel>()

        try {
            cursor = db.rawQuery("select * from NoteHistorytable where CustomerNoteType='"+RemarksTypeUser+"' and CustomerNote != '' " ,null)
            Log.e(TAG,"cursor  601   "+cursor.count)
            if (cursor!!.moveToFirst()) {
                while (!cursor.isAfterLast){

                    customerNote_ArrayList.add(
                        CustomerNoteModel(
                            cursor.getString(cursor.getColumnIndex("CustomerNote")),
                            cursor.getString(cursor.getColumnIndex("CustomerNoteType"))
                        )
                    )
                    arraysort.add(
                        CustomerNoteModel(
                            cursor.getString(cursor.getColumnIndex("CustomerNote")),
                            cursor.getString(cursor.getColumnIndex("CustomerNoteType"))
                        )
                    )
                    cursor.moveToNext()
                }
            }

            adapter = CustomerNoteListAdapter(
                this@OfflineCallRemarkActivity,
                arraysort
            )
            list_view!!.setAdapter(adapter)
            list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                // Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,view)
                arraysort.get(position).CustomerNote
                tv_custnote.setText(arraysort[position].CustomerNote)
                // strBranchtype=array_sort[position].AgentNote
                // strBranchTypecode=array_sort[position].BranchCode
                dialog.dismiss()
            })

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
                        this@OfflineCallRemarkActivity,
                        arraysort
                    )
                    list_view!!.adapter = adapter
                }
            })


        }
        catch (e: SQLiteException) {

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
//            dbHelper.deleteSiteVisitData()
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

        imacustnote     = findViewById(R.id.imacustnote)
        imagentnote     = findViewById(R.id.imagentnote)
        immaster     = findViewById(R.id.immaster)
        imagentsave     = findViewById(R.id.imagentsave)
        imcustsave     = findViewById(R.id.imcustsave)
        im_down     = findViewById(R.id.im_down)

        til_agentnote     = findViewById(R.id.til_agentnote)
        til_custnote     = findViewById(R.id.til_custnote)

        imacustnote!!.setOnClickListener(this)
        imagentnote!!.setOnClickListener(this)
        im_down!!.setOnClickListener(this)
        imagentsave!!.setOnClickListener(this)
        imcustsave!!.setOnClickListener(this)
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
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.callstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            listView.emptyView = layout.findViewById(R.id.tv_no_data)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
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
                    when (listItem.indexOf(value)) {
                        0 -> strCallStatus = "1"
                        1 -> strCallStatus = "2"
                        2 -> strCallStatus = "3"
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
                remarksbyparty      = tv_custnote.text.toString(),
                remarksbyuser       = tv_agentnote.text.toString(),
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
                customermessage     = "",
                savenoteparty       = SaveNoteUser,  //customer
                savenoteuser        = SaveNoteParty,   // agent
                remarktypeparty     = RemarksTypeUser,
                remarktypeuser      = RemarksTypeParty,
                remarkmode          = RemarksMode
            )
        )



        if (result!!.equals(true)){
            progressDialog!!.dismiss()
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@OfflineCallRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Call Summary added successfully.")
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
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.riskstatus_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            val ivClose = layout.findViewById<android.widget.ImageView>(R.id.ivClose)
            listView.emptyView = layout.findViewById(R.id.tv_no_data)
            builder.setView(layout)
            val alertDialog = builder.create()
            ivClose?.setOnClickListener { alertDialog.dismiss() }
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
                    when (listItem.indexOf(value)) {
                        0 -> strRisktype = "1"
                        1 -> strRisktype = "2"
                        2 -> strRisktype = "3"
                    }
                    alertDialog.dismiss()
                }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

}
