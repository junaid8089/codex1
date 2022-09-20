package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.WindowManager
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R


class SplashActivity : AppCompatActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
		setContentView(R.layout.activity_splash)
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
					if (Loginpref.getString("loginsession", null) == null) {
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

}