package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Helper.onItemClickListener
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class NotificationPostInboxAdapter (internal val mContext: Context, internal val jsInfo: JSONArray, internal val clickItem: onItemClickListener):
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.single_list_inbox, parent, false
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
                val message = jsonObject!!.getString("NotificationMessage")
                val date = jsonObject!!.getString("TransDate")
               // val od_mon_user = jsonObject!!.getString("ID_OdMonNotification")

                holder.tvHeader!!.setText(message)
                holder.tvDate!!.setText(date)

                holder.lnLayout!!.setOnClickListener(){

                    holder.lnLayout!!.isEnabled = false
                    clickItem.onItemClick("",position)

                    Handler(Looper.getMainLooper()).postDelayed({
                        holder.lnLayout!!.isEnabled = true
                    }, 3000)


                }


            }


        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }
    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var lnLayout: LinearLayout? = null
        var tvHeader: TextView? = null
        var tvnew: TextView? = null
        var tvDate: TextView? = null
        init  {
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            tvHeader = v.findViewById<View>(R.id.tvHeader) as TextView
           // tvnew = v.findViewById<View>(R.id.tvnew) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
        }
    }

}