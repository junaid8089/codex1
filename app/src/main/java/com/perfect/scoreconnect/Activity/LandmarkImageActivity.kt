package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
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
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.session.BaseActivity
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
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
import org.json.JSONArray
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

class LandmarkImageActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "LandmarkImageActivity";
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    lateinit var personalJobjArrayList : JSONArray
    var ReqModeDeletion: String? = ""
    var selectedID: String? = ""
    var Submode: String? = ""
    var ID_Customer: String? = ""
    private var imDelete: ImageView? = null

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
/*        setContentView(R.layout.activity_landmark_image)
        setImage(intent.getStringExtra("ReqMode"),intent.getStringExtra("ID_Customer"))*/
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_landmark_image)

        setRegViews()

        selectedID  = intent.getStringExtra("selectedID")
        Submode  = intent.getStringExtra("Submode")
        ID_Customer  = intent.getStringExtra("ID_Customer")



        if (intent.getStringExtra("selectedID").equals("0")){

            if (intent.getStringExtra("ReqMode").equals("1")){
                landmark_header.text = "LANDMARK ONE"
            }
            else{
                landmark_header.text = "LANDMARK TWO"
            }
            ReqModeDeletion = intent.getStringExtra("ReqMode")
            setImage(intent.getStringExtra("ReqMode")!!, intent.getStringExtra("ID_Customer")!!)

        }else if (intent.getStringExtra("Submode").equals("3")){
            ReqModeDeletion = intent.getStringExtra("Submode")
            landmark_header.text = "LANDMARK ONE"
            Showimageloc(intent.getStringExtra("Submode")!!, intent.getStringExtra("ID_Customer")!!,intent.getStringExtra("selectedID")!!)

        }else if(intent.getStringExtra("Submode").equals("4")){
            ReqModeDeletion = intent.getStringExtra("Submode")
            landmark_header.text = "LANDMARK TWO"
            Showimageloc(intent.getStringExtra("Submode")!!, intent.getStringExtra("ID_Customer")!!,intent.getStringExtra("selectedID")!!)
        }

        Log.e(TAG,"222220003   ID DOCS  :  "+selectedID+"  ReqMode  :  "+ReqModeDeletion+"  SubMode  :  "+Submode+"  ID_Customer  :  "+ID_Customer)
