package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import com.perfect.scoreconnect.session.BaseActivity
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_landmark_image.imHome
import kotlinx.android.synthetic.main.activity_landmark_image.imLandmark
import kotlinx.android.synthetic.main.activity_landmark_image.imback
import kotlinx.android.synthetic.main.activity_landmark_image.landmark_header
import kotlinx.android.synthetic.main.activity_landmark_image.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_landmark_image.tv_Email
import kotlinx.android.synthetic.main.activity_landmark_image.tv_Post
import kotlinx.android.synthetic.main.activity_landmark_image.tv_address
import kotlinx.android.synthetic.main.activity_landmark_image.tv_mob_no
import kotlinx.android.synthetic.main.activity_landmark_image.tv_name
import okhttp3.OkHttpClient
import okhttp3.RequestBody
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
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class LocationDetailsSurety: BaseActivity() , View.OnClickListener {
    val TAG: String = "LocationDetailsSurety";
    private var progressDialog: ProgressDialog? = null
    var Custid: String = ""
    var Custname: String = ""
    var from: String = ""
    var submodule: String = ""
    var fkacnt: String = ""
    var fkodmonuser: String = ""
    var cusname: String = ""
    var memberno: String = ""
    var Sec_Cusaddress: String = ""
    var Sec_ParentName: String = ""
    var Sec_PlaceName: String = ""
    var Sec_PostName: String = ""
    var Sec_District: String = ""
    var Sec_Mobile: String = ""
    var Sec_Email: String = ""

    var ReqModeDeletion: String? = ""
    private var imDelete: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_locdetailsurety)
        Custid = intent.getStringExtra("cusid")!!
        Custname = intent.getStringExtra("cusname")!!
        from = intent.getStringExtra("from")!!
        Sec_Cusaddress = intent.getStringExtra("Sec_Cusaddress")!!
        Sec_ParentName = intent.getStringExtra("Sec_ParentName")!!
        Sec_PlaceName = intent.getStringExtra("Sec_PlaceName")!!
        Sec_PostName = intent.getStringExtra("Sec_PostName")!!
        Sec_District = intent.getStringExtra("Sec_District")!!
        Sec_Mobile = intent.getStringExtra("Sec_Mobile")!!
        Sec_Email = intent.getStringExtra("Sec_Email")!!

