package com.perfect.scoreconnect.Adapter

import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.onItemClickListener
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class NotificationInfoAdapter(internal val mContext: Context, internal val jsInfo: JSONArray, internal val isDark: Boolean = false, internal val clickItem: onItemClickListener):
    RecyclerView.Adapter<RecyclerView.ViewHolder>(){
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    internal var jsonObject: JSONObject? = null

    private val avatarColors = intArrayOf(
        Color.parseColor("#E53935"), // Red
        Color.parseColor("#8E24AA"), // Purple
        Color.parseColor("#1E88E5"), // Blue
        Color.parseColor("#00897B"), // Teal
        Color.parseColor("#F4511E"), // Deep Orange
        Color.parseColor("#43A047"), // Green
        Color.parseColor("#FB8C00"), // Orange
        Color.parseColor("#6D4C41")  // Brown
    )
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.single_info_notification, parent, false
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
            if (holder is MainViewHolder) {
                val isRead = jsonObject!!.getString("readStatus")
                var message = jsonObject!!.getString("NotificationMessage")
//                val message = "ou have a scheduled event: 'Marketing Review Meeting' at 3:00 PM today in Conference Room B. Please bring your monthly report and presentation deck. Add a reminder or mark as done."
                val date = jsonObject!!.getString("NoticeDate")
                val SenderName = jsonObject!!.getString("SenderName")
                val od_mon_user = jsonObject!!.getString("ID_OdMonNotificationDetails")


                if(isRead.equals("0")){

                //    holder.lnLayout!!.setBackgroundColor(mContext.getResources().getColor(R.color.colorWhite))
                    holder.tvnew!!.setVisibility(View.VISIBLE)

                }else{

//                    holder.lnLayout!!.setBackgroundColor(
//                        mContext.getResources().getColor(R.color.greylight)
//                    )
                    holder.tvnew!!.setVisibility(
                        View.GONE
                    )

                }

                holder.tvHeader!!.setText(message)
                holder.tvDate!!.setText(date)
                holder.tvName!!.setText(SenderName)

                // Avatar: first letter + color based on sender name
                val initial = SenderName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                holder.tvInitial?.text = initial
                val colorIdx = (SenderName.firstOrNull()?.code ?: 0) % avatarColors.size
                holder.tvInitial?.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(avatarColors[colorIdx])
                }

                // Dark / light card theming
                if (isDark) {
                    holder.lnLayout?.setBackgroundColor(Color.parseColor("#0D1B2E"))
                    holder.cardRoot?.setCardBackgroundColor(Color.parseColor("#142233"))
                    holder.tvName?.setTextColor(Color.parseColor("#E8EDF5"))
                    holder.tvDate?.setTextColor(Color.parseColor("#6B84A0"))
                    holder.tvHeader?.setTextColor(Color.parseColor("#6B84A0"))
                } else {
                    holder.lnLayout?.setBackgroundColor(Color.WHITE)
                    holder.cardRoot?.setCardBackgroundColor(Color.WHITE)
                    holder.tvName?.setTextColor(Color.parseColor("#1F2933"))
                    holder.tvDate?.setTextColor(Color.parseColor("#9AA3AE"))
                    holder.tvHeader?.setTextColor(Color.parseColor("#7B8794"))
                }
                holder.lnLayout!!.setOnClickListener(){

                    holder.lnLayout!!.isEnabled = false
                    clickItem.onItemClick(od_mon_user, position)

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
        var cardRoot: CardView? = null
        var tvHeader: TextView? = null
        var tvnew: TextView? = null
        var tvDate: TextView? = null
        var tvName: TextView? = null
        var tvInitial: TextView? = null

        init {
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            cardRoot = lnLayout?.getChildAt(0) as? CardView
            tvHeader = v.findViewById<View>(R.id.tvHeader) as TextView
            tvnew = v.findViewById<View>(R.id.tvnew) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvInitial = v.findViewById(R.id.tvInitial)
        }
    }





}