package com.perfect.scoreconnect.Activity

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.perfect.scoreconnect.Adapter.OfflineLoanListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Model.AccountModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_filter.*
import kotlinx.android.synthetic.main.activity_offline_loan_listing.*
import kotlinx.android.synthetic.main.activity_offline_loan_listing.edt_txt_module
import kotlinx.android.synthetic.main.activity_offline_loan_listing.edt_txt_pending
import kotlinx.android.synthetic.main.activity_offline_loan_listing.edt_txt_pendingInstallment
import kotlinx.android.synthetic.main.activity_offline_loan_listing.imHome
import kotlinx.android.synthetic.main.activity_offline_loan_listing.imback
import kotlinx.android.synthetic.main.activity_offline_loan_listing.llOverdue
import org.json.JSONArray


class OfflineLoanListingActivity : BaseActivity()  , View.OnClickListener {

    lateinit var dbHelper : DBHandler
    internal var transactionlist = ArrayList<AccountModel>()

    var strModule               : String?   = ""
    var strSubModule            : String?   = ""
    var strPendingInst          : String?   = ""
    var strPendingInstname      : String?   = ""
    var PendingInstcriteria     : String?   = ">="
    var spinner                 : Spinner?  = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_offline_loan_listing)

        try {
            setRegViews()
            val PendingInstalment = arrayListOf<String>()
                PendingInstalment.add(">=")
                PendingInstalment.add("<=")
                PendingInstalment.add("=")
                PendingInstalment.add("<")
                PendingInstalment.add(">")

            spinner = findViewById<Spinner>(R.id.spPending)
            if (spinner != null) {
                val adapter = ArrayAdapter(this,
                    R.layout.spinner_item1, PendingInstalment)
                spinner!!.adapter = adapter

                spinner!!.onItemSelectedListener = object :
                    AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>,
                                                view: View, position: Int, id: Long) {
                        if(position==0){
                            PendingInstcriteria=">="
                        }
                        if(position==1){
                            PendingInstcriteria="<="
                        }
                        if(position==2){
                            PendingInstcriteria="="
                        }
                        if(position==3){
                            PendingInstcriteria="<"
                        }
                        if(position==4){
                            PendingInstcriteria=">"
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {
                        // write code to perform some action
                    }
                }
            }
        }catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getPendingInstallment() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.pendinginst_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.pending_inst)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_pendingInstallment.setText(value)
                if (position == 0) {
                    strPendingInst = "1"
                    strPendingInstname="Full OD"
                    llOverdue.visibility= View.GONE
                }
                if (position ==1) {
                    strPendingInst = "0"
                    strPendingInstname="Installment OD"
                    llOverdue.visibility= View.VISIBLE
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun getModule() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.module_popup, null)
            val listView  = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            val alertDialog = builder.create()
            val listItem = resources.getStringArray(R.array.module)
            val adapter = ArrayAdapter(
                this,
                R.layout.spinner_item, android.R.id.text1, listItem
            )
            listView.setAdapter(adapter)
            listView.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, position, l ->
                // TODO Auto-generated method stub
                val value = adapter.getItem(position)
                edt_txt_module.setText(value)
                if (position == 0) {
                    strModule = "Member Loan"
                    strSubModule = "TLML"
                }
                if (position == 1) {
                    strModule = "Cash Credit Loan"
                    strSubModule = "TLOD"
                }
                if (position == 2) {
                    strModule = "Group Deposit Scheme"
                    strSubModule = "ODGD"
                }
                alertDialog.dismiss()
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        btnReset.setOnClickListener(this)
        btnSearch.setOnClickListener(this)
        edt_txt_module.setOnClickListener(this)
        edt_txt_module.keyListener=null
        edt_txt_pendingInstallment.setOnClickListener(this)
        edt_txt_pendingInstallment.keyListener=null
    }

    override fun onClick(v: View) {
        when(v.id){
            R.id.btnSearch->{
                Config.Utils.hideSoftKeyBoard(this@OfflineLoanListingActivity,v)
                if(!strModule!!.isEmpty()) {
                    dbHelper = DBHandler(this)
                    if(strPendingInst.equals("1")) {
                        transactionlist =ArrayList(dbHelper.getFitlerFullODData(strSubModule!!, strPendingInst!!))
                    }
                    else if(strPendingInst.equals("0")) {
                        transactionlist =ArrayList(dbHelper.getFitlerInstODData(strSubModule!!, strPendingInst!!,edt_txt_pending.text.toString(),PendingInstcriteria!!))
                    }
                    else{
                        transactionlist =ArrayList(dbHelper.getFitlerOnlyModule(strSubModule!!))

                    }
                    if (transactionlist.size != 0){
                        offline_data_list.visibility=View.VISIBLE
                        val gson = Gson()
                        val listString = gson.toJson(transactionlist, object : TypeToken<ArrayList<AccountModel>>() {}.type)
                        val jsnarray = JSONArray(listString)
                        val lLayout = GridLayoutManager(this@OfflineLoanListingActivity, 1)
                        offline_data_list!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                        offline_data_list!!.setHasFixedSize(true)
                        val adapter = OfflineLoanListAdapter(this@OfflineLoanListingActivity, jsnarray)
                        offline_data_list!!.adapter = adapter
                        resetAll()
                    }
                    else {
                        offline_data_list.visibility=View.GONE
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineLoanListingActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("No data found.")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    //finish()
                                })
                        val alert= dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                    }
                }else{
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineLoanListingActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                dialog, id -> dialog.dismiss()
                        })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.RED)}
            }
            R.id.edt_txt_module->{
                getModule()
            }

            R.id.edt_txt_pendingInstallment->{
                getPendingInstallment()
            }
            R.id.btnReset->{
                Config.Utils.hideSoftKeyBoard(this@OfflineLoanListingActivity,v)
                resetAll()
            }
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }
        }
    }

    private fun resetAll() {

        edt_txt_module.text=null
        edt_txt_pendingInstallment.text=null
        edt_txt_pending.text=null
        llOverdue.visibility= View.GONE
        strModule=""
        strSubModule=""
        strPendingInst=""
        strSubModule=""
        PendingInstcriteria=">="
        spinner!!.setSelection(0)

    }
}
