package com.perfect.scoreconnect.Adapter


import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*
import android.app.Activity
import android.content.Intent
import androidx.recyclerview.widget.GridLayoutManager
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import kotlinx.android.synthetic.main.activity_loan_action_summary.*


class LoanActionMainListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.actionmain_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                holder.tvDate.text = jsonObject!!.getString("Date")

                val jarray = jsonObject!!.getJSONArray("loanData")
                val lLayout =
                    GridLayoutManager(context, 1)
                holder.rvActionsublist!!.layoutManager = lLayout as RecyclerView.LayoutManager?
                holder.rvActionsublist!!.setHasFixedSize(true)
                val adapter = LoanActionSubListAdapter(context, jarray)
                holder.rvActionsublist!!.adapter = adapter




            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvDate: TextView
        internal var rvActionsublist: RecyclerView

        init {
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
            rvActionsublist = v.findViewById<View>(R.id.rvActionsublist) as RecyclerView
        }
    }




}
