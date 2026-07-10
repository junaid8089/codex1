package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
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
import android.graphics.Typeface
import android.location.Address
import android.location.Geocoder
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
import android.view.Window
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import com.bumptech.glide.Glide
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabItem
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.AgentNoteListAdapter
import com.perfect.scoreconnect.Adapter.CustomerNoteListAdapter
import com.perfect.scoreconnect.Adapter.DocumentListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.Config.disableClick
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.RoundedImageView
import com.perfect.scoreconnect.Model.AgentNoteModel
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.Model.DocumentModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_add_remark_admin.personal_img
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_Email
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_Post
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_address
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_mob_no
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_name
import kotlinx.android.synthetic.main.activity_add_remark_admin.tv_number
import kotlinx.android.synthetic.main.activity_addremark.btnSubmit
import kotlinx.android.synthetic.main.activity_addremark.edt_txt_Docs
import kotlinx.android.synthetic.main.activity_addremark.edt_txt_risktype
import kotlinx.android.synthetic.main.activity_addremark.etxt_lat
import kotlinx.android.synthetic.main.activity_addremark.etxt_lat_property
import kotlinx.android.synthetic.main.activity_addremark.etxt_long
import kotlinx.android.synthetic.main.activity_addremark.etxt_long_property
import kotlinx.android.synthetic.main.activity_addremark.imHome
import kotlinx.android.synthetic.main.activity_addremark.imback
import kotlinx.android.synthetic.main.activity_addremark.llReset
import kotlinx.android.synthetic.main.activity_addremark.ll_loc
import kotlinx.android.synthetic.main.activity_addremark.ll_loc_property
import kotlinx.android.synthetic.main.activity_addremark.ll_location
import kotlinx.android.synthetic.main.activity_addremark.ll_location_Property
import kotlinx.android.synthetic.main.activity_addremark.tv_agentnote
import kotlinx.android.synthetic.main.activity_addremark.tv_custamt
import kotlinx.android.synthetic.main.activity_addremark.tv_custdate
import kotlinx.android.synthetic.main.activity_addremark.tv_custnote
import kotlinx.android.synthetic.main.activity_addremark.tv_date
import kotlinx.android.synthetic.main.activity_addremark.tv_time
import kotlinx.android.synthetic.main.activity_addremark.tvaccno
import kotlinx.android.synthetic.main.activity_addremark.tvamt
import kotlinx.android.synthetic.main.activity_addremark.tvcustdate
import kotlinx.android.synthetic.main.activity_addremark.tvcustname
import kotlinx.android.synthetic.main.activity_filter.edt_txt_accType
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
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class SitevisitRemarkActivity: BaseActivity(),GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener,View.OnClickListener  {

    var TAG : String = "SitevisitRemarkActivity"
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    private var mGoogleApiClient: GoogleApiClient? = null
    private var mLocation: Location? = null
    private var mLocationManager: LocationManager? = null
    private var destination: File? = null
    private var destination_property: File? = null
    private var mLocationRequest: LocationRequest? = null
    private val UPDATE_INTERVAL = (2 * 1000).toLong()  /* 10 secs */
    private val FASTEST_INTERVAL: Long = 2000 /* 2 sec */
    private var submodule: String? = null
    private var fkaccount: String? = null
    private var strImage: String? = null
    private var cusname: String? = null
    private var accountno: String? = null
    private var ID_Customer: String? = null
    private val PERMISSION_REQUEST_CODE = 200
    private var transDate: String? = null
    private var nxtDate: String? = null
    private var transTime: String? = null
    private var ReqTypeMode: String? = null
    private var strRisktype: String? = ""
    private var locationManager: LocationManager? = null
    private var lat = ""
    private var longi = ""
    private var mYear:Int = 0
    private var mMonth: Int = 0
    private val mHour: Int = 0
    private var mDay: Int = 0
    private var location = ""
    private val mMinute: Int = 0
    private var encode1 = ""
    private var encode2 = ""
    private val GALLERY = 1
    private val CAMERA = 2
    private val  STORAGE_PERMISSION_CODE = 3
    private val CAMERA_PERMISSION_CODE = 100
    private var image1 = ""
    private var image2 = ""
    private val MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE = 1
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    var gps_enabled:Boolean = false
    var network_enabled:Boolean = false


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
    private var imagentsave:ImageView?=null
    private var imcustsave:ImageView?=null
    private var im_down:LinearLayout?=null
    private var imacustnote:ImageView?=null
    private var imagentnote:ImageView?=null
    private var immaster:ImageView?=null
    private var img_image1:ImageView?=null
    private var img_image2:ImageView?=null



    private var imgv_fileupload:ImageView?=null
    private var imgv_fileupload2:ImageView?=null

    private var til_agentnote: TextInputLayout?=null
    private var til_custnote: TextInputLayout?=null
    private var ll_custnote: LinearLayout?=null

    private var ll_Loanee_detail: LinearLayout?=null
    private var ll_Property_detail: LinearLayout?=null
//    private var edt_txt_Docs: TextInputEditText?=null
    private var tv_location_Property: TextView?=null
//    private var im_img_property: TextView?=null
    private var tv_popuptitle: TextView?=null
    private var img_image1_property:ImageView?=null
    private var img_image2_property:ImageView?=null
    private var imgv_fileupload_property:ImageView?=null
    private var imgv_fileupload2_property:ImageView?=null
    private var tab_loanee:TabItem?=null
    private var tab_Property:TabItem?=null
    private var viewPager: ViewPager? = null
    private lateinit var tabLayout: TabLayout
    private var documentjarray: JSONArray? = null
    private var strSecNumber:String?=""
    private var ID_Security: String?= ""
    private var Documentadapter: DocumentListAdapter? = null
    private var array_sort2 =ArrayList<DocumentModel>()
    private var documentArrayList2 = ArrayList<DocumentModel>()
    private var etsearch_docs:EditText? =null
    private var strImage_property: String? = null
    private var proprty_image1 = ""
    private var proprty_image2 = ""

    private var Property_encode1 = ""
    private var Property_encode2 = ""
    private var property_click = "0"
    private var location_property = ""
    private var lat_property = ""
    private var long_property = ""


    private var etxtsearch:EditText? =null
    private var list_view: ListView?=null
    private var array_sort =ArrayList<AgentNoteModel>()
    private var agentNote_ArrayList = ArrayList<AgentNoteModel>()
    private var sadapter: AgentNoteListAdapter? = null
    private var textlength = 0
    private var arraysort =ArrayList<CustomerNoteModel>()
    private var customerNote_ArrayList = ArrayList<CustomerNoteModel>()
    private var adapter: CustomerNoteListAdapter? = null

    @RequiresApi(Build.VERSION_CODES.O)
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_addremark)
        setRegViews()


        val tvLoanee = findViewById<TextView>(R.id.tvLoanee)
        val tvProperty = findViewById<TextView>(R.id.tvProperty)
        val indicatorView = findViewById<View>(R.id.indicatorView)
        ll_Property_detail          = findViewById(R.id.ll_Property_detail)
        ll_Loanee_detail          = findViewById(R.id.ll_Loanee_detail)


        if (checkCamera()){} else{
            requestPermission()
        }

        Log.e(TAG,"START  167")
        Log.v("sdfsdfsdd","ID_Customer  "+ID_Customer)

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
        if (getIntent().hasExtra("ReqTypeMode")) {
            ReqTypeMode = intent.getStringExtra("ReqTypeMode")
        }

        if (getIntent().hasExtra("Custname")) {
            cusname = intent.getStringExtra("Custname")
            tvcustname.text = cusname
        }
        if (getIntent().hasExtra("AccountNo")) {
            accountno = intent.getStringExtra("AccountNo")
            tvaccno.text = "Loan Account: "+accountno
        }
        if (getIntent().hasExtra("ID_Customer")) {
            ID_Customer = intent.getStringExtra("ID_Customer")
        }

        tvLoanee.post {
            setIndicatorPosition(tvLoanee, indicatorView) // Set initial position
        }

        tvLoanee.setOnClickListener {
            setIndicatorPosition(tvLoanee, indicatorView)
            tvLoanee.setTextColor(Color.WHITE)
            tvProperty.setTextColor(Color.BLACK)
            ll_Property_detail!!.visibility = View.GONE
            ll_Loanee_detail!!.visibility = View.VISIBLE

            property_click  = "0"
        }

        tvProperty.setOnClickListener {
            setIndicatorPosition(tvProperty, indicatorView)
            tvProperty.setTextColor(Color.WHITE)
            tvLoanee.setTextColor(Color.BLACK)
            ll_Property_detail!!.visibility = View.VISIBLE
            ll_Loanee_detail!!.visibility = View.GONE

            property_click = "1"
//            getDocument()
        }


        mGoogleApiClient = GoogleApiClient.Builder(this)
            .addConnectionCallbacks(this)
            .addOnConnectionFailedListener(this)
            .addApi(LocationServices.API)
            .build()
        mLocationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        checkGPSStatus()
        if(ReqTypeMode.equals("2")){
            til_custnote!!.visibility=View.GONE
            ll_custnote!!.visibility=View.GONE
           tvcustdate.visibility=View.GONE
           tvamt.visibility=View.GONE
        }else{
            til_custnote!!.visibility=View.VISIBLE
            ll_custnote!!.visibility=View.VISIBLE
            tvcustdate.visibility=View.VISIBLE
            tvamt.visibility=View.VISIBLE
        }

        getPersonalDetail()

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
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, v)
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
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, v)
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

    private fun setIndicatorPosition(selectedTextView: TextView, indicator: View) {
        indicator.animate()
            .x(selectedTextView.x) // Move indicator under the selected tab
            .setDuration(200)
            .start()

        // Manually update the width
        val params = indicator.layoutParams
        params.width = selectedTextView.width
        indicator.layoutParams = params
    }

    private fun setRegViews() {
        tv_custdate.setOnClickListener(this)
        tv_date.keyListener=null
        tv_time.keyListener=null
        tv_custdate.keyListener=null
        edt_txt_risktype.keyListener=null
        edt_txt_Docs.keyListener=null
        etxt_lat.keyListener           = null
        etxt_long.keyListener          = null
        etxt_lat_property.keyListener           = null
        etxt_long_property.keyListener          = null
        imgv_fileupload     = findViewById(R.id.imgv_fileupload)
        imgv_fileupload2     = findViewById(R.id.imgv_fileupload2)

//            ...................*******.........................
//        tabLayout                   = findViewById(R.id.tabLayout)
//        viewPager                   = findViewById(R.id.viewpager) as ViewPager
//        ll_Loanee_detail            = findViewById(R.id.ll_Loanee_detail)
//        edt_txt_Docs                = findViewById(R.id.edt_txt_Docs)
        tv_location_Property        = findViewById(R.id.tv_location_Property)
//        im_img_property             = findViewById(R.id.im_img_property)
        img_image1_property         = findViewById(R.id.img_image1_property) as RoundedImageView
        img_image2_property         = findViewById(R.id.img_image2_property) as RoundedImageView
        imgv_fileupload_property    = findViewById(R.id.imgv_fileupload_property)
        imgv_fileupload2_property   = findViewById(R.id.imgv_fileupload2_property)



//            ..................*******..........................

        edt_txt_risktype.setOnClickListener(this)
        imgv_fileupload!!.setOnClickListener(this)
        imgv_fileupload2!!.setOnClickListener(this)
        imgv_fileupload_property!!.setOnClickListener(this)
        imgv_fileupload2_property!!.setOnClickListener(this)
        edt_txt_Docs!!.setOnClickListener(this)
        ll_location!!.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        llReset.setOnClickListener(this)
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        ll_location_Property.setOnClickListener(this)
//        tabLayout.getTabAt(0)?.select()
//        tabLayout.getTabAt(1)?.select()


         img_image1 = findViewById(R.id.img_image1) as RoundedImageView

         img_image2 = findViewById(R.id.img_image2) as RoundedImageView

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
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        } else {
         //  Toast.makeText(this, "Location not Detected.", Toast.LENGTH_SHORT).show()
/*            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                this@SitevisitRemarkActivity,
                R.style.MyDialogTheme
            )
            dialogBuilder.setMessage("Location not Detected.")
                .setCancelable(false)
                .setPositiveButton(
                    "OK",
                    DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                        val intent = Intent(this,HomeActivity::class.java)
                        startActivity(intent)
                    })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)*/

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
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            return
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient,
            mLocationRequest, this)
        Log.d("reque", "--->>>>")
    }

    override fun onLocationChanged(location: Location) {

        // You can now create a LatLng Object for use with maps
        val latLng = LatLng(location.latitude, location.longitude)
         lat = location.latitude.toString()
         longi = location.longitude.toString()

        val msg = "Updated Location: " + lat+"\n"+longi
        Log.i("MSG",msg)

         getAddress()
    }

    private fun getAddress() {
        try{
        val geocoder: Geocoder
        val addresses: List<Address>
        geocoder = Geocoder(this, Locale.getDefault())
        val latitude: Double = lat.toDouble()//here lat is string
        val longitude: Double = longi.toDouble()//here long is string

//            Log.i("Location", (latitude.toDouble()+longitude.toDouble()).toString());
//        addresses = geocoder.getFromLocation(latitude, longitude, 1)!!
//        val address = addresses.get(0).getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
//        val city = addresses.get(0).getLocality()
            if (property_click.equals("1")){

                addresses = geocoder.getFromLocation(latitude, longitude, 1)!!
                val address = addresses.get(0).getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                val city = addresses.get(0).getLocality()

                location_property = ""
                location_property = address + "." + city
                Log.e("4467....",location_property);
                Log.e("location_property : ",property_click);

            }else{

                addresses = geocoder.getFromLocation(latitude, longitude, 1)!!
                val address = addresses.get(0).getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                val city = addresses.get(0).getLocality()
                location = ""
                location = address + "." + city
                Log.e("oc.....second",location);
                Log.e("location_property : ",property_click);
            }
        }

        catch (e: Exception){
            e.printStackTrace()
        }
    }




    companion object {
        private val TAG = "MainActivity"
    }

    override fun onClick(v: View) {
        when(v.id) {
            R.id.ll_location -> {
                property_click = "0"
               if ( checkGPSStatus1()){
                   Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                   checkLocationPermission()
                   if(lat!=null && longi !=null)
                   {
                       ll_loc.visibility=View.VISIBLE
                       etxt_lat.text = Editable.Factory.getInstance().newEditable(lat)
                       etxt_long.text = Editable.Factory.getInstance().newEditable(longi)


                   }

                   if(lat.equals("0")&& longi .equals("0")){
                       ll_loc.visibility=View.GONE
                       try {
                           val dialog1 = SessionDialog(this)
                           dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
                           dialog1 .setCancelable(false)
                           dialog1 .setContentView(R.layout.popup_loc)
                           val btn_Yes = dialog1 .findViewById(R.id.btnYes) as Button
                           val btn_No = dialog1 .findViewById(R.id.btnNo) as Button
                           btn_No.setOnClickListener {
                               dialog1 .dismiss()
                           }
                           btn_Yes.setOnClickListener {
                               dialog1.dismiss()

                           }
                           dialog1.show()
                       } catch (e: Exception) {
                           e.printStackTrace()
                       }
                   }
                   if(lat.equals("")&& longi .equals("")){
                       ll_loc.visibility=View.GONE
                       try {
                           val dialog1 = SessionDialog(this)
                           dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
                           dialog1 .setCancelable(false)
                           dialog1 .setContentView(R.layout.popup_loc)
                           val btn_Yes = dialog1 .findViewById(R.id.btnYes) as Button
                           val btn_No = dialog1 .findViewById(R.id.btnNo) as Button
                           btn_No.setOnClickListener {
                               dialog1 .dismiss()
                           }
                           btn_Yes.setOnClickListener {
                               dialog1.dismiss()

                           }
                           dialog1.show()
                       } catch (e: Exception) {
                           e.printStackTrace()
                       }
                   }
               }

            }
            R.id.ll_location_Property -> {
                Log.e(TAG,"2222221133  ..in")
                property_click = "1"
                if ( checkGPSStatus1()){
                    Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                    checkLocationPermission()
                    if(lat!=null && longi !=null)
                    {
                        ll_loc_property.visibility=View.VISIBLE
                        etxt_lat_property.text = Editable.Factory.getInstance().newEditable(lat)
                        etxt_long_property.text = Editable.Factory.getInstance().newEditable(longi)
                        lat_property = etxt_lat_property.text.toString()
                        long_property = etxt_long_property.text.toString()

                        Log.e(TAG,"2222221133  ..ccc" + lat_property +" "+long_property)
                    }

                    if(lat.equals("0")&& longi .equals("0")){
                        ll_loc_property.visibility=View.GONE
                        try {
                            val dialog1 = SessionDialog(this)
                            dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
                            dialog1 .setCancelable(false)
                            dialog1 .setContentView(R.layout.popup_loc)
                            val btn_Yes = dialog1 .findViewById(R.id.btnYes) as Button
                            val btn_No = dialog1 .findViewById(R.id.btnNo) as Button
                            btn_No.setOnClickListener {
                                dialog1 .dismiss()
                            }
                            btn_Yes.setOnClickListener {
                                dialog1.dismiss()

                            }
                            dialog1.show()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    if(lat.equals("")&& longi .equals("")){
                        ll_loc.visibility=View.GONE
                        try {
                            val dialog1 = SessionDialog(this)
                            dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
                            dialog1 .setCancelable(false)
                            dialog1 .setContentView(R.layout.popup_loc)
                            val btn_Yes = dialog1 .findViewById(R.id.btnYes) as Button
                            val btn_No = dialog1 .findViewById(R.id.btnNo) as Button
                            btn_No.setOnClickListener {
                                dialog1 .dismiss()
                            }
                            btn_Yes.setOnClickListener {
                                dialog1.dismiss()

                            }
                            dialog1.show()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

            }
            R.id.imgv_fileupload -> {
                try
                {
                    Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                    strImage="1"
                    showPictureDialog()
                }
                catch(e:java.lang.Exception)
                {
                    if (checkCamera()){} else{
                        requestPermission()
                    }
                }
            }
            R.id.imgv_fileupload2 -> {
                try
                {
                    Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                    strImage="2"
                    showPictureDialog()
                }
                catch(e:java.lang.Exception)
                {
                    if (checkCamera()){} else{
                        requestPermission()
                    }
                }
            }

            R.id.imgv_fileupload_property -> {
                try
                {
                    Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                    strImage_property="1"
                    showPictureDialog()
                }
                catch(e:java.lang.Exception)
                {
                    if (checkCamera()){} else{
                        requestPermission()
                    }
                }
            }

            R.id.imgv_fileupload2_property -> {
                try
                {
                    Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                    strImage_property="2"
                    showPictureDialog()
                }
                catch(e:java.lang.Exception)
                {
                    if (checkCamera()){} else{
                        requestPermission()
                    }
                }
            }

            R.id.tv_custdate -> {
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                dateSelector1()
            }
            R.id.edt_txt_risktype -> {
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                getRisk()
            }
            R.id.edt_txt_Docs -> {
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
//                getDocumentlist()
                getDocument()
                disableClick(v)
            }
            R.id.btnSubmit -> {
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                if (property_click.equals("1")){

                    Log.e(TAG,"nbnbnbkldkdk  "+property_click)
                    validation_property()

                }else{
                    validation()
                }

            }
            R.id.llReset -> {
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                resetAll()
            }
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }

            R.id.imagentnote -> {
                // Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                getAgentNote()
            }
            R.id.imacustnote -> {
                // Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity,v)
                getCustomerNote()
            }
            R.id.im_down -> {

                Log.e(TAG, "immaster  351  " + RemarksMode)
                Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, v)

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

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
                this,
                arrayOf<String>(Manifest.permission.CAMERA),
                PERMISSION_REQUEST_CODE)

    }

    private fun checkCamera(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;
    }

//    private fun validation() {
//        if(tv_agentnote.text.toString().trim().isEmpty()){
//            tv_agentnote.error = "Please Enter Agent Note"
//        }else{
//            getAddRemark()
//        }
//
//    }


    private fun validation() {
        if(tv_agentnote.text.toString().trim().isEmpty()) {
            tv_agentnote.error = "Please Enter Agent Note"
        }
        else {
          //  offlineActions()
            dbHelper = DBHandler(this)
            Log.e(TAG,"readAllData  441    "+dbHelper.readAllData().size)
            if (ArrayList(dbHelper.readAllData()).size == 0) {
                getAddRemark()
            }
            else {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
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
    }

    private fun validation_property() {


        Log.e(TAG,"saveeee........ in12"+proprty_image1)
        Log.e(TAG,"saveeee........ in13"+proprty_image2)

        if(proprty_image1.equals("")) {

            Property_encode1 = ""

        } else {

            val bitmap = BitmapFactory.decodeFile(proprty_image1)
            val stream =  ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Property_encode1 = Base64.getEncoder().encodeToString(stream.toByteArray());
            } else {
                Property_encode1 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
            }
        }


        if(proprty_image2.equals("")) {

            Property_encode2 = ""

        } else {
            val bitmap = BitmapFactory.decodeFile(proprty_image2)
            val stream =  ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Property_encode2 = Base64.getEncoder().encodeToString(stream.toByteArray())
            } else {
                Property_encode2 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
            }
        }

        Log.e(TAG,"saveeee........ in")
        Log.e(TAG,"saveeee........ 1"+lat_property)
        Log.e(TAG,"saveeee........ 2"+long_property)

        Log.e(TAG,"saveeee........ 3"+Property_encode1)
        Log.e(TAG,"saveeee........ 4"+Property_encode2)
        Log.e(TAG,"saveeee........ 5"+ID_Security)


        if (ID_Security.equals("")){

            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "Please Select Document", Snackbar.LENGTH_SHORT)
            mySnackbar.show()

        }else if (lat_property.equals("") && (long_property.equals("")) && Property_encode1!!.equals("") && Property_encode2!!.equals("")) {

            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "Please select either a location or upload an image.", Snackbar.LENGTH_SHORT)
            mySnackbar.show()

        } else {

            getPropertySave()
            Log.e(TAG,"saveeee........ ")
        }

//        if (edt_txt_Docs.equals("") && etxt_lat_property.equals("") && (etxt_long_property.equals("")) || img_image1_property!!.equals("") || img_image2_property!!.equals("")){
//
//            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "Details not available", Snackbar.LENGTH_SHORT)
//            mySnackbar.show()
//            Log.e(TAG,"saveeee........ second")
//
//        }else{
//
//            getPropertySave()
//            Log.e(TAG,"saveeee........ ")
//        }
    }


    fun offlineActions() {
       /* dbHelper = DBHandler(this)
        Log.e(TAG,"readAllData  441    "+dbHelper.readAllData().size)
        if (ArrayList(dbHelper.readAllData()).size == 0) {
            getAddRemark()
        }
        else {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this, R.style.MyDialogTheme)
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
        }*/
    }


    @SuppressLint("Range")
    private fun syncData(){
        when(ConnectivityUtils.isConnected(this!!)) {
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
                try {
                    progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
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

                                        dbHelper = DBHandler(this@SitevisitRemarkActivity)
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synced Successffully.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                               // finish()
                                                dialog.dismiss()
                                                getAddRemark()
                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@SitevisitRemarkActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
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

    private fun checkGPSStatus1(): Boolean {
        val gpsEnabled = mLocationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
        val networkEnabled = mLocationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ?: false

        if (!gpsEnabled && !networkEnabled) {
            // Notify user
            showLocationIsDisabledAlert()
        }

        // Return true if either GPS or Network is enabled, otherwise false
        return gpsEnabled || networkEnabled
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
        val datePickerDialog = DatePickerDialog(this@SitevisitRemarkActivity,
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
                progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                //progressDialog!!.setMessage("Loading please wait..")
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
                    //image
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
                        } else {
                            encode1 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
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
                        requestObject1.put("SubModule", submodule)
                        requestObject1.put("FK_Account", fkaccount)
                        requestObject1.put("RemarksByParty", tv_custnote.text.toString())
                        requestObject1.put("RemarksByUser", tv_agentnote.text.toString())
                        requestObject1.put("NextActDate", nxtDate )
                        requestObject1.put("ActionMode", "2")
                        requestObject1.put("ActionReqNotice", "0")
                        requestObject1.put("ActionReqSitevisit", "3")
                        requestObject1.put("ActionTime", transTime)
                        requestObject1.put("ActionDuration", "0")
                        requestObject1.put("CallStatus", "0")
                        requestObject1.put("LandMarkimage", null)
                        requestObject1.put("VoiceNote", "0")
                        requestObject1.put("AccountRiskType",strRisktype )
                        requestObject1.put("OdmdtlCollectionAmount", tv_custamt.text.toString())
                        requestObject1.put("CuslocLongitude", etxt_long.text.toString())
                        requestObject1.put("CuslocLatitude", etxt_lat.text.toString())
                        requestObject1.put("CuslocLocName", location)
                        requestObject1.put("CuslocLandMark1", encode1)
                        requestObject1.put("CuslocLandMark2", encode2)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("CallType", "0")
                        requestObject1.put("ReqTypeMode", ReqTypeMode)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("SaveNoteParty", SaveNoteUser) // true/false  // customer
                        requestObject1.put("RemarksTypeUser", RemarksTypeParty) // eng 2 /mal 1  // agent
                        requestObject1.put("RemarksMode", RemarksMode) //save 0 / 1  // agent
                        requestObject1.put("RemarksTypeParty", RemarksTypeUser)// eng 2 /mal 1 // customer
                        requestObject1.put("SaveNoteUser", SaveNoteParty)  //true/false  // agent

                        Log.e(TAG,"requestObject1  12261    "+requestObject1)
                        Log.e(TAG,"requestObject1  12261    "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                   /*     val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.",
                            Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()*/
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                            this@SitevisitRemarkActivity,
                            R.style.MyDialogTheme
                        )
                        dialogBuilder.setMessage("Some technical issues.")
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
                                Log.e(TAG,"response  12262    "+response.body())
                                progressDialog!!.dismiss()
                                val jObject1 = JSONObject(response.body())
                                val jobjt1 = jObject1.getJSONObject("OdMonActionDetailsList")
                                if (jObject1.getString("StatusCode") == "0"){
                                    progressDialog!!.dismiss()


                                   // Toast.makeText(applicationContext,"site visited",Toast.LENGTH_LONG).show()
                                    val dialogBuilder1 = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                   // dialogBuilder1.setMessage("Site visit details added successfully.")
                                    dialogBuilder1.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                val callInfo = applicationContext.getSharedPreferences(
                                                    Config.SHARED_PREF24,
                                                    0
                                                )
                                                val pCallInfo = callInfo.edit()
                                                pCallInfo.putString("callInfod", "0")
                                                pCallInfo.commit()


                                                onBackPressed()
                                                finish()


                                            })
                                    val alert1 = dialogBuilder1.create()
                                    alert1.show()
                                    val pbutton = alert1.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                               else if(jObject1.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@SitevisitRemarkActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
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
                          /*      val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()*/
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                    this@SitevisitRemarkActivity,
                                    R.style.MyDialogTheme
                                )
                                dialogBuilder.setMessage("Some technical issues.")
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

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                          /*  val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()*/
                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                this@SitevisitRemarkActivity,
                                R.style.MyDialogTheme
                            )
                            dialogBuilder.setMessage("Some technical issues.")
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
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                   /* val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()*/
                  //  Snackbar.make(findViewById(android.R.id.content), " Some technical issues.", Snackbar.LENGTH_LONG).show();
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                        this@SitevisitRemarkActivity,
                        R.style.MyDialogTheme
                    )
                    dialogBuilder.setMessage("Some technical issues.")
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
            false -> {
           /*     val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()*/
                val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity)
                builder.setMessage("") //                                builder.setMessage("No data found.")
                    .setPositiveButton("No Internet Connection!!") { dialog, which -> dialog.dismiss() }
                val alert = builder.create()
                alert.show()
            }
        }
    }

    private fun getDocument() {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

                val FK_Customer: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF2, 0)
                val FK_CustomerSP = FK_Customer.getString("FK_Customer", null)

//                val SubModule: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF9, 0)
//                val SubModuleSP = SubModule.getString("SubModule", null)

                progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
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
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "27")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("FK_Account", fkaccount)
                        requestObject1.put("SubModule", submodule)



                        Log.e(TAG, "requestObject1  001121     " + requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonPropertyDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                Log.e(TAG, "BODY   61612  " + response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                val jobj = jObject.getJSONObject("OdMonPropertyDetails")

                                if (jObject.getInt("StatusCode").equals(0)) {
                                    if (jobj.getString("PropertyDetails") == "null") {
//                                        edt_txt_Docs.setOnClickListener(this@SitevisitRemarkActivity)
                                    } else {
                                        documentjarray = jobj.getJSONArray("PropertyDetails")
                                        Log.e(TAG, "documentjarray   628  " + documentjarray!!.length())
                                        if (documentjarray!!.length() > 0) {

                                            getDocumentlist()
//                                            for (k in 0 until documentjarray!!.length()) {
//                                                val jsonObject = documentjarray!!.getJSONObject(k)
//
//                                                ID_Security = jsonObject.getString("ID_Security")
//                                                strSecNumber = jsonObject.getString("SecNumber")
//
//                                            }

                                        } else {

                                        }

                                    }

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                            dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@SitevisitRemarkActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
//                                    edt_txt_Docs.setOnClickListener(this@SitevisitRemarkActivity)

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobj.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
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
//                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }



    private fun getDocumentlist() {
        try {
            Log.e(TAG,"wwwwwewwewewewc  IN..")
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity)
            val inflater1 =
                this@SitevisitRemarkActivity!!.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.documentselectpopup, null)
            list_view = layout.findViewById(R.id.list_view_docs11)
            etxtsearch  = layout.findViewById(R.id.etsearch_docs)

            builder.setView(layout)
            val alertDialog = builder.create()
            getDocumentList(alertDialog, documentjarray)
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getDocumentList(dialog: android.app.AlertDialog, jarray: JSONArray?) {
        array_sort2 = java.util.ArrayList<DocumentModel>()
        array_sort2 = ArrayList<DocumentModel>()
        documentArrayList2 = ArrayList<DocumentModel>()
        for (k in 0 until jarray!!.length()) {
            val jsonObject = jarray!!.getJSONObject(k)

            documentArrayList2.add(
                DocumentModel(
                    jsonObject.getString("ID_Security"),
                    jsonObject.getString("SecNumber")
                )
            )
            array_sort2.add(
                DocumentModel(
                    jsonObject.getString("ID_Security"),
                    jsonObject.getString("SecNumber")
                )
            )
        }
        Documentadapter = DocumentListAdapter(this@SitevisitRemarkActivity, array_sort2)
        list_view!!.setAdapter(Documentadapter)
        list_view!!.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

            Config.Utils.hideSoftKeyBoard(this@SitevisitRemarkActivity, view)
            array_sort2.get(position).SecNumber
            edt_txt_Docs.setText(array_sort2[position].SecNumber)
            strSecNumber = array_sort2[position].SecNumber
            ID_Security = array_sort2[position].ID_Security
//            edt_txt_accType.text = null
            dialog.dismiss()
        })
    }

    private fun getPropertySave() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

                val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                //progressDialog!!.setMessage("Loading please wait..")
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

                    //image
//                    if(proprty_image1.equals("")) {
//
//                        Property_encode1 = ""
//
//                    } else {
//
//                        val bitmap = BitmapFactory.decodeFile(proprty_image1)
//                        val stream =  ByteArrayOutputStream()
//                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                            Property_encode1 = Base64.getEncoder().encodeToString(stream.toByteArray());
//                        } else {
//                            Property_encode1 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
//                        }
//                    }
//
//
//                    if(proprty_image2.equals("")) {
//
//                        Property_encode2 = ""
//
//                    } else {
//                        val bitmap = BitmapFactory.decodeFile(proprty_image2)
//                        val stream =  ByteArrayOutputStream()
//                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                            Property_encode2 = Base64.getEncoder().encodeToString(stream.toByteArray())
//                        } else {
//                            Property_encode2 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
//                        }
//                    }

                    if(tv_date.text.toString().isEmpty()){
                        transDate=""
                    }else {
                        val parser = SimpleDateFormat("dd-MM-yyyy")
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        transDate=formatter.format(parser.parse(tv_date.text.toString()))
                    }
//                    if(tv_custdate.text.toString().isEmpty()){
//                        nxtDate=""
//                    }else {
//                        val parser = SimpleDateFormat("dd-MM-yyyy")
//                        val formatter = SimpleDateFormat("yyyy-MM-dd")
//                        nxtDate= formatter.format(parser.parse(tv_custdate.text.toString()))
//                    }

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""

                    val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                    token1=TokenSP.getString("Token", null)!!

                    try {


                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("TransDate", transDate )
                        requestObject1.put("SubModule", submodule)
                        requestObject1.put("FK_Account", fkaccount)
                        requestObject1.put("ID_SecDocument", ID_Security)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("PptlocLongitude", long_property)
                        requestObject1.put("PptlocLatitude", lat_property)
                        requestObject1.put("PptlocLocName", location_property)
                        requestObject1.put("PptlocLandMark1", Property_encode1)
                        requestObject1.put("PptlocLandMark2", Property_encode2)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("ReqTypeMode", ReqTypeMode)


                        Log.e(TAG,"requestObject1  Propertysave    "+requestObject1)
                        Log.e(TAG,"requestObject1  12261    "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()


                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Some technical issues.")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                            })


                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)


                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonPropertyLocation("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            try {
                                Log.e(TAG,"response  12262    "+response.body())
                                progressDialog!!.dismiss()
                                val jObject1 = JSONObject(response.body())
                                val jobjt1 = jObject1.getJSONObject("OdMonPropertyLocation")
                                if (jObject1.getString("StatusCode") == "0"){
                                    progressDialog!!.dismiss()


                                    val dialogBuilder1 = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
                                        R.style.MyDialogTheme
                                    )

                                    dialogBuilder1.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
//                                                val callInfo = applicationContext.getSharedPreferences(Config.SHARED_PREF24, 0)
//                                                val pCallInfo = callInfo.edit()
//                                                pCallInfo.putString("callInfod", "0")
//                                                pCallInfo.commit()
                                                onBackPressed()
                                                finish()


                                            })
                                    val alert1 = dialogBuilder1.create()
                                    alert1.show()
                                    val pbutton = alert1.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else if(jObject1.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@SitevisitRemarkActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage("Failed to add Site visit Property details.")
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

                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                    this@SitevisitRemarkActivity,
                                    R.style.MyDialogTheme
                                )
                                dialogBuilder.setMessage("Some technical issues.")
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

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()

                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                this@SitevisitRemarkActivity,
                                R.style.MyDialogTheme
                            )
                            dialogBuilder.setMessage("Some technical issues.")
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
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()

                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                        this@SitevisitRemarkActivity,
                        R.style.MyDialogTheme
                    )
                    dialogBuilder.setMessage("Some technical issues.")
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
            false -> {

                val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SitevisitRemarkActivity)
                builder.setMessage("") //                                builder.setMessage("No data found.")
                    .setPositiveButton("No Internet Connection!!") { dialog, which -> dialog.dismiss() }
                val alert = builder.create()
                alert.show()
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

