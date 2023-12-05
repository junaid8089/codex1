package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.perfect.scoreconnect.Adapter.OfflineSiteVisitAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_offlineactionsummary.*
import org.json.JSONArray

class OfflineArchActionSummaryActivity: AppCompatActivity() , View.OnClickListener  {
    lateinit var dbHelper : DBHandler
    internal var sitevisitlist = ArrayList<SiteVisitModel>()
    private var result:Boolean? = null
    var jsnarray  = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_offlineactionsummary)

        dbHelper = DBHandler(this)
        sitevisitlist =ArrayList(dbHelper.readAllArchData())

        sitevisit_data_list.visibility  = View.VISIBLE
        val gson                        = Gson()
        val listString          = gson.toJson(sitevisitlist, object : TypeToken<ArrayList<SiteVisitModel>>() {}.type)
        jsnarray                        = JSONArray(listString)
        val lLayout                     =
            GridLayoutManager(
                this@OfflineArchActionSummaryActivity,
                1
            )
            sitevisit_data_list!!.layoutManager = lLayout as RecyclerView.LayoutManager?
            sitevisit_data_list!!.setHasFixedSize(true)
        val adapter = OfflineSiteVisitAdapter(this@OfflineArchActionSummaryActivity, jsnarray)
            sitevisit_data_list!!.adapter = adapter
        setRegViews()
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        llSyncData.setOnClickListener(this)

        llArchSync.visibility = View.GONE

    }

        @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }
            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
        }
    }


}