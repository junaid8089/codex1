package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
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
	private val NOTIFICATION_PERMISSION_REQUEST_CODE = 2001
	private var progressDialog: ProgressDialog? = null
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
		setContentView(R.layout.activity_splash)
		// Apply saved color theme
		val theme = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
		findViewById<android.view.View>(R.id.rl_main)
			.setBackgroundColor(com.perfect.scoreconnect.Helper.ThemeManager.parseColor(theme.bgColor))
	/*	val TokenSP1 = applicationContext.getSharedPreferences(Config.SHARED_PREF,0)VC,
		val TokenEditer1 = TokenSP1.edit()
		val sess2 =""
		TokenEditer1.putString("loginsession", sess2)
		TokenEditer1.commit()
*/

		handleIntent(intent)

	//	checkAndRequestNotificationPermission(this)

//		gotoChecking()
		getMaintenanceMessage()

	}

	private fun getMaintenanceMessage() {

		val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
		val commonCode = CommonCodepref.getString("commonappcode", null)
		Log.d(TAG,"4545454  "+Config.BASE_URL)
		try {
			val client = OkHttpClient.Builder()
				.sslSocketFactory(getSSLSocketFactory())
				.hostnameVerifier(getHostnameVerifier())
				.build()
			val gson = GsonBuilder().setLenient().create()
			val retrofit: Retrofit = Retrofit.Builder()
				.baseUrl(Config.BASE_URL)
				.addConverterFactory(ScalarsConverterFactory.create())
				.addConverterFactory(GsonConverterFactory.create(gson))
				.client(client)
				.build()
			val apiService = retrofit.create(ApiInterface::class.java)

			val requestObject1 = JSONObject()
			var token1:String=""
			try {
//				val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
//				token1=TokenSP.getString("Token", null)!!

				requestObject1.put("ReqMode", ("29"))
				requestObject1.put("UtlProjectType", ("1"))
				requestObject1.put("BankKey",(resources.getString(R.string.BankKey)))
				Log.e("TAG", "BASE_URL   Maintenance $requestObject1")
                Log.d(TAG, "1170000001 ${requestObject1}")
			} catch (e: java.lang.Exception) {
				e.printStackTrace()
			}

			val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
			val call = apiService.getMaintenanceMessage("perfect_url",token1,body)
			call!!.enqueue(object : Callback<String?> {
				override fun onResponse(call: Call<String?>, response: Response<String?>) {
					try {
                        Log.d(TAG, "1170000002 ${response.body()}")
						//Log.i("Imagedetails", response.body())
						val jObject = JSONObject(response.body())
						val statuscode = jObject.getString("StatusCode")
						if (statuscode == "0") {
                            Log.d(TAG, "1170000003 0")
							val jobjt = jObject.getJSONObject("MaintenanceMessage")
							val maintenancejobjt = jobjt.getJSONArray("MaintenanceMessageList")
							val MaintenanceMessageList = maintenancejobjt.getJSONObject(0)
							val type = MaintenanceMessageList.getString("Type")
							var message = ""

							for (i in 0 until maintenancejobjt.length()) {
								val MaintenanceMessageL = maintenancejobjt.getJSONObject(i)
								message += MaintenanceMessageL.getString("Description") + "\n"
							}

							when (type) {
								"-1" -> {
//									startApp()
                                    Log.d(TAG, "1170000004 -1")
									gotoChecking()
								}
								"0" -> {
                                    Log.d(TAG, "117000000 0")
									val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity)
									builder.setMessage(message.trim())
										.setCancelable(false)
										.setPositiveButton("Proceed") { dialog, _ ->
											dialog.dismiss()
//											startApp()
											gotoChecking()
										}
										.setNegativeButton("Cancel") { dialog, _ ->
											dialog.dismiss()
											finishAffinity() // Closes the app
										}
									builder.create().show()
								}
								"1" -> {
                                    Log.d(TAG, "1170000005 1")
									val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity)
									builder.setMessage(message.trim())
										.setCancelable(false)
										.setPositiveButton("Ok") { dialog, _ ->
											dialog.dismiss()
											finishAffinity() // Closes the app
										}
									builder.create().show()
								}
							}
						} else {
                            Log.d(TAG, "1170000006 else")
							try {
								val jobjt = jObject.getJSONObject("MaintenanceMessage")
								val ResponseMessage = jobjt.getString("ResponseMessage")
								val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity)
								builder.setMessage(ResponseMessage)
									.setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }
								builder.create().show()
							} catch (e: JSONException) {
								val EXMessage = jObject.getString("EXMessage")
								val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity)
								builder.setMessage(EXMessage)
									.setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }
								builder.create().show()
							}
						}
					} catch (e: java.lang.Exception) {
                        Log.d(TAG, "1170000007 ${e}")
						e.printStackTrace()
					}
				}

				override fun onFailure(call: Call<String?>, t: Throwable) {
                    Log.d(TAG, "1170000008 ${t}")
					Log.i("Imagedetails", "Something went wrong")
				}
			})
		} catch (e: java.lang.Exception) {
            Log.d(TAG, "1170000009 ${e}")
			e.printStackTrace()
		}
	}