//    private fun takePhotoFromCamera() {
//      val photo =  Intent(MediaStore.ACTION_IMAGE_CAPTURE)
//        startActivityForResult(photo, CAMERA)
//    }

    private fun takePhotoFromCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE)
        } else {
            openCamera()
        }
    }

    // Handle Permission Result
//    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        if (requestCode == CAMERA_PERMISSION_CODE) {
//            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                openCamera()
//            } else {
//                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                // Check if the user selected "Don't ask again"
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
                    // Permission permanently denied, show settings dialog
                    showPermissionSettingsDialog()
                } else {
                    // Permission denied, show a simple toast or message
                    openCamera()
                }
            }
        }
    }

    private fun showPermissionSettingsDialog() {
        com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
            .setTitle("Camera Permission Required")
            .setMessage("You have denied camera permission permanently. Enable it from settings.")
            .setPositiveButton("Go to Settings") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.fromParts("package", packageName, null)
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openCamera() {
        val photo =  Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(photo, CAMERA)
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ request READ_MEDIA_IMAGES
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                STORAGE_PERMISSION_CODE
            )
        } else {
            // Android 12 and below request READ_EXTERNAL_STORAGE
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_CODE
            )
        }
    }

    private fun choosePhotoFromGallary() {
        if (hasStoragePermission()) {
            val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(galleryIntent, GALLERY)
        } else {
            requestStoragePermission()
        }
    }

    private fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ requires READ_MEDIA_IMAGES
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Android 12 and below require READ_EXTERNAL_STORAGE
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @RequiresApi(Build.VERSION_CODES.KITKAT)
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

