package com.perfect.scoreconnect.Activity

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.perfect.scoreconnect.Adapter.LoanActionMainListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_action_summary.*
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import org.json.JSONArray
import org.json.JSONObject

class LoanActionSummaryActivity : AppCompatActivity(), View.OnClickListener {

    val  TAG : String="LoanActionSummaryActivity"
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null
    private var tvTitle: TextView?=null

    var AccountNo : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    var ShaNumber : String =""
    var count : Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags( WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN )
        setContentView(R.layout.activity_loan_action_summary)
        setRegViews()


        var bundle :Bundle ?= intent.extras
        var message = bundle!!.getString("Callsummarydetails")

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

        tvTitle  = findViewById(R.id.tvTitle)
        tvcustname  = findViewById(R.id.tvcustname)
        tvmemberno     = findViewById(R.id.tvmemberno)
        tvaccno     = findViewById(R.id.tvaccno)

        val callInfo = applicationContext.getSharedPreferences(Config.SHARED_PREF24, 0)
        val pCallInfo = callInfo.edit()
        pCallInfo.putString("callInfod", "")
        pCallInfo.commit()

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        val callsummaryJobjArrayList = JSONArray(message)

        for(i in 0..callsummaryJobjArrayList.length()-1)
        {
           val jsonObject = callsummaryJobjArrayList.getJSONObject(i)
           val jarray = jsonObject!!.getJSONArray("loanData")
            count+=jarray.length()

        }
        val strCount=count.toString()
        tvTitle!!.text= ""+strCount+""

        if(callsummaryJobjArrayList.length()>0) {
            val lLayout = GridLayoutManager(
                this@LoanActionSummaryActivity,
                1
            )
            rvActionlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvActionlist!!.setHasFixedSize(true)
            val adapter = LoanActionMainListAdapter(this@LoanActionSummaryActivity, callsummaryJobjArrayList)
            rvActionlist!!.adapter = adapter
        }else{
            val dialogBuilder = android.app.AlertDialog.Builder(this@LoanActionSummaryActivity, R.style.MyDialogTheme)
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