//        setImage(intent.getStringExtra("ReqMode")!!, intent.getStringExtra("ID_Customer")!!)


        personalJobjArrayList = JSONArray(intent.getStringExtra("personalJobjArrayList"))

        tv_name.text        = personalJobjArrayList.getJSONObject(0).getString("CusName")
        tv_address.text     = personalJobjArrayList.getJSONObject(0).getString("ParentName")
        tv_CusAddress1.text = personalJobjArrayList.getJSONObject(0).getString("CusAddress1")+", "+
                personalJobjArrayList.getJSONObject(0).getString("Place")
        tv_Post.text        = personalJobjArrayList.getJSONObject(0).getString("Post")+", "+
                personalJobjArrayList.getJSONObject(0).getString("District")
        if(!personalJobjArrayList.getJSONObject(0).getString("CusMobile").isEmpty()) {
            tv_mob_no.text = "Mobile No : " + personalJobjArrayList.getJSONObject(
                0
            ).getString("CusMobile")
        }
        if(!personalJobjArrayList.getJSONObject(0).getString("Email").isEmpty()) {
            tv_Email.text ="Email Id : "+personalJobjArrayList.getJSONObject(0).getString("Email")
        }
    }


    private fun setImage(ReqMode:String,fkId:String) {
        try {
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
            when(ConnectivityUtils.isConnected(this)) {
                true -> {
                    progressDialog = ProgressDialog(this@LandmarkImageActivity, R.style.Progress)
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

                        val apiService = retrofit.create(ApiInterface::class.java!!)
                        val requestObject1 = JSONObject()
                        var token1:String=""
                        try {

                            val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                            token1=TokenSP.getString("Token", null)!!
                            val sharedPref: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF1, 0)
                            requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                            requestObject1.put("Token", TokenSP.getString("Token", null))
                            requestObject1.put("Reqmode", ReqMode)
                            requestObject1.put("FK_customer", fkId)
                            requestObject1.put("BankKey", commonCode)
                            requestObject1.put("CommonAPIURL",CommonAPIURL)
                            requestObject1.put("CommonAPI", CommonAPI)

                            Log.e("tag","12441  "+ requestObject1.toString())

                        } catch (e: Exception) {
                            progressDialog!!.dismiss()
                            e.printStackTrace()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                        val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                        val call = apiService.getCustomerLocationImages("perfect_url",token1,body)
                        call.enqueue(object: retrofit2.Callback<String> {
                            override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                                try {
                                    progressDialog!!.dismiss()
                                    Log.e("LandMarkImage","response  12442 "+response.body())
                                    val jObject = JSONObject(response.body())

                                    Log.i("Response",response.body())
                                    val jobjt = jObject.getJSONObject("CustomerLocationImages")
                                    if (jObject.getString("StatusCode") == "0") {



                                        val CusImage=jobjt.getString("LocationLandMark")
                                        if (!CusImage!!.isEmpty()) {
                                            try {
                                                imDelete!!.visibility = View.VISIBLE
                                                val decodedString = Base64.decode(CusImage, Base64.DEFAULT)
                                                ByteArrayToBitmap(decodedString)
                                                val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                                val stream = ByteArrayOutputStream()
                                                decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                                Glide.with(this@LandmarkImageActivity) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark)
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }else{
                                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                            dialogBuilder.setMessage("No Data Found.")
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

                                   else if(jObject.getString("StatusCode") == "1") {
                                        progressDialog!!.dismiss()

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                    dialog, id -> dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(Intent(this@LandmarkImageActivity, SplashActivity::class.java))

                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                    else {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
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
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                    mySnackbar.show()
                }
            }
        }catch (e:java.lang.Exception)
        {
            e.printStackTrace()
        }


    }

    private fun Showimageloc(ReqMode:String,fkId:String,ID_SecDocument: String) {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                imDelete!!.visibility = View.GONE
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

//                val FK_Customer: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF2, 0)
//                val FK_CustomerSP = FK_Customer.getString("FK_Customer", null)


                progressDialog = ProgressDialog(this@LandmarkImageActivity, R.style.Progress)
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

                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", ReqMode)
                        requestObject1.put("FK_customer", fkId)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ID_SecDocument", ID_SecDocument)


                        Log.e("TAG","requestObject12.........:- "+requestObject1)
                    } catch (e: Exception) {

                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()

                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonPropertyLocationImages("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                Log.e("TAG","response  12262    "+response.body())
                                progressDialog!!.dismiss()
                                val jObject1 = JSONObject(response.body())
                                val jobjt1 = jObject1.getJSONObject("OdMonPropertyLocationImages")
                                if (jObject1.getString("StatusCode") == "0"){
                                    progressDialog!!.dismiss()

                                    val CusImage = jobjt1.getString("LocationLandMark")
                                    if (!CusImage!!.isEmpty()) {
                                        try {
                                            imDelete!!.visibility = View.VISIBLE
                                            val decodedString = Base64.decode(CusImage, Base64.DEFAULT)
                                            ByteArrayToBitmap(decodedString)
                                            val decodedByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                                            val stream = ByteArrayOutputStream()
                                            decodedByte.compress(Bitmap.CompressFormat.PNG,100, stream)
                                            Glide.with(this@LandmarkImageActivity) .load(stream.toByteArray()) .placeholder(R.drawable.person).error(R.drawable.person).into(imLandmark)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }else{
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("No Data Found.")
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

                                else if(jObject1.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@LandmarkImageActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            }catch (e: Exception) {
                                progressDialog!!.dismiss()

                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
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

    private fun setRegViews() {


        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        imDelete = findViewById(R.id.imDelete)
        imDelete!!.setOnClickListener(this@LandmarkImageActivity)
    }
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.imHome->{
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


                progressDialog = ProgressDialog(this@LandmarkImageActivity, R.style.Progress)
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
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ID_SecDocument", selectedID)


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
                                        context = this@LandmarkImageActivity,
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
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt1.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@LandmarkImageActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }

                                else{
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LandmarkImageActivity,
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
                                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LandmarkImageActivity, R.style.MyDialogTheme)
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
