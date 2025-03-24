package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Adapter.LoanActionAgentAdapter
import com.perfect.scoreconnect.Adapter.LoanActionMainListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_action_summary.rvActionlist
import kotlinx.android.synthetic.main.activity_loan_action_summary.rvAgentlist
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import org.json.JSONArray
import org.json.JSONObject

class LoanActionSummaryActivity : AppCompatActivity(), View.OnClickListener {

    val TAG: String = "LoanActionSummaryActivity";
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null
    private var tvTitle: TextView?=null
    private var card_agent: CardView?=null

    var AccountNo : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    var ShaNumber : String =""
    var fk_account : String =""
    var SubModule : String =""
    var count : Int = 0

    @SuppressLint("LongLogTag", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags( WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN )
        setContentView(R.layout.activity_loan_action_summary)
        setRegViews()


        var bundle :Bundle ?= intent.extras
        var message = bundle!!.getString("Callsummarydetails")
        AccountNo  = intent.getStringExtra("AccountNo")!!
        Custname  = intent.getStringExtra("Custname")!!
        ShaNumber = intent.getStringExtra("ShaNumber")!!
        fk_account = intent.getStringExtra("fk_account")!!
        MemberNo = ShaNumber.toString()

        tvTitle  = findViewById(R.id.tvTitle)
        tvcustname  = findViewById(R.id.tvcustname)
        tvmemberno     = findViewById(R.id.tvmemberno)
        tvaccno     = findViewById(R.id.tvaccno)
        card_agent     = findViewById(R.id.card_agent)

        val callInfo = applicationContext.getSharedPreferences(Config.SHARED_PREF24, 0)
        val pCallInfo = callInfo.edit()
        pCallInfo.putString("callInfod", "")
        pCallInfo.commit()

        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        val callsummaryJobjArrayList = JSONArray(message)
        val finalJsonArray = JSONArray()
        val finalJsonArray2 = JSONArray()
        for(i in 0..callsummaryJobjArrayList.length()-1)
        {
            val jsonObject1 = JSONObject()//
            val filteredArray = JSONArray()
            val jsonObject2 = JSONObject()//
            val jsonObject = callsummaryJobjArrayList.getJSONObject(i)
            val jarray = jsonObject!!.getJSONArray("loanData")
            val date=jsonObject!!.getString("Date")
            Log.e(TAG,"finalJsonArray  0001122210022001  "+finalJsonArray2.toString())
            Log.e(TAG,"  00011221  date "+date)
            Log.e("sdfsdfsdf","date "+date)
            for (i in 0 until jarray.length()) {
                val loanDataObject = jarray.getJSONObject(i)
                val SiteVisitedCusName=loanDataObject!!.getString("SiteVisitedCusName")
                val Fk_SuretyCusID = loanDataObject.getString("Fk_SuretyCusID")
                Log.e(TAG,"  000112210010fghfgh'   "+SiteVisitedCusName+"  :  "+loanDataObject!!.getString("TransDate"))
                if (Fk_SuretyCusID==fk_account) {
                    filteredArray.put(loanDataObject)

                    val result = containsName(finalJsonArray2, SiteVisitedCusName)

                    Log.e(TAG,"  00000000000011  result "+result+"  :  "+SiteVisitedCusName)
                    if (!result){
                        jsonObject2.put("Date", date)
                        Log.e(TAG,"  0000000000001100  result "+result+"  :  "+date+"  :  "+SiteVisitedCusName)
                        jsonObject2.put("Name", SiteVisitedCusName)
                        finalJsonArray2.put(jsonObject2)
                    }

                }
            }
            if(filteredArray.length()!=0) {
                jsonObject1.put("Date", date)
                jsonObject1.put("loanData", filteredArray)
                finalJsonArray.put(jsonObject1)

                Log.e(TAG,"finalJsonArray  00000000000022  "+filteredArray)

//                jsonObject2.put("Date", date)
//                jsonObject2.put("Name", SiteVisitedCusName)
//                finalJsonArray2.put(jsonObject2)
            }
        }


        //  jsonObject1.put("Date", "24-02-2024")
        Log.e(TAG,"finalJsonArray  000112220  "+finalJsonArray.toString())
        Log.e(TAG,"finalJsonArray  0001122210022002  "+finalJsonArray2.toString())
        count+=finalJsonArray.length()
        val strCount=count.toString()
        tvTitle!!.text= ""+strCount+""
        if(finalJsonArray.length()>0) {
            val lLayout = GridLayoutManager(this@LoanActionSummaryActivity, 1)
            rvActionlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvActionlist!!.setHasFixedSize(true)
            val adapter = LoanActionMainListAdapter(this@LoanActionSummaryActivity, finalJsonArray)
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

        if(finalJsonArray2.length()>0) {
            card_agent!!.visibility = View.VISIBLE
            val lLayout = GridLayoutManager(this@LoanActionSummaryActivity, 1)
            rvAgentlist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvAgentlist!!.setHasFixedSize(true)
            val adapter = LoanActionAgentAdapter(this@LoanActionSummaryActivity, finalJsonArray2)
            rvAgentlist!!.adapter = adapter
        }


    }

    fun containsName(finalJsonArray2: JSONArray, targetName: String): Boolean {
        return (0 until finalJsonArray2.length()).any {
            finalJsonArray2.getJSONObject(it).getString("Name") == targetName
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
