package com.perfect.scoreconnect.Activity

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.perfect.scoreconnect.Adapter.NoticeListAdapter
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_loan_listing.imback
import kotlinx.android.synthetic.main.activity_loan_notice.*
import org.json.JSONArray
import org.json.JSONObject

class LoanNoticeActivity : AppCompatActivity() , View.OnClickListener {

    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null

    var AccountNo : String = ""
    var Custname : String = ""
    var ShaNumber : String = ""
    var MemberNo : String =""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_loan_notice)
        setRegViews()
//        val listString1 = intent.getStringExtra("personalJobjArrayList")
//
//        val list2 = JSONArray(listString1)
//
//        val jsonObject: JSONObject = list2.getJSONObject(0)
//        val memberno= jsonObject.get("ShaNumber")


        AccountNo  = intent.getStringExtra("AccountNo")!!
        Custname  = intent.getStringExtra("Custname")!!
        ShaNumber = intent.getStringExtra("ShaNumber")!!
        MemberNo = ShaNumber.toString()

        tvcustname  = findViewById(R.id.tvcustname)
        tvaccno     = findViewById(R.id.tvaccno)
        tvmemberno     = findViewById(R.id.tvmemberno)


        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        val listString = intent.getStringExtra("CourtActionJobjArrayList")
        val CourtActionJobjArrayList = JSONArray(listString)
        if(CourtActionJobjArrayList.length()>0){
            val lLayout = GridLayoutManager(
                this@LoanNoticeActivity,
                1
            )
            rvNoticelist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvNoticelist!!.setHasFixedSize(true)
            val adapter = NoticeListAdapter(this@LoanNoticeActivity, CourtActionJobjArrayList)
            rvNoticelist!!.adapter = adapter
        }
        else{
            val dialogBuilder = android.app.AlertDialog.Builder(this@LoanNoticeActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("No Data Found.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id -> dialog.dismiss()
                    finish()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)}
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }

}
