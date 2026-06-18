package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class MessageReadStatusAdpater (internal val mContext: Context, internal val jsInfo: JSONArray):
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_message_readstatus, parent, false
        )
        vh = MainViewHolder(v)
        return vh

    }

    override fun getItemCount(): Int {
        return  jsInfo.length()
    }



    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsInfo.getJSONObject(position)
            if (holder is MainViewHolder) {
                val colcor = 0
                val ReceiverName = jsonObject!!.getString("ReceiverName")
                val ReadStatus = jsonObject!!.getString("ReadStatus")
                val ReadDate = jsonObject!!.getString("ReadDate")
                val ReadTime = jsonObject!!.getString("ReadTime")


                Log.e("TAG","000000  ResdStatus   "+ReadStatus)
                holder.tvName!!.setText(ReceiverName)
                if (ReadStatus.equals("1")){
                    holder.tvDate!!.visibility  = View.VISIBLE
                    holder.tvTime!!.visibility  = View.VISIBLE
                    holder.tvDate!!.setText(ReadDate)
                    holder.tvTime!!.setText(ReadTime)
                    holder.imgStatus!!.setImageResource(R.drawable.icon_read)
                }else{
                    holder.tvDate!!.visibility  = View.GONE
                    holder.tvTime!!.visibility  = View.GONE
                    holder.imgStatus!!.setImageResource(R.drawable.icon_unread)
                }

            }


        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }
    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var lnLayout    : LinearLayout? = null
        var tvName      : TextView? = null
        var tvDate      : TextView? = null
        var tvTime      : TextView? = null
        var imgStatus   : ImageView? = null
        init  {
            lnLayout    = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            tvName      = v.findViewById<View>(R.id.tvName) as TextView
            tvDate      = v.findViewById<View>(R.id.tvDate) as TextView
            tvTime      = v.findViewById<View>(R.id.tvTime) as TextView
            imgStatus   = v.findViewById<View>(R.id.imgStatus) as ImageView
        }
    }

}