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
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_add_remark_admin.*
import kotlinx.android.synthetic.main.activity_add_remark_admin.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark_admin.chkNotice
import kotlinx.android.synthetic.main.activity_add_remark_admin.chkVisit
import kotlinx.android.synthetic.main.activity_add_remark_admin.imHome
import kotlinx.android.synthetic.main.activity_add_remark_admin.imback
import kotlinx.android.synthetic.main.activity_add_remark_admin.pers_info_detail
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_date
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_risk
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_time
import kotlinx.android.synthetic.main.activity_add_remark_admin.tvaccno
import kotlinx.android.synthetic.main.activity_add_remark_admin.tvcustname
import kotlinx.android.synthetic.main.activity_addremark.*

import java.text.SimpleDateFormat
import java.util.*

class OfflineAddRemarkAdminActivity : AppCompatActivity() , View.OnClickListener{

    private var progressDialog      : ProgressDialog?        = null
    private var submodule           : String?                = null
    private var fkaccount           : String?                = null
    private var cusname           : String?                = null
    private var loannumber            : String?                = null
    private var membernumb           : String?                = null
    private var odmonuseradmin            : String?                = null

    private var mYear:Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0

    private var strRisktype:String?=""
    var siteVisit:String?="0"
    var cNotice:Int?=0

    lateinit var dbHelper : DBHandler
    private var result:Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_add_remark_admin)

        dbHelper = DBHandler(this)
        setRegViews()

        val sdf = SimpleDateFormat("dd-MM-yyyy")
        val currentDate = sdf.format(Date())
        tv_date.setText(currentDate)
        val sdf1 = SimpleDateFormat("hh:mm a")
        val currentTime = sdf1.format(Date())
        tv_time.setText(currentTime)


        if (getIntent().hasExtra("SubModule")) {
            submodule = intent.getStringExtra("SubModule")
        }
        if (getIntent().hasExtra("FK_Account")) {
            fkaccount = intent.getStringExtra("FK_Account")
        }
        if (getIntent().hasExtra("cusname")) {
            cusname = intent.getStringExtra("cusname")
        }

        if (getIntent().hasExtra("membernumb")) {
            membernumb = intent.getStringExtra("membernumb")
        }
        if (getIntent().hasExtra("loannumber")) {
            loannumber = intent.getStringExtra("loannumber")
        }

//        tvcustname!!.text = cusname
//        tvaccno!!.text = "Loan Account : "+fkaccount
        tvcustname!!.text = cusname + "\n("+ membernumb +")"
//        tvcustname!!.text = cusname
        tvaccno!!.text = loannumber


    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imHome.visibility=View.INVISIBLE

        pers_info_detail.visibility = View.GONE
        tvcustname.visibility=View.VISIBLE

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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                dateSelector1()
            }
            R.id.tv_date -> {
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                dateSelector2()
            }
            R.id.tv_time -> {
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                getTime(tv_time,this)
            }
            R.id.tv_risk -> {
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                getRisk()
            }
            R.id.chkVisit->{
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                if(chkVisit.isChecked){
                    siteVisit= "2"
                }else{
                    siteVisit= "0"
                }
            }
            R.id.chkNotice->{
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                if(chkNotice.isChecked){
                    cNotice = 1
                }else{
                    cNotice = 0
                }
            }
            R.id.llResets ->{
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                resetAll()
            }

            R.id.btnSubmit ->{
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity,v)
                checkValidation()
            }
        }


    }

    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@OfflineAddRemarkAdminActivity,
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
        val datePickerDialog = DatePickerDialog(this@OfflineAddRemarkAdminActivity,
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
    private fun checkValidation() {


        if(strRisktype!!.isEmpty()){
            tv_agentnote.error = "Please Select risk type"
        }
        else if(tv_agentnote.text.toString().trim().isEmpty()){
            tv_agentnote.error = "Please Enter Agent Note"
        }else{
            offlineActions()
        }

    }

    private fun offlineActions() {
        progressDialog = ProgressDialog(this@OfflineAddRemarkAdminActivity, R.style.Progress)
        progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
        progressDialog!!.setCancelable(false)
        progressDialog!!.isIndeterminate = true
        progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
        progressDialog!!.show()

        val d= Date()
        val  sdf= SimpleDateFormat("hh:mm a")
        var currentDateTimeString = sdf.format(d)

        /*  val sharedPref: SharedPreferences =
              getSharedPreferences(Config.SHARED_PREF1, 0)
          var odmonuser = sharedPref.getString("FK_OdMonUsers", null)
  */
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
            cusname             = cusname.toString(),
            loannumber          = loannumber.toString(),
            fkodmonusers        = odmonuseradmin!!,
            transdate           = tv_date.text.toString(),
            submodule           = submodule.toString(),
            fkaccount           = fkaccount.toString(),
            remarksbyparty      = tv_agentnote.text.toString(),
            remarksbyuser       = tv_custnote.text.toString(),
            nextactiondate      = tv_custdate.text.toString(),
            actionmode          = "0",
            actionreqnotice     = ""+cNotice,
            actionreqsitevisit  = siteVisit!!,
            actiontime          = currentDateTimeString,
            actionduration      = "",
            callstatus          = "",
            landmarkimg         = "",
            voicenote           = "",
            accountrisktype     = strRisktype.toString(),
            collectionamount    = "",
            cusloclongitude     = "",
            cusloclatitude      = "",
            cuslocname          = "",
            cusloclandmark1     = "",
            cusloclandmark2     = "",
            sendackno           = "",
            customermessage     = ""
        )
        )

        if (result!!.equals(true)){
            progressDialog!!.dismiss()
            val dialogBuilder = android.app.AlertDialog.Builder(
                this@OfflineAddRemarkAdminActivity,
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
                this@OfflineAddRemarkAdminActivity,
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
}