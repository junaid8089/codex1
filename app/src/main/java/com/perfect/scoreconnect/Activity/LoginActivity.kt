package com.perfect.scoreconnect.Activity

import android.Manifest
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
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
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_login.btnLogin
import kotlinx.android.synthetic.main.activity_login.etMobileno
import kotlinx.android.synthetic.main.activity_login.etprefix
import kotlinx.android.synthetic.main.activity_login.txt_policy
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LoginActivity : AppCompatActivity(), View.OnClickListener , GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener {


    var telephonyManager: TelephonyManager? = null
    private var strIMEI: String? = ""
    private var progressDialog: ProgressDialog? = null

    private val MY_PERMISSIONS_REQUEST_LOCATION = 1
    private var mLocationManager: LocationManager? = null
    var gps_enabled:Boolean = false
    var network_enabled:Boolean = false
    private var mLocationRequest: LocationRequest? = null
    private var mLocation: Location? = null
    private var mGoogleApiClient: GoogleApiClient? = null
    private val PERMISSION_REQUEST_CODE = 200
    private val FASTEST_INTERVAL: Long = 2000
    private val UPDATE_INTERVAL = (2 * 1000).toLong()
    private var lat = ""
    private var longi = ""
    private var location = ""
    var CommonApp: String =""
    private val REQUEST_READ_PHONE_STATE = 123
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_login)
        applyColorTheme()
        setRegViews()
        strIMEI = Settings.Secure.getString(applicationContext.getContentResolver(), Settings.Secure.ANDROID_ID)

        mGoogleApiClient = GoogleApiClient.Builder(this)
            .addConnectionCallbacks(this)
            .addOnConnectionFailedListener(this)
            .addApi(LocationServices.API)
            .build()
        mLocationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        checkGPSStatus()
        checkPhoneStatePermission()
        if (checkWrite()){} else{
            requestwritePermission()
        }

        checkLocationPermission()

        if(checkStorage()){}else{
            storagePermission()
        }

        if (checkCamera()){} else{
            requestPermission()
        }

        if(checkcalenderpermission())
        {

        }
        else
        {
            calenderpermission()
        }
    }

    private fun checkPhoneStatePermission() {

// Check for permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted, request it
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_PHONE_STATE),
                REQUEST_READ_PHONE_STATE
            )
        } else {
            // Permission is already granted
            // Proceed with your logic for listening to phone call states
        }
    }

    private fun getdeviceId() {
        try {
            telephonyManager = this.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_PHONE_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.READ_PHONE_STATE),
                    101
                )
                return
            } else {
                val imei: String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    telephonyManager!!.getImei(1)
                } else {
                    TODO("VERSION.SDK_INT < O")
                }
                Log.e("imei", "=$imei")
                if (imei != null && !imei.isEmpty()) {
                    strIMEI = imei
                    /*val toast = Toast.makeText(applicationContext, strIMEI, Toast.LENGTH_LONG)
                toast.show()*/
                }
            }
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        try{
            when (requestCode){
                101 ->{
                    if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_PHONE_STATE), 101)
                            return
                        } else {
                            val imei: String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                telephonyManager!!.getImei(1)
                            } else {
                                val toast = Toast.makeText(
                                    applicationContext,
                                    "qwertyuiop",
                                    Toast.LENGTH_LONG
                                )
                                toast.show()
                                TODO("VERSION.SDK_INT < O")
                            }
                            Log.e("imei", "=$imei")
                            if (imei != null && !imei.isEmpty()) {
                                strIMEI = imei
                            }
                        }
                    }
                    else{
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                            this@LoginActivity,
                            R.style.MyDialogTheme
                        )
                        dialogBuilder.setMessage("Please give permission to access phone to proceed login process.")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dentPopup(dialog)
                                })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton =
                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                    }
                }
            }
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    private fun dentPopup(dialog: DialogInterface) {
        dialog.dismiss()

        var intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        var uri = Uri.fromParts("package", packageName, null)
        intent.data = uri
        startActivity(intent)
        finish()
    }

    private fun applyColorTheme() {
        val tm = com.perfect.scoreconnect.Helper.ThemeManager
        val c  = tm.resolve(this)
        val dp = resources.displayMetrics.density

        // Root background
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(tm.parseColor(c.bgColor))

        // Text colours
        findViewById<android.widget.TextView>(R.id.tv_otp1)
            .setTextColor(tm.parseColor(c.textPrimary))
        findViewById<android.widget.TextView>(R.id.tv_otp2)
            .setTextColor(tm.parseColor(c.textSecondary))
        (findViewById<android.view.View?>(R.id.tv_phone_label) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))
        (findViewById<android.view.View?>(R.id.txt_policy) as? android.widget.TextView)
            ?.setTextColor(tm.parseColor(c.textSecondary))

        // Input row background + border
        val inputShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(tm.parseColor(c.inputBgColor))
            setStroke((1.5f * dp).toInt(),
                android.graphics.Color.parseColor(if (c.isDark) "#444444" else "#CCCCCC"))
        }
        findViewById<android.view.View>(R.id.ll_phone_row).background = inputShape

        // EditText colours
        val prefix = findViewById<android.widget.EditText>(R.id.etprefix)
        prefix.setTextColor(tm.parseColor(c.inputTextColor))

        val mobile = findViewById<android.widget.EditText>(R.id.etMobileno)
        mobile.setTextColor(tm.parseColor(c.inputTextColor))
        mobile.setHintTextColor(tm.parseColor(c.inputHintColor))

        // Button
        val btnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(tm.parseColor(c.buttonColor))
            cornerRadius = 10f * dp
        }
        btnLogin.background = btnShape
    }

    private fun setRegViews() {
        btnLogin.setOnClickListener(this)
        txt_policy.setOnClickListener(this)
        etprefix.isFocusable=false
    }

    override fun onClick(v: View) {
        when(v.id){
            R.id.btnLogin->{
                Config.Utils.hideSoftKeyBoard(this@LoginActivity,v)
                validation()
            }
            R.id.txt_policy->{
                Log.v("sfsdfsdf", "clicked")

                val intent = Intent(Intent.ACTION_VIEW)
                intent.setData(Uri.parse(Config.PRIVACY_POLICY_URL))
                val chooser = Intent.createChooser(intent, "Open with")
                startActivity(chooser)
            }
        }
    }

    private fun validation(){
        if (etMobileno!!.text.toString() == null || etMobileno!!.text.toString().isEmpty()) {
            etMobileno.setError("Please Enter Mobile Number")
        }
       else if (etMobileno!!.text.toString().isNotEmpty() && etMobileno!!.text.toString().length!=10) {
            etMobileno.setError("Please Enter Valid Mobile Number")
        }else{
            login()
        }
    }

    private fun login() {
        try {

            when(ConnectivityUtils.isConnected(this)) {
                true -> {
                    progressDialog = ProgressDialog(this@LoginActivity, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()
                    val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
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

                        val apiService = retrofit.create(ApiInterface::class.java!!)
                        val requestObject1 = JSONObject()
                        try {
                            requestObject1.put("Reqmode", "1")
                            requestObject1.put("User_MobileNumber", etMobileno!!.text.toString())
                            requestObject1.put("IMEI", strIMEI)
                            requestObject1.put("BankKey",  commonCode)
                            requestObject1.put("CommonAPIURL",CommonAPIURL)
                            requestObject1.put("CommonAPI", CommonAPI)

                            Log.e(TAG,"Config.BASE_URL  251  "+Config.BASE_URL)
                            Log.e(TAG,"requestObject1   251  "+requestObject1)

                        } catch (e: Exception) {
                            progressDialog!!.dismiss()
                            e.printStackTrace()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }

                        val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                        Log.e(TAG,"BODY_LOGIN 263    "+body.toString())
                        val call = apiService.getLogin("perfect_url","",body)
                        call.enqueue(object: retrofit2.Callback<String> {
                            override fun onResponse(call: retrofit2.Call<String>, response:
                            Response<String>
                            ) {

                                Log.e(TAG,"RESPONSE  270     "+response.body())
                                try {
                                    progressDialog!!.dismiss()
                                    val jObject = JSONObject(response.body())
                                    if (jObject.getString("StatusCode") == "0") {

                                        val jobjt = jObject.getJSONObject("UserLoginInfodet")
                                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
                                        val TokenEditer = TokenSP.edit()
                                        TokenEditer.putString("Token", jobjt.getString("Token"))
                                        TokenEditer.commit()

                                        val sslcrtfcte = Config.CERT_NAME
                                        val CrtfcteSP = applicationContext.getSharedPreferences(Config.SHARED_PREF26,0)
                                        val CrtfcteSPEditer = CrtfcteSP.edit()
                                        CrtfcteSPEditer.putString("sslcertificate",sslcrtfcte)
                                        CrtfcteSPEditer.commit()



                                        intent = Intent(applicationContext, OtpActivity::class.java)
                                        intent.putExtra("FK_OdMonUsers", jobjt.getString("FK_OdMonUsers"))
                                        intent.putExtra("FK_Customer", jobjt.getString("FK_Customer"))
                                        intent.putExtra("Mobileno", etMobileno!!.text.toString())
                                        intent.putExtra("strIMEI", strIMEI)
                                        startActivity(intent)
                                        finish()
                                    }
                                    else if(jObject.getString("StatusCode") == "-8") {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoginActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("Please Update License.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                    else {
                                        val jobjt = jObject.getJSONObject("UserLoginInfodet")
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoginActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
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
                                    Log.e(TAG,"3341     "+e.toString())
                                    progressDialog!!.dismiss()
                                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                    )
                                    mySnackbar.show()
                                    e.printStackTrace()
                                }
                            }
                            override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
                                progressDialog!!.dismiss()
                                Log.e(TAG,"3342     "+t.message)
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                            }
                        })

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        Log.e(TAG,"3343    "+e.toString())
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                }
                false -> {
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                    mySnackbar.show()
                }
            }
        }catch (e:java.lang.Exception)
        {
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


    private fun checkGPSStatus() {

        gps_enabled = mLocationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)
        network_enabled = mLocationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if(!gps_enabled && !network_enabled) {
            // notify user
            showLocationIsDisabledAlert()
        }


    }
    private fun showLocationIsDisabledAlert() {

        val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
        dialog.setTitle("Allow Location Permissions")
            // .setMessage("This app wants to change your device settings.")
            .setPositiveButton("Location Services") { paramDialogInterface, paramInt ->
                val myIntent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(myIntent)
            }
            .setNegativeButton("Deny") { paramDialogInterface, paramInt ->


                //  val intent = Intent(this,HomeActivity::class.java)
                //  startActivity(intent)
            }
        dialog.show()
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


                val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
                dialog.setTitle("Allow application to access location services")
                    //  .setMessage("This app wants to change your app permissions.")
                    .setPositiveButton("Location") { paramDialogInterface, paramInt ->
                        //  val myIntent = Intent(Settings.Intent.ACTION_CALL)
                        // val callIntent =  Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        //startActivity(callIntent)
                        startActivity( Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.perfect.scoreconnect")));
                    }
                    .setNegativeButton("Deny") { paramDialogInterface, paramInt ->

                        //  val intent = Intent(applicationContext, HomeActivity::class.java)
                        //   startActivity(intent)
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
    private fun checkStorage(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;

    }
    private fun checkLocation(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;

    }
    private fun checkPermission(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;

    }

    private fun showMessageOKCancel(message: String, okListener: DialogInterface.OnClickListener) {
        com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoginActivity)
            .setMessage(message)
            .setPositiveButton("OK", okListener)
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    override fun onLocationChanged(location: Location) {
        val msg = "Updated Location: " + java.lang.Double.toString(location.latitude) + "," + java.lang.Double.toString(location.longitude)
        // You can now create a LatLng Object for use with maps
        val latLng = LatLng(location.latitude, location.longitude)
        lat = location.latitude.toString()
        longi = location.longitude.toString()
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
       // Log.i(SitevisitRemarkActivity.TAG, "Connection failed. Error: " + connectionResult.getErrorCode())
    }

    override fun onConnectionSuspended(p0: Int) {
       // Log.i(SitevisitRemarkActivity.TAG, "Connection Suspended")
        mGoogleApiClient!!.connect()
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
            Toast.makeText(this, "Location not Detected.", Toast.LENGTH_SHORT).show()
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

    companion object {
        private val TAG = "LoginActivity"
    }
    private fun storagePermission(): Boolean {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) !== PackageManager.PERMISSION_GRANTED
        ) {

            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {


                val dialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
                dialog.setTitle("Storage permissions")
                    //  .setMessage("This app wants to change your app permissions.")
                    .setPositiveButton("Permissions") { paramDialogInterface, paramInt ->
                        //  val myIntent = Intent(Settings.Intent.ACTION_CALL)
                        // val callIntent =  Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        //startActivity(callIntent)
                        startActivity( Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.perfect.scoreconnect")));
                    }
                    .setNegativeButton("Deny") { paramDialogInterface, paramInt ->

                        // val intent = Intent(applicationContext, HomeActivity::class.java)
                        //  startActivity(intent)
                    }
                dialog.show()

            } else {
                // No explanation needed, we can request the permission.
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf<String>(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    MY_PERMISSIONS_REQUEST_LOCATION
                )
            }
            return false
        } else {
            return true
        }


    }
    private fun checkcalenderpermission(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;
        }
        return true;

    }

    private fun calenderpermission() {

        ActivityCompat.requestPermissions(
            this!!,
            arrayOf(Manifest.permission.READ_CALENDAR),
            1
        )
    }
    private fun checkWrite(): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted
            return false;
        }
        return true;
    }

    private fun requestwritePermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf<String>(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            PERMISSION_REQUEST_CODE)
    }

    override fun onBackPressed() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            finishAffinity()
        }
    }
}
