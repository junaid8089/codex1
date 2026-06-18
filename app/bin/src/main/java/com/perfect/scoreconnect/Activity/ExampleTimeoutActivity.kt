package com.perfect.scoreconnect.Activity

import android.os.Bundle
import android.view.WindowManager
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.session.BaseActivity

class ExampleTimeoutActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_main)
    }
}