//	fun checkAndRequestNotificationPermission(activity: Activity) {
//		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//			if (ContextCompat.checkSelfPermission(
//					activity,
//					Manifest.permission.POST_NOTIFICATIONS
//				) != PackageManager.PERMISSION_GRANTED
//			) {
//				ActivityCompat.requestPermissions(
//					activity,
//					arrayOf(Manifest.permission.POST_NOTIFICATIONS),
//					NOTIFICATION_PERMISSION_REQUEST_CODE
//				)
//			} else {
//				Log.e("NotificationPermission", "Permission already granted.")
//				// Permission granted, proceed
//				gotoChecking()
//			}
//		} else {
//			Log.e("NotificationPermission", "Permission not required below Android 13.")
//			// No need to request permission on Android < 13
//			gotoChecking()
//		}
//	}

	fun checkAndRequestNotificationPermission(activity: Activity) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			if (ContextCompat.checkSelfPermission(
					activity,
					Manifest.permission.POST_NOTIFICATIONS
				) != PackageManager.PERMISSION_GRANTED
			) {
				// Step 1: Show dialog
				com.perfect.scoreconnect.session.SessionAlertDialogBuilder(activity)
					.setTitle("Permission Needed")
					.setMessage("This app needs notification permission to send you alerts.")
					.setPositiveButton("Allow") { _, _ ->
						// Step 2: Ask for permission
						ActivityCompat.requestPermissions(
							activity,
							arrayOf(Manifest.permission.POST_NOTIFICATIONS),
							NOTIFICATION_PERMISSION_REQUEST_CODE
						)
					}
					.setNegativeButton("Cancel") { dialog, _ ->

						Log.e(TAG,"000222000220001   ")
						val i = Intent(this@SplashActivity, LoginActivity::class.java)
						startActivity(i)
						finish()
					}
					.show()
			} else {
				Log.e("NotificationPermission", "Permission already granted.")
//				gotoChecking()
				Log.e(TAG,"000222000220002   ")
				val i = Intent(this@SplashActivity, LoginActivity::class.java)
				startActivity(i)
				finish()
			}
		} else {
			Log.e("NotificationPermission", "Permission not required below Android 13.")
			//gotoChecking()
			Log.e(TAG,"000222000220003   ")
			val i = Intent(this@SplashActivity, LoginActivity::class.java)
			startActivity(i)
			finish()
		}
	}

	private fun gotoChecking() {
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

	override fun onRequestPermissionsResult(
		requestCode: Int,
		permissions: Array<out String>,
		grantResults: IntArray
	) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults)

		if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
			if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
				Log.d("NotificationPermission", "Notification permission granted.")
				// You can now show notifications
			} else {
				val shouldShow = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)
				if (!shouldShow) {
					// User has permanently denied the permission
					showSettingsDialog()
				} else {
					//Toast.makeText(this, "Notification permission denied.", Toast.LENGTH_SHORT).show()
					showSettingsDialog()
				}
			}
		}

		if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
			if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
				Log.e("NotificationPermission", "Permission granted by user.")
			//	gotoChecking()
				Log.e(TAG,"000222000220004   ")
				val i = Intent(this@SplashActivity, LoginActivity::class.java)
				startActivity(i)
				finish()

			} else {
				Log.e("NotificationPermission", "Permission denied by user.")
				checkAndRequestNotificationPermission(this)
			}
		}
	}

	private fun showSettingsDialog() {
		com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
			.setTitle("Notification Permission Required")
			.setMessage("Please enable notification permission in settings to receive important alerts.")
			.setPositiveButton("Go to Settings") { _, _ ->
				val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
					data = Uri.fromParts("package", packageName, null)
				}
				startActivity(intent)
			}
			.setNegativeButton("Cancel") { _, _ ->
				finishAffinity() // Optional: exit app if needed
			}
			.show()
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

											Log.e(TAG,"000222000220005   ")
											checkAndRequestNotificationPermission(this@SplashActivity)
//											val i = Intent(this@SplashActivity, LoginActivity::class.java)
//											startActivity(i)
//											finish()
										}

									}
									else if (jObject.getString("StatusCode") == "1") {
										//val jobjt = jObject.getJSONObject("EXMessage")
										val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity, R.style.MyDialogTheme)
										dialogBuilder.setMessage(jObject.getString("EXMessage"))
											.setCancelable(false)
											.setPositiveButton("OK", DialogInterface.OnClickListener {
													dialog, id -> dialog.dismiss()
												Log.e(TAG,"000222000220006   ")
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
			val dialog = SessionDialog(this)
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
										val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@SplashActivity, R.style.MyDialogTheme)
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
						Log.e(TAG,"000222000220007   ")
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

						checkAndRequestNotificationPermission(this@SplashActivity)
//						val i = Intent(this@SplashActivity, LoginActivity::class.java)
//						startActivity(i)
//						finish()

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

	override fun onRestart() {
		super.onRestart()
	  //	checkAndRequestNotificationPermission(this)
	}
}