//                            val bitmap1 = BitmapFactory.decodeFile(file.absolutePath)
//                            val stream = ByteArrayOutputStream()
//                            bitmap1!!.compress(Bitmap.CompressFormat.JPEG, 90, stream)
//                            val image = stream.toByteArray()
//                            Log.e(TAG,"image        1689100    "+image)
//
//                            val pixel1 = bitmap1.getPixel(0, 0)
//                            Log.e(TAG,"pixel        1689111    "+pixel1)

                            val bitmap2 = BitmapFactory.decodeFile(file.absolutePath)
                            Log.e(TAG,"WIDTH HEIGHT  16890    "+bitmap2.width+"     "+bitmap2.height)

                            val pixel = bitmap2.getPixel(0, 1)
                            Log.e(TAG,"pixel        169331    "+pixel)

                            val redValue = Color.red(pixel)
                            val blueValue = Color.blue(pixel)
                            val greenValue = Color.green(pixel)

                            Log.e(TAG,"redValue     16892    "+redValue)
                            Log.e(TAG,"blueValue    16892    "+blueValue)
                            Log.e(TAG,"greenValue   16894    "+greenValue)


//working
//                            if(strImage.equals("1")) {
//
//
////                                img_image1!!.setImageBitmap(bitmap2)
////                                image1 = destination!!.absolutePath
//
//                                img_image1!!.setImageURI(contentURI)
//                                image1 = getRealPathFromURI(selectedImageUri)
//                                if (image1 != null) {
//                                }
//                            }
//                            if(strImage.equals("2")) {
//
////                                img_image2!!.setImageBitmap(bitmap2)
////                                image1 = destination!!.absolutePath
//
//                                img_image2!!.setImageURI(contentURI)
//                                image2 = getRealPathFromURI(selectedImageUri)
//                                if (image2 != null) {
//                                }
//                            }

