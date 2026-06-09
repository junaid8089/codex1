package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_filter.*

class PerformanceDetialActivity : BaseActivity(), View.OnClickListener {

    var OdMonPerformance : String = ""
    var FK_OdMonUsers : String = ""
    var Point : String = ""
    var PerformanceName : String = ""
    var Image : String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_performance_detial)

        setRegViews()

        OdMonPerformance   = intent.getStringExtra("ID_OdMonPerformance")!!
        FK_OdMonUsers  = intent.getStringExtra("FK_OdMonUsers")!!
        Point = intent.getStringExtra("Point")!!
        PerformanceName = intent.getStringExtra("PerformanceName")!!
        Image = intent.getStringExtra("Image")!!


    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }

    override fun onClick(v: View) {

        when(v.id){
            R.id.imHome->{
//                intent = Intent(applicationContext, HomeActivity::class.java)
//                startActivity(intent)
                onBackPressed()
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }
}