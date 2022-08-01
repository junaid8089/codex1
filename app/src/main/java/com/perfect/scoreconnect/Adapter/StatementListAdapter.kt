package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class StatementListAdapter(internal val mContext: Context, internal val jsInfo: JSONArray): RecyclerView.Adapter<RecyclerView.ViewHolder>()  {

    internal var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_statementlist, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun getItemCount(): Int {
        return jsInfo.length()
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {

            jsonObject = jsInfo.getJSONObject(position)

            if (holder is StatementListAdapter.MainViewHolder) {

                /*  val date = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).parse(jsonObject!!.getString("HolidayDate"))
                  val formattedDatesString = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(date)*/

                holder.tv_date!!.setText(jsonObject!!.getString("TransDate"))
                var amt = Config.getDecimelFormate(jsonObject!!.getDouble("Amount"))
                var TransType =jsonObject!!.getString("TransType");
                if (TransType.equals("Cr")){
                    holder.tv_amount!!.setTextColor(ContextCompat.getColor(mContext!!, R.color.green))
                }
                if (TransType.equals("Dr")){
                    holder.tv_amount!!.setTextColor(ContextCompat.getColor(mContext!!, R.color.redDark))
                }
                holder.tv_amount!!.setText("₹"+amt +" "+TransType)

//                val amt1 =amt.toDouble()
//                holder.tv_Amt1!!.setText("\u20B9 " +Config.getDecimelFormate(amt1))
                holder.tv_naration!!.setText(jsonObject!!.getString("Narration"))




            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {



        var tv_date: TextView? = null
        var tv_amount: TextView? = null
        var tv_naration: TextView? = null


        init {
            tv_date = v.findViewById<View>(R.id.tv_date) as TextView
            tv_amount = v.findViewById<View>(R.id.tv_amount) as TextView
            tv_naration = v.findViewById<View>(R.id.tv_naration) as TextView


        }
    }
}