//
//                            for (i in 0 until bitmap2.width) {
//
//                                for (j in 0 until bitmap2.height) {
//
//                                    val p: Int = bitmap2.getPixel(i, j)
//                                    Log.e(TAG,"p     16895    "+p)
//                                }
//
//                            }



//                            val w: Int = bitmap2.getWidth()
//                            val h: Int = bitmap2.getHeight()
//
//                            val pixel = bitmap2.getPixel(bitmap2.width, bitmap2.height)

//                            val pixel = bitmap2.getPixel(bitmap2.width, bitmap2.height)
//                            Log.e(TAG,"pixel   1689    "+pixel)
                            //  val bytes2 = ByteArrayOutputStream()
                              val nh = (bitmap2.getHeight() * (512.0 / bitmap2.getWidth()))
                              val scaled = Bitmap.createScaledBitmap(bitmap2, 512, nh.toInt(), true)
//                            bitmap2!!.compress(Bitmap.CompressFormat.JPEG, 50, bytes2)
//
//
                            val pixel2 = scaled.getPixel(0, 1)
                            Log.e(TAG,"pixel2        169332  "+pixel2)

                            destination = File((getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)).toString()+ "/" +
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

//                       ...............................******...................................

                            destination_property = File((getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)).toString()+ "/" +
                                    getString(R.string.app_name),
                                "IMG_" + System.currentTimeMillis() + ".jpg"
                            )
                            val fot: FileOutputStream

                            try {
                                if (!destination_property!!.getParentFile().exists()) {
                                    destination_property!!.getParentFile().mkdirs()
                                }
                                if (!destination_property!!.exists()) {
                                    destination_property!!.createNewFile()
                                }
                                fot = FileOutputStream(destination_property)
                                scaled.compress(Bitmap.CompressFormat.PNG, 90, fot);
//                                fo.write(bytes2.toByteArray())
                                fot.flush()
                                fot.close()
                            } catch (e: FileNotFoundException) {
                                e.printStackTrace()
                            } catch (e: IOException) {
                                e.printStackTrace()
                            }

