package com.perfect.scoreconnect.Helper

import android.app.ActivityManager
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.util.Log
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.Task
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.MyFirebaseMessagingService
import kotlinx.android.synthetic.main.activity_landmark_image.imLandmark
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

object FireBaseConfig {

    var TAG = "FireBaseConfig"
    var deviceId = ""

    fun getToken(context: Context) {
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String?> ->
                Log.e(TAG,"002211001     :  "+ task.result!!)
                if (task.isSuccessful){
                    Log.e(TAG,"002211002     :  "+ task.result!!)
                    // val deviceId: String = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                    deviceId = DeviceHelper.getDeviceID(context)
                    Log.e(TAG,"002211003     :  uniqueId   "+ deviceId)
                    checkUserToken(context,task.result!!,deviceId)
                    Log.e(TAG,"002211004     :  uniqueId    "+ deviceId)


                    //   fetchFcmServerKey()

                    //    updateUserTokenDeviceID(context,task.result!!,deviceId)

                }
                else {
                    // Token retrieval failed
                    Log.e(TAG, "  002211005     :     Failed to get FCM token", task.exception)
                }

            }
        }
        catch(e : IOException)
        {
            Log.e(TAG, "  00221100     :    Exception occurred while getting FCM token", e)
        }

    }

    fun checkUserToken(context: Context, userToken: String, deviceId1: String) {

//        val fireBaseTokenSP = context.getSharedPreferences(Config.SHARED_PREF35, 0)
//        val fireBaseTokenEditer = fireBaseTokenSP.edit()
//        fireBaseTokenEditer.putString("fireBaseToken", "")
//        fireBaseTokenEditer.commit()
//
//        val deviceIDSP = context.getSharedPreferences(Config.SHARED_PREF36, 0)
//        val deviceIDEditer = deviceIDSP.edit()
//        deviceIDEditer.putString("deviceID", "")
//        deviceIDEditer.commit()

        try {
            val fireBaseTokenSP = context.getSharedPreferences(Config.SHARED_PREF35, 0)
            val fireBaseToken = fireBaseTokenSP.getString("fireBaseToken","")
            val deviceIDSP = context.getSharedPreferences(Config.SHARED_PREF36, 0)
            val deviceIDNew = deviceIDSP.getString("deviceID","")
            Log.e(TAG,"7811100  usertoken 1  "+userToken)
            Log.e(TAG,"7811100  deviceId   "+deviceId1)
            Log.e(TAG,"7811100  deviceIDNew   "+deviceIDNew)

            if (fireBaseToken.equals("") || deviceIDNew.equals("")){
                Log.e(TAG,"78111001  deviceIDNew   "+deviceIDNew)
                updateUserTokenDeviceID(context,userToken,deviceId)

            }
            else if (!fireBaseToken.equals(userToken) || !deviceIDNew.equals(deviceId1)){
                Log.e(TAG,"78111002  deviceIDNew   "+deviceIDNew)
                updateUserTokenDeviceID(context,userToken,deviceId1)
            }

            Log.e(TAG,"7811100  usertoken2   "+userToken)
        }catch (e : Exception){
            Log.e(TAG,"7811100  error   "+e)
        }

    }

    fun ServiceStart(context: Context) {
        val isMyServiceRunning = Config.isServiceRunning(context, MyFirebaseMessagingService::class.java)
        if (!isMyServiceRunning){
            context.startService(Intent(context, MyFirebaseMessagingService::class.java))
        }

    }

    private fun updateUserTokenDeviceID(context: Context, userToken: String, deviceId1: String) {


        try {

            val CommonAPIpref: SharedPreferences = context.applicationContext.getApplicationContext()
                .getSharedPreferences(Config.SHARED_PREF32, 0)
            val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
            val CommonAPIURLpref: SharedPreferences = context.applicationContext.getApplicationContext()
                .getSharedPreferences(Config.SHARED_PREF33, 0)
            val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
            val CommonCodepref: SharedPreferences = context.applicationContext.getApplicationContext()
                .getSharedPreferences(Config.SHARED_PREF30, 0)
            val commonCode = CommonCodepref.getString("commonappcode", null)
            when(ConnectivityUtils.isConnected(context)) {
                true -> {

                    try{
                        val client = OkHttpClient.Builder()
                            .sslSocketFactory(getSSLSocketFactory(context))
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
//
//                            {
//                                "Reqmode": "1",
//                                "FK_OdMonUsers": "2",
//                                "DeviceId": "anfdfgrfji2334455",
//                                "DeviceUserToken": "ashjhjasdhj-kjnfjkfnjkfnbnb",
//                                "Token": "090FB889-D15A-4ABB-8DA0-ACEABCBAF52E",
//                                "FK_customer": "85578",
//                                "BankKey": "d.22333",
//                                "CommonAPIURL": "",
//                                "CommonAPI": "false"
//                            }

                            val TokenSP = context.applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                            token1=TokenSP.getString("Token", null)!!
                            val sharedPref: SharedPreferences =  context.getSharedPreferences(Config.SHARED_PREF1, 0)

                            val FK_CustomerSP = context.getSharedPreferences(Config.SHARED_PREF2,0)
                            var FK_Customer=FK_CustomerSP.getString("FK_Customer", null)

                            requestObject1.put("Reqmode", "1")
                            requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                            requestObject1.put("DeviceId", deviceId1)
                            requestObject1.put("DeviceUserToken", userToken)
                            requestObject1.put("Token", TokenSP.getString("Token", null))
                            requestObject1.put("FK_customer", FK_Customer)
                            requestObject1.put("BankKey", commonCode)
                            requestObject1.put("CommonAPIURL",CommonAPIURL)
                            requestObject1.put("CommonAPI", CommonAPI)

                            Log.e(TAG,"1630000  "+ requestObject1.toString())

//                            val fireBaseTokenSP = context.getSharedPreferences(Config.SHARED_PREF35, 0)
//                            val fireBaseTokenEditer = fireBaseTokenSP.edit()
//                            fireBaseTokenEditer.putString("fireBaseToken", userToken)
//                            fireBaseTokenEditer.commit()
//
//                            val deviceIDSP = context.getSharedPreferences(Config.SHARED_PREF36, 0)
//                            val deviceIDEditer = deviceIDSP.edit()
//                            deviceIDEditer.putString("deviceID", deviceId1)
//                            deviceIDEditer.commit()

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                        val call = apiService.getOdMonDeviceRegister("perfect_url",token1,body)
                        call.enqueue(object: retrofit2.Callback<String> {
                            override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                                try {
                                    Log.e(TAG,"Response  2051001   "+response.body())
                                    val jObject = JSONObject(response.body())
                                    if (jObject.getString("StatusCode")=="0"){
                                        Log.e(TAG,"Response  2051002   "+response.body())

                                        val fireBaseTokenSP = context.getSharedPreferences(Config.SHARED_PREF35, 0)
                                        val fireBaseTokenEditer = fireBaseTokenSP.edit()
                                        fireBaseTokenEditer.putString("fireBaseToken", userToken)
                                        fireBaseTokenEditer.commit()

                                        val deviceIDSP = context.getSharedPreferences(Config.SHARED_PREF36, 0)
                                        val deviceIDEditer = deviceIDSP.edit()
                                        deviceIDEditer.putString("deviceID", deviceId1)
                                        deviceIDEditer.commit()

                                    }


                                } catch (e: Exception) {

                                    e.printStackTrace()
                                }
                            }
                            override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {

                            }
                        })

                    } catch (e: Exception) {

                    }
                }
                false -> {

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

    private fun getSSLSocketFactory(context: Context): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput =
            context.applicationContext.assets.open(Config.CERT_NAME)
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


}