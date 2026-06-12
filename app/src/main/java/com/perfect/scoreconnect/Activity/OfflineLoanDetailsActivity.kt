package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.session.BaseActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.PhoneCallStatesService
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import kotlinx.android.synthetic.main.activity_loan_details.tv_mob_no
import kotlinx.android.synthetic.main.activity_offline_loan_details.add_callremark
import kotlinx.android.synthetic.main.activity_offline_loan_details.add_remark
import kotlinx.android.synthetic.main.activity_offline_loan_details.add_siteremark
import kotlinx.android.synthetic.main.activity_offline_loan_details.adress
import kotlinx.android.synthetic.main.activity_offline_loan_details.imCall
import kotlinx.android.synthetic.main.activity_offline_loan_details.llPenal
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvBalance
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvBranchName
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvDueDate
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvEmail
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvHDBalance
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvHDInterest
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvHDPendingInst
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvHDPrnDueAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvHDSancAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvInterest
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvLoanNo
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvName
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvPenalInterest
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvPendingInst
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvPeriod
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvPrnDueAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvSancAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvStartDate
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvTaxAmount
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvTotalExp
import kotlinx.android.synthetic.main.activity_offline_loan_details.tvTypeName
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

class OfflineLoanDetailsActivity : BaseActivity(), View.OnClickListener {

    val TAG :String ="OfflineLoanDetailsActivity"
    var jsonObjectString : String = ""
    lateinit var jsonObject  : JSONObject
    @SuppressLint("ResourceAsColor")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags( WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN )
        setContentView(R.layout.activity_offline_loan_details)

        jsonObjectString        = intent.getStringExtra("jsonObject")!!
        jsonObject              = JSONObject(jsonObjectString)

        tvName.text             = jsonObject!!.getString("cusname")
        adress.text             = jsonObject!!.getString("cusaddress")
        tv_mob_no.text          = "Mobile Number : "+ jsonObject!!.getString("mobilenumber")
        tvEmail.text            = "Email ID : "+ jsonObject!!.getString("email")
        tvBranchName.text       = jsonObject!!.getString("branchname")
        tvLoanNo.text           = jsonObject!!.getString("loannumber")
        tvTypeName.text         = jsonObject!!.getString("typename")
        tvStartDate.text        = jsonObject!!.getString("startdate")
        tvDueDate.text          = jsonObject!!.getString("duedate")
        tvPeriod.text           = jsonObject!!.getString("period")
        tvBalance.text          = "₹ " + jsonObject!!.getString("balance")
        tvPrnDueAmount.text     = "₹ " + jsonObject!!.getString("prndueamount")
        tvInterest.text         = "₹ " + jsonObject!!.getString("interest")
        tvPenalInterest.text    = "₹ " + jsonObject!!.getString("penalinterest")
        tvTotalExp.text         = "₹ " + jsonObject!!.getString("totalexp")
        tvTaxAmount.text        = "₹ " +  jsonObject!!.getString("taxamount")
        if (jsonObject!!.getString("submodule").equals("ODGD")) {
            tvHDSancAmount.text     = "Pending Installment"
            tvSancAmount.text       = jsonObject!!.getString("sanctionamount").replace(".00","")
            tvHDBalance.text        = "Installment Amount"
            tvHDPrnDueAmount.text   = "Bonus Amount"
            tvHDPendingInst.setText("Forfeit Amount")
            tvPendingInst.text      = "₹ " +jsonObject!!.getString("pendinginst") +".00"
            tvHDInterest.setText("Fine")
            llPenal.visibility      = View.GONE

        }
        else {
            tvHDSancAmount.text     = "Sanction Amount"
            tvHDBalance.text        = "Balance Amount"
            tvHDPrnDueAmount.text   = "Principal Due Amount"
            tvHDPendingInst.setText("Pending Installment")
            tvPendingInst.text      = jsonObject!!.getString("pendinginst")
            tvHDInterest.setText("Interest")
            llPenal.visibility      = View.VISIBLE
            tvSancAmount.text       = "₹ " + jsonObject!!.getString("sanctionamount")

        }

        val s           = jsonObject!!.getString("totaldue")
        val p              = s.indexOf('.')
        if (p >= 0) {
            val left = s.substring(0, p)
            val right = s.substring(p + 1)
            if (right.equals("0")) {
                tvAmount.text = "₹ " + commSeperator(left)
            }
            else{
                tvAmount.text = "₹ " + commSeperator(left) + "." + right
            }
        }
        else {
            // s does not contain '-'
        }

        setRegViews()