//                         .............................******...................................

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
//                       ...............................*******.....................................

                            if (strImage_property.equals("1")) {
                                Log.e("Imagee","innnn 1" )
                                proprty_image1 = destination_property!!.getAbsolutePath()
                                destination_property = File(proprty_image1)

                                val myBitmap = BitmapFactory.decodeFile(destination_property.toString())


                                if (img_image1_property != null) {
                                    img_image1_property!!.setImageBitmap(myBitmap)
                                }
                                else {
                                    img_image1_property!!.setImageBitmap(myBitmap)
                                }

                                if (proprty_image1 != null) {

                                }
                            }


                            if (strImage_property.equals("2")) {
                                Log.e("Imagee","innnn 2" )
                                proprty_image2 = destination_property!!.getAbsolutePath()
                                destination_property = File(proprty_image2)

                                val myBitmap = BitmapFactory.decodeFile(destination_property.toString())


                                if (img_image2_property != null) {
                                    img_image2_property!!.setImageBitmap(myBitmap)
                                }
                                else {
                                    img_image2_property!!.setImageBitmap(myBitmap)
                                }

                                if (proprty_image2 != null) {

                                }
                            }
//                      ................................*******....................................


//                            WORKING
////                            data.getData()

                        } catch (e: Exception) {
                            Log.e(TAG,"Exception   1702    "+e.toString())
                            e.printStackTrace()
                            Toast.makeText(this@SitevisitRemarkActivity, "Failed!", Toast.LENGTH_SHORT).show()
                        }
