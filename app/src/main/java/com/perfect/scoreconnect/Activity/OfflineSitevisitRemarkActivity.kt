package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.textfield.TextInputLayout
import com.perfect.scoreconnect.Adapter.AgentNoteListAdapter
import com.perfect.scoreconnect.Adapter.CustomerNoteListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.RoundedImageView
import com.perfect.scoreconnect.Model.AgentNoteModel
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_addremark.*
import java.io.*
import java.text.SimpleDateFormat
import java.util.*


class OfflineSitevisitRemarkActivity: BaseActivity(),GoogleApiClient.ConnectionCallbacks,
    GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener,View.OnClickListener  {

    private var progressDialog      : ProgressDialog?        = null
    private var mGoogleApiClient    : GoogleApiClient?       = null
    private var mLocation           : Location?              = null
    private var mLocationManager    : LocationManager?       = null
    private var destination         : File?                  = null
    private var mLocationRequest    : LocationRequest?       = null
    private val UPDATE_INTERVAL     = (2 * 1000).toLong()  /* 10 secs */
    private val FASTEST_INTERVAL    : Long                   = 2000 /* 2 sec */
    private var submodule           : String?                = null
    private var fkaccount           : String?                = null
    private var strImage            : String?                = null
    private var cusname           : String?                = null
    private var membernumb           : String?                = null
    private var loannumber            : String?                = null
    private var odmonuseradmin            : String?                = null
    private var strRisktype         : String?                = ""
    private var locationManager     : LocationManager?       = null
    private var lat                 = ""
    private var longi               = ""
    private var mYear               : Int   = 0
    private var mMonth              : Int   = 0
    private val mHour               : Int   = 0
    private var mDay                : Int   = 0
    private var location            = ""
    private val mMinute             : Int   = 0
    private var encode1             = ""
    private var encode2             = ""
    private val GALLERY             = 1
    private val CAMERA              = 2
    private var image1              = ""
    private var image2              = ""
    private val MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE       = 1
    private val MY_PERMISSIONS_REQUEST_LOCATION             = 1
    var gps_enabled                 : Boolean               = false
    var network_enabled             : Boolean               = false



    lateinit var dbHelper : DBHandler
    private var result:Boolean? = null

    internal var transactionlist = ArrayList<SiteVisitModel>()

    var RemarksType : String = "2"
    var RemarksMode : String = "1"
    var RemarksTypeParty : String = "2"
    var RemarksTypeUser : String = "2"
    var SaveNoteParty : String = "false"
    var SaveNoteUser : String = "false"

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


    @RequiresApi(Build.VERSION_CODES.O)
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_addremark)


        dbHelper = DBHandler(this)

        setRegViews()

     //   decodes()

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

        mGoogleApiClient = GoogleApiClient.Builder(this)
            .addConnectionCallbacks(this)
            .addOnConnectionFailedListener(this)
            .addApi(LocationServices.API)
            .build()
        mLocationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        checkGPSStatus()
        tvcustname!!.text = cusname + "\n("+ membernumb +")"
        tvaccno!!.text = loannumber

        checkLocationPermission()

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
                Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity, v)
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

    @SuppressLint("NewApi")
    private fun decodes() {


        val string = "Some text"
        // encode a string using Base64 encoder
        val encoder: Base64.Encoder = Base64.getEncoder()
        val encoded: String = encoder.encodeToString(string.toByteArray())
       // println("Encoded Data: $encoded")
        Log.e(TAG,"Encoded Data  :   "+encoded)
        Log.e(TAG,"Encoded Data  :   "+encoded.toByteArray())

        // decode the encoded data
        val decoder: Base64.Decoder = Base64.getDecoder()
        val decoded = String(decoder.decode(encoded))
      //  println("Decoded Data: $decoded")
        Log.e(TAG,"Decoded Data  :   "+decoded)


    }

    private fun setRegViews() {

        pers_info_detail.visibility = View.GONE
        tvcustname.visibility=View.VISIBLE
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imHome.visibility=View.INVISIBLE
        tv_custdate.setOnClickListener(this)
        tv_custdate.keyListener=null

        tv_date.keyListener=null
        tv_time.keyListener=null
        edt_txt_risktype.setOnClickListener(this)
        edt_txt_risktype.keyListener=null

        imgv_fileupload.setOnClickListener(this)
        imgv_fileupload2.setOnClickListener(this)
        ll_location!!.setOnClickListener(this)
        llReset.setOnClickListener(this)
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

    @SuppressLint("MissingPermission")
    override fun onConnected(p0: Bundle?) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            return
        }
        startLocationUpdates()
        mLocation = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient)
        if (mLocation == null) {
            startLocationUpdates()
        }
        if (mLocation != null) {

        }
        else {
           Toast.makeText(this, "Location not Detected.", Toast.LENGTH_SHORT).show()
       }
    }

    override fun onConnectionSuspended(i: Int) {
        Log.i(TAG, "Connection Suspended")
        mGoogleApiClient!!.connect()
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
        Log.i(TAG, "Connection failed. Error: " + connectionResult.getErrorCode())
    }

    override fun onStart() {
        super.onStart()
        if (mGoogleApiClient != null) {
            mGoogleApiClient!!.connect()
        }
    }

    override fun onStop() {
        super.onStop()
        if (mGoogleApiClient!!.isConnected()) {
            mGoogleApiClient!!.disconnect()
        }
    }

    @SuppressLint("MissingPermission")
    protected fun startLocationUpdates() {
        mLocationRequest = LocationRequest.create()
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
            .setInterval(UPDATE_INTERVAL)
            .setFastestInterval(FASTEST_INTERVAL)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            return
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this)
    }

    override fun onLocationChanged(location: Location) {
        val msg = "Updated Location: " + java.lang.Double.toString(location.latitude) + "," + java.lang.Double.toString(location.longitude)
        // You can now create a LatLng Object for use with maps
        val latLng = LatLng(location.latitude, location.longitude)
        lat = location.latitude.toString()
        longi = location.longitude.toString()
//        getAddress()
    }

