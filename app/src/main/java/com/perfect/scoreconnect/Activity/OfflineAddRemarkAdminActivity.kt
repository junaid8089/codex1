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
import android.database.sqlite.SQLiteException
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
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
import kotlinx.android.synthetic.main.activity_add_remark_admin.btnSubmit
import kotlinx.android.synthetic.main.activity_add_remark_admin.chkNotice
import kotlinx.android.synthetic.main.activity_add_remark_admin.chkVisit
import kotlinx.android.synthetic.main.activity_add_remark_admin.imHome
import kotlinx.android.synthetic.main.activity_add_remark_admin.imback
import kotlinx.android.synthetic.main.activity_add_remark_admin.llResets
import kotlinx.android.synthetic.main.activity_add_remark_admin.pers_info_detail
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_agentnote
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_custdate
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_custnote
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_date
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_risk
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_time
import kotlinx.android.synthetic.main.activity_add_remark_admin.tvaccno
import kotlinx.android.synthetic.main.activity_add_remark_admin.tvcustname
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

class OfflineAddRemarkAdminActivity : BaseActivity() , View.OnClickListener{

    public val TAG:String ="OfflineAddRemarkAdminActivity"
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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity, v)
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

        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        tv_custdate.setOnClickListener(this)
        tv_risk.setOnClickListener(this)
        chkNotice.setOnClickListener(this)
        chkVisit.setOnClickListener(this)
        llResets.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)


        imacustnote     = findViewById(R.id.imacustnote)
        imagentnote     = findViewById(R.id.imagentnote)
        immaster     = findViewById(R.id.immaster)
        imagentsave     = findViewById(R.id.imagentsave)
        imcustsave     = findViewById(R.id.imcustsave)
        im_down     = findViewById(R.id.im_down)

        til_agentnote     = findViewById(R.id.til_agentnote)
        til_custnote     = findViewById(R.id.til_custnote)
        ll_custnote     = findViewById(R.id.ll_custnote)

        imacustnote!!.setOnClickListener(this)
        imagentnote!!.setOnClickListener(this)
        im_down!!.setOnClickListener(this)
        imagentsave!!.setOnClickListener(this)
        imcustsave!!.setOnClickListener(this)

    }

    @SuppressLint("LongLogTag")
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
                Config.Utils.hideSoftKeyBoard(this@OfflineAddRemarkAdminActivity, v)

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

    @SuppressLint("LongLogTag", "Range")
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
                this@OfflineAddRemarkAdminActivity,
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
                        this@OfflineAddRemarkAdminActivity,
                        array_sort
                    )
                    list_view!!.adapter = sadapter
                }
            })


        }
        catch (e: SQLiteException) {

        }
    }

    @SuppressLint("LongLogTag", "Range")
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
                this@OfflineAddRemarkAdminActivity,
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
                        this@OfflineAddRemarkAdminActivity,
                        arraysort
                    )
                    list_view!!.adapter = adapter
                }
            })


        }
        catch (e: SQLiteException) {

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
            remarksbyparty      = tv_custnote.text.toString(),
            remarksbyuser       = tv_agentnote.text.toString(),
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
            customermessage     = "",
            savenoteparty       = SaveNoteUser,
            savenoteuser        = SaveNoteParty,
            remarktypeparty     = RemarksTypeUser,
            remarktypeuser      = RemarksTypeParty,
            remarkmode          = RemarksMode
        )
        )

        if (result!!.equals(true)){
            progressDialog!!.dismiss()
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@OfflineAddRemarkAdminActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage(" Remark added successfully.")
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