package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class OfflineSiteVisitAdapter(
    internal var context: Context,
    internal var jsonArray: JSONArray,
    private val isDark: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null

    // ── Theme palettes ──────────────────────────────────────────────────────
    private val cardBg        = if (isDark) "#142233" else "#FFFFFF"
    private val textMain      = if (isDark) "#FFFFFF" else "#1F2933"
    private val textMuted     = if (isDark) "#6B84A0" else "#7B8794"
    private val dividerColor  = if (isDark) "#1E3450" else "#DDE4EE"
    // status chip colours – Call
    private val callChipBg    = if (isDark) "#0D3320" else "#E6F6EF"
    private val callChipText  = if (isDark) "#4CD97B" else "#11845B"
    // status chip colours – Site Visit
    private val visitChipBg   = if (isDark) "#0D2545" else "#E8F3FB"
    private val visitChipText = if (isDark) "#6EB5FF" else "#145C8A"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.offline_sitevisit_list, parent, false)
        return MainViewHolder(v)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder !is MainViewHolder) return
            val dp = context.resources.displayMetrics.density

            // ── Populate data ──────────────────────────────────────────────
            holder.tv_name.text   = jsonObject!!.getString("cusname")
            holder.tv_date.text   = jsonObject!!.getString("transdate")
            holder.tv_time.text   = jsonObject!!.getString("actiontime")

            val actionMode = jsonObject!!.getString("actionmode")
            val chipShape = { bg: String ->
                GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 14f * dp
                    setColor(Color.parseColor(bg))
                }
            }
            when (actionMode) {
                "1" -> {
                    holder.tv_status.visibility = View.VISIBLE
                    holder.tv_status.text = "Call"
                    holder.tv_status.setTextColor(Color.parseColor(callChipText))
                    holder.tv_status.background = chipShape(callChipBg)
                }
                "2" -> {
                    holder.tv_status.visibility = View.VISIBLE
                    holder.tv_status.text = "Site Visit"
                    holder.tv_status.setTextColor(Color.parseColor(visitChipText))
                    holder.tv_status.background = chipShape(visitChipBg)
                }
                else -> holder.tv_status.visibility = View.GONE
            }

            // ── Apply theme to card ────────────────────────────────────────
            // Card background
            (holder.itemView as? CardView)?.setCardBackgroundColor(Color.parseColor(cardBg))

            // Customer name
            holder.tv_name.setTextColor(Color.parseColor(textMain))

            // Divider
            holder.viewDivider.setBackgroundColor(Color.parseColor(dividerColor))

            // Date / time labels
            holder.tvDateLabel.setTextColor(Color.parseColor(textMuted))
            holder.tvTimeLabel.setTextColor(Color.parseColor(textMuted))

            // Date / time values
            holder.tv_date.setTextColor(Color.parseColor(textMain))
            holder.tv_time.setTextColor(Color.parseColor(textMain))

        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int = jsonArray.length()

    override fun getItemId(position: Int): Long = super.getItemId(position)

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tv_name: TextView    = v.findViewById(R.id.tv_name)
        val tv_date: TextView    = v.findViewById(R.id.tv_date)
        val tv_time: TextView    = v.findViewById(R.id.tv_time)
        val tv_status: TextView  = v.findViewById(R.id.tv_status)
        val viewDivider: View    = v.findViewById(R.id.viewDivider)
        val tvDateLabel: TextView = v.findViewById(R.id.tvDateLabel)
        val tvTimeLabel: TextView = v.findViewById(R.id.tvTimeLabel)
    }
}