//    private fun getAddress() {
//        val geocoder: Geocoder
//        val addresses: List<Address>
//            geocoder            = Geocoder(this, Locale.getDefault())
//        val latitude: Double    = lat.toDouble()//here lat is string
//        val longitude: Double   = longi.toDouble()//here long is string
//            addresses           = geocoder.getFromLocation(latitude, longitude, 1)
//        val address     = addresses.get(0).getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
//        val city        = addresses.get(0).getLocality()
//        location                = address + "." + city
//    }

    companion object {
        private val TAG = "MainActivity"
    }

    override fun onClick(v: View) {
        when(v.id) {
            R.id.ll_location -> {
                checkLocationPermission()
                if (lat!=null && longi !=null) {
                    ll_loc.visibility       = View.VISIBLE
                    etxt_lat.text           = Editable.Factory.getInstance().newEditable(lat)

                    etxt_long.text          = Editable.Factory.getInstance().newEditable(longi)
                }
                if (!etxt_lat.text!!.equals("") || !etxt_lat.text!!.equals("")) {
                    etxt_lat.keyListener    = null
                    etxt_long.keyListener   = null
                }

            }
            R.id.imgv_fileupload -> {
                strImage="1"
                showPictureDialog()
            }
            R.id.imgv_fileupload2 -> {
                strImage="2"
                showPictureDialog()
            }
            R.id.tv_custdate -> {
                dateSelector1()
            }
            R.id.edt_txt_risktype -> {
                getRisk()
            }
            R.id.llReset -> {
                resetAll()
            }
            R.id.btnSubmit -> {
                if(tv_agentnote.text.toString().trim().isEmpty()){
                    tv_agentnote.error = "Please Enter Agent Note"
                }
                else{
                    getAddRemark()
                }

            }
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }

            R.id.imagentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity,v)
                getAgentNote()
            }
            R.id.imacustnote -> {
                // Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity,v)
                getCustomerNote()
            }
            R.id.im_down -> {

                Log.e(TAG, "immaster  351  " + RemarksMode)
                Config.Utils.hideSoftKeyBoard(this@OfflineSitevisitRemarkActivity, v)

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




            }

            R.id.imagentsave -> {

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
            val builder = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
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
            val builder = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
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
                this@OfflineSitevisitRemarkActivity,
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
                        this@OfflineSitevisitRemarkActivity,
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
                this@OfflineSitevisitRemarkActivity,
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
                        this@OfflineSitevisitRemarkActivity,
                        arraysort
                    )
                    list_view!!.adapter = adapter
                }
            })


        }
        catch (e: SQLiteException) {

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
            val adapter = ArrayAdapter(this, R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_risktype.setText(value)
                when (listItem.indexOf(value)) {
                    0 -> strRisktype = "1"
                    1 -> strRisktype = "2"
                    2 -> strRisktype = "3"
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkGPSStatus() {

        gps_enabled = mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)
        network_enabled = mLocationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if(!gps_enabled && !network_enabled) {
            // notify user
            showLocationIsDisabledAlert()
        }


    }

    private fun showLocationIsDisabledAlert() {

        val dialog = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
        dialog.setTitle("Allow Permissions")
            .setMessage("This app wants to change your device settings.")
            .setPositiveButton("Location Settings") { paramDialogInterface, paramInt ->
                val myIntent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(myIntent)
            }
            .setNegativeButton("Deny") { paramDialogInterface, paramInt ->


                val intent = Intent(this,HomeActivity::class.java)
                startActivity(intent)
            }
        dialog.show()
    }

    private fun dateSelector1() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this@OfflineSitevisitRemarkActivity,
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


    private fun getAddRemark() {

        progressDialog = ProgressDialog(this@OfflineSitevisitRemarkActivity, R.style.Progress)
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

        if(image1.equals(""))
        {
            encode1 = ""
        }
        else
        {
            val bitmap = BitmapFactory.decodeFile(image1)
            val stream =  ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                encode1 = Base64.getEncoder().encodeToString(stream.toByteArray());

//                val decode: ByteArray = Base64.getDecoder().decode(encode1)
//
//                val charset = Charsets.UTF_8
//                val byteArray = Base64.getEncoder().encodeToString(stream.toByteArray()).toByteArray(charset)
                Log.e(TAG,"byteArray   100811     "+stream.toByteArray())
                Log.e(TAG,"toByteArray   100811     "+encode1.toByteArray())

                val by = encode1.toByteArray()
                val s: String = String(by)
                Log.e(TAG,"byteArray   1008112     "+by.toString())
                Log.e(TAG,"byteArray   1008112     "+s)
                Log.e(TAG,"byteArray   1008112     "+s)

            } else {
                encode1 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)

//                val charset = Charsets.UTF_8
//                val byteArray =(android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)).toByteArray(charset)

                Log.e(TAG,"byteArray   100821     "+stream.toByteArray())
                Log.e(TAG,"byteArray   100821     "+encode1.toByteArray())
            }
        }
        if(image2.equals(""))
        {
            encode2 = ""
        }
        else
        {
            val bitmap = BitmapFactory.decodeFile(image2)
            val stream =  ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                encode2 = Base64.getEncoder().encodeToString(stream.toByteArray())
            } else {
                encode2 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
            }
        }

        Log.e(TAG,"encode1  10201    "+encode1)
        Log.e(TAG,"encode2  10202    "+encode2)
        Log.e(TAG,"encode1  102011    "+encode1)
        Log.e(TAG,"encode2  102022    "+encode2)

        result = dbHelper.insertCusSiteVisit(SiteVisitModel(
            cusname             = cusname.toString(),
            loannumber          = loannumber.toString(),
            fkodmonusers        = odmonuseradmin!!,
            transdate           = tv_date.text.toString(),
            submodule           = submodule.toString(),
            fkaccount           = fkaccount.toString(),
            remarksbyparty      = tv_custnote.text.toString(),
            remarksbyuser       = tv_agentnote.text.toString(),
            nextactiondate      = tv_custdate.text.toString(),
            actionmode          = "2",
            actionreqnotice     = "0",
            actionreqsitevisit  = "0",
            actiontime          = currentDateTimeString,
            actionduration      = "0",
            callstatus          = "0",
            landmarkimg         = null.toString(),
            voicenote           = "0",
            accountrisktype     = strRisktype.toString(),
            collectionamount    = tv_custamt.text.toString(),
            cusloclongitude     = etxt_long.text.toString(),
            cusloclatitude      = etxt_lat.text.toString(),
            cuslocname          = location,
            cusloclandmark1     = encode1,
            cusloclandmark2     = encode2,
            sendackno           = "",
            customermessage     = "",
            savenoteparty       = SaveNoteUser,
            savenoteuser        = SaveNoteParty,
            remarktypeparty     = RemarksTypeUser,
            remarktypeuser      = RemarksTypeParty,
            remarkmode          = RemarksMode
        ))

        if (result!!.equals(true)){
            progressDialog!!.dismiss()
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@OfflineSitevisitRemarkActivity,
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
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@OfflineSitevisitRemarkActivity,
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

    private fun showPictureDialog() {

        val pictureDialog = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
        pictureDialog.setTitle("Select From")
        val pictureDialogItems = arrayOf("Gallery", "Camera")
        pictureDialog.setItems(pictureDialogItems
        ) { dialog, which ->
            when (which) {
                0 -> choosePhotoFromGallary()
                1 -> takePhotoFromCamera()
            }
        }
        pictureDialog.show()

    }

    private fun takePhotoFromCamera() {
      val photo =  Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(photo, CAMERA)
    }

    private fun choosePhotoFromGallary() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY)
    }

    public override fun onActivityResult(requestCode:Int, resultCode:Int, data: Intent?) {

        super.onActivityResult(requestCode, resultCode, data)

        val bitmap: Bitmap
        if (requestCode == GALLERY) {
            if (data != null) {
                val contentURI = data!!.data

                Log.e(TAG,"fileSizeInKB   16601    "+contentURI.toString())
                val picturePath = getRealPathFromURI(contentURI!!)
                Log.e(TAG,"picturePath   16601    "+picturePath)
                val file = File(picturePath)

                if (file.exists()) {
                    val bytes = file.length().toDouble()
                    val kilobytes = bytes / 1024
                    // converting file size to bytes to kb
                    val megabytes = kilobytes / 1024
                    // converting file size tolb to mb
                    val gigabytes = megabytes / 1024
                    Log.e(TAG,"bytes   166011    "+bytes)
                    Log.e(TAG,"kilobytes   166012    "+kilobytes)
                    Log.e(TAG,"megabytes   166013    "+megabytes)

//                    if (megabytes < 2){
                        try {
                            var selectedImageUri: Uri = data.getData()!!
                          //  data.getData()

                            val bitmap2 = BitmapFactory.decodeFile(file.absolutePath)

                            val nh = (bitmap2.getHeight() * (512.0 / bitmap2.getWidth()))
                            val scaled = Bitmap.createScaledBitmap(bitmap2, 512, nh.toInt(), true)
//                            bitmap2!!.compress(Bitmap.CompressFormat.JPEG, 50, bytes2)
//
//
                            val pixel2 = scaled.getPixel(0, 1)
                            Log.e(TAG,"pixel2        169332  "+pixel2)

                            destination = File((Environment.getExternalStorageDirectory()).toString() + "/" +
                                    getString(R.string.app_name),
                                "IMG_" + System.currentTimeMillis() + ".jpg"
                            )
                            val fo: FileOutputStream

                            try {
                                if (!destination!!.getParentFile().exists()) {
                                    destination!!.getParentFile().mkdirs()
                                }
                                if (!destination!!.exists()) {
                                    destination!!.createNewFile()
                                }
                                fo = FileOutputStream(destination)
                                scaled.compress(Bitmap.CompressFormat.PNG, 90, fo);
//                                fo.write(bytes2.toByteArray())
                                fo.flush()
                                fo.close()
                            } catch (e: FileNotFoundException) {
                                e.printStackTrace()
                            } catch (e: IOException) {
                                e.printStackTrace()
                            }

                            if (strImage.equals("1")) {
                                image1 = destination!!.getAbsolutePath()
                                destination = File(image1)

                                val myBitmap = BitmapFactory.decodeFile(destination.toString())


                                if (img_image1 != null) {
                                    img_image1!!.setImageBitmap(myBitmap)
                                }
                                else {
                                    img_image1!!.setImageBitmap(myBitmap)
                                }

                                if (image1 != null) {

                                }
                            }

                            if (strImage.equals("2")) {
                                image2 = destination!!.getAbsolutePath()
                                destination = File(image2)

                                val myBitmap = BitmapFactory.decodeFile(destination.toString())


                                if (img_image2 != null) {
                                    img_image2!!.setImageBitmap(myBitmap)
                                }
                                else {
                                    img_image2!!.setImageBitmap(myBitmap)
                                }

                                if (image2 != null) {

                                }
                            }

//                            if(strImage.equals("1")) {
//
//                                val img_image1 = findViewById(R.id.img_image1) as RoundedImageView
//                                img_image1.setImageURI(contentURI)
//
//                                image1 = getRealPathFromURI(selectedImageUri)
//                                if (image1 != null) {
//
//                                }
//                            }
//                            if(strImage.equals("2")) {
//
//                                val img_image2 = findViewById(R.id.img_image2) as RoundedImageView
//                                img_image2.setImageURI(contentURI)
//                                image2 = getRealPathFromURI(selectedImageUri)
//                                if (image2 != null) {
//
//                                }
//                            }
                        } catch (e: IOException) {
                            e.printStackTrace()
                            Toast.makeText(this@OfflineSitevisitRemarkActivity, "Failed!", Toast.LENGTH_SHORT).show()
                        }
//                    }
//                    else{
//                        Toast.makeText(applicationContext,"Image Size Limit Exceeded",Toast.LENGTH_SHORT).show()
//                    }

                } else {
                    Toast.makeText(applicationContext,"File does not exists!",Toast.LENGTH_SHORT).show()

                }





            }

        } else if (requestCode == CAMERA) {
            try {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    ) {
                        // Show an explanation to the user *asynchronously* -- don't block
                        // this thread waiting for the user's response! After the user
                        // sees the explanation, try again to request the permission.

                    } else {
                        // No explanation needed; request the permission
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                            MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE
                        )
                    }
                } else {

                    val thumbnail = data!!.getExtras()!!.get("data") as Bitmap
                    val bytes = ByteArrayOutputStream()
                    thumbnail!!.compress(Bitmap.CompressFormat.JPEG, 90, bytes)
                    destination = File(
                        (Environment.getExternalStorageDirectory()).toString() + "/" +
                                getString(R.string.app_name),
                        "IMG_" + System.currentTimeMillis() + ".jpg"
                    )
                    val fo: FileOutputStream

                    try {
                        if (!destination!!.getParentFile().exists()) {
                            destination!!.getParentFile().mkdirs()
                        }
                        if (!destination!!.exists()) {
                            destination!!.createNewFile()
                        }
                        fo = FileOutputStream(destination)
                        fo.write(bytes.toByteArray())
                        fo.close()
                    } catch (e: FileNotFoundException) {
                        e.printStackTrace()
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                    if (strImage.equals("1")) {
                        image1 = destination!!.getAbsolutePath()
                        destination = File(image1)
                        val myBitmap = BitmapFactory.decodeFile(destination.toString())
                        val img_image1 = findViewById(R.id.img_image1) as RoundedImageView
                        if (img_image1 != null) {
                            img_image1!!.setImageBitmap(myBitmap)
                        }
                        img_image1!!.setImageBitmap(myBitmap)
                        if (image1 != null) {
                        }
                    }
                    if (strImage.equals("2")) {
                        image2 = destination!!.getAbsolutePath()
                        destination = File(image2)
                        val myBitmap = BitmapFactory.decodeFile(destination.toString())
                        val img_image2 = findViewById(R.id.img_image2) as RoundedImageView
                        if (img_image2 != null) {
                            img_image2!!.setImageBitmap(myBitmap)
                        }
                        img_image2!!.setImageBitmap(myBitmap)
                        if (image2 != null) {
                        }
                    }
                }
            }
            catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this@OfflineSitevisitRemarkActivity, "Failed!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun getRealPathFromURI(uri: Uri): String {
        var path = ""
        if (getContentResolver() != null) {
            val cursor = getContentResolver().query(uri, null, null, null, null)
            if (cursor != null) {
                cursor!!.moveToFirst()
                val idx = cursor!!.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
                path = cursor!!.getString(idx)
                cursor!!.close()
            }
        }
        return path
    }

    private fun checkLocationPermission():Boolean  {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED)
        {
            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                val dialog = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
                dialog.setTitle("Allow application to access permissions")
                    .setMessage("This app wants to change your app permissions.")
                    .setPositiveButton("Permissions") { paramDialogInterface, paramInt ->
                        //  val myIntent = Intent(Settings.Intent.ACTION_CALL)
                        // val callIntent =  Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        //startActivity(callIntent)
                        startActivity( Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.perfect.scoreconnect")));
                    }
                    .setNegativeButton("Deny") { paramDialogInterface, paramInt ->

                        val intent = Intent(applicationContext, HomeActivity::class.java)
                        startActivity(intent)
                    }
                dialog.show()
            }
            else {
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

    private fun resetAll() {
        edt_txt_risktype.text   = null
        strRisktype             = ""
        tv_agentnote.text       = null
        tv_custnote.text        = null
        tv_custdate.text        = null
        tv_custamt.text         = null
        ll_loc.visibility       = View.GONE
        etxt_lat.text           = null
        etxt_long.text          = null
        location                = ""
        encode1                 = ""
        encode2                 = ""
        img_image1.setImageResource(R.drawable.placeholderimage)
        img_image2.setImageResource(R.drawable.placeholderimage)
    }

}