//                    }
//                    else{
//                        Toast.makeText(applicationContext,"Image Size Limit Exceeded",Toast.LENGTH_SHORT).show()
//                    }

                } else {
                    Toast.makeText(applicationContext,"File does not exists!",Toast.LENGTH_SHORT).show()

                }
//                val fileSize = file.length().toInt()
//                Log.e(TAG,"fileSize   16601    "+fileSize)
//                val file_size = java.lang.String.valueOf(file.length() / 1024).toInt()
//                Log.e(TAG,"file_size   16601    "+file_size)
//                val fileSizeInBytes = file.length()
//                Log.e(TAG,"fileSizeInBytes   16601    "+fileSizeInBytes)
//                val fileSizeInKB = fileSizeInBytes / 1024
//                Log.e(TAG,"fileSizeInKB   16601    "+fileSizeInKB)
//                val fileSizeInMB = fileSizeInKB / 1024
//                Log.e(TAG,"fileSizeInMB   16601    "+fileSizeInMB)


//             //   Log.e(TAG,"fileSizeInKB   16601    "+lengthbmp)
//                Log.e(TAG,"fileSizeInKB   16602    "+bitmapss.byteCount/1024)
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
//                    Log.e(TAG,"fileSizeInKB   16603    "+bitmapss.allocationByteCount/1024)
//                }
//                Log.e(TAG,"fileSizeInKB   16604    "+bitmapss.rowBytes)



            }

        } else if (requestCode == CAMERA) {
            try {
              /*  if (checkCamera()){*/
            /*    if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {*/
                   /* if (ActivityCompat.shouldShowRequestPermissionRationale(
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
                    }*/
             /*   } else {*/
                 //   requestPermission()
                    val thumbnail = data!!.getExtras()!!.get("data") as Bitmap
                    /* if(thumbnail!=null)
             {*/
                    val bytes = ByteArrayOutputStream()
                    thumbnail!!.compress(Bitmap.CompressFormat.JPEG, 90, bytes)
//                    destination = File((Environment.getExternalStorageDirectory()).toString() + "/" +
//                                getString(R.string.app_name),
//                        "IMG_" + System.currentTimeMillis() + ".jpg"
//                    )

                destination = File(
                    getExternalFilesDir(Environment.DIRECTORY_PICTURES),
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
                        Log.e(TAG,"0011221   :  "+e)
                    } catch (e: IOException) {
                        Log.e(TAG,"0011222   :  "+e)
                        e.printStackTrace()
                    }
//                  ...............................******...................................

                destination_property = File(
                    getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "IMG_" + System.currentTimeMillis() + ".jpg"
                )
                val fot: FileOutputStream

                try {
                    if (!destination_property!!.getParentFile().exists()) {
                        destination_property!!.getParentFile().mkdirs()
                    }
                    if (!destination_property!!.exists()) {
                        destination_property!!.createNewFile()
                    }
                    fot = FileOutputStream(destination_property)
                    fot.write(bytes.toByteArray())
                    fot.close()
                } catch (e: FileNotFoundException) {
                    e.printStackTrace()
                    Log.e(TAG,"0011221   :  "+e)
                } catch (e: IOException) {
                    Log.e(TAG,"0011222   :  "+e)
                    e.printStackTrace()
                }

//              .............................******.......................................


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
           /*     else {
                    finish()
                    startActivity(getIntent())
                }*/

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
                    // }
                  /*  else {
                        finish()
                        startActivity(getIntent())
                    }*/

//                ...............................******.........................................


                if (strImage_property.equals("1")) {
                    proprty_image1 = destination_property!!.getAbsolutePath()
                    destination_property = File(proprty_image1)

                    val myBitmap = BitmapFactory.decodeFile(destination_property.toString())


                    if (img_image1_property != null) {
                        img_image1_property!!.setImageBitmap(myBitmap)
                    }
                    else {
                        img_image1_property!!.setImageBitmap(myBitmap)
                    }

                    if (proprty_image1 != null) {

                    }
                }

                if (strImage_property.equals("2")) {
                    proprty_image2 = destination_property!!.getAbsolutePath()
                    destination_property = File(proprty_image2)

                    val myBitmap = BitmapFactory.decodeFile(destination_property.toString())


                    if (img_image2_property != null) {
                        img_image2_property!!.setImageBitmap(myBitmap)
                    }
                    else {
                        img_image2_property!!.setImageBitmap(myBitmap)
                    }

                    if (proprty_image2 != null) {

                    }
                }
//                ...............................******.........................................


             //   }
            }
            catch (e: IOException) {
                    e.printStackTrace()
                    Toast.makeText(this@SitevisitRemarkActivity, "Failed!", Toast.LENGTH_SHORT).show()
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
                progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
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
                        requestObject1.put("SubModule", submodule)
                        requestObject1.put("FK_Account", fkaccount)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode",  "2")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG,"requestObject1 2088  "+requestObject1)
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
                                    tv_number.text      = "Member No : "+personalJobjArrayList.getJSONObject(0).getString("ShaNumber")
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
                                            val decodedString = android.util.Base64.decode(CusImage, android.util.Base64.DEFAULT)
                                            ByteArrayToBitmap(decodedString)
                                            val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                            val stream = ByteArrayOutputStream()
                                            decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                            Glide.with(this@SitevisitRemarkActivity) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(personal_img)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }



                                }

                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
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
                                Log.e(TAG,"Exception   2148    "+e.toString())
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()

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

    private fun checkLocationPermission():Boolean  {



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

    private fun resetAll() {

        if (property_click.equals("0")){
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
            img_image1!!.setImageResource(R.drawable.placeholderimage)
            img_image2!!.setImageResource(R.drawable.placeholderimage)
        }else{

            edt_txt_Docs.text       = null
            ID_Security             = ""
            Property_encode1        = ""
            Property_encode2        = ""
            etxt_long_property.text = null
            etxt_lat_property.text  = null
            long_property           = ""
            lat_property            = ""
            proprty_image1          = ""
            proprty_image2          = ""
            img_image1_property!!.setImageResource(R.drawable.placeholderimage)
            img_image2_property!!.setImageResource(R.drawable.placeholderimage)
            ll_loc_property.visibility       = View.GONE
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

    private fun getAgentNoteList(dialog: android.app.AlertDialog) {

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
                                        array_sort = ArrayList<AgentNoteModel>()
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
                                            this@SitevisitRemarkActivity,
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
                                                this@SitevisitRemarkActivity,
                                                array_sort
                                            )
                                            list_view!!.adapter = sadapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetails")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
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
                                                        this@SitevisitRemarkActivity,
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
                                        this@SitevisitRemarkActivity,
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
                                this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

    private fun getCustomerNoteList(dialog: android.app.AlertDialog) {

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
                                            this@SitevisitRemarkActivity,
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
                                                this@SitevisitRemarkActivity,
                                                arraysort
                                            )
                                            list_view!!.adapter = adapter
                                        }
                                    })
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetail")
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@SitevisitRemarkActivity,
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
                                                        this@SitevisitRemarkActivity,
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
                                        this@SitevisitRemarkActivity,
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
                                this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                   val mySnackbar = Snackbar.make(
                        this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()

                }
            }
            false -> {
                val mySnackbar = Snackbar.make(
                    this@SitevisitRemarkActivity.findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }





}


