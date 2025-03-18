package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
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

class SplashActivity : AppCompatActivity() {
	private var progressDialog: ProgressDialog? = null
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
		setContentView(R.layout.activity_splash)
	/*	val TokenSP1 = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)VC,
		val TokenEditer1 = TokenSP1.edit()
		val sess2 =""
		TokenEditer1.putString("loginsession", sess2)
		TokenEditer1.commit()
*/

		handleIntent(intent)

		val Loginpref = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
		var sessi = Loginpref.getString("loginsession", "")
		System.out.println("Loginsession"+sessi)
		if (Loginpref.getString("loginsession", "").equals("")||Loginpref.getString("loginsession", "").equals("No")) {
			val ID_CommonApp =
				applicationContext.getSharedPreferences(Config.SHARED_PREF28, 0)
			var chkstatus = ID_CommonApp.getString("appcheck", "")

			if (chkstatus.equals("")) {
				getcommonappheck()

			}

		}
        else {
                  getThread()
		}

	}

	override fun onNewIntent(intent: Intent?) {
		super.onNewIntent(intent)
		intent?.let { handleIntent(it) } // Handle the new intent if activity was already open
	}

	private fun handleIntent(intent: Intent) {
		val screenValue = intent.getStringExtra("screen")
		Log.e(TAG, "001122   Screen value: $screenValue")

		if (!screenValue.isNullOrEmpty()) {
			//navigateToScreen(screenValue)
		}
	}
	companion object {
		private val TAG = "SplashActivity"
	}

	@SuppressLint("LongLogTag")
	private fun getcommonappheck() {
		try {

			when(ConnectivityUtils.isConnected(this)) {
				true -> {
					progressDialog = ProgressDialog(this@SplashActivity, R.style.Progress)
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
						try {

							requestObject1.put("BankKey",  "")
							Log.e(TAG,"Config.BASE_URL  251  "+Config.BASE_URL)
							Log.e(TAG,"requestObject1   252 "+requestObject1)

						} catch (e: Exception) {
							progressDialog!!.dismiss()
							e.printStackTrace()
							val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
								" Some technical issues.", Snackbar.LENGTH_SHORT
							)
							mySnackbar.show()
						}

						val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
						Log.e(TAG,"BODY_COMMONAPP 264    "+body.toString())
						val call = apiService.getCommomappchecking(body)
						call.enqueue(object: retrofit2.Callback<String> {
							override fun onResponse(call: retrofit2.Call<String>, response:
							Response<String>
							) {

								Log.e(TAG,"RESPONSE COMMONAPP     "+response.body())
								try {
									progressDialog!!.dismiss()
									val jObject = JSONObject(response.body())
									if (jObject.getString("StatusCode") == "0") {

										val status =jObject.getString("CommonApp")
										val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF29,0)
										val TokenEditer = TokenSP.edit()
										TokenEditer.putString("appcheckstatus", status)
										TokenEditer.commit()

										val commonappstatus = applicationContext.getSharedPreferences(Config.SHARED_PREF29, 0)

										var status2=commonappstatus.getString("appcheckstatus", null)
										//var status2="false"
										if(status2.equals("true")) {
											Log.i("APPSTATUS", status2!!)
											val i = Intent(this@SplashActivity, CommonCodeActivity::class.java)
											startActivity(i)
											finish()
										}
										if(status2.equals("false")) {
											val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF30,0)
											val TokenEditer = TokenSP.edit()
											TokenEditer.putString("commonappcode", getString(R.string.BankKey))
											TokenEditer.commit()


											val commonapiurlSP = applicationContext.getSharedPreferences(Config.SHARED_PREF33,0)
											val commonapiurlSPEditer = commonapiurlSP.edit()
											commonapiurlSPEditer.putString("CommonAPIURL", "")
											commonapiurlSPEditer.commit()


											val commonapiSP = applicationContext.getSharedPreferences(Config.SHARED_PREF32,0)
											val commonapiSPEditer = commonapiSP.edit()
											commonapiSPEditer.putString("CommonAPI", "false")
											commonapiSPEditer.commit()

											val i = Intent(this@SplashActivity, LoginActivity::class.java)
											startActivity(i)
											finish()
										}

									}
									else if (jObject.getString("StatusCode") == "1") {
										//val jobjt = jObject.getJSONObject("EXMessage")
										val dialogBuilder = android.app.AlertDialog.Builder(this@SplashActivity, R.style.MyDialogTheme)
										dialogBuilder.setMessage(jObject.getString("EXMessage"))
											.setCancelable(false)
											.setPositiveButton("OK", DialogInterface.OnClickListener {
													dialog, id -> dialog.dismiss()
												val i = Intent(this@SplashActivity, LoginActivity::class.java)
												startActivity(i)
												finish()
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



	private fun appcodepopup() {
			val dialog = Dialog(this)
			dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
			dialog.setContentView(R.layout.popup_commonappcode)
			dialog.setCanceledOnTouchOutside(false);
			dialog.setCancelable(false);


			val etxt_appcode: EditText = dialog.findViewById<EditText>(R.id.etxt_appcode)
			val btn_submit: Button = dialog.findViewById<Button>(R.id.btn_submit)

			//Glide.with(this).load(R.drawable.otpgif).into(idImgV1)
			btn_submit.setOnClickListener {
				if(!etxt_appcode!!.text.toString().equals("")){
					var appcode = etxt_appcode!!.text.toString()

					dialog.dismiss()
					getappCode(appcode)

				}else {
					Toast.makeText(applicationContext,"Enter Valid Code", Toast.LENGTH_LONG).show()
				}
			}

			dialog.show()



	}

	private fun getappCode(appcode: String) {

		try {

			when(ConnectivityUtils.isConnected(this)) {
				true -> {
					progressDialog = ProgressDialog(this@SplashActivity, R.style.Progress)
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
						try {

							requestObject1.put("BankKey",  "")
							requestObject1.put("CommonCode",  appcode)
							Log.e(TAG,"requestObject1  commonappcode "+requestObject1)
							Log.e(TAG,"requestObject1  commonappcode "+Config.BASE_URL)

						} catch (e: Exception) {
							progressDialog!!.dismiss()
							e.printStackTrace()
							val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
								" Some technical issues.", Snackbar.LENGTH_SHORT
							)
							mySnackbar.show()
						}

						val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
						Log.e(TAG,"BODY_COMMONAPPCODE    "+body.toString())
						val call = apiService.getCommoncode("perfect_url","",body)
						call.enqueue(object: retrofit2.Callback<String> {
							override fun onResponse(call: retrofit2.Call<String>, response:
							Response<String>
							) {

								Log.e(TAG,"RESPONSE COMMONAPP    "+response.body())
								try {
									progressDialog!!.dismiss()
									val jObject = JSONObject(response.body())
									if (jObject.getString("StatusCode") == "0") {


										val commoncode =jObject.getString("CommonCode")
										val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF30,0)
										val TokenEditer = TokenSP.edit()
										TokenEditer.putString("commonappcode", commoncode)
										TokenEditer.commit()



										val TokenSP1 = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)
										val TokenEditer1 = TokenSP1.edit()
										val sess2 =""
										TokenEditer1.putString("loginsession", sess2)
										TokenEditer1.commit()

										val Loginpref = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
										if (Loginpref.getString("loginsession", "")== "") {
											getThread()
										}

									}
									else if (jObject.getString("StatusCode") == "1") {

										//val jobjt = jObject.getJSONObject("EXMessage")
										val dialogBuilder = android.app.AlertDialog.Builder(this@SplashActivity, R.style.MyDialogTheme)
										dialogBuilder.setMessage(jObject.getString("EXMessage"))
											.setCancelable(false)
											.setPositiveButton("OK", DialogInterface.OnClickListener {
													dialog, id ->
												dialog.dismiss()
												appcodepopup()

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

	private fun getThread() {
		val background = object : Thread() {
			override fun run() {
				try {
					Thread.sleep((2 * 1000).toLong())

//					val i = Intent(this@SplashActivity, LoginActivity::class.java)
//					startActivity(i)
//					finish()


					val i = Intent(this@SplashActivity, SplashRedirectionActivity::class.java)
					startActivity(i)
					finish()

					val Loginpref = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
				//	var sess = Loginpref.getString("loginsession", "")
					var sess = Loginpref.getString("loginsession", "")
					System.out.println("Loginsession"+sess)
					if (Loginpref.getString("loginsession", "").equals("")) {
						val i = Intent(this@SplashActivity, LoginActivity::class.java)
						startActivity(i)
						finish()
					} else if (Loginpref.getString(
							"loginsession",
							null
						) != null && !Loginpref.getString(
							"loginsession",
							null
						)!!.isEmpty() && Loginpref.getString("loginsession", null) == "Yes"
					) {
						val i = Intent(this@SplashActivity, MpinActivity::class.java)
						startActivity(i)
						finish()
					} else if (Loginpref.getString(
							"loginsession",
							null
						) != null && !Loginpref.getString(
							"loginsession",
							null
						)!!.isEmpty() && Loginpref.getString("loginsession", null) == "No"
					) {
						//getcommonappheck()
						val i = Intent(this@SplashActivity, LoginActivity::class.java)
						startActivity(i)
						finish()

					}
					else if (Loginpref.getString(
							"loginsession",
							null
						) != null && !Loginpref.getString(
							"loginsession",
							null
						)!!.isEmpty() && Loginpref.getString("loginsession", null) == "OTP"
					) {
						val i = Intent(this@SplashActivity, SetMpinActivity::class.java)
						startActivity(i)
						finish()
					}

				} catch (e: Exception) {
					e.printStackTrace()
				}
			}
		}
		background.start()

	}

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
}