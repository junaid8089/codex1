package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.bumptech.glide.Glide
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_addremark.*
import kotlinx.android.synthetic.main.activity_landmark_image.*
import kotlinx.android.synthetic.main.activity_landmark_image.imHome
import kotlinx.android.synthetic.main.activity_landmark_image.imback
import kotlinx.android.synthetic.main.activity_landmark_image.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_landmark_image.tv_Email
import kotlinx.android.synthetic.main.activity_landmark_image.tv_Post
import kotlinx.android.synthetic.main.activity_landmark_image.tv_address
import kotlinx.android.synthetic.main.activity_landmark_image.tv_mob_no
import kotlinx.android.synthetic.main.activity_landmark_image.tv_name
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
import javax.net.ssl.*

class LandmarkImageActivity : AppCompatActivity(), View.OnClickListener {

    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    lateinit var personalJobjArrayList : JSONArray

     var submodule: String? = null
     var fkaccount: String? = null
     var strImage: String? = null
     var cusname: String? = null
     var accountno: String? = null
     var ReqTypeMode: String? = null
    var from: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
/*        setContentView(R.layout.activity_landmark_image)
        setImage(intent.getStringExtra("ReqMode"),intent.getStringExtra("ID_Customer"))*/
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_landmark_image)

        if (getIntent().hasExtra("froms")) {
            from = intent.getStringExtra("froms")
        }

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
        /*    if(cusname.isNullOrBlank()){
                tvcustname.text = ""
            }
            else{
                tvcustname.text = cusname
            }*/
        }
      /*  if (getIntent().hasExtra("Custname")) {
            cusname = intent.getStringExtra("Custname")
            tvcustname.text = cusname
        }*/
        if (getIntent().hasExtra("AccountNo")) {
            accountno = intent.getStringExtra("AccountNo")
           /* if(cusname.isNullOrBlank()){
                tvaccno.text = "Loan Account: "+""
            }
            else{
                tvaccno.text = "Loan Account: "+accountno
            }*/

        }

        Log.i("TAG", "LADET  " + submodule + "\n" + fkaccount + "  " + cusname+"\n"+accountno)



        if (intent.getStringExtra("ReqMode").equals("1")){
            landmark_header.text = "LANDMARK ONE"
        }
        else{
            landmark_header.text = "LANDMARK TWO"
        }
        setImage(intent.getStringExtra("ReqMode")!!, intent.getStringExtra("ID_Customer")!!)
        setRegViews()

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
                            token1= TokenSP.getString("Token", null)!!
                            val sharedPref: SharedPreferences =  getSharedPreferences(Config.SHARED_PREF1, 0)
                            requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                            requestObject1.put("Token", TokenSP.getString("Token", null))
                            requestObject1.put("Reqmode", ReqMode)
                            requestObject1.put("FK_customer", fkId)
                            requestObject1.put("BankKey",  commonCode)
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
                            @SuppressLint("SuspiciousIndentation", "MissingInflatedId")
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

                                            val builder = AlertDialog.Builder(this@LandmarkImageActivity)
                                            val inflater1 = this@LandmarkImageActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                                            val layout = inflater1.inflate(R.layout.location_notfound, null)
                                            val btn_Yes  = layout.findViewById<Button>(R.id.btn_Yes)
                                            val txtv_landmrkerr  = layout.findViewById<TextView>(R.id.txtv_landmrkerr)
                                            txtv_landmrkerr.text = "Location Is Not Mapped Against This Customer Do You Want To Map It?"
                                            val btn_No  = layout.findViewById<Button>(R.id.btn_No)
                                            builder.setView(layout)
                                            val alertDialog = builder.create()
                                            btn_Yes.setOnClickListener(object : View.OnClickListener{
                                                override fun onClick(v: View?) {
                                                    alertDialog.dismiss()
                                                    var from ="1"
                                                    try {

                                                        intent = Intent(applicationContext, SitevisitRemarkActivity::class.java)
                                                        intent.putExtra("froms","land")
                                                        intent.putExtra("SubModule",submodule)
                                                        intent.putExtra("FK_Account",fkaccount )
                                                        intent.putExtra("AccountNo",accountno )
                                                        intent.putExtra("Custname",cusname)
                                                        intent.putExtra("ReqTypeMode", ReqTypeMode)



                                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                        startActivity(intent)
                                                        finish()



//                                (context as Activity).finish()
//
                                                    } catch (e: JSONException) {
                                                        e.printStackTrace()
                                                        Log.e("TAG","JSONException   "+e.toString())
                                                    }
                                                   /* jsonObject = jsonArray.getJSONObject(position)
                                                    val i = Intent(this, SitevisitRemarkActivity::class.java)
                                                    i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                                                    i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountCode") )
                                                    // i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                                                    i.putExtra("AccountNo",jsonObject!!.getString("AccountNumber"))
                                                    i.putExtra("Custname",jsonObject!!.getString("CustomerName"))
                                                    i.putExtra("ReqTypeMode", "1")
                                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                    this.startActivity(i)*/
                                                    /*  val i = Intent(this, LocationDetailsSurety::class.java)
                                                       this@LandmarkImageActivity.startActivity(i)*/
                                                }})
                                            btn_No.setOnClickListener(object : View.OnClickListener{
                                                override fun onClick(v: View?) {
                                                    alertDialog.dismiss()


                                                    /*  var from ="2"
                                                        val i = Intent(context, LocationDetailsSurety::class.java)
                                                        i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId"))
                                                        context.startActivity(i)*/

                                                }})

                                            alertDialog.show()
