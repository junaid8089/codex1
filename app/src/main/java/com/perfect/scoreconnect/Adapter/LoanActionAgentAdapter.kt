package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.nfc.Tag
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class LoanActionAgentAdapter (internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    var TAG : String = "LoanActionAgentAdapter"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.action_agent_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                Log.e(TAG,"0000000000001100111  "+jsonObject!!.getString("SiteVisitedCusName"))
                holder.tv_agentdate.text = jsonObject!!.getString("TransDate")
                holder.tv_agentname.text = jsonObject!!.getString("SiteVisitedCusName")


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
        return position
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tv_agentname: TextView
        internal var tv_agentdate: TextView

        init {
            tv_agentname = v.findViewById<View>(R.id.tv_agentname) as TextView
            tv_agentdate = v.findViewById<View>(R.id.tv_agentdate) as TextView

        }
    }


}