        val i = Intent(this@OfflineLoanDetailsActivity, PhoneCallStatesService::class.java)
        i.putExtra("SubModule",jsonObject!!.getString("submodule"))
        i.putExtra("FK_Account",jsonObject!!.getString("fkaccountno"))
        i.putExtra("AccountNo",jsonObject!!.getString("loannumber"))
        i.putExtra("Custname",jsonObject!!.getString("cusname"))
        startService(i)
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        imCall.setOnClickListener(this)
        add_remark.setOnClickListener(this)
        add_siteremark.setOnClickListener(this)
        add_callremark.setOnClickListener(this)

    }

    @SuppressLint("ResourceAsColor", "LongLogTag")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }
            R.id.call_lonee -> {
            }
            R.id.imHome->{
//                intent = Intent(applicationContext, HomeActivity::class.java)
//                startActivity(intent)
            }
            R.id.add_siteremark->{
                when(ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineLoanDetailsActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it, Please go to online mode for further working")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
                                    val fromEditer = fromSP.edit()
                                    fromEditer.putString("From", "HOME")
                                    fromEditer.commit()
                                    intent = Intent(applicationContext, HomeActivity::class.java)
                                    startActivity(intent)
                                })
                            .setNegativeButton(
                                "cancel",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                        val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                        nbutton.setTextColor(Color.BLUE)

                    }
                    false -> {
                        intent = Intent(applicationContext, OfflineSitevisitRemarkActivity::class.java)
                        intent.putExtra("SubModule",    jsonObject!!.getString("submodule") )
                        intent.putExtra("FK_Account",   jsonObject!!.getString("fkaccountno") )
                        intent.putExtra("cusname",      jsonObject!!.getString("cusname") )
                        intent.putExtra("loannumber",   jsonObject!!.getString("loannumber") )
                        intent.putExtra("membernumb",   jsonObject!!.getString("membernumb") )
                        startActivity(intent)
                    }
                }


            }
            R.id.add_callremark->{

                when(ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineLoanDetailsActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it, Please go to online mode for further working")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
                                    val fromEditer = fromSP.edit()
                                    fromEditer.putString("From", "HOME")
                                    fromEditer.commit()
                                    intent = Intent(applicationContext, HomeActivity::class.java)
                                    startActivity(intent)
                                })
                            .setNegativeButton(
                                "cancel",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                        val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                        nbutton.setTextColor(Color.BLUE)

                    }
                    false -> {
                        val intent = Intent(applicationContext, OfflineCallRemarkActivity::class.java)
                        intent.putExtra("SubModule",jsonObject!!.getString("submodule"))
                        intent.putExtra("FK_Account",jsonObject!!.getString("fkaccountno"))
                        intent.putExtra("Request",true)
                        intent.putExtra("AccountNo",jsonObject!!.getString("loannumber"))
                        intent.putExtra("Custname",jsonObject!!.getString("cusname"))
                        intent.putExtra("membernumb",   jsonObject!!.getString("membernumb") )
                        startActivity(intent)
                    }
                }

            }

            R.id.add_remark->{


                when(ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineLoanDetailsActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it, Please go to online mode for further working")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14,0)
                                    val fromEditer = fromSP.edit()
                                    fromEditer.putString("From", "HOME")
                                    fromEditer.commit()
                                    intent = Intent(applicationContext, HomeActivity::class.java)
                                    startActivity(intent)
                                })
                            .setNegativeButton(
                                "cancel",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                        val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                        nbutton.setTextColor(Color.BLUE)

                    }
                    false -> {

                        Log.e(TAG,"submodule    "+jsonObject!!.getString("submodule"))
                        Log.e(TAG,"fkaccountno   "+jsonObject!!.getString("fkaccountno"))
                        Log.e(TAG,"loannumber   "+jsonObject!!.getString("loannumber"))
                        Log.e(TAG,"cusname    "+jsonObject!!.getString("cusname"))

                        val intent = Intent(applicationContext, OfflineAddRemarkAdminActivity::class.java)
                        intent.putExtra("SubModule",    jsonObject!!.getString("submodule") )
                        intent.putExtra("FK_Account",   jsonObject!!.getString("fkaccountno") )
                        intent.putExtra("cusname",      jsonObject!!.getString("cusname") )
                        intent.putExtra("loannumber",   jsonObject!!.getString("loannumber") )
                        intent.putExtra("membernumb",   jsonObject!!.getString("membernumb") )
                        startActivity(intent)
                    }
                }

            }


            R.id.imCall->{

                if (ContextCompat.checkSelfPermission(this@OfflineLoanDetailsActivity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {

                    if(ActivityCompat.shouldShowRequestPermissionRationale(this@OfflineLoanDetailsActivity,
                            Manifest.permission.CALL_PHONE)){

                    }else{

                        // No explanation needed, we can request the permission.
                        ActivityCompat.requestPermissions(this@OfflineLoanDetailsActivity,
                            arrayOf(Manifest.permission.CALL_PHONE), 1)

                    }

                }else{

                    if (ContextCompat.checkSelfPermission(this@OfflineLoanDetailsActivity, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {

                        if(ActivityCompat.shouldShowRequestPermissionRationale(this@OfflineLoanDetailsActivity,
                                Manifest.permission.READ_CALL_LOG)){

                        }else{

                            // No explanation needed, we can request the permission.
                            ActivityCompat.requestPermissions(this@OfflineLoanDetailsActivity,
                                arrayOf(Manifest.permission.READ_CALL_LOG), 1)

                        }
                    }else{
                        intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:"+ "+91"+jsonObject!!.getString("mobilenumber")))
                        startActivity(intent)
                    }

                }

            }

        }
    }

    fun commSeperator(originalString: String?): String {
        var originalString = originalString
        if (originalString == null || originalString.isEmpty())
            return ""
        val longval: Long?
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
            longval = java.lang.Long.parseLong(originalString)
        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
            formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }
}