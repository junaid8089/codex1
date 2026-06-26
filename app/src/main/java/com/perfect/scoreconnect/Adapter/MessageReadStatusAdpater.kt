package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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

class MessageReadStatusAdpater(
    internal val mContext: Context,
    internal val jsInfo: JSONArray,
    internal val isDark: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null

    private val avatarColors = intArrayOf(
        Color.parseColor("#E53935"),
        Color.parseColor("#8E24AA"),
        Color.parseColor("#1E88E5"),
        Color.parseColor("#00897B"),
        Color.parseColor("#F4511E"),
        Color.parseColor("#43A047"),
        Color.parseColor("#FB8C00"),
        Color.parseColor("#6D4C41")
    )

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_message_readstatus, parent, false
        )
        return MainViewHolder(v)
    }

    override fun getItemCount(): Int = jsInfo.length()

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsInfo.getJSONObject(position)
            if (holder is MainViewHolder) {
                val receiverName = jsonObject!!.getString("ReceiverName")
                val readStatus = jsonObject!!.getString("ReadStatus")
                val readDate = jsonObject!!.getString("ReadDate")
                val readTime = jsonObject!!.getString("ReadTime")

                Log.e("TAG", "000000  ReadStatus   $readStatus")

                holder.tvName!!.text = receiverName

                // Avatar initial + color
                val initial = receiverName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                holder.tvInitialStatus?.text = initial
                val colorIdx = (receiverName.firstOrNull()?.code ?: 0) % avatarColors.size
                holder.tvInitialStatus?.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(avatarColors[colorIdx])
                }

                if (readStatus == "1") {
                    holder.tvDate!!.visibility = View.VISIBLE
                    holder.tvTime!!.visibility = View.VISIBLE
                    holder.tvDate!!.text = readDate
                    holder.tvTime!!.text = readTime
                    holder.imgStatus!!.setImageResource(R.drawable.icon_read)
                } else {
                    holder.tvDate!!.visibility = View.GONE
                    holder.tvTime!!.visibility = View.GONE
                    holder.imgStatus!!.setImageResource(R.drawable.icon_unread)
                }

                // Dark / light theming
                if (isDark) {
                    holder.lnLayout?.setBackgroundColor(Color.parseColor("#1A2535"))
                    holder.tvName?.setTextColor(Color.parseColor("#E8EDF5"))
                    holder.tvDate?.setTextColor(Color.parseColor("#6B84A0"))
                    holder.tvTime?.setTextColor(Color.parseColor("#6B84A0"))
                } else {
                    holder.lnLayout?.setBackgroundColor(Color.WHITE)
                    holder.tvName?.setTextColor(Color.parseColor("#1F2933"))
                    holder.tvDate?.setTextColor(Color.parseColor("#9AA3AE"))
                    holder.tvTime?.setTextColor(Color.parseColor("#9AA3AE"))
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        var lnLayout: LinearLayout? = null
        var tvInitialStatus: TextView? = null
        var tvName: TextView? = null
        var tvDate: TextView? = null
        var tvTime: TextView? = null
        var imgStatus: ImageView? = null

        init {
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            tvInitialStatus = v.findViewById(R.id.tvInitialStatus)
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
            tvTime = v.findViewById<View>(R.id.tvTime) as TextView
            imgStatus = v.findViewById<View>(R.id.imgStatus) as ImageView
        }
    }
}
