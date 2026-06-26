package com.perfect.scoreconnect.Fragment

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.fragment.app.Fragment
import com.perfect.scoreconnect.Helper.ThemeManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Activity.LoginActivity
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.Adapter.UserListViewAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.UserList
import com.perfect.scoreconnect.Model.UserDetailsListItem
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.fragment_higher_auth.*
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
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
import javax.net.ssl.*

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HigherAuthFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HigherAuthFragment : Fragment() {

    val TAG : String = "HigherAuthFragment"
    private var isDark = false
    private var progressDialog: ProgressDialog? = null
    lateinit var dbHelper : DBHandler
    var jsArray = JSONArray()
    private var array_sort1 = java.util.ArrayList<UserDetailsListItem>()
    var Useradapter: UserListViewAdapter?=null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_higher_auth, container, false)
        isDark = ThemeManager.isDarkMode(requireContext())
        // Apply fragment root background
        rootView.findViewById<RelativeLayout>(R.id.rlFragRoot)?.setBackgroundColor(
            if (isDark) Color.parseColor("#0D1B2E") else Color.parseColor("#F5F7FA")
        )
        getHoghetAuthList()
        return rootView
    }

   /*  private fun getHoghetAuthList() {

         when(ConnectivityUtils.isConnected(context!!)) {
             true -> {
                 try {
                     progressDialog = ProgressDialog(context!!, R.style.Progress)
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
                     try {
                         val TokenSP     = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                         val sharedPref  =  context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                         val BranchCodesp: SharedPreferences = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                         requestObject1.put("Reqmode", "14")
                         requestObject1.put("Token", TokenSP.getString("Token", null))
                         requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))
                         requestObject1.put("BankKey",  resources.getString(R.string.BankKey))
                     }catch (e:java.lang.Exception){
                         e.printStackTrace()
                     }
                     val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                     val call  = apiService.getHigerAutList(body)
                     call.enqueue(object :retrofit2.Callback<String>{
                         override fun onResponse(call: Call<String>?, response: Response<String>?) {
                             try {
                                 progressDialog!!.dismiss()
                                 val jObject = JSONObject(response!!.body())
                                 val jobj = jObject.getJSONObject("UserDetailsInfo")
                                 if (jObject.getString("StatusCode") == "0") {
                                   *//*  val  jArray = jobj.getJSONArray("UserDetailsList")
                                     if (jobj.getString("UserDetailsList") == "null") {
                                     } else {
                                         val jarray = jobj.getJSONArray("UserDetailsList")
                                         array_sort1 = java.util.ArrayList<UserDetailsListItem>()
                                         for (k in 0 until jarray.length()) {
                                             val jsonObject = jarray.getJSONObject(k)
                                             array_sort1.add(
                                                 UserDetailsListItem(
                                                     jsonObject.getString("User_ID"),
                                                     jsonObject.getString("UserName")
                                                 )
                                             )
                                         }*//*
                                     val  jArray = jobj.getJSONArray("UserDetailsList")
                                     if (jobj.getString("UserDetailsList") == "null") {
                                     } else {
                                         val jarray = jobj.getJSONArray("UserDetailsList")
                                         array_sort1 = java.util.ArrayList<UserDetailsListItem>()
                                         for (k in 0 until jarray.length()) {
                                             val jsonObject = jarray.getJSONObject(k)
                                             array_sort1.add(
                                                 UserDetailsListItem(
                                                     jsonObject.getString("User_ID"),
                                                     jsonObject.getString("UserName")
                                                 )
                                             )
                                         }
                                         rv_recycler_view.layoutManager =  LinearLayoutManager(context!!, LinearLayout.VERTICAL, false)
                                         Useradapter  = UserListViewAdapter(context!!,jArray,
                                             UserList { ListData ->
                                                 val jsonData = JSONObject()
                                                 val userListData = context!!.getSharedPreferences(Config.SHARED_PREF21, 0)
                                                 if(ListData.size==0){
                                                     userListData.edit().clear().apply()
                                                 }else {
                                                     var mStringArray =
                                                         arrayOfNulls<String>(ListData!!.size)
                                                     mStringArray = ListData.toArray(mStringArray)
                                                     for (i in 0 until mStringArray.size) {
                                                         jsonData.put("User_ID", mStringArray[i])
                                                     }
                                                     jsArray.put(jsonData)
                                                     userListData.edit()
                                                         .putString("jsData", jsArray.toString())
                                                         .apply()
                                                 }

                                             })
                                         *//*rv_recycler_view.layoutManager =  LinearLayoutManager(context!!, LinearLayout.VERTICAL, false)
                                         Useradapter  = UserListViewAdapter(context!!,array_sort1,object:
                                             UserList {
                                             override fun setUserList(ListData: ArrayList<String>?) {
                                                 var mStringArray = arrayOfNulls<String>(ListData!!.size)
                                                 mStringArray = ListData.toArray(mStringArray)
                                                 for(i in  0 until mStringArray.size) {
                                                     val jsonData = JSONObject()
                                                     jsonData.put("User_ID",mStringArray[i])
                                                     jsArray.put(jsonData)
                                                     val UserListData = context!!.getSharedPreferences(Config.SHARED_PREF21,0)
                                                     val UserListEditer = UserListData.edit()
                                                     UserListEditer.putString("jsData", jsArray.toString())
                                                     UserListEditer.apply()

                                                 }
                                                 //jsonObject1.put("List",jsArray)

                                             }

                                         })*//*
                                         rv_recycler_view.adapter = Useradapter

                                     }


                                 }else if(jObject.getString("StatusCode") == "1") {
                                     progressDialog!!.dismiss()
                                     val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                     dialogBuilder.setMessage("Token Mismatch.")
                                         .setCancelable(false)
                                         .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                 dialog, id -> dialog.dismiss()
                                             dologoutchanges()
                                             startActivity(Intent(context!!, LoginActivity::class.java))
                                         })
                                     val alert = dialogBuilder.create()
                                     alert.show()
                                     val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                     pbutton.setTextColor(Color.RED)
                                 }
                                 else {
                                     progressDialog!!.dismiss()
                                     val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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

                             }catch (e:java.lang.Exception){
                                 progressDialog!!.dismiss()
                                 e.printStackTrace()
                             }

                         }
                         override fun onFailure(call: Call<String>?, t: Throwable?) {
                             progressDialog!!.dismiss()
                         }

                     });

                 } catch (e: Exception) {
                     progressDialog!!.dismiss()
                     e.printStackTrace()
                 }
             }
             false -> {
                 val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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

     }*/


    private fun getHoghetAuthList() {

        when(ConnectivityUtils.isConnected(context!!)) {
            true -> {
                try {
                    val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                        .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    progressDialog = ProgressDialog(context!!, R.style.Progress)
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
                        val TokenSP     = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref  =  context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val BranchCodesp: SharedPreferences = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("Reqmode", "14")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1  297   "+requestObject1)
                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getHigerAutList("perfect_url",token1,body)
                    call.enqueue(object :retrofit2.Callback<String>{
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG,"response  297   "+response!!.body())
                                val jObject = JSONObject(response!!.body())
                                val jobj = jObject.getJSONObject("UserDetailsInfo")
                                if (jObject.getString("StatusCode") == "0") {
                                    val  jArray = jobj.getJSONArray("UserDetailsList")
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    } else {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        array_sort1 = java.util.ArrayList<UserDetailsListItem>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)
                                            array_sort1.add(
                                                UserDetailsListItem(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                        }

                                        rv_recycler_view.layoutManager =  LinearLayoutManager(context!!, LinearLayout.VERTICAL, false)
                                        Useradapter  = UserListViewAdapter(context!!,jArray,
                                                UserList { ListData ->

                                                    val userListData = context!!.getSharedPreferences(Config.SHARED_PREF22, 0)
                                                    if (ListData.size == 0) {
                                                        userListData.edit().clear().apply()
                                                    } else {
                                                        var mStringArray =
                                                                arrayOfNulls<String>(ListData!!.size)
                                                        mStringArray = ListData.toArray(mStringArray)

                                                        jsArray = JSONArray();
                                                        for (i in 0 until mStringArray.size) {

                                                            val jsonData = JSONObject()
                                                            jsonData.put("User_ID", mStringArray[i])
                                                            jsArray.put(jsonData)
                                                        }

                                                        userListData.edit()
                                                                .putString("jsData", jsArray.toString())
                                                                .apply()
                                                        val jsData = userListData.getString("jsData", null)

                                                        Log.e("ListData", "ListData   348    " + jsData);
                                                    }

                                                }, isDark)
                                        rv_recycler_view.adapter = Useradapter

                                    }


                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(context!!, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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

                            }catch (e:java.lang.Exception){
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }

                        }
                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                        }

                    });

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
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


        val loginSP = context!!.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = context!!.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = context!!.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = context!!.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = context!!.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = context!!.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = context!!.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = context!!.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = context!!.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = context!!.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = context!!.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = context!!.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = context!!.getSharedPreferences(Config.SHARED_PREF,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = context!!.getSharedPreferences(Config.SHARED_PREF13,0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = context!!.getSharedPreferences(Config.SHARED_PREF14,0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = context!!.getSharedPreferences(Config.SHARED_PREF15,0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(context!!)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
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
            context!!.assets.open(Config.CERT_NAME)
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