package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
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
import com.perfect.scoreconnect.Adapter.SuretyListAdapter
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_demandlist.*
import kotlinx.android.synthetic.main.activity_loan_details_surety.*
import kotlinx.android.synthetic.main.activity_loan_details_surety.imHome
import kotlinx.android.synthetic.main.activity_loan_details_surety.imback
import org.json.JSONArray
import org.json.JSONObject

class LoanDetailsSuretyActivity : AppCompatActivity(), View.OnClickListener {

    val TAG : String = "LoanDetailsSuretyActivity"
    var SubModule : String = ""
    var FK_Account : String = ""
    var AccountNo : String = ""
    var Custname : String = ""
    var MemberNo : String =""
    var list : String =""
    var FK_OdMonUsers : Int? = null
    var custid:String=""
    private var tvTitle: TextView?=null
    private var tvcustname: TextView?=null
    private var tvaccno: TextView?=null
    private var tvmemberno: TextView?=null
    lateinit var personalJobjArrayList : JSONArray
    @SuppressLint("ResourceAsColor")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_loan_details_surety)

        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)

        var sp1   = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        FK_OdMonUsers   = sp1.getString("FK_OdMonUsers", null)!!.toInt()

        val listString = intent.getStringExtra("suretyJobjArrayList")
        val listString1 = intent.getStringExtra("personalJobjArrayList")

        val list2 = JSONArray(listString1)

        val jsonObject: JSONObject = list2.getJSONObject(0)
        val memberno= jsonObject.get("ShaNumber")



      //  personalJobjArrayList = jObject.getJSONArray(jObject)



        SubModule   = intent.getStringExtra("SubModule")!!
        FK_Account  = intent.getStringExtra("FK_Account")!!
        AccountNo  = intent.getStringExtra("AccountNo")!!
        Custname  = intent.getStringExtra("Custname")!!
        MemberNo = memberno.toString()
        list= listString!!

        tvTitle  = findViewById(R.id.tvTitle)
        tvcustname  = findViewById(R.id.tvcustname)
        tvaccno     = findViewById(R.id.tvaccno)
        tvmemberno     = findViewById(R.id.tvmemberno)
        tvcustname!!.text = Custname
        tvaccno!!.text = "Loan Account : "+AccountNo
        tvmemberno!!.text = "[ Member No : "+MemberNo+" ]"

        val suretyJobjArrayList = JSONArray(listString)
        val personalJobjArrayList = JSONArray(listString1)

        Log.e(TAG,"suretyJobjArrayList    871   "+suretyJobjArrayList)
        Log.e(TAG,"personalJobjArrayList  872   "+personalJobjArrayList)

        tvTitle!!.text= ""+suretyJobjArrayList.length().toString()+""

        if(suretyJobjArrayList.length()>0){
                val lLayout = GridLayoutManager(
                    this@LoanDetailsSuretyActivity,
                    1
                )
                rvsuretylist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                rvsuretylist!!.setHasFixedSize(true)
                val adapter = SuretyListAdapter(this@LoanDetailsSuretyActivity, suretyJobjArrayList,personalJobjArrayList,findViewById(R.id.rl_main),SubModule,FK_Account, FK_OdMonUsers!!,Custname,MemberNo,AccountNo,listString)
                rvsuretylist!!.adapter = adapter
            }
        else{
            val dialogBuilder = android.app.AlertDialog.Builder(this@LoanDetailsSuretyActivity, R.style.MyDialogTheme)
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


    @SuppressLint("ResourceAsColor")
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