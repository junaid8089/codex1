package com.perfect.scoreconnect.Adapter

import android.content.Context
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
import com.perfect.scoreconnect.Helper.onItemClickListener
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class NotificationPostInboxAdapter(
    internal val mContext: Context,
    internal val jsInfo: JSONArray,
    internal val isDark: Boolean = false,
    internal val clickItem: onItemClickListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.single_list_inbox, parent, false
        )
        return MainViewHolder(v)
    }

    override fun getItemCount(): Int = jsInfo.length()

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsInfo.getJSONObject(position)
            if (holder is MainViewHolder) {
                val message = jsonObject!!.getString("NotificationMessage")
                val date = jsonObject!!.getString("TransDate")

                holder.tvHeader!!.text = message
                holder.tvDate!!.text = date

                // Dark / light card theming
                if (isDark) {
                    holder.lnLayout?.setBackgroundColor(Color.parseColor("#0D1B2E"))
                    holder.cardRoot?.setCardBackgroundColor(Color.parseColor("#142233"))
                    holder.tvHeader?.setTextColor(Color.parseColor("#6B84A0"))
                    holder.tvDate?.setTextColor(Color.parseColor("#6B84A0"))
                    // Outbox avatar — darker blue tint in dark mode
                    holder.avatarLayout?.background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.parseColor("#0D3B7A"))
                    }
                } else {
                    holder.lnLayout?.setBackgroundColor(Color.WHITE)
                    holder.cardRoot?.setCardBackgroundColor(Color.WHITE)
                    holder.tvHeader?.setTextColor(Color.parseColor("#7B8794"))
                    holder.tvDate?.setTextColor(Color.parseColor("#9AA3AE"))
                    holder.avatarLayout?.background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.parseColor("#1565C0"))
                    }
                }

                holder.lnLayout!!.setOnClickListener {
                    holder.lnLayout!!.isEnabled = false
                    clickItem.onItemClick("", position)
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
        var avatarLayout: LinearLayout? = null
        var tvHeader: TextView? = null
        var tvDate: TextView? = null

        init {
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            cardRoot = lnLayout?.getChildAt(0) as? CardView
            // avatarLayout is the first LinearLayout inside the card's content LinearLayout
            val cardContent = (cardRoot?.getChildAt(0) as? LinearLayout)
            avatarLayout = cardContent?.getChildAt(0) as? LinearLayout
            tvHeader = v.findViewById<View>(R.id.tvHeader) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
        }
    }
}
