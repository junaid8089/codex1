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
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.util.Base64
import android.widget.*
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.content.ContextCompat.getSystemService
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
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
import kotlinx.android.synthetic.main.activity_add_remark.*
import kotlinx.android.synthetic.main.activity_add_remark.chkNotice
import kotlinx.android.synthetic.main.activity_add_remark.chkVisit
import kotlinx.android.synthetic.main.activity_add_remark.imHome
import kotlinx.android.synthetic.main.activity_add_remark.imback
import kotlinx.android.synthetic.main.activity_add_remark.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark.tv_date
import kotlinx.android.synthetic.main.activity_add_remark.tv_risk
import kotlinx.android.synthetic.main.activity_add_remark.tv_time
import kotlinx.android.synthetic.main.activity_add_remark_admin.*
import kotlinx.android.synthetic.main.activity_add_remark_admin.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark_admin.etxt_lat
import kotlinx.android.synthetic.main.activity_add_remark_admin.etxt_long
import kotlinx.android.synthetic.main.activity_add_remark_admin.personal_img
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_Email
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_Post
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_address
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_mob_no
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_name
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_number
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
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
import java.security.spec.PSSParameterSpec.DEFAULT
import java.text.DateFormat.DEFAULT
import java.text.SimpleDateFormat
import java.util.*
import java.util.Base64.getEncoder
import javax.net.ssl.*

class AddRemarkAdminActivity : BaseActivity() , View.OnClickListener {

    val TAG: String="AddRemarkAdminActivity"
    lateinit var dbHelper : DBHandler
    private var strRisktype:String?=""

    private var transDate: String? = null
    private var nxtDate: String? = null
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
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
    var ReqTypeMode : String = ""
    var dircode:Int?=null
    var AudioFile:String =""
    var dateFormatGmt: SimpleDateFormat?=null
    var request: Boolean? = null
    private var progressDialog: ProgressDialog? = null
    private var transTime: String? = null
    private var result:Boolean? = null
    var jsnarray  = JSONArray()


    lateinit var personalJobjArrayList : JSONArray
    var Custname1 : String = ""
    var CusNumber : String = ""
    var address : String = ""
    var cusAddress1 : String = ""
    var Place : String = ""
    var Post : String = ""
    var District : String = ""
    var CusMobile : String = ""
    var Email : String = ""

    var mobileno : String =""
    var emailid : String =""


    var RemarksType : String = "2"
    var RemarksMode : String = "1"
    var RemarksTypeParty : String = "2"
    var RemarksTypeUser : String = "2"
    var SaveNoteParty : String = "false"
    var SaveNoteUser : String = "false"

    private var switchlang: Switch?=null
    private var agentswitchlang: Switch?=null
    private var customerswitchlang: Switch?=null
    private var imagentsave: ImageView?=null
    private var imcustsave: ImageView?=null
    private var im_down: LinearLayout?=null
    private var imacustnote: ImageView?=null
    private var imagentnote: ImageView?=null
    private var immaster: ImageView?=null

    private var til_agentnote: TextInputLayout?=null
    private var til_custnote: TextInputLayout?=null
    private var ll_custnote: LinearLayout?=null

    private var etxtsearch: EditText? =null
    private var list_view: ListView?=null
    private var array_sort =ArrayList<AgentNoteModel>()
    private var agentNote_ArrayList = ArrayList<AgentNoteModel>()
    private var sadapter: AgentNoteListAdapter? = null
    private var textlength = 0
    private var arraysort =ArrayList<CustomerNoteModel>()
    private var customerNote_ArrayList = ArrayList<CustomerNoteModel>()
    private var adapter: CustomerNoteListAdapter? = null

    private var tl_adminReview: TextInputLayout? = null
    private var tv_adminReview: TextInputEditText? = null
    var adminReview: String? = "0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark_admin)



