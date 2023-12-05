package com.perfect.scoreconnect.Adapter


import android.content.Context
import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Activity.OfflineLoanDetailsActivity
import com.perfect.scoreconnect.Activity.OfflineSitevisitRemarkActivity
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*


class DetailedConsolidatedReportAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    var isDropDownOpenList = ArrayList<Boolean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.consolidated_detailedreport_list, parent, false
        )
        vh = MainViewHolder(v)

        for (i in 0 until jsonArray.length()) {
            isDropDownOpenList.add(i, false)
        }
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)

            if (holder is MainViewHolder) {
                var status = ""
                val pos = position+1
                holder.tv_sl.text             = pos.toString()
                //holder.tv_date.text          = jsonObject!!.getString("AccountNo")
               /* holder.tv_time.text          = jsonObject!!.getString("TransDate")
                holder.tv_name.text          = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"*/

    /*            if(jsonObject!!.getString("ActionMode").equals("1"))
                {
                    status = "Call"
                }
                else if(jsonObject!!.getString("ActionMode").equals("2"))
                {
                    status = "Site Visit"
                }
                else if(jsonObject!!.getString("ActionMode").equals("3"))
                {
                    status = "SMS"
                }
                else if(jsonObject!!.getString("ActionMode").equals("4"))
                {
                    status = "Email"
                }
                else if(jsonObject!!.getString("ActionMode").equals("5"))
                {
                    status = "WhatsApp"
                }*/

                holder.tv_time.text          = jsonObject!!.getString("Date")
                holder.tv_name.text          = jsonObject!!.getString("Name")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccNo")+"]"

                if(jsonObject!!.getString("ActionMode").equals("0"))
                {
                    holder.tv_status.visibility = View.GONE
                }
                
                if(jsonObject!!.getString("ActionMode").equals("1"))
                {
                    status = "Call"+"\n"+jsonObject!!.getString("callstatus")
                }
                else if(jsonObject!!.getString("ActionMode").equals("2"))
                {
                    status = "Site Visit"
                }
                else if(jsonObject!!.getString("ActionMode").equals("3"))
                {
                    status = "SMS"
                }
                else if(jsonObject!!.getString("ActionMode").equals("4"))
                {
                    status = "Email"
                }
                else if(jsonObject!!.getString("ActionMode").equals("5"))
                {
                    status = "Social Media"
                }


                holder.tv_status.text        = status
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
        internal var tv_sl: TextView
        internal var tv_name: TextView
       // internal var tv_date: TextView
        internal var tv_time: TextView
        internal var tv_status: TextView
        init {
            tv_sl   = v.findViewById<View>(R.id.tv_sl) as TextView
            tv_name   = v.findViewById<View>(R.id.tv_name) as TextView
           // tv_date   = v.findViewById<View>(R.id.tv_date) as TextView
            tv_time = v.findViewById<View>(R.id.tv_time) as TextView
            tv_status = v.findViewById<View>(R.id.tv_status) as TextView
        }
    }
}