/*
                                        val dialogBuilder = android.app.AlertDialog.Builder(this@LandmarkImageActivity, R.style.MyDialogTheme)
                                            dialogBuilder.setMessage("No Data Found.")
                                                .setCancelable(false)
                                                .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                        dialog, id -> dialog.dismiss()
                                                    finish()
                                                })
                                            val alert = dialogBuilder.create()
                                            alert.show()
                                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                            pbutton.setTextColor(Color.RED)*/
                                        }


                                    }

                                   else if(jObject.getString("StatusCode") == "1") {
                                        progressDialog!!.dismiss()
                                        val builder = AlertDialog.Builder(this@LandmarkImageActivity)
                                        val inflater1 = this@LandmarkImageActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                                        val layout = inflater1.inflate(R.layout.location_notfound, null)
                                        val btn_Yes  = layout.findViewById<Button>(R.id.btn_Yes)
                                        val txtv_landmrkerr  = layout.findViewById<TextView>(R.id.txtv_landmrkerr)
                                        txtv_landmrkerr.text = "Location Is Not Mapped Against This Customer Do You Want To Map It?"
                                        val btn_No  = layout.findViewById<Button>(R.id.btn_No)
                                        builder.setView(layout)
                                        val alertDialog = builder.create()
                                        btn_Yes.setOnClickListener(object : View.OnClickListener{
                                            override fun onClick(v: View?) {
                                                alertDialog.dismiss()
                                                var from ="1"
                                                try {
                                                    intent = Intent(applicationContext, SitevisitRemarkActivity::class.java)
                                                    intent.putExtra("froms","land")
                                                    intent.putExtra("SubModule",submodule)
                                                    intent.putExtra("FK_Account",fkaccount )
                                                    intent.putExtra("AccountNo",accountno )
                                                    intent.putExtra("Custname",cusname)
                                                    intent.putExtra("ReqTypeMode", ReqTypeMode)


                                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                    startActivity(intent)
                                                    finish()





//                                (context as Activity).finish()
//
                                                } catch (e: JSONException) {
                                                    e.printStackTrace()
                                                    Log.e("TAG","JSONException   "+e.toString())
                                                }
                                            }})
                                        btn_No.setOnClickListener(object : View.OnClickListener{
                                            override fun onClick(v: View?) {
                                                alertDialog.dismiss()
                                                /*  var from ="2"
                                                    val i = Intent(context, LocationDetailsSurety::class.java)
                                                    i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId"))
                                                    context.startActivity(i)*/

                                            }})

                                        alertDialog.show()
                                       /* val dialogBuilder = android.app.AlertDialog.Builder(this@LandmarkImageActivity, R.style.MyDialogTheme)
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
                                        pbutton.setTextColor(Color.RED)*/
                                    }
                                    else {
                                        val builder = AlertDialog.Builder(this@LandmarkImageActivity)
                                        val inflater1 = this@LandmarkImageActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                                        val layout = inflater1.inflate(R.layout.location_notfound, null)
                                        val btn_Yes  = layout.findViewById<Button>(R.id.btn_Yes)
                                        val txtv_landmrkerr  = layout.findViewById<TextView>(R.id.txtv_landmrkerr)
                                        txtv_landmrkerr.text = "Location Is Not Mapped Against This Customer Do You Want To Map It?"
                                        val btn_No  = layout.findViewById<Button>(R.id.btn_No)
                                        builder.setView(layout)
                                        val alertDialog = builder.create()
                                        btn_Yes.setOnClickListener(object : View.OnClickListener{
                                            override fun onClick(v: View?) {
                                                alertDialog.dismiss()
                                                var from ="1"
                                                try {

                                                    intent = Intent(applicationContext, SitevisitRemarkActivity::class.java)
                                                    intent.putExtra("froms","land")
                                                    intent.putExtra("SubModule",submodule)
                                                    intent.putExtra("FK_Account",fkaccount )
                                                    intent.putExtra("AccountNo",accountno )
                                                    intent.putExtra("Custname",cusname)
                                                    intent.putExtra("ReqTypeMode", ReqTypeMode)

                                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                    startActivity(intent)
                                                    finish()
//                                (context as Activity).finish()
//
                                                } catch (e: JSONException) {
                                                    e.printStackTrace()
                                                    Log.e("TAG","JSONException   "+e.toString())
                                                }
                                            }})
                                        btn_No.setOnClickListener(object : View.OnClickListener{
                                            override fun onClick(v: View?) {
                                                alertDialog.dismiss()
                                                /*  var from ="2"
                                                    val i = Intent(context, LocationDetailsSurety::class.java)
                                                    i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId"))
                                                    context.startActivity(i)*/

                                            }})

                                        alertDialog.show()
                                     /*   val dialogBuilder = android.app.AlertDialog.Builder(this@LandmarkImageActivity, R.style.MyDialogTheme)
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
        }
    }
}