        Accno       = intent.getStringExtra("AccountNo")!!
        Custname    = intent.getStringExtra("Custname")!!
        /* AudioFile   = intent.getStringExtra("audiofile")*/
        if(intent.getStringExtra("audiofile")!=null){
            AudioFile   = intent.getStringExtra("audiofile")!!
        }else{
            AudioFile = "";
        }
        SubModule   = intent.getStringExtra("SubModule")!!
        FK_Account  = intent.getStringExtra("FK_Account")!!
        request     = intent.getBooleanExtra("Request",false)
        ReqTypeMode     = intent.getStringExtra("ReqTypeMode")!!

        setRegViews()
        getPersonalDetail()

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+Accno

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
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)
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

    private fun setRegViews() {

        tvcustname  = findViewById(R.id.tvcustname)
        tvaccno     = findViewById(R.id.tvaccno)

        tv_date.keyListener=null
        tv_time.keyListener=null
        tv_risk.keyListener=null
        tv_custdate.keyListener=null

        tv_date.text!!.clear()
        tv_time.text!!.clear()
        tv_date.setOnClickListener(this)
        tv_time.setOnClickListener(this)

        val sdf = SimpleDateFormat("dd-MM-yyyy")
        val currentDate = sdf.format(Date())
        tv_date.setText(currentDate)
        val sdf1 = SimpleDateFormat("hh:mm a")
        val currentTime = sdf1.format(Date())
        tv_time.setText(currentTime)


        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tv_custdate.setOnClickListener(this)
        tv_risk.setOnClickListener(this)
        chkNotice.setOnClickListener(this)
        chkVisit.setOnClickListener(this)
        llResets.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        chkReview1.setOnClickListener(this)


        imacustnote     = findViewById(R.id.imacustnote)
        imagentnote     = findViewById(R.id.imagentnote)
        immaster     = findViewById(R.id.immaster)
        imagentsave     = findViewById(R.id.imagentsave)
        imcustsave     = findViewById(R.id.imcustsave)
        im_down     = findViewById(R.id.im_down)
        tv_adminReview = findViewById(R.id.tv_adminReview)
        tl_adminReview = findViewById(R.id.tl_adminReview)

        til_agentnote     = findViewById(R.id.til_agentnote)
        til_custnote     = findViewById(R.id.til_custnote)
        ll_custnote     = findViewById(R.id.ll_custnote)

        imacustnote!!.setOnClickListener(this)
        imagentnote!!.setOnClickListener(this)
        im_down!!.setOnClickListener(this)
        imagentsave!!.setOnClickListener(this)
        imcustsave!!.setOnClickListener(this)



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
            R.id.tv_custdate -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                dateSelector1()
            }
            R.id.tv_date -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                dateSelector2()
            }
            R.id.tv_time -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                getTime(tv_time,this)
            }
            R.id.tv_risk -> {
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                getRisk()
            }
            R.id.chkVisit->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                if(chkVisit.isChecked){
                    siteVisit= "2"
                }else{
                    siteVisit= "0"
                }
            }
            R.id.chkNotice->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                if(chkNotice.isChecked){
                    cNotice = 1
                }else{
                    cNotice = 0
                }
            }

            R.id.chkReview1 -> {
                Log.v("sfsdfsdd", "review Clicked")
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)
                if (chkReview1.isChecked) {
                    tl_adminReview!!.visibility = View.VISIBLE
                    adminReview = "1"
                } else {
                    tl_adminReview!!.visibility = View.GONE
                    tv_adminReview!!.setText("")
                    adminReview = "0"
                }
            }
            R.id.llResets ->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                resetAll()
            }

            R.id.btnSubmit ->{
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                checkValidation()
            }

            R.id.imagentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                getAgentNote()
            }
            R.id.imacustnote -> {
                // Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,v)
                getCustomerNote()
            }
            R.id.im_down -> {
                Log.e(TAG, "immaster  351  " + RemarksMode)
                Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity, v)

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



    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@AddRemarkAdminActivity,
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
        val datePickerDialog = DatePickerDialog(this@AddRemarkAdminActivity,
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

    private fun checkValidation() {

        Log.e(TAG,"356   "+cNotice+"  "+siteVisit+"  "+strRisktype)

        if(strRisktype!!.isEmpty()){
            tv_agentnote.error = "Please Select risk type"
        }
        else if(tv_agentnote.text.toString().trim().isEmpty()){
            tv_agentnote.error = "Please Enter Agent Note"
        }else if (adminReview.equals("1") && tv_adminReview!!.text!!.length == 0) {
            Log.v("sfsdfsdfs", "in")
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@AddRemarkAdminActivity,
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
        }else{
            offlineActions()
        }

    }

    fun offlineActions() {


        dbHelper = DBHandler(this)
        if (ArrayList(dbHelper.readAllData()).size == 0) {
            Log.e(TAG,"saveDataItems   282")
            saveDataItems()

        }
        else {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please synchronize your offline data & continue.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id ->
                    Log.e(TAG,"syncData   292")
                           syncData()
                    dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            nbutton.setTextColor(Color.MAGENTA)
        }


//        saveDataItems()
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
                progressDialog = ProgressDialog(this@AddRemarkAdminActivity, R.style.Progress)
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
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode",  "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG,"requestObject1   "+requestObject1)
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
                                progressDialog!!.dismiss()
                                Log.e(TAG,"HHHHHHHH   "+response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                    personalJobjArrayList = jobjt.getJSONArray("personalDetailsList")

                                    Custname1 = personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    CusNumber = personalJobjArrayList.getJSONObject(0).getString("CusNumber")
                                    address = personalJobjArrayList.getJSONObject(0).getString("ParentName")
                                    cusAddress1 = personalJobjArrayList.getJSONObject(0).getString("CusAddress1")
                                    Place = personalJobjArrayList.getJSONObject(0).getString("Place")
                                    Post  = personalJobjArrayList.getJSONObject(0).getString("Post")
                                    District  = personalJobjArrayList.getJSONObject(0).getString("District")
                                    CusMobile  = personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                    Email  = personalJobjArrayList.getJSONObject(0).getString("Email")



                                    tv_name.text        = personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    tv_number.text      = personalJobjArrayList.getJSONObject(0).getString("ShaNumber")
                                    tv_address.text     = personalJobjArrayList.getJSONObject(0).getString("ParentName")
                                    tv_CusAddress1.text = personalJobjArrayList.getJSONObject(0).getString("CusAddress1") +", "+ personalJobjArrayList.getJSONObject(0).getString("Place")
                                    tv_Post.text        = personalJobjArrayList.getJSONObject(0).getString("Post") +", "+ personalJobjArrayList.getJSONObject(0).getString("District")
                                    if(!personalJobjArrayList.getJSONObject(0).getString("CusMobile").isEmpty()) {
                                        tv_mob_no.text = "Mobile No : " + personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                        mobileno=personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                    }
                                    if(!personalJobjArrayList.getJSONObject(0).getString("Email").isEmpty()) {
                                        tv_Email.text ="Email Id : "+personalJobjArrayList.getJSONObject(0).getString("Email")
                                        emailid=personalJobjArrayList.getJSONObject(0).getString("Email")
                                    }

                                    val CusImage=personalJobjArrayList.getJSONObject(0).getString("CusImage")

                                    if (!CusImage!!.isEmpty()) {
                                        try {
                                            val decodedString = Base64.decode(CusImage, Base64.DEFAULT)
                                            ByteArrayToBitmap(decodedString)
                                            val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                            val stream = ByteArrayOutputStream()
                                            decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                            Glide.with(this@AddRemarkAdminActivity) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(personal_img)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }



                                }

                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkAdminActivity,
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
        NoSuchAlgorithmException::class, KeyManagementException::class)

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
                progressDialog = ProgressDialog(this@AddRemarkAdminActivity, R.style.Progress)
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
                    val sharedPref: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    val sharedPref2: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF9, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)
                    val d= Date()
                    val  sdf= SimpleDateFormat("hh:mm a")
                    var currentDateTimeString = sdf.format(d)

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
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {
                        transTime=tv_time.text.toString()
                        val sdf3 = SimpleDateFormat("hh:mm a")
                        val TmTime = sdf3.parse(transTime)
                        val sdf4 = SimpleDateFormat("HH:mm:ss")
                        transTime = sdf4.format(TmTime)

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
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("TransDate", transDate )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("RemarksByParty", tv_custnote.text.toString())
                        requestObject1.put("RemarksByUser", tv_agentnote.text.toString())
                        requestObject1.put("NextActDate", nxtDate )
                        requestObject1.put("ActionMode", "0")
                        requestObject1.put("AdminReviewMode", adminReview)
                        requestObject1.put("AdminReviewReason", tv_adminReview!!.text.toString())
                        requestObject1.put("ActionReqNotice", cNotice)
                        requestObject1.put("ActionReqSitevisit", siteVisit)
                        requestObject1.put("ActionTime", transTime)
                        requestObject1.put("ActionDuration", "")
                        requestObject1.put("CallStatus", "")
                        requestObject1.put("LandMarkimage", "")
                        requestObject1.put("VoiceNote", "")
                        requestObject1.put("AccountRiskType",strRisktype )
                        requestObject1.put("OdmdtlCollectionAmount", "")
                        requestObject1.put("CuslocLongitude", "")
                        requestObject1.put("CuslocLatitude", "")
                        requestObject1.put("CuslocLocName", "")
                        requestObject1.put("CuslocLandMark1", "")
                        requestObject1.put("CuslocLandMark2", "")
                        requestObject1.put("BankKey",  resources.getString(R.string.BankKey))
                        requestObject1.put("CallType", "0")
                        requestObject1.put("ReqTypeMode", ReqTypeMode)

                        requestObject1.put("SaveNoteParty", SaveNoteUser) // true/false  // customer
                        requestObject1.put("RemarksTypeUser", RemarksTypeParty) // eng 2 /mal 1  // agent
                        requestObject1.put("RemarksMode", RemarksMode) //save 0 / 1  // agent
                        requestObject1.put("RemarksTypeParty", RemarksTypeUser)// eng 2 /mal 1 // customer
                        requestObject1.put("SaveNoteUser", SaveNoteParty)  //true/false  // agent

                        Log.e(TAG,"requestObject1  10351    "+requestObject1)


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
                    val call = apiService.getOdMonActionDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                Log.e(TAG,"response  10352    "+response.body())
                                progressDialog!!.dismiss()
                                val jObject1 = JSONObject(response.body())
                                val jobjt1 = jObject1.getJSONObject("OdMonActionDetailsList")
                                if (jObject1.getString("StatusCode") == "0"){
                                    progressDialog!!.dismiss()


                                    // Toast.makeText(applicationContext,"site visited",Toast.LENGTH_LONG).show()
                                    val dialogBuilder1 = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkAdminActivity,
                                        R.style.MyDialogTheme
                                    )
                                    // dialogBuilder1.setMessage("Site visit details added successfully.")
                                    dialogBuilder1.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                finish()

                                                dialog.dismiss()
                                            })
                                    val alert1 = dialogBuilder1.create()
                                    alert1.show()
                                    val pbutton = alert1.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else if(jObject1.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddRemarkAdminActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AddRemarkAdminActivity)
                                            startActivity(Intent(this@AddRemarkAdminActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkAdminActivity,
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
                            }catch (e: Exception) {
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
                    /* val mySnackbar = Snackbar.make(
                         findViewById(R.id.rl_main),
                         " Some technical issues.", Snackbar.LENGTH_SHORT
                     )
                     mySnackbar.show()*/
                    Snackbar.make(findViewById(android.R.id.content), " Some technical issues.", Snackbar.LENGTH_LONG).show();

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

    private fun syncData(){
        when(ConnectivityUtils.isConnected(this!!)) {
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
                    progressDialog = ProgressDialog(this@AddRemarkAdminActivity, R.style.Progress)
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
                    var token1:String=""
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
                        token1=TokenSP.getString("Token", null)!!
                        // requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("UserAction", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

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
                                    jsonObject1.put("SaveNoteUser", cursor.getString(cursor.getColumnIndex("savenoteparty")))
                                    jsonObject1.put("RemarksTypeUser", cursor.getString(cursor.getColumnIndex("remarktypeparty")))
                                    jsonObject1.put("RemarksTypeParty", cursor.getString(cursor.getColumnIndex("remarktypeuser")))
                                    jsonObject1.put("RemarksMode", cursor.getString(cursor.getColumnIndex("remarkmode")))
                                    jsonObject1.put("SaveNoteParty", cursor.getString(cursor.getColumnIndex("savenoteuser")))

                                    Log.e(TAG,"jsonObject1  526   "+jsonObject1);

                                }
                                catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                                try {
                                    jsonArray.put(i, jsonObject1)
                                    Log.e(TAG,"jsonArray  534   "+jsonArray);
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
                    val call  = apiService.getUpdateOffLineDataInfo("perfect_url",token1,body)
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

                                        dbHelper = DBHandler(this@AddRemarkAdminActivity)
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
                                                customermessage     = jsonObject.getString("customermessage"),
                                                savenoteparty = jsonObject.getString("savenoteparty"),
                                                savenoteuser = jsonObject.getString("savenoteuser"),
                                                remarktypeparty = jsonObject.getString("remarktypeparty"),
                                                remarktypeuser = jsonObject.getString("remarktypeuser"),
                                                remarkmode = jsonObject.getString("remarkmode")
                                            )
                                        )
                                    }
                                    dbHelper.deleteSiteVisitData()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddRemarkAdminActivity, R.style.MyDialogTheme)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddRemarkAdminActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            Config.dologoutchanges(this@AddRemarkAdminActivity)
                                            startActivity(Intent(this@AddRemarkAdminActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddRemarkAdminActivity, R.style.MyDialogTheme)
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
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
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

    private fun resetAll() {

        tv_risk.text   = null
        strRisktype             = ""
        tv_agentnote.text       = null
        tv_custnote.text        = null
        tv_custdate.text        = null
        chkVisit.isChecked =false
        chkNotice.isChecked=false
        siteVisit = "0"
        cNotice = 0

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

    private fun getAgentNoteList(dialog: AlertDialog) {

        when(ConnectivityUtils.isConnected(this)) {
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
                    var token1:String=""
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1=TokenSP.getString("Token", null)!!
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
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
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
                    val call = apiService.getAgentNoteHistoryDetails("perfect_url",token1,body)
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
                                            this@AddRemarkAdminActivity,
                                            array_sort
                                        )
                                        list_view!!.setAdapter(sadapter)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            // Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,view)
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
                                                this@AddRemarkAdminActivity,
                                                array_sort
                                            )
                                            list_view!!.adapter = sadapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkAdminActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkAdminActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkAdminActivity,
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
                                        this@AddRemarkAdminActivity,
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
                                this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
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
                    var token1:String=""
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1=TokenSP.getString("Token", null)!!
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
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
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
                    val call = apiService.getAgentNoteHistoryDetails("perfect_url",token1,body)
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
                                            this@AddRemarkAdminActivity,
                                            arraysort
                                        )
                                        list_view!!.setAdapter(adapter)
                                        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
                                            // Config.Utils.hideSoftKeyBoard(this@AddRemarkAdminActivity,view)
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
                                                this@AddRemarkAdminActivity,
                                                arraysort
                                            )
                                            list_view!!.adapter = adapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@AddRemarkAdminActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                Config.dologoutchanges(this@AddRemarkAdminActivity)
                                                startActivity(
                                                    Intent(
                                                        this@AddRemarkAdminActivity,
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
                                        this@AddRemarkAdminActivity,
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
                                this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@AddRemarkAdminActivity.findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }


}