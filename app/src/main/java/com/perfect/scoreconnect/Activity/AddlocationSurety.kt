package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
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
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.RoundedImageView
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_addremark.btnSubmit
import kotlinx.android.synthetic.main.activity_addremark.etxt_lat
import kotlinx.android.synthetic.main.activity_addremark.etxt_long
import kotlinx.android.synthetic.main.activity_addremark.imHome
import kotlinx.android.synthetic.main.activity_addremark.imback
import kotlinx.android.synthetic.main.activity_addremark.imgv_fileupload
import kotlinx.android.synthetic.main.activity_addremark.imgv_fileupload2
import kotlinx.android.synthetic.main.activity_addremark.llReset
import kotlinx.android.synthetic.main.activity_addremark.ll_loc
import kotlinx.android.synthetic.main.activity_addremark.ll_location
import kotlinx.android.synthetic.main.activity_addremark.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_addremark.tv_Email
import kotlinx.android.synthetic.main.activity_addremark.tv_Post
import kotlinx.android.synthetic.main.activity_addremark.tv_address
import kotlinx.android.synthetic.main.activity_addremark.tv_mob_no
import kotlinx.android.synthetic.main.activity_addremark.tv_name
import okhttp3.OkHttpClient
import okhttp3.RequestBody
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
import java.util.Base64
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class AddlocationSurety : BaseActivity(),GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener,
    View.OnClickListener {
    var cusname: String = ""
    var parentname: String = ""
    var Callsummarydetails: String = ""
    private var progressDialog: ProgressDialog? = null
    private var lat = ""
    private var image1 = ""
    private var image2 = ""
    private var longi = ""
    var address: String = ""
    var cusid: String = ""
    var post: String = ""
    var reqtype: String = ""
    private var location = ""
    private val GALLERY = 1
    private val CAMERA = 2
    private val  STORAGE_PERMISSION_CODE = 3
    private val CAMERA_PERMISSION_CODE = 100
    var mobile: String = ""
    var Sec_LocationLandMark1: String = ""
    var Sec_LocationLandMark2: String = ""
    var email: String = ""
    private val UPDATE_INTERVAL = (2 * 1000).toLong()  /* 10 secs */
    private val FASTEST_INTERVAL: Long = 2000 /* 2 sec */
    private val MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE = 1
    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    private var mGoogleApiClient: GoogleApiClient? = null
    private var mLocation: Location? = null
    private var mLocationManager: LocationManager? = null
    private var strImage: String? = null
    private var destination: File? = null
    private var encode1 = ""
    private var encode2 = ""
    private var mLocationRequest: LocationRequest? = null
    var gps_enabled: Boolean = false
    private val PERMISSION_REQUEST_CODE = 200
    var network_enabled: Boolean = false
    var custname: String = ""
    var from: String = ""
    var submodule: String = ""
    var fkacnt: String = ""
    var list: String = ""
    var fkodmonuser: String = ""
    var memberno: String = ""
    var accno: String = ""
    private var img_image1: ImageView?=null
    private var img_image2: ImageView?=null
    @SuppressLint("WrongThread")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_addremark1)

        /* if (checkCamera()){} else{
             requestPermission()
         }*/

        submodule = intent.getStringExtra("submodule")!!
        fkacnt = intent.getStringExtra("fkaccount")!!
//        fkodmonuser = intent.getStringExtra("fkodmonuser")
        custname = intent.getStringExtra("custname")!!
        memberno = intent.getStringExtra("memberno")!!
        accno = intent.getStringExtra("accno")!!
        list = intent.getStringExtra("list")!!

        setRegViews()
        if (getIntent().hasExtra("cusname")) {
            cusname = intent.getStringExtra("cusname")!!
            tv_name.text=cusname
        }
        if (getIntent().hasExtra("cusid")) {
            cusid = intent.getStringExtra("cusid")!!

        }
        if (getIntent().hasExtra("parentname")) {
            parentname = intent.getStringExtra("parentname")!!
            tv_address.text = parentname

        }
        if (getIntent().hasExtra("Callsummarydetails")) {
            Callsummarydetails = intent.getStringExtra("Callsummarydetails")!!

        }
        if (getIntent().hasExtra("address")) {
            address = intent.getStringExtra("address")!!
            tv_CusAddress1.text = address
        }

        if (getIntent().hasExtra("post")) {
            post = intent.getStringExtra("post")!!
            tv_Post.text = post

        }
        if (getIntent().hasExtra("ReqTypeMode")) {
            reqtype = intent.getStringExtra("ReqTypeMode")!!

        }
        if (getIntent().hasExtra("mobile")) {
            mobile = intent.getStringExtra("mobile")!!
            tv_mob_no.text = mobile
        }

//        if (getIntent().hasExtra("Sec_LocationLandMark1")) {
//            Sec_LocationLandMark1 = intent.getStringExtra("Sec_LocationLandMark1")
//            Log.v(TAG,"sadasdsssssdfff "+Sec_LocationLandMark1)
//            imLandmark1.visibility=View.VISIBLE
//            try {
//                val decodedString = android.util.Base64.decode(Sec_LocationLandMark1, android.util.Base64.DEFAULT)
//                ByteArrayToBitmap(decodedString)
//                val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
//                val stream = ByteArrayOutputStream()
//                decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
//                Glide.with(this@AddlocationSurety) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark1)
//            } catch (e: Exception) {
//                Log.v(TAG,"weweewewe "+e)
//                e.printStackTrace()
//                imLandmark1.visibility=View.GONE
//            }
//
//        }
//        if (getIntent().hasExtra("Sec_LocationLandMark2")) {
//            Sec_LocationLandMark2 = intent.getStringExtra("Sec_LocationLandMark2")
//            imLandmark2.visibility=View.VISIBLE
//            try {
//                val decodedString = android.util.Base64.decode(Sec_LocationLandMark2, android.util.Base64.DEFAULT)
//                ByteArrayToBitmap(decodedString)
//                val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
//                val stream = ByteArrayOutputStream()
//                decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
//                Glide.with(this@AddlocationSurety) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark2)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                imLandmark2.visibility=View.GONE
//            }
//
//        }
        if (getIntent().hasExtra("email")) {
            email = intent.getStringExtra("email")!!
            tv_Email.text = email

        }

        mGoogleApiClient = GoogleApiClient.Builder(this)
            .addConnectionCallbacks(this)
            .addOnConnectionFailedListener(this)
            .addApi(LocationServices.API)
            .build()
        mLocationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        checkGPSStatus()
    }

    fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
    }

    private fun setRegViews() {
        ll_location!!.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        llReset.setOnClickListener(this)
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imgv_fileupload.setOnClickListener(this)
        imgv_fileupload2.setOnClickListener(this)
        etxt_lat.keyListener           = null
        etxt_long.keyListener          = null
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        img_image1 = findViewById(R.id.img_image1) as RoundedImageView

        img_image2 = findViewById(R.id.img_image2) as RoundedImageView
    }

    private fun checkGPSStatus() {
        gps_enabled = mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)
        network_enabled = mLocationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if (!gps_enabled && !network_enabled) {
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


                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
            }
        dialog.show()
    }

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

        }
    }

    private fun startLocationUpdates() {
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

    override fun onConnectionSuspended(p0: Int) {
        Log.i(AddlocationSurety.TAG, "Connection Suspended")
        mGoogleApiClient!!.connect()
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
        Log.i(AddlocationSurety.TAG, "Connection failed. Error: " + connectionResult.getErrorCode())
    }

    override fun onLocationChanged(location: Location) {
        val msg = "Updated Location: " + java.lang.Double.toString(location.latitude) + "," + java.lang.Double.toString(location.longitude)
        // You can now create a LatLng Object for use with maps
        val latLng = LatLng(location.latitude, location.longitude)
        lat = location.latitude.toString()
        longi = location.longitude.toString()
        getAddress()
    }

    private fun getAddress() {
        try{
            val geocoder: Geocoder
            val addresses: List<Address>
            geocoder = Geocoder(this, Locale.getDefault())
            val latitude: Double = lat.toDouble()//here lat is string
            val longitude: Double = longi.toDouble()//here long is string
            addresses = geocoder.getFromLocation(latitude, longitude, 1)!!
            val address = addresses.get(0).getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            val city = addresses.get(0).getLocality()
            location = address + "." + city}
        catch (e: Exception){
            e.printStackTrace()
        }
    }

    companion object {
        private val TAG = "MainActivity"
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.ll_location -> {
                Config.Utils.hideSoftKeyBoard(this@AddlocationSurety, v)
                //      checkLocationPermission()
                if (lat != null && longi != null) {
                    ll_loc.visibility = View.VISIBLE
                    etxt_lat.text = Editable.Factory.getInstance().newEditable(lat)
                    etxt_long.text = Editable.Factory.getInstance().newEditable(longi)
                }
            }
            R.id.imgv_fileupload -> {
                try
                {
                    Config.Utils.hideSoftKeyBoard(this@AddlocationSurety,v)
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
                try {
                    Config.Utils.hideSoftKeyBoard(this@AddlocationSurety,v)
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
            R.id.btnSubmit -> {
                customerlocationfetch(submodule,fkacnt,custname,memberno,accno,list)

                //  startActivity(Intent(this@AddlocationSurety, LoanDetailsSuretyActivity::class.java))
                //  finish()
            }
            R.id.llReset -> {
                Config.Utils.hideSoftKeyBoard(this@AddlocationSurety,v)
                resetAll()
            }
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun resetAll() {

        ll_loc.visibility       = View.GONE
        etxt_lat.text           = null
        etxt_long.text          = null
        location                = ""
        encode1                 = ""
        encode2                 = ""
        img_image1!!.setImageResource(R.drawable.placeholderimage)
        img_image2!!.setImageResource(R.drawable.placeholderimage)
    }

    private fun customerlocationfetch(submodule: String, fkacnt: String, custname: String, memberno: String, accno: String, list: String) {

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
                progressDialog = ProgressDialog(this@AddlocationSurety, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try{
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

//                        if(image1.equals(""))
//                        {
//                            encode1 = ""
//                        }
//                        else
//                        {
//                            val bitmap = BitmapFactory.decodeFile(image1)
//                            val stream =  ByteArrayOutputStream()
//                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                                encode1 = Base64.getEncoder().encodeToString(stream.toByteArray());
//                            } else {
//                                encode1 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
//                            }
//                        }
//                        if(image2.equals(""))
//                        {
//                            encode2 = ""
//                        }
//                        else
//                        {
//                            val bitmap = BitmapFactory.decodeFile(image2)
//                            val stream =  ByteArrayOutputStream()
//                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                                encode2 = Base64.getEncoder().encodeToString(stream.toByteArray())
//                            } else {
//                                encode2 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.DEFAULT)
//                            }
//                        }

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

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {


                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val Fkodmonuser = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Fkcustomer = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
                        requestObject1.put("Reqmode", "19")
                        requestObject1.put("FK_OdMonUsers", Fkodmonuser.getString("FK_OdMonUsers",null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG,"509001  ")
                        requestObject1.put("FK_Customer",  cusid)
                        Log.e(TAG,"509002  ")
                        requestObject1.put("CuslocLongitude", etxt_long.text.toString())
                        Log.e(TAG,"509003  ")
                        requestObject1.put("CuslocLatitude", etxt_lat.text.toString())
                        Log.e(TAG,"509004  ")
                        requestObject1.put("CuslocLocName", "")
                        Log.e(TAG,"509005  ")
                        requestObject1.put("CuslocLandMark1", encode1)
                        Log.e(TAG,"509006  ")
                        requestObject1.put("CuslocLandMark2", encode2)
                        Log.e(TAG,"509007  ")
                        Log.e(TAG,"requestObject1 5166  :  "+requestObject1.toString())

                    } catch (e: Exception) {
                        Log.e(TAG,"509008  ")
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashBoardlocationdets("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            Log.e(TAG,"509009  ")
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("Location response",response.body())
                                //     val jobjt = jObject.getJSONObject("UserLoginInfodet")

                                Log.e(TAG,"5090091  "+response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val personalJob = applicationContext.getSharedPreferences(Config.SHARED_PREF25, 0)
                                    var personalJobDet = personalJob.getString("personalJobjArrayList","")
                                    //  val i = Intent(this, LoanDetailsSuretyActivity::class.java)
                                    val i = Intent(applicationContext, LoanDetailsSuretyActivity::class.java)

                                    i.putExtra("SubModule", submodule)
                                    i.putExtra("FK_Account",fkacnt)
                                    i.putExtra("Callsummarydetails", Callsummarydetails)
                                    i.putExtra("personalJobjArrayList", personalJobDet)
                                    i.putExtra("Custname", custname)
                                    i.putExtra("ShaNumber", memberno)
                                    i.putExtra("AccountNo",accno)
                                    i.putExtra("suretyJobjArrayList",list)
                                    startActivity(i)
                                    finish()
                                }
                                else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddlocationSurety, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            //dologoutchanges()
                                            Config.dologoutchanges(this@AddlocationSurety)
                                            startActivity(Intent(this@AddlocationSurety, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddlocationSurety, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                Log.e(TAG,"5090092  ")
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                            Log.e(TAG,"5090093  ")
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    Log.e(TAG,"5090094  ")
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                Log.e(TAG,"5090095  ")
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }


    }

    private fun checkCamera(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;

    }

    private fun requestPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf<String>(Manifest.permission.CAMERA),
            PERMISSION_REQUEST_CODE)
    }
    private fun showPictureDialog() {
        val pictureDialog = com.perfect.scoreconnect.session.SessionAppCompatAlertDialogBuilder(this)
        pictureDialog.setTitle("Select From")
        val pictureDialogItems = arrayOf("Gallery", "Camera")
        pictureDialog.setItems(pictureDialogItems
        ) { dialog, which ->
            when (which) {
                0 -> choosePhotoFromGallery()
                1 -> takePhotoFromCamera()
            }
        }
        pictureDialog.show()
    }

//    private fun takePhotoFromCamera() {
//        val photo =  Intent(MediaStore.ACTION_IMAGE_CAPTURE)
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
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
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

    private fun choosePhotoFromGallery() {
        Log.e(TAG,"hasStoragePermission()  :   "+hasStoragePermission())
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

//    private fun choosePhotoFromGallary() {
//        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
//        startActivityForResult(galleryIntent, GALLERY)
//    }

    private fun checkLocationPermission():Boolean{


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

    public override fun onActivityResult(requestCode:Int, resultCode:Int, data: Intent?) {

        super.onActivityResult(requestCode, resultCode, data)

        val bitmap: Bitmap
//        if (requestCode == GALLERY) {
//            if (data != null) {
//                val contentURI = data!!.data
//                try {
//                    var selectedImageUri: Uri = data.getData()!!
//                    data.getData()
//                    if(strImage.equals("1")) {
//
//
//                        img_image1!!.setImageURI(contentURI)
//                        image1 = getRealPathFromURI(selectedImageUri)
//                        if (image1 != null) {
//                        }
//                    }
//                    if(strImage.equals("2")) {
//
//
//                        img_image2!!.setImageURI(contentURI)
//                        image2 = getRealPathFromURI(selectedImageUri)
//                        if (image2 != null) {
//                        }
//                    }
//                } catch (e: IOException) {
//                    e.printStackTrace()
//                    Toast.makeText(this@AddlocationSurety, "Failed!", Toast.LENGTH_SHORT).show()
//                }
//
//            }
//
//        }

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



//                            WORKING
////                            data.getData()

                    } catch (e: Exception) {
                        Log.e(TAG,"Exception   1702    "+e.toString())
                        e.printStackTrace()
                        Toast.makeText(this@AddlocationSurety, "Failed!", Toast.LENGTH_SHORT).show()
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

        }

        else if (requestCode == CAMERA) {
            try {

                Log.e(TAG,"1111220  ")
//                if (ContextCompat.checkSelfPermission(
//                        this,
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE
//                    ) != PackageManager.PERMISSION_GRANTED
//                ) {
//                    if (ActivityCompat.shouldShowRequestPermissionRationale(
//                            this,
//                            Manifest.permission.WRITE_EXTERNAL_STORAGE
//                        )
//                    ) {
//                        // Show an explanation to the user *asynchronously* -- don't block
//                        // this thread waiting for the user's response! After the user
//                        // sees the explanation, try again to request the permission.
//
//                    } else {
//                        // No explanation needed; request the permission
//                        ActivityCompat.requestPermissions(
//                            this,
//                            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
//                            MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE
//                        )
//                    }
//                } else {
                    Log.e(TAG,"1111221  ")
//                    val thumbnail = data!!.getExtras()!!.get("data") as Bitmap
//                    val bytes = ByteArrayOutputStream()
//                    thumbnail!!.compress(Bitmap.CompressFormat.JPEG, 90, bytes)
//                    destination = File(
//                        (Environment.getExternalStorageDirectory()).toString() + "/" +
//                                getString(R.string.app_name),
//                        "IMG_" + System.currentTimeMillis() + ".jpg"
//                    )
//                    val fo: FileOutputStream
//
//                    try {
//                        if (!destination!!.getParentFile().exists()) {
//                            destination!!.getParentFile().mkdirs()
//                        }
//                        if (!destination!!.exists()) {
//                            destination!!.createNewFile()
//                        }
//                        fo = FileOutputStream(destination)
//                        fo.write(bytes.toByteArray())
//                        fo.close()
//                    } catch (e: FileNotFoundException) {
//                        Log.e(TAG,"1111222  ")
//                        e.printStackTrace()
//
//                    } catch (e: IOException) {
//                        e.printStackTrace()
//                        Log.e(TAG,"1111223  "+e.toString())
//                    }
//

                    val thumbnail = data!!.getExtras()!!.get("data") as Bitmap

                    val bytes = ByteArrayOutputStream()
                    thumbnail!!.compress(Bitmap.CompressFormat.JPEG, 90, bytes)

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


                    Log.e(TAG,"1111224  ")
                    if (strImage.equals("1")) {
                        image1 = destination!!.getAbsolutePath()
                        destination = File(image1)


                        val myBitmap = BitmapFactory.decodeFile(destination.toString())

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

               // }
            }
            catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this@AddlocationSurety, "Failed!", Toast.LENGTH_SHORT).show()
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

}