//        Log.e("wwweeeww","bbnnccsee"+Sec_Cusaddress)

        submodule = intent.getStringExtra("submodule")!!
        fkacnt = intent.getStringExtra("fkaccount")!!
     //   fkodmonuser = intent.getStringExtra("fkodmonuser")
        cusname = intent.getStringExtra("custname")!!
        memberno = intent.getStringExtra("memberno")!!

        if (intent.getStringExtra("from").equals("1")) {
            landmark_header.text = "LANDMARK ONE"
            ReqModeDeletion = "1"
        } else {
            landmark_header.text = "LANDMARK TWO"
            ReqModeDeletion = "2"
        }
        setRegViews()
        getcustomerlocationfetch()
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        imDelete = findViewById(R.id.imDelete)
        imDelete!!.setOnClickListener(this@LocationDetailsSurety)
    }

    private fun getcustomerlocationfetch() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                Log.e(TAG,"00123001  "+from)
                imDelete!!.visibility = View.GONE
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LocationDetailsSurety, R.style.Progress)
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
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val Fkodmonuser = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Fkcustomer = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
                        requestObject1.put("Reqmode", "20")
                        requestObject1.put("FK_OdMonUsers", Fkodmonuser.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Customer", Custid)

                        Log.e("requestObject1","requestObject12 11  328  "+requestObject1)

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getDashBoardcustlocationdets("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                //     val jobjt = jObject.getJSONObject("UserLoginInfodet")


                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("CustomerLoactionDets")
                                    val CuslocLocName = jobjt.getString("CuslocLocName")
                                    val CuslocLandmark1 = jobjt.getString("CuslocLandMark1")
                                    val CuslocLandmark2 = jobjt.getString("CuslocLandMark2")
                                    val CuslocLongitude = jobjt.getString("CuslocLongitude")
                                    val CuslocLatitude = jobjt.getString("CuslocLatitude")
                                    tv_name.text=Custname
//                                    tv_address.text=CuslocLocName
                                    tv_address.text=Sec_ParentName
                                    tv_CusAddress1.text=Sec_Cusaddress+","+Sec_PlaceName
                                    tv_Post.text=Sec_PostName+","+Sec_District
                                    tv_mob_no.text=Sec_Mobile
                                    tv_Email.text=Sec_Email

                                    Log.e("ewweeew","rtrtrtrtrfgf"+Custname)
                                    Log.e("ewweeew","rtrtrtrtrfgf32321"+CuslocLocName)
                                    if(from.equals("1"))
                                    {
                                        if (!CuslocLandmark1!!.isEmpty() && !CuslocLandmark1.equals("null")) {
                                            try {
                                                Log.e(TAG,"00123002  "+CuslocLandmark1)
                                                imDelete!!.visibility = View.VISIBLE
                                                val decodedString = Base64.decode(CuslocLandmark1, Base64.DEFAULT)
                                                ByteArrayToBitmap(decodedString)
                                                val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                                val stream = ByteArrayOutputStream()
                                                decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                                Glide.with(this@LocationDetailsSurety) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark)
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                        else{
                                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LocationDetailsSurety, R.style.MyDialogTheme)
                                            dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                                    .setCancelable(false)
                                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                        dialog, id -> dialog.dismiss()
                                                        finish()
                                                    })
                                            val alert = dialogBuilder.create()
                                            alert.show()
                                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                            pbutton.setTextColor(Color.RED)
                                        }
                                    }
                                    if(from.equals("2")){
                                        if (!CuslocLandmark2!!.isEmpty() && !CuslocLandmark2.equals("null")) {
                                            try {
                                                Log.e(TAG,"00123003  "+CuslocLandmark2)
                                                imDelete!!.visibility = View.VISIBLE
                                                val decodedString = Base64.decode(CuslocLandmark2, Base64.DEFAULT)
                                                ByteArrayToBitmap(decodedString)
                                                val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                                val stream = ByteArrayOutputStream()
                                                decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                                Glide.with(this@LocationDetailsSurety) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark)
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                        else{
                                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LocationDetailsSurety, R.style.MyDialogTheme)
                                            dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                                    .setCancelable(false)
                                                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                        dialog, id -> dialog.dismiss()
                                                        finish()
                                                    })
                                            val alert = dialogBuilder.create()
                                            alert.show()
                                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                            pbutton.setTextColor(Color.RED)
                                        }
                                    }
                                 //   tv_address.text=CuslocLocName


                                    /*  if(jobjt.getString("UserType") == "1"||jobjt.getString("UserType") == "2"){

                                          val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                          val UserIDSPEditer = UserIDSP.edit()
                                          UserIDSPEditer.putString("strUserId", jobjt.getString("User_ID"))
                                          UserIDSPEditer.commit()
                                      }
                                      else{

                                          val UserIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF19,0)
                                          val UserIDSPEditer = UserIDSP.edit()
                                          UserIDSPEditer.putString("strUserId", jobjt.getString("FK_OdMonUsers"))
                                          UserIDSPEditer.commit()
                                      }

                                      val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
                                      val loginEditer = loginSP.edit()
                                      loginEditer.putString("loginsession", "OTP")
                                      loginEditer.commit()

                                      val FK_OdMonUsersAdminSP = applicationContext.getSharedPreferences(Config.SHARED_PREF20,0)
                                      val FK_OdMonUsersAdminEditer = FK_OdMonUsersAdminSP.edit()
                                      FK_OdMonUsersAdminEditer.putString("FK_OdMonUsersAdmin", jobjt.getString("FK_OdMonUsers"))
                                      FK_OdMonUsersAdminEditer.commit()

                                      val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1,0)
                                      val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
                                      FK_OdMonUsersEditer.putString("FK_OdMonUsers", jobjt.getString("FK_OdMonUsers"))
                                      FK_OdMonUsersEditer.commit()


                                      val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2,0)
                                      val FK_CustomerEditer = FK_CustomerSP.edit()
                                      FK_CustomerEditer.putString("FK_Customer", jobjt.getString("FK_Customer"))
                                      FK_CustomerEditer.commit()


                                      val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3,0)
                                      val TokenEditer = TokenSP.edit()
                                      TokenEditer.putString("Token", jobjt.getString("Token"))
                                      TokenEditer.commit()

                                      val CustNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4,0)
                                      val CustnameEditer = CustNameSP.edit()
                                      CustnameEditer.putString("CustomerName", jobjt.getString("CustomerName"))
                                      CustnameEditer.commit()

                                      val CustID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5,0)
                                      val CustID_AreaEditer = CustID_AreaSP.edit()
                                      CustID_AreaEditer.putString("ID_Area", jobjt.getString("ID_Area"))
                                      CustID_AreaEditer.commit()

                                      val CustAreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6,0)
                                      val CustAreaEditer = CustAreaSP.edit()
                                      CustAreaEditer.putString("AreaName", jobjt.getString("AreaName"))
                                      CustAreaEditer.commit()


                                      val CustTypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7,0)
                                      val CustTypeCodeEditer = CustTypeCodeSP.edit()
                                      CustTypeCodeEditer.putString("TypeCode", jobjt.getString("TypeCode"))
                                      CustTypeCodeEditer.commit()


                                      val CustTypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8,0)
                                      val CustTypeNameEditer = CustTypeNameSP.edit()
                                      CustTypeNameEditer.putString("TypeName", jobjt.getString("TypeName"))
                                      CustTypeNameEditer.commit()


                                      val CustSubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9,0)
                                      val CustSubModuleEditer = CustSubModuleSP.edit()
                                      CustSubModuleEditer.putString("SubModule", jobjt.getString("SubModule"))
                                      CustSubModuleEditer.commit()


                                      val CustBranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10,0)
                                      val CustBranchEditer = CustBranchSP.edit()
                                      CustBranchEditer.putString("Branch", jobjt.getString("Branch"))
                                      CustBranchEditer.commit()

                                      val CustDesignationSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11,0)
                                      val CustDesignationEditer = CustDesignationSP.edit()
                                      CustDesignationEditer.putString("Designation", jobjt.getString("Designation"))
                                      CustDesignationEditer.commit()

                                      val CustCusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF12,0)
                                      val CustCusImageEditer = CustCusImageSP.edit()
                                      CustCusImageEditer.putString("CusImage", jobjt.getString("CusImage"))
                                      CustCusImageEditer.commit()

                                      val UserTypeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF16,0)
                                      val UserTypeEditer = UserTypeSP.edit()
                                      UserTypeEditer.putString("UserType", jobjt.getString("UserType"))
                                      UserTypeEditer.commit()

                                      val BranchCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF17,0)
                                      val BranchCodeEditer = BranchCodeSP.edit()
                                      BranchCodeEditer.putString("BranchCode", jobjt.getString("BranchCode"))
                                      BranchCodeEditer.commit()

                                      intent = Intent(applicationContext, SetMpinActivity::class.java)
                                      startActivity(intent)
                                      finish()*/
                                } else if (jObject.getString("StatusCode") == "1") {
                                    /*    progressDialog!!.dismiss()

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddlocationSurety, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(Intent(this@AddlocationSurety, LoginActivity::class.java))

                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)*/
                                } else {

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LocationDetailsSurety, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jObject.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            finish()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                    /*  progressDialog!!.dismiss()

                                      val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@AddlocationSurety, R.style.MyDialogTheme)
                                      dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                          .setCancelable(false)
                                          .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                  dialog, id -> dialog.dismiss()
                                          })
                                      val alert = dialogBuilder.create()
                                      alert.show()
                                      val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                      pbutton.setTextColor(Color.RED)*/
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                        " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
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

    private fun ByteArrayToBitmap(byteArray: ByteArray):Bitmap {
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

    override fun onClick(v: View) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imDelete->{

                showDeleteDialog()

            }
        }

    }

    private fun showDeleteDialog() {
        CustomDialogUtil.showRoundedDialog(
            context = this,
            title = "Delete File?",
            message = "Are you sure, Do you want to delete this file?",
            imageResId = R.drawable.icon_warning,
            onOkClick = {
                // OK clicked
                deleteFile()
            },
            onCancelClick = {
                // Cancel clicked
            }
        )
    }

    private fun deleteFile() {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {


                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)


                progressDialog = ProgressDialog(this@LocationDetailsSurety, R.style.Progress)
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

//                        {"FK_OdMonUsers":"2","Token":"92F13494-8B88-435C-91B4-EC4671258E9D","Reqmode":"3","FK_customer":"5155","BankKey":"d.22333",
//                            "CommonAPIURL":"","CommonAPI":"false","ID_SecDocument":"1"}
//                        {
//                            "OdMonLocationDelete": {
//                            "ResponseCode": "0",
//                            "ResponseMessage": "Successfully Removed"
//                        },
//                            "StatusCode": 0,
//                            "EXMessage": null
//                        }

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", ReqModeDeletion)
                        requestObject1.put("FK_customer", Custid)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ID_SecDocument", "0")


                        Log.e(TAG,"222220001  Delete "+requestObject1)
                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()

                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.ApiLocationDelete("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                Log.e(TAG,"222220002  Response  "+response.body())
                                progressDialog!!.dismiss()
                                val jObject1 = JSONObject(response.body())
                                val jobjt1 = jObject1.getJSONObject("OdMonLocationDelete")
                                if (jObject1.getString("StatusCode") == "0"){
                                    progressDialog!!.dismiss()

                                    imDelete!!.visibility = View.GONE
                                    imLandmark.setImageResource(0)
                                    //  Toast.makeText(applicationContext,"Deleted "+jobjt1.getString("ResponseMessage"),Toast.LENGTH_SHORT).show()

                                    CustomDialogUtil.showSuccessDialog(
                                        context = this@LocationDetailsSurety,
                                        message = ""+jobjt1.getString("ResponseMessage"),
                                        imageResId = R.drawable.icon_warning,
                                        onOkClick = {
                                            // OK clicked
                                            onBackPressed()
                                        },

                                        )

                                }

                                else if(jObject1.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LocationDetailsSurety, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                          //  dologoutchanges()
                                            startActivity(Intent(this@LocationDetailsSurety, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LocationDetailsSurety,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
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
                                Log.e(TAG,"11000003   "+e.message)
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LocationDetailsSurety, R.style.MyDialogTheme)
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
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Log.e(TAG,"11000001   "+t.message)
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
                    Log.e(TAG,"11000002   "+e.message)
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

}