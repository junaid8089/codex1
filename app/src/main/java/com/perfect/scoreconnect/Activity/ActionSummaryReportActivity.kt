package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.Adapter.ActionSummaryReportAdapter
import com.perfect.scoreconnect.Adapter.LoanDuelistAdapter
import com.perfect.scoreconnect.Adapter.SuretyListAdapter
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_action_summary_report.*
import kotlinx.android.synthetic.main.activity_loan_details_surety.*
import kotlinx.android.synthetic.main.activity_loan_listing.*
import kotlinx.android.synthetic.main.activity_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_loan_listing.imback
import org.json.JSONArray

class ActionSummaryReportActivity : AppCompatActivity() , View.OnClickListener {

    val TAG : String? ="ActionSummaryReportActivity";

    private var reporttype:String?=""

    @SuppressLint("LongLogTag")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_action_summary_report)
        setRegViews()

        Log.e(TAG,"Start  33 ");
        reporttype = intent.getStringExtra("reporttype")
        tv_typereport.text = reporttype
        val listString = intent.getStringExtra("jarray")
        getConsolatedList(listString)
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }

    private fun getConsolatedList(listString: String) {
        val reportJobjArrayList = JSONArray(listString)
        tv_typereport.text = reporttype
        txtHeader.text = ""+reportJobjArrayList.length().toString()+""

        if(reportJobjArrayList.length()>0){
            val lLayout = GridLayoutManager(this@ActionSummaryReportActivity, 1)
            rvActionSummarylist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            rvActionSummarylist!!.setHasFixedSize(true)
            val adapter = ActionSummaryReportAdapter(this@ActionSummaryReportActivity, reportJobjArrayList)
            rvActionSummarylist!!.adapter = adapter
        }
        else{
            val dialogBuilder = android.app.AlertDialog.Builder(this@ActionSummaryReportActivity, R.style.MyDialogTheme)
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

    override fun onClick(v: View) {
        when(v.id